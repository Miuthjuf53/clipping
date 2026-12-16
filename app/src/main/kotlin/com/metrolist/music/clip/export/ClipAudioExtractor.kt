package com.metrolist.music.clip.export

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.ConnectivityManager
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import androidx.media3.common.C
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.ContentMetadata
import androidx.media3.datasource.okhttp.OkHttpDataSource
import com.metrolist.innertube.YouTube
import com.metrolist.innertubex.extraction.ContentHints
import com.metrolist.music.constants.AudioQuality
import com.metrolist.music.db.MusicDatabase
import com.metrolist.music.utils.InnerTubeXPlayer
import java.nio.ByteBuffer
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import java.io.File
import java.io.FileOutputStream

class ClipExportException(message: String, cause: Throwable? = null) : Exception(message, cause)

object ClipAudioExtractor {
    private const val MAX_STREAM_ATTEMPTS = 3

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .callTimeout(90, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .proxy(YouTube.proxy)
            .proxyAuthenticator { _, response ->
                YouTube.proxyAuth?.let { auth ->
                    response.request.newBuilder()
                        .header("Proxy-Authorization", auth)
                        .build()
                } ?: response.request
            }
            .build()
    }

    suspend fun copyCachedAudioIfAvailable(
        songId: String,
        downloadCache: Cache,
        playerCache: Cache,
        workDir: File,
    ): File? = withContext(Dispatchers.IO) {
        if (songId.isBlank()) return@withContext null
        workDir.mkdirs()
        val outputFile = File(workDir, "clip_audio_src_$songId.bin")
        if (outputFile.exists() && isValidAudioFile(outputFile)) {
            return@withContext outputFile
        }
        outputFile.delete()

        if (tryCopyFullyCached(downloadCache, songId, workDir, outputFile)) {
            return@withContext outputFile
        }
        if (tryCopyFullyCached(playerCache, songId, workDir, outputFile)) {
            return@withContext outputFile
        }
        null
    }

    private const val MIN_EXPORT_CACHED_BITRATE_BPS = 96_000L

    internal fun resolveExportAudioQuality(): AudioQuality = AudioQuality.HIGH

    internal fun hasAdequateAudioBitrate(file: File): Boolean {
        val bitrate = probeAudioBitrateBps(file) ?: return true
        return bitrate >= MIN_EXPORT_CACHED_BITRATE_BPS
    }

    internal fun probeAudioBitrateBps(file: File): Long? {
        if (!file.exists() || file.length() < 1024L) return null
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(file.absolutePath)
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (!mime.startsWith("audio/")) continue
                if (fmt.containsKey(MediaFormat.KEY_BIT_RATE)) {
                    val b = fmt.getInteger(MediaFormat.KEY_BIT_RATE).toLong()
                    if (b > 0L) return b
                }
                if (fmt.containsKey(MediaFormat.KEY_DURATION)) {
                    val durUs = fmt.getLong(MediaFormat.KEY_DURATION)
                    if (durUs > 1_000_000L) {
                        return (file.length() * 8_000_000L) / durUs
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        } finally {
            runCatching { extractor.release() }
        }
    }

    suspend fun extractAudioToTempFile(
        context: Context,
        songId: String,
        database: MusicDatabase,
        downloadCache: Cache,
        playerCache: Cache,
        workDir: File,
    ): File = withContext(Dispatchers.IO) {
        if (songId.isBlank()) {
            throw ClipExportException("No track selected for audio extraction.")
        }
        workDir.mkdirs()
        val outputFile = File(workDir, "clip_audio_src_$songId.bin")
        if (outputFile.exists() && isValidAudioFile(outputFile) && hasAdequateAudioBitrate(outputFile)) {
            return@withContext outputFile
        }
        outputFile.delete()

        // 1. Try offline download cache first
        if (tryCopyFullyCached(downloadCache, songId, workDir, outputFile)) {
            return@withContext outputFile
        }

        // 2. Check player cache; only accept immediately if bitrate meets high-quality export floor
        val cachedFallback = File(workDir, "clip_audio_cached_fallback_$songId.bin")
        cachedFallback.delete()
        val hasCachedFallback = tryCopyFullyCached(playerCache, songId, workDir, cachedFallback)
        if (hasCachedFallback && hasAdequateAudioBitrate(cachedFallback)) {
            if (cachedFallback.renameTo(outputFile)) {
                return@withContext outputFile
            }
            cachedFallback.copyTo(outputFile, overwrite = true)
            cachedFallback.delete()
            if (isValidAudioFile(outputFile)) {
                return@withContext outputFile
            }
        }

        // 3. Stream high-quality audio via InnerTubeX with automatic stream-client fallback and atomic .part writes
        val connectivityManager = context.getSystemService<ConnectivityManager>()
        if (connectivityManager == null) {
            if (hasCachedFallback && promoteFallbackFile(cachedFallback, outputFile)) {
                return@withContext outputFile
            }
            throw ClipExportException("Network service is unavailable on this device.")
        }
        val audioQuality = resolveExportAudioQuality()
        val partFile = File(workDir, "clip_audio_src_${songId}.part")

        var lastError: Throwable? = null
        for (attempt in 0 until MAX_STREAM_ATTEMPTS) {
            partFile.delete()
            val resolvedPlayback = AtomicReference<InnerTubeXPlayer.PlaybackData?>(null)

            val upstreamFactory = OkHttpDataSource.Factory(httpClient)
            val cacheDataSourceFactory = CacheDataSource.Factory()
                .setCache(playerCache)
                .setCacheWriteDataSinkFactory(null)
                .setUpstreamDataSourceFactory(upstreamFactory)

            val resolvingFactory = ResolvingDataSource.Factory(cacheDataSourceFactory) { dataSpec ->
                val key = dataSpec.key ?: songId
                val reqLength = if (dataSpec.length >= 0L) dataSpec.length else 1L
                if (playerCache.isCached(key, dataSpec.position, reqLength)) {
                    return@Factory dataSpec
                }

                val playback = resolvedPlayback.get() ?: runBlocking(Dispatchers.IO) {
                    val song = database.songEntity(key)
                    InnerTubeXPlayer.playerResponseForPlayback(
                        videoId = key,
                        audioQuality = audioQuality,
                        connectivityManager = connectivityManager,
                        contentHints = ContentHints(
                            isExplicit = song?.explicit,
                            isUploaded = song?.isUploaded,
                        ),
                        allowBoundedRange = false,
                    ).getOrElse { err ->
                        throw ClipExportException(
                            "Unable to resolve audio stream. Download the track or check your connection.",
                            err,
                        )
                    }
                }.also { resolvedPlayback.set(it) }

                val withHeaders = dataSpec
                    .withUri(playback.streamUrl.toUri())
                    .withRequestHeaders(dataSpec.httpRequestHeaders + playback.streamHeaders)

                if ((!playback.requireBoundedRange && !playback.useRangeChunks) ||
                    playback.rangeChunkSizeBytes <= 0L
                ) {
                    withHeaders
                } else {
                    val boundedLength = if (withHeaders.length == C.LENGTH_UNSET.toLong()) {
                        playback.rangeChunkSizeBytes
                    } else {
                        minOf(withHeaders.length, playback.rangeChunkSizeBytes)
                    }
                    withHeaders.subrange(0, boundedLength)
                }
            }

            val dataSource = resolvingFactory.createDataSource()
            try {
                FileOutputStream(partFile).use { fos ->
                    val buffer = ByteArray(64 * 1024)
                    var offset = 0L
                    var expectedLength: Long? = ContentMetadata
                        .getContentLength(playerCache.getContentMetadata(songId))
                        .takeIf { it > 0L }

                    while (true) {
                        val spec = DataSpec.Builder()
                            .setUri(songId.toUri())
                            .setKey(songId)
                            .setPosition(offset)
                            .setLength(C.LENGTH_UNSET.toLong())
                            .build()
                        val openedLen = dataSource.open(spec)
                        if (expectedLength == null) {
                            expectedLength = resolvedPlayback.get()?.format?.contentLength?.takeIf { it > 0L }
                        }
                        try {
                            var readInChunk = 0L
                            while (true) {
                                val read = dataSource.read(buffer, 0, buffer.size)
                                if (read == C.RESULT_END_OF_INPUT) break
                                if (read > 0) {
                                    fos.write(buffer, 0, read)
                                    offset += read
                                    readInChunk += read
                                }
                            }
                            if (readInChunk == 0L) break
                            if (expectedLength != null && offset >= expectedLength) break
                            if (openedLen != C.LENGTH_UNSET.toLong() && readInChunk >= openedLen && expectedLength == null) {
                                break
                            }
                        } finally {
                            runCatching { dataSource.close() }
                        }
                    }
                    fos.flush()
                }

                if (isValidAudioFile(partFile)) {
                    outputFile.delete()
                    if (partFile.renameTo(outputFile)) {
                        return@withContext outputFile
                    }
                    partFile.copyTo(outputFile, overwrite = true)
                    partFile.delete()
                    if (isValidAudioFile(outputFile)) {
                        return@withContext outputFile
                    }
                }
                lastError = ClipExportException("Downloaded audio stream was incomplete or unreadable.")
            } catch (e: Throwable) {
                lastError = e
            } finally {
                runCatching { dataSource.close() }
                partFile.delete()
            }

            val failedPlayback = resolvedPlayback.get()
            if (failedPlayback != null && attempt < MAX_STREAM_ATTEMPTS - 1) {
                InnerTubeXPlayer.markStreamClientFailed(songId, failedPlayback.streamClient)
                runCatching { InnerTubeXPlayer.refreshAfterStreamRejection() }
            }
            if (attempt < MAX_STREAM_ATTEMPTS - 1) {
                delay(220L * (attempt + 1))
            }
        }

        outputFile.delete()
        if (hasCachedFallback && promoteFallbackFile(cachedFallback, outputFile)) {
            return@withContext outputFile
        }
        cachedFallback.delete()
        val finalErr = lastError
        if (finalErr is ClipExportException) throw finalErr
        throw ClipExportException(
            "Could not load track audio after retrying. Download the song offline or check your connection.",
            finalErr,
        )
    }

    private fun promoteFallbackFile(fallback: File, outputFile: File): Boolean {
        if (!isValidAudioFile(fallback)) return false
        outputFile.delete()
        if (fallback.renameTo(outputFile)) return true
        fallback.copyTo(outputFile, overwrite = true)
        fallback.delete()
        return isValidAudioFile(outputFile)
    }

    private fun tryCopyFullyCached(
        cache: Cache,
        songId: String,
        workDir: File,
        outputFile: File,
    ): Boolean {
        val cachedBytes = runCatching { cache.getCachedBytes(songId, 0, Long.MAX_VALUE) }.getOrDefault(0L)
        if (cachedBytes <= 0L) return false

        val expectedLen = runCatching { ContentMetadata.getContentLength(cache.getContentMetadata(songId)) }
            .getOrDefault(C.LENGTH_UNSET.toLong())
        if (expectedLen > 0L && cachedBytes < expectedLen) {
            return false
        }

        val dataSource = CacheDataSource.Factory()
            .setCache(cache)
            .setCacheWriteDataSinkFactory(null)
            .setUpstreamDataSourceFactory(null)
            .createDataSource()

        val partFile = File(workDir, "clip_cache_${songId}.part")
        return try {
            partFile.delete()
            val spec = DataSpec.Builder()
                .setUri(songId.toUri())
                .setKey(songId)
                .build()
            dataSource.open(spec)
            FileOutputStream(partFile).use { fos ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = dataSource.read(buffer, 0, buffer.size)
                    if (read == C.RESULT_END_OF_INPUT) break
                    if (read > 0) {
                        fos.write(buffer, 0, read)
                    }
                }
                fos.flush()
            }
            if (isValidAudioFile(partFile)) {
                outputFile.delete()
                if (partFile.renameTo(outputFile)) {
                    true
                } else {
                    partFile.copyTo(outputFile, overwrite = true)
                    partFile.delete()
                    isValidAudioFile(outputFile)
                }
            } else {
                partFile.delete()
                false
            }
        } catch (_: Exception) {
            partFile.delete()
            false
        } finally {
            runCatching { dataSource.close() }
        }
    }

    internal fun isValidAudioFile(file: File): Boolean {
        if (!file.exists() || file.length() < 1024L) return false
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(file.absolutePath)
            var audioTrack = -1
            for (i in 0 until extractor.trackCount) {
                val mime = extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrack = i
                    break
                }
            }
            if (audioTrack < 0) return false
            extractor.selectTrack(audioTrack)
            val probeBuffer = ByteBuffer.allocate(64 * 1024)
            extractor.readSampleData(probeBuffer, 0) > 0
        } catch (_: Exception) {
            false
        } finally {
            runCatching { extractor.release() }
        }
    }
}
