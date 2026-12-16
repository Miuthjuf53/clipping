package com.metrolist.music.clip.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.media.AudioFormat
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
import com.metrolist.music.clip.model.VideoBitrateTier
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
        bitrateTier: VideoBitrateTier = VideoBitrateTier.HIGH,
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

            val needsTimeline =
                input.customization.audioReactivity != com.metrolist.music.clip.model.AudioReactivityLevel.OFF &&
                    !timelineCoversClip(input.audioTimeline, input.clipStartMs, input.clipEndMs)
            val analyzedTimeline = if (needsTimeline) {
                onProgress(0.07f, "Analyzing track rhythm & beats…")
                currentCoroutineContext().ensureActive()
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

            // Overlap AAC audio stream-copy / transcode concurrently with parallel frame rendering & GPU encode
            val audioJob = coroutineScope {
                val asyncAudio = async(Dispatchers.Default) {
                    val remuxed = tryRemuxTrimmedAacTrack(
                        sourceAudioFile = sourceAudioFile,
                        outputM4aFile = tempAudio,
                        clipStartMs = input.clipStartMs,
                        clipEndMs = input.clipEndMs,
                    )
                    if (!remuxed) {
                        tempAudio.delete()
                        transcodeTrimmedAudioToAac(
                            sourceAudioFile = sourceAudioFile,
                            outputM4aFile = tempAudio,
                            clipStartMs = input.clipStartMs,
                            clipEndMs = input.clipEndMs,
                        )
                    }
                }

                val (width, height) = renderInput.aspectRatio.dimensions(quality)
                val fps = fpsOption.fps
                val durationMs = (renderInput.clipEndMs - renderInput.clipStartMs).coerceAtLeast(1_000L)
                val totalFrames = computeExpectedFrameCount(durationMs, fps)

                val typefaceCache = ClipTypefaceCache(context)
                val workerCount = (Runtime.getRuntime().availableProcessors() - 1).coerceIn(2, 4)
                val slotCount = workerCount + 2
                val allSlots = List(slotCount) { FrameSlot(Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)) }
                val freeQueue = java.util.concurrent.ArrayBlockingQueue<FrameSlot>(slotCount).apply {
                    addAll(allSlots)
                }
                val windowLock = java.util.concurrent.locks.ReentrantLock()
                val windowCondition = windowLock.newCondition()
                val completedFrames = HashMap<Int, EncodedFrameTask>(slotCount * 2)
                var nextAssignedFrame = 0
                var expectedEncodeIdx = 0

                val aborted = java.util.concurrent.atomic.AtomicBoolean(false)
                val workerOrConsumerError = java.util.concurrent.atomic.AtomicReference<Throwable?>(null)
                val encodedCount = java.util.concurrent.atomic.AtomicInteger(0)

                val targetBitrate = computeTargetVideoBitrate(
                    quality = quality,
                    fps = fps,
                    tier = bitrateTier,
                    isYouTubeFormat = renderInput.aspectRatio.isYouTubeFormat,
                )

                val sharedAssets = com.metrolist.music.clip.render.ClipRenderPrimitives.prepareSharedExportAssets(
                    input = renderInput,
                    width = width,
                    height = height,
                )

                val backgroundAlwaysOpaque =
                    renderInput.customization.backgroundStyle == com.metrolist.music.clip.model.ClipBackgroundStyle.ALBUM_BLUR ||
                        (Color.alpha(renderInput.effectiveBgPrimary) == 255 && Color.alpha(renderInput.effectiveBgSecondary) == 255)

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
                        val progressStride = if (totalFrames > 1_200) 10 else 4
                        while (!aborted.get()) {
                            var task: EncodedFrameTask? = null
                            var done = false
                            windowLock.lock()
                            try {
                                while (!aborted.get()) {
                                    if (expectedEncodeIdx >= totalFrames) {
                                        done = true
                                        break
                                    }
                                    val ready = completedFrames.remove(expectedEncodeIdx)
                                    if (ready != null) {
                                        task = ready
                                        break
                                    }
                                    windowCondition.await(40, java.util.concurrent.TimeUnit.MILLISECONDS)
                                }
                            } finally {
                                windowLock.unlock()
                            }
                            if (done) break
                            val frameTask = task ?: continue
                            val slot = frameTask.slot ?: break

                            encoder.encodeFrame(slot.bitmap, frameTask.ptsNs)
                            val encIdx = encodedCount.incrementAndGet() - 1

                            // Return slot BEFORE advancing expectedEncodeIdx so waiting workers always find a free slot
                            freeQueue.put(slot)
                            windowLock.lock()
                            try {
                                expectedEncodeIdx++
                                windowCondition.signalAll()
                            } finally {
                                windowLock.unlock()
                            }

                            if (encIdx % progressStride == 0 || encIdx == totalFrames - 1) {
                                val videoFrac = ((encIdx + 1).toFloat() / totalFrames.toFloat()).coerceIn(0f, 1f)
                                onProgress(0.10f + 0.72f * videoFrac, "Rendering video frames (${(videoFrac * 100).toInt()}%)…")
                            }
                        }
                        if (!aborted.get()) {
                            encoder.finish()
                        }
                    } catch (t: Throwable) {
                        workerOrConsumerError.compareAndSet(null, t)
                        aborted.set(true)
                        windowLock.lock()
                        try {
                            windowCondition.signalAll()
                        } finally {
                            windowLock.unlock()
                        }
                    } finally {
                        runCatching { encoder?.release() }
                    }
                }, "clip-egl-encode")

                val workerThreads = List(workerCount) { workerIdx ->
                    Thread({
                        val renderCache = com.metrolist.music.clip.render.ClipRenderPrimitives.beginExportFrameCache(sharedAssets)
                        try {
                            while (!aborted.get()) {
                                var assignedFrame = -1
                                windowLock.lock()
                                try {
                                    while (!aborted.get()) {
                                        if (nextAssignedFrame >= totalFrames) {
                                            break
                                        }
                                        // Bounded sliding window guarantees lower-indexed frames never starve for slots
                                        if (nextAssignedFrame < expectedEncodeIdx + slotCount) {
                                            assignedFrame = nextAssignedFrame++
                                            break
                                        }
                                        windowCondition.await(40, java.util.concurrent.TimeUnit.MILLISECONDS)
                                    }
                                } finally {
                                    windowLock.unlock()
                                }
                                if (assignedFrame < 0) break

                                var slot: FrameSlot? = null
                                while (slot == null && !aborted.get()) {
                                    slot = freeQueue.poll(40, java.util.concurrent.TimeUnit.MILLISECONDS)
                                }
                                if (slot == null || aborted.get()) {
                                    slot?.let { freeQueue.offer(it) }
                                    break
                                }

                                val frameTimeMs = renderInput.clipStartMs + ((assignedFrame.toLong() * 1000L) + fps / 2L) / fps
                                if (!backgroundAlwaysOpaque) {
                                    slot.bitmap.eraseColor(Color.BLACK)
                                }
                                ClipFrameRenderer.drawFrame(
                                    canvas = slot.canvas,
                                    width = width,
                                    height = height,
                                    input = renderInput,
                                    timeMs = frameTimeMs,
                                    typefaceCache = typefaceCache,
                                )
                                val ptsNs = computeVideoPtsNs(assignedFrame, fps)
                                val task = EncodedFrameTask(slot = slot, ptsNs = ptsNs)
                                windowLock.lock()
                                try {
                                    completedFrames[assignedFrame] = task
                                    windowCondition.signalAll()
                                } finally {
                                    windowLock.unlock()
                                }
                            }
                        } catch (t: Throwable) {
                            workerOrConsumerError.compareAndSet(null, t)
                            aborted.set(true)
                            windowLock.lock()
                            try {
                                windowCondition.signalAll()
                            } finally {
                                windowLock.unlock()
                            }
                        } finally {
                            com.metrolist.music.clip.render.ClipRenderPrimitives.endExportFrameCache(renderCache)
                        }
                    }, "clip-frame-worker-$workerIdx")
                }

                encoderThread.start()
                workerThreads.forEach { it.start() }
                try {
                    while (encoderThread.isAlive) {
                        currentCoroutineContext().ensureActive()
                        workerOrConsumerError.get()?.let { throw it }
                        encoderThread.join(60L)
                    }
                    workerThreads.forEach { worker ->
                        currentCoroutineContext().ensureActive()
                        worker.join(2_000L)
                    }
                    workerOrConsumerError.get()?.let { throw it }
                } catch (t: Throwable) {
                    aborted.set(true)
                    windowLock.lock()
                    try {
                        completedFrames.clear()
                        windowCondition.signalAll()
                    } finally {
                        windowLock.unlock()
                    }
                    workerThreads.forEach { runCatching { it.join(1_000L) } }
                    runCatching { encoderThread.join(2_000L) }
                    throw t
                } finally {
                    sharedAssets.release()
                    allSlots.forEach { slot ->
                        if (!slot.bitmap.isRecycled) slot.bitmap.recycle()
                    }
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

    internal fun timelineCoversClip(
        timeline: com.metrolist.music.clip.model.ClipAudioTimeline?,
        clipStartMs: Long,
        clipEndMs: Long,
    ): Boolean {
        val samples = timeline?.samples ?: return false
        if (samples.size < 4) return false
        return samples.first().timeMs <= clipStartMs + 100L &&
            samples.last().timeMs >= clipEndMs - 100L
    }

    internal fun computeTargetVideoBitrate(
        quality: VideoQuality,
        fps: Int,
        tier: VideoBitrateTier,
        isYouTubeFormat: Boolean,
    ): Int {
        val base = quality.bitrateFor(fps = fps, tier = tier)
        val adjusted = if (isYouTubeFormat) (base * 1.15f).toInt() else base
        return adjusted.coerceIn(2_000_000, 28_000_000)
    }

    internal fun computeExpectedFrameCount(durationMs: Long, fps: Int): Int {
        val safeDur = durationMs.coerceAtLeast(1_000L)
        val safeFps = fps.coerceAtLeast(1)
        return max(1, ((safeDur * safeFps + 500L) / 1000L).toInt())
    }

    internal fun computeVideoPtsNs(frameIndex: Int, fps: Int): Long {
        val safeFps = fps.coerceAtLeast(1)
        return (frameIndex.toLong() * 1_000_000_000L) / safeFps
    }

    internal fun resolveAudioBitrateCandidates(): IntArray = intArrayOf(320_000, 256_000, 192_000)

    internal fun alignPcmByteLength(rawByteCount: Int, channels: Int): Int {
        if (rawByteCount <= 0) return 0
        val bytesPerFrame = max(1, channels * 2)
        return (rawByteCount / bytesPerFrame) * bytesPerFrame
    }

    internal fun convertFloatPcmTo16BitLe(
        src: ByteArray,
        srcOffset: Int,
        byteLength: Int,
    ): ByteArray {
        val sampleCount = byteLength / 4
        val out = ByteArray(sampleCount * 2)
        for (i in 0 until sampleCount) {
            val base = srcOffset + i * 4
            val bits = (src[base].toInt() and 0xFF) or
                ((src[base + 1].toInt() and 0xFF) shl 8) or
                ((src[base + 2].toInt() and 0xFF) shl 16) or
                ((src[base + 3].toInt() and 0xFF) shl 24)
            val f = java.lang.Float.intBitsToFloat(bits).coerceIn(-1f, 1f)
            val s = (f * 32767f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            val outIdx = i * 2
            out[outIdx] = (s and 0xFF).toByte()
            out[outIdx + 1] = ((s ushr 8) and 0xFF).toByte()
        }
        return out
    }

    internal fun downmixMultichannelPcm16ToStereo(
        src: ByteArray,
        channels: Int,
    ): ByteArray {
        if (channels <= 2) return src
        val bytesPerFrame = channels * 2
        val frameCount = src.size / bytesPerFrame
        val out = ByteArray(frameCount * 4)
        for (f in 0 until frameCount) {
            val base = f * bytesPerFrame
            // Map front-left (ch 0) and front-right (ch 1) cleanly, mixing center (ch 2) if 3+ ch
            val fl = ((src[base + 1].toInt() shl 8) or (src[base].toInt() and 0xFF)).toShort().toInt()
            val fr = ((src[base + 3].toInt() shl 8) or (src[base + 2].toInt() and 0xFF)).toShort().toInt()
            val fc = if (channels >= 3) {
                ((src[base + 5].toInt() shl 8) or (src[base + 4].toInt() and 0xFF)).toShort().toInt()
            } else {
                0
            }
            val l = (fl + (fc * 0.707f).toInt()).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            val r = (fr + (fc * 0.707f).toInt()).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            val outBase = f * 4
            out[outBase] = (l and 0xFF).toByte()
            out[outBase + 1] = ((l ushr 8) and 0xFF).toByte()
            out[outBase + 2] = (r and 0xFF).toByte()
            out[outBase + 3] = ((r ushr 8) and 0xFF).toByte()
        }
        return out
    }

    private fun tryRemuxTrimmedAacTrack(
        sourceAudioFile: File,
        outputM4aFile: File,
        clipStartMs: Long,
        clipEndMs: Long,
    ): Boolean {
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        return try {
            extractor.setDataSource(sourceAudioFile.absolutePath)
            var audioTrackIndex = -1
            var inputFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime == MediaFormat.MIMETYPE_AUDIO_AAC) {
                    audioTrackIndex = i
                    inputFormat = fmt
                    break
                }
            }
            if (audioTrackIndex < 0 || inputFormat == null) return false

            extractor.selectTrack(audioTrackIndex)
            val formatDurationUs = if (inputFormat.containsKey(MediaFormat.KEY_DURATION)) {
                inputFormat.getLong(MediaFormat.KEY_DURATION).coerceAtLeast(1_000_000L)
            } else {
                Long.MAX_VALUE
            }
            val rawStartUs = max(0L, clipStartMs * 1000L)
            val clipStartUs = min(rawStartUs, max(0L, formatDurationUs - 500_000L))
            val clipEndUs = min(max(clipStartUs + 1_000_000L, clipEndMs * 1000L), formatDurationUs)

            if (clipStartUs > 0L) {
                extractor.seekTo(clipStartUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            } else {
                extractor.seekTo(0L, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            }

            val m4aMuxer = MediaMuxer(outputM4aFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            muxer = m4aMuxer
            val outTrack = m4aMuxer.addTrack(inputFormat)
            m4aMuxer.start()
            muxerStarted = true

            val buffer = ByteBuffer.allocateDirect(256 * 1024)
            val info = MediaCodec.BufferInfo()
            var firstPtsUs: Long? = null
            var lastWrittenPtsUs = -1L
            var framesWritten = 0

            while (true) {
                val size = extractor.readSampleData(buffer, 0)
                if (size < 0) break
                val sampleTimeUs = extractor.sampleTime
                if (sampleTimeUs < 0L) {
                    extractor.advance()
                    continue
                }
                if (sampleTimeUs > clipEndUs + 25_000L) break

                // Include sample at or just preceding clipStartUs (<= 1 AAC frame) to prevent leading gap
                if (sampleTimeUs + 24_000L >= clipStartUs) {
                    val baseUs = firstPtsUs ?: sampleTimeUs.also { firstPtsUs = it }
                    val shiftedPtsUs = max(0L, sampleTimeUs - baseUs)
                    if (shiftedPtsUs > lastWrittenPtsUs) {
                        info.offset = 0
                        info.size = size
                        info.presentationTimeUs = shiftedPtsUs
                        info.flags = mapSampleFlags(extractor.sampleFlags)
                        m4aMuxer.writeSampleData(outTrack, buffer, info)
                        lastWrittenPtsUs = shiftedPtsUs
                        framesWritten++
                    }
                }
                extractor.advance()
            }
            framesWritten >= 10 && outputM4aFile.exists() && outputM4aFile.length() > 1024L
        } catch (_: Exception) {
            false
        } finally {
            runCatching { if (muxerStarted) muxer?.stop() }
            runCatching { muxer?.release() }
            runCatching { extractor.release() }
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
        var encoded = transcodeTrimmedPass(
            sourceAudioFile = sourceAudioFile,
            outputM4aFile = outputM4aFile,
            clipStartMs = clipStartMs,
            clipEndMs = clipEndMs,
            useSeek = true,
        )
        if (encoded == 0L && clipStartMs > 450L) {
            outputM4aFile.delete()
            encoded = transcodeTrimmedPass(
                sourceAudioFile = sourceAudioFile,
                outputM4aFile = outputM4aFile,
                clipStartMs = clipStartMs,
                clipEndMs = clipEndMs,
                useSeek = false,
            )
        }
        if (encoded == 0L) {
            throw ClipExportException("Could not decode audio for the selected clip range.")
        }
    }

    private suspend fun transcodeTrimmedPass(
        sourceAudioFile: File,
        outputM4aFile: File,
        clipStartMs: Long,
        clipEndMs: Long,
        useSeek: Boolean,
    ): Long = withContext(Dispatchers.Default) {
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
            val formatDurationUs = if (inputFormat.containsKey(MediaFormat.KEY_DURATION)) {
                inputFormat.getLong(MediaFormat.KEY_DURATION).coerceAtLeast(1_000_000L)
            } else {
                Long.MAX_VALUE
            }
            val rawClipStartUs = max(0L, clipStartMs * 1000L)
            val clipStartUs = min(rawClipStartUs, max(0L, formatDurationUs - 500_000L))
            val clipEndUs = min(
                max(clipStartUs + 1_000_000L, clipEndMs * 1000L),
                formatDurationUs,
            )
            if (useSeek) {
                val seekTargetUs = max(0L, clipStartUs - 400_000L)
                extractor.seekTo(seekTargetUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            } else {
                extractor.seekTo(0L, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            }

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

            var encoderChannelCount = channelCount.coerceIn(1, 2)
            var isFloatPcm = false
            if (inputFormat.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                isFloatPcm = inputFormat.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT
            }

            decoder = MediaCodec.createDecoderByType(inputMime)
            decoder.configure(inputFormat, null, null, 0)
            decoder.start()

            val aacMuxer = MediaMuxer(outputM4aFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            muxer = aacMuxer

            fun createEncoder(sr: Int, ch: Int): MediaCodec {
                val safeCh = ch.coerceIn(1, 2)
                var lastErr: Exception? = null
                for (bitrateCandidate in resolveAudioBitrateCandidates()) {
                    val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
                    try {
                        val aacFmt = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sr, safeCh).apply {
                            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                            setInteger(MediaFormat.KEY_BIT_RATE, bitrateCandidate)
                            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 262_144)
                        }
                        codec.configure(aacFmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                        codec.start()
                        encoderChannelCount = safeCh
                        return codec
                    } catch (e: Exception) {
                        lastErr = e
                        runCatching { codec.release() }
                    }
                }
                throw lastErr ?: ClipExportException("Unable to configure AAC audio encoder.")
            }

            var audioMuxTrack = -1
            var inputEos = false
            var decodeEos = false
            var encodeEos = false
            var encoderInputEnded = false
            var encodedSamplesWritten = 0L

            val decInfo = MediaCodec.BufferInfo()
            val encInfo = MediaCodec.BufferInfo()
            var scratchBytes = ByteArray(16_384)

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
                val bytesPerFrame = max(1, encoderChannelCount * 2)
                var pos = offset
                val end = offset + alignPcmByteLength(length, encoderChannelCount)
                while (pos + bytesPerFrame <= end) {
                    val encInIdx = enc.dequeueInputBuffer(5_000L)
                    if (encInIdx >= 0) {
                        val encBuf = enc.getInputBuffer(encInIdx) ?: break
                        encBuf.clear()
                        val toWrite = alignPcmByteLength(min(end - pos, encBuf.remaining()), encoderChannelCount)
                        if (toWrite <= 0) break
                        encBuf.put(pcmBytes, pos, toWrite)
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
                        isFloatPcm = outFmt.containsKey(MediaFormat.KEY_PCM_ENCODING) &&
                            outFmt.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT
                        if (encoder == null) {
                            encoder = createEncoder(sampleRate, channelCount)
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = decoder.getOutputBuffer(outIdx)
                        if (outBuf != null && decInfo.size > 0) {
                            outBuf.position(decInfo.offset)
                            outBuf.limit(decInfo.offset + decInfo.size)

                            val srcBytesPerSample = if (isFloatPcm) 4 else 2
                            val srcBytesPerFrame = max(1, channelCount * srcBytesPerSample)
                            val chunkFrames = decInfo.size / srcBytesPerFrame
                            val chunkStartUs = decInfo.presentationTimeUs
                            val chunkDurationUs = (chunkFrames.toLong() * 1_000_000L) / sampleRate
                            val chunkEndUs = chunkStartUs + chunkDurationUs

                            if (chunkEndUs > clipStartUs && chunkStartUs < clipEndUs) {
                                if (scratchBytes.size < decInfo.size) {
                                    scratchBytes = ByteArray(decInfo.size)
                                }
                                outBuf.get(scratchBytes, 0, decInfo.size)

                                val skipStartUs = max(0L, clipStartUs - chunkStartUs)
                                val keepEndUs = min(chunkDurationUs, clipEndUs - chunkStartUs)
                                val startFrame = ((skipStartUs * sampleRate) / 1_000_000L).toInt()
                                    .coerceIn(0, chunkFrames)
                                val endFrame = ((keepEndUs * sampleRate) / 1_000_000L).toInt()
                                    .coerceIn(startFrame, chunkFrames)

                                val byteStart = startFrame * srcBytesPerFrame
                                val byteLen = (endFrame - startFrame) * srcBytesPerFrame
                                if (byteLen > 0) {
                                    val pcm16Raw = if (isFloatPcm) {
                                        convertFloatPcmTo16BitLe(scratchBytes, byteStart, byteLen)
                                    } else {
                                        scratchBytes.copyOfRange(byteStart, byteStart + byteLen)
                                    }
                                    val pcm16Stereo = if (channelCount > 2) {
                                        downmixMultichannelPcm16ToStereo(pcm16Raw, channelCount)
                                    } else {
                                        pcm16Raw
                                    }
                                    feedPcmToEncoder(pcm16Stereo, 0, pcm16Stereo.size)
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

            val enc = encoder
            if (encodedSamplesWritten > 0L && enc != null && !encoderInputEnded) {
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
            encodedSamplesWritten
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
