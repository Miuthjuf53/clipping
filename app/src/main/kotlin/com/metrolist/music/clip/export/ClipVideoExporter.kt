package com.metrolist.music.clip.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.media3.datasource.cache.Cache
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.VideoFps
import com.metrolist.music.clip.model.VideoQuality
import com.metrolist.music.clip.render.ClipFrameRenderer
import com.metrolist.music.clip.render.ClipTypefaceCache
import com.metrolist.music.db.MusicDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class ExportResult(
    val uri: Uri,
    val displayPath: String,
)

object ClipVideoExporter {

    suspend fun exportClip(
        context: Context,
        input: ClipRenderInput,
        quality: VideoQuality,
        fpsOption: VideoFps,
        database: MusicDatabase,
        downloadCache: Cache,
        playerCache: Cache,
        onProgress: (progress: Float, stage: String) -> Unit,
    ): ExportResult = withContext(Dispatchers.Default) {
        val workDir = File(context.cacheDir, "clip_work_${System.currentTimeMillis()}")
        workDir.mkdirs()

        val tempVideo = File(workDir, "video_only.mp4")
        val tempAudio = File(workDir, "audio_only.m4a")
        val tempFinal = File(workDir, "muxed_clip.mp4")

        try {
            onProgress(0.03f, "Preparing audio segment…")
            currentCoroutineContext().ensureActive()

            val sourceAudioFile = ClipAudioExtractor.extractAudioToTempFile(
                context = context,
                songId = input.songId,
                database = database,
                downloadCache = downloadCache,
                playerCache = playerCache,
                workDir = workDir,
            )

            onProgress(0.07f, "Analyzing track rhythm & beats…")
            currentCoroutineContext().ensureActive()
            val analyzedTimeline = if (input.customization.audioReactivity != com.metrolist.music.clip.model.AudioReactivityLevel.OFF) {
                ClipAudioAnalyzer.analyzeAudioFile(
                    sourceAudioFile = sourceAudioFile,
                    clipStartMs = input.clipStartMs,
                    clipEndMs = input.clipEndMs,
                ) ?: input.audioTimeline
            } else {
                input.audioTimeline
            }
            val renderInput = if (analyzedTimeline != null) {
                input.copy(audioTimeline = analyzedTimeline)
            } else {
                input
            }

            onProgress(0.10f, "Rendering video frames…")
            currentCoroutineContext().ensureActive()

            // Overlap AAC audio transcode concurrently with GPU/CPU video rendering
            val audioJob = coroutineScope {
                val asyncAudio = async(Dispatchers.Default) {
                    transcodeTrimmedAudioToAac(
                        sourceAudioFile = sourceAudioFile,
                        outputM4aFile = tempAudio,
                        clipStartMs = input.clipStartMs,
                        clipEndMs = input.clipEndMs,
                    )
                }

                val (width, height) = renderInput.aspectRatio.dimensions(quality)
                val fps = fpsOption.fps
                val durationMs = (renderInput.clipEndMs - renderInput.clipStartMs).coerceAtLeast(1_000L)
                val totalFrames = max(1, ((durationMs * fps) / 1000L).toInt())

                val typefaceCache = ClipTypefaceCache(context)
                val slotA = FrameSlot(Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888))
                val slotB = FrameSlot(Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888))
                val freeQueue = java.util.concurrent.ArrayBlockingQueue<FrameSlot>(2).apply {
                    add(slotA)
                    add(slotB)
                }
                val readyQueue = java.util.concurrent.ArrayBlockingQueue<EncodedFrameTask>(2)
                val aborted = java.util.concurrent.atomic.AtomicBoolean(false)
                val consumerError = java.util.concurrent.atomic.AtomicReference<Throwable?>(null)
                val encodedCount = java.util.concurrent.atomic.AtomicInteger(0)

                val targetBitrate = if (renderInput.aspectRatio.isYouTubeFormat) {
                    (quality.bitrateBps * 5) / 4
                } else {
                    quality.bitrateBps
                }

                val encoderThread = Thread({
                    var encoder: EglBitmapVideoEncoder? = null
                    try {
                        encoder = EglBitmapVideoEncoder(
                            width = width,
                            height = height,
                            fps = fps,
                            bitrateBps = targetBitrate,
                            outputFile = tempVideo,
                        )
                        while (!aborted.get()) {
                            val task = readyQueue.poll(40, java.util.concurrent.TimeUnit.MILLISECONDS) ?: continue
                            val slot = task.slot ?: break // Poison pill -> clean EOS
                            encoder.encodeFrame(slot.bitmap, task.ptsNs)
                            encodedCount.incrementAndGet()
                            while (!aborted.get()) {
                                if (freeQueue.offer(slot, 40, java.util.concurrent.TimeUnit.MILLISECONDS)) break
                            }
                        }
                        if (!aborted.get()) {
                            encoder.finish()
                        }
                    } catch (t: Throwable) {
                        consumerError.compareAndSet(null, t)
                        aborted.set(true)
                    } finally {
                        runCatching { encoder?.release() }
                    }
                }, "clip-egl-encode")

                val backgroundAlwaysOpaque =
                    renderInput.customization.backgroundStyle == com.metrolist.music.clip.model.ClipBackgroundStyle.ALBUM_BLUR ||
                        (Color.alpha(renderInput.effectiveBgPrimary) == 255 && Color.alpha(renderInput.effectiveBgSecondary) == 255)

                encoderThread.start()
                val renderCache = com.metrolist.music.clip.render.ClipRenderPrimitives.beginExportFrameCache()
                try {
                    val progressStride = if (totalFrames > 1_200) 10 else 4
                    for (frameIndex in 0 until totalFrames) {
                        currentCoroutineContext().ensureActive()
                        consumerError.get()?.let { throw it }

                        var freeSlot: FrameSlot? = null
                        while (freeSlot == null) {
                            currentCoroutineContext().ensureActive()
                            consumerError.get()?.let { throw it }
                            freeSlot = freeQueue.poll(40, java.util.concurrent.TimeUnit.MILLISECONDS)
                        }

                        val frameTimeMs = renderInput.clipStartMs + (frameIndex * 1000L) / fps
                        if (!backgroundAlwaysOpaque) {
                            freeSlot.bitmap.eraseColor(Color.BLACK)
                        }
                        ClipFrameRenderer.drawFrame(
                            canvas = freeSlot.canvas,
                            width = width,
                            height = height,
                            input = renderInput,
                            timeMs = frameTimeMs,
                            typefaceCache = typefaceCache,
                        )
                        val ptsNs = (frameIndex * 1_000_000_000L) / fps
                        val task = EncodedFrameTask(slot = freeSlot, ptsNs = ptsNs)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            consumerError.get()?.let { throw it }
                            if (readyQueue.offer(task, 40, java.util.concurrent.TimeUnit.MILLISECONDS)) break
                        }

                        if (frameIndex % progressStride == 0 || frameIndex == totalFrames - 1) {
                            val encFrames = max(encodedCount.get(), frameIndex)
                            val videoFrac = ((encFrames + 1).toFloat() / totalFrames.toFloat()).coerceIn(0f, 1f)
                            onProgress(0.10f + 0.72f * videoFrac, "Rendering video frames (${(videoFrac * 100).toInt()}%)…")
                        }
                    }

                    // Signal clean EOS and wait for encoder thread completion
                    val eosTask = EncodedFrameTask(slot = null, ptsNs = -1L)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        consumerError.get()?.let { throw it }
                        if (readyQueue.offer(eosTask, 40, java.util.concurrent.TimeUnit.MILLISECONDS)) break
                    }
                    encoderThread.join()
                    consumerError.get()?.let { throw it }
                } catch (t: Throwable) {
                    aborted.set(true)
                    readyQueue.clear()
                    readyQueue.offer(EncodedFrameTask(slot = null, ptsNs = -1L))
                    runCatching { encoderThread.join(2_000L) }
                    throw t
                } finally {
                    com.metrolist.music.clip.render.ClipRenderPrimitives.endExportFrameCache(renderCache)
                    if (!slotA.bitmap.isRecycled) slotA.bitmap.recycle()
                    if (!slotB.bitmap.isRecycled) slotB.bitmap.recycle()
                }

                currentCoroutineContext().ensureActive()
                onProgress(0.84f, "Finalizing audio track…")
                asyncAudio.await()
            }
            @Suppress("UNUSED_VARIABLE")
            val unused = audioJob

            currentCoroutineContext().ensureActive()
            onProgress(0.90f, "Muxing MP4 video…")
            muxVideoAndAudio(
                videoFile = tempVideo,
                audioFile = tempAudio,
                outputFile = tempFinal,
            )

            currentCoroutineContext().ensureActive()
            onProgress(0.96f, "Saving to Movies…")
            val result = saveMp4ToMovies(context, tempFinal, input.title)
            onProgress(1.0f, "Saved to Movies")
            result
        } catch (e: ClipExportException) {
            throw e
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            throw ClipExportException(
                e.message?.takeIf { it.isNotBlank() } ?: "Could not export video. Try lowering resolution or FPS.",
                e,
            )
        } finally {
            runCatching { workDir.deleteRecursively() }
        }
    }

    private class FrameSlot(val bitmap: Bitmap) {
        val canvas = Canvas(bitmap)
    }

    private class EncodedFrameTask(
        val slot: FrameSlot?,
        val ptsNs: Long,
    )

    private suspend fun transcodeTrimmedAudioToAac(
        sourceAudioFile: File,
        outputM4aFile: File,
        clipStartMs: Long,
        clipEndMs: Long,
    ) = withContext(Dispatchers.Default) {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var muxerStarted = false

        try {
            extractor.setDataSource(sourceAudioFile.absolutePath)
            var audioTrackIndex = -1
            var inputFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    inputFormat = fmt
                    break
                }
            }
            if (audioTrackIndex < 0 || inputFormat == null) {
                throw ClipExportException("No audio stream found for this track.")
            }

            extractor.selectTrack(audioTrackIndex)
            val clipStartUs = max(0L, clipStartMs * 1000L)
            val clipEndUs = max(clipStartUs + 1_000_000L, clipEndMs * 1000L)
            val seekTargetUs = max(0L, clipStartUs - 400_000L)
            extractor.seekTo(seekTargetUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

            val inputMime = inputFormat.getString(MediaFormat.KEY_MIME)
                ?: throw ClipExportException("Unsupported audio format.")
            var sampleRate = if (inputFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            } else {
                44100
            }
            var channelCount = if (inputFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            } else {
                2
            }

            decoder = MediaCodec.createDecoderByType(inputMime)
            decoder.configure(inputFormat, null, null, 0)
            decoder.start()

            val aacMuxer = MediaMuxer(outputM4aFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            muxer = aacMuxer

            fun createEncoder(sr: Int, ch: Int): MediaCodec {
                val aacFmt = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sr, ch).apply {
                    setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                    setInteger(MediaFormat.KEY_BIT_RATE, 192_000)
                    setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 262_144)
                }
                return MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
                    configure(aacFmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                    start()
                }
            }

            var audioMuxTrack = -1
            var inputEos = false
            var decodeEos = false
            var encodeEos = false
            var encoderInputEnded = false
            var encodedSamplesWritten = 0L

            val decInfo = MediaCodec.BufferInfo()
            val encInfo = MediaCodec.BufferInfo()

            fun drainEncoder(endOfStream: Boolean) {
                val enc = encoder ?: return
                val timeoutUs = if (endOfStream) 10_000L else 0L
                while (!encodeEos) {
                    val outIdx = enc.dequeueOutputBuffer(encInfo, timeoutUs)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (!muxerStarted) {
                                audioMuxTrack = aacMuxer.addTrack(enc.outputFormat)
                                aacMuxer.start()
                                muxerStarted = true
                            }
                        }
                        outIdx >= 0 -> {
                            val outBuf = enc.getOutputBuffer(outIdx)
                            if (outBuf != null) {
                                if ((encInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                                    encInfo.size = 0
                                }
                                if (encInfo.size > 0 && muxerStarted && audioMuxTrack >= 0) {
                                    outBuf.position(encInfo.offset)
                                    outBuf.limit(encInfo.offset + encInfo.size)
                                    aacMuxer.writeSampleData(audioMuxTrack, outBuf, encInfo)
                                }
                            }
                            enc.releaseOutputBuffer(outIdx, false)
                            if ((encInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                encodeEos = true
                                break
                            }
                        }
                    }
                }
            }

            fun feedPcmToEncoder(pcmBytes: ByteArray, offset: Int, length: Int) {
                val enc = encoder ?: createEncoder(sampleRate, channelCount).also { encoder = it }
                var pos = offset
                val end = offset + length
                while (pos < end) {
                    val encInIdx = enc.dequeueInputBuffer(5_000L)
                    if (encInIdx >= 0) {
                        val encBuf = enc.getInputBuffer(encInIdx) ?: break
                        encBuf.clear()
                        val toWrite = min(end - pos, encBuf.remaining())
                        encBuf.put(pcmBytes, pos, toWrite)
                        val bytesPerFrame = max(1, channelCount * 2)
                        val samplesInChunk = toWrite / bytesPerFrame
                        val ptsUs = (encodedSamplesWritten * 1_000_000L) / sampleRate
                        enc.queueInputBuffer(encInIdx, 0, toWrite, ptsUs, 0)
                        encodedSamplesWritten += samplesInChunk
                        pos += toWrite
                    }
                    drainEncoder(endOfStream = false)
                }
            }

            while (!decodeEos) {
                currentCoroutineContext().ensureActive()

                if (!inputEos) {
                    val inIdx = decoder.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val inBuf = decoder.getInputBuffer(inIdx)!!
                        val read = extractor.readSampleData(inBuf, 0)
                        if (read < 0) {
                            decoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputEos = true
                        } else {
                            val sampleTimeUs = extractor.sampleTime
                            decoder.queueInputBuffer(inIdx, 0, read, sampleTimeUs, 0)
                            extractor.advance()
                            if (sampleTimeUs > clipEndUs + 250_000L) {
                                inputEos = true
                                val eosIdx = decoder.dequeueInputBuffer(5_000L)
                                if (eosIdx >= 0) {
                                    decoder.queueInputBuffer(
                                        eosIdx,
                                        0,
                                        0,
                                        0L,
                                        MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                                    )
                                }
                            }
                        }
                    }
                }

                val outIdx = decoder.dequeueOutputBuffer(decInfo, 5_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = decoder.outputFormat
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channelCount = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                        }
                        if (encoder == null) {
                            encoder = createEncoder(sampleRate, channelCount)
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = decoder.getOutputBuffer(outIdx)
                        if (outBuf != null && decInfo.size > 0) {
                            outBuf.position(decInfo.offset)
                            outBuf.limit(decInfo.offset + decInfo.size)

                            val bytesPerFrame = max(1, channelCount * 2)
                            val chunkFrames = decInfo.size / bytesPerFrame
                            val chunkStartUs = decInfo.presentationTimeUs
                            val chunkDurationUs = (chunkFrames.toLong() * 1_000_000L) / sampleRate
                            val chunkEndUs = chunkStartUs + chunkDurationUs

                            if (chunkEndUs > clipStartUs && chunkStartUs < clipEndUs) {
                                val rawBytes = ByteArray(decInfo.size)
                                outBuf.get(rawBytes)

                                val skipStartUs = max(0L, clipStartUs - chunkStartUs)
                                val keepEndUs = min(chunkDurationUs, clipEndUs - chunkStartUs)
                                val startFrame = ((skipStartUs * sampleRate) / 1_000_000L).toInt()
                                    .coerceIn(0, chunkFrames)
                                val endFrame = ((keepEndUs * sampleRate) / 1_000_000L).toInt()
                                    .coerceIn(startFrame, chunkFrames)

                                val byteStart = startFrame * bytesPerFrame
                                val byteLen = (endFrame - startFrame) * bytesPerFrame
                                if (byteLen > 0) {
                                    feedPcmToEncoder(rawBytes, byteStart, byteLen)
                                }
                            }
                        }
                        decoder.releaseOutputBuffer(outIdx, false)
                        if ((decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            decodeEos = true
                        }
                    }
                }
            }

            if (encodedSamplesWritten == 0L) {
                throw ClipExportException("Could not decode audio for the selected clip range.")
            }

            val enc = encoder
            if (enc != null && !encoderInputEnded) {
                val encInIdx = enc.dequeueInputBuffer(10_000L)
                if (encInIdx >= 0) {
                    val ptsUs = (encodedSamplesWritten * 1_000_000L) / sampleRate
                    enc.queueInputBuffer(
                        encInIdx,
                        0,
                        0,
                        ptsUs,
                        MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                    )
                    encoderInputEnded = true
                }
                drainEncoder(endOfStream = true)
            }
        } finally {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            runCatching { encoder?.stop() }
            runCatching { encoder?.release() }
            runCatching { if (muxerStarted) muxer?.stop() }
            runCatching { muxer?.release() }
            runCatching { extractor.release() }
        }
    }

    private fun muxVideoAndAudio(
        videoFile: File,
        audioFile: File,
        outputFile: File,
    ) {
        val videoExtractor = MediaExtractor()
        val audioExtractor = MediaExtractor()
        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var muxerStarted = false

        try {
            videoExtractor.setDataSource(videoFile.absolutePath)
            var vTrack = -1
            var vFormat: MediaFormat? = null
            for (i in 0 until videoExtractor.trackCount) {
                val fmt = videoExtractor.getTrackFormat(i)
                if ((fmt.getString(MediaFormat.KEY_MIME) ?: "").startsWith("video/")) {
                    vTrack = i
                    vFormat = fmt
                    break
                }
            }

            audioExtractor.setDataSource(audioFile.absolutePath)
            var aTrack = -1
            var aFormat: MediaFormat? = null
            for (i in 0 until audioExtractor.trackCount) {
                val fmt = audioExtractor.getTrackFormat(i)
                if ((fmt.getString(MediaFormat.KEY_MIME) ?: "").startsWith("audio/")) {
                    aTrack = i
                    aFormat = fmt
                    break
                }
            }

            if (vTrack < 0 || vFormat == null || aTrack < 0 || aFormat == null) {
                throw ClipExportException("Failed to combine video and audio tracks.")
            }

            videoExtractor.selectTrack(vTrack)
            audioExtractor.selectTrack(aTrack)

            val outVideoTrack = muxer.addTrack(vFormat)
            val outAudioTrack = muxer.addTrack(aFormat)
            muxer.start()
            muxerStarted = true

            val buffer = ByteBuffer.allocateDirect(512 * 1024)
            val info = MediaCodec.BufferInfo()

            // Copy all video frames
            while (true) {
                val size = videoExtractor.readSampleData(buffer, 0)
                if (size < 0) break
                info.offset = 0
                info.size = size
                info.presentationTimeUs = max(0L, videoExtractor.sampleTime)
                info.flags = mapSampleFlags(videoExtractor.sampleFlags)
                muxer.writeSampleData(outVideoTrack, buffer, info)
                videoExtractor.advance()
            }

            // Copy all audio frames
            while (true) {
                val size = audioExtractor.readSampleData(buffer, 0)
                if (size < 0) break
                info.offset = 0
                info.size = size
                info.presentationTimeUs = max(0L, audioExtractor.sampleTime)
                info.flags = mapSampleFlags(audioExtractor.sampleFlags)
                muxer.writeSampleData(outAudioTrack, buffer, info)
                audioExtractor.advance()
            }
        } finally {
            runCatching { if (muxerStarted) muxer.stop() }
            runCatching { muxer.release() }
            runCatching { videoExtractor.release() }
            runCatching { audioExtractor.release() }
        }
    }

    private fun mapSampleFlags(extractorFlags: Int): Int {
        var flags = 0
        if ((extractorFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
            flags = flags or MediaCodec.BUFFER_FLAG_KEY_FRAME
        }
        return flags
    }

    private suspend fun saveMp4ToMovies(
        context: Context,
        sourceFile: File,
        songTitle: String,
    ): ExportResult = withContext(Dispatchers.IO) {
        val safeTitle = songTitle
            .replace(Regex("[^a-zA-Z0-9._-]+"), "_")
            .trim('_')
            .take(28)
            .ifBlank { "Track" }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "MetrolistClip_${safeTitle}_$timestamp.mp4"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_MOVIES}/MetrolistClip",
                )
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }

            val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val uri = resolver.insert(collection, values)
                ?: throw ClipExportException("Could not create video file in Movies folder.")

            try {
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(sourceFile).use { input ->
                        input.copyTo(out, 64 * 1024)
                    }
                    out.flush()
                } ?: throw ClipExportException("Could not write video to Movies folder.")

                val publishValues = ContentValues().apply {
                    put(MediaStore.Video.Media.IS_PENDING, 0)
                }
                resolver.update(uri, publishValues, null, null)
                return@withContext ExportResult(
                    uri = uri,
                    displayPath = "Movies/MetrolistClip/$fileName",
                )
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                throw ClipExportException("Failed saving clip to Movies.", e)
            }
        } else {
            val publicMovies = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
            val publicDir = File(publicMovies, "MetrolistClip")
            val targetDir = if (publicDir.exists() || publicDir.mkdirs()) {
                publicDir
            } else {
                File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "MetrolistClip").apply {
                    mkdirs()
                }
            }
            val destFile = File(targetDir, fileName)
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(destFile).use { out ->
                    input.copyTo(out, 64 * 1024)
                    out.flush()
                }
            }
            MediaScannerConnection.scanFile(
                context,
                arrayOf(destFile.absolutePath),
                arrayOf("video/mp4"),
                null,
            )
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.FileProvider",
                destFile,
            )
            return@withContext ExportResult(
                uri = uri,
                displayPath = "Movies/MetrolistClip/$fileName",
            )
        }
    }
}
