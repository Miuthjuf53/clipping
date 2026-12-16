package com.metrolist.music.clip.viewmodel

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import androidx.core.graphics.scale
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.datasource.cache.Cache
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.metrolist.music.clip.export.ClipAudioAnalyzer
import com.metrolist.music.clip.export.ClipAudioExtractor
import com.metrolist.music.clip.export.ClipExportException
import com.metrolist.music.clip.export.ClipThumbnailGenerator
import com.metrolist.music.clip.export.ClipVideoExporter
import com.metrolist.music.clip.export.ExportResult
import com.metrolist.music.clip.model.AspectRatioOption
import com.metrolist.music.clip.model.AudioReactivityLevel
import com.metrolist.music.clip.model.ClipAudioTimeline
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipBrandPersistence
import com.metrolist.music.clip.model.ClipBranding
import com.metrolist.music.clip.model.ClipCreationMode
import com.metrolist.music.clip.model.ClipCustomization
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipLyricLine
import com.metrolist.music.clip.model.ClipLyricsProcessor
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipThumbnailLightingStyle
import com.metrolist.music.clip.model.ClipThumbnailModeLabel
import com.metrolist.music.clip.model.ClipThumbnailPaletteMode
import com.metrolist.music.clip.model.ClipThumbnailStyle
import com.metrolist.music.clip.model.ClipVisualizerPattern
import com.metrolist.music.clip.model.ExportState
import com.metrolist.music.clip.model.LyricAnimationStyle
import com.metrolist.music.clip.model.SocialPlatform
import com.metrolist.music.clip.model.ThumbnailState
import com.metrolist.music.clip.model.VideoBitrateTier
import com.metrolist.music.clip.model.VideoFps
import com.metrolist.music.clip.model.VideoQuality
import com.metrolist.music.clip.render.ClipTypefaceCache
import com.metrolist.music.clip.theme.ClipThemeConfig
import com.metrolist.music.clip.theme.ClipThemes
import com.metrolist.music.db.MusicDatabase
import com.metrolist.music.db.entities.LyricsEntity
import com.metrolist.music.di.DownloadCache
import com.metrolist.music.di.PlayerCache
import com.metrolist.music.lyrics.LyricsHelper
import com.metrolist.music.models.MediaMetadata
import com.metrolist.music.playback.PlayerConnection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.min

data class ClipStudioUiState(
    val songId: String = "",
    val title: String = "",
    val artist: String = "",
    val albumTitle: String? = null,
    val thumbnailUrl: String? = null,
    val songDurationMs: Long = 0L,
    val coverArt: Bitmap? = null,
    val blurredCoverArt: Bitmap? = null,
    val lyrics: List<ClipLyricLine> = emptyList(),
    val isLoadingLyrics: Boolean = false,
    val clipStartMs: Long = 0L,
    val clipEndMs: Long = 30_000L,
    val maxClipDurationMs: Long = 60_000L,
    val previewPositionMs: Long = 0L,
    val isPreviewPlaying: Boolean = false,
    val selectedTheme: ClipThemeConfig = ClipThemes.all[3], // Neon Synthwave default
    val customization: ClipCustomization = ClipCustomization(),
    val branding: ClipBranding = ClipBranding(),
    val aspectRatio: AspectRatioOption = AspectRatioOption.SQUARE,
    val quality: VideoQuality = VideoQuality.HD_720,
    val fps: VideoFps = VideoFps.FPS_30,
    val videoBitrateTier: VideoBitrateTier = VideoBitrateTier.HIGH,
    val isFullMusic: Boolean = false,
    val customYouTubeVideoTitle: String? = null,
    val customYouTubeDescription: String? = null,
    val exportState: ExportState = ExportState.Idle,
    val thumbnailState: ThumbnailState = ThumbnailState.Idle,
    val audioTimeline: ClipAudioTimeline? = null,
) {
    val hasSong: Boolean get() = songId.isNotBlank()
    val clipDurationMs: Long get() = (clipEndMs - clipStartMs).coerceAtLeast(1_000L)
    val hasActiveLyrics: Boolean
        get() = customization.creationMode != ClipCreationMode.VISUALIZER_ONLY && lyrics.isNotEmpty()

    val effectiveChannelName: String
        get() = branding.effectiveChannelLabel

    val effectiveYouTubeVideoTitle: String
        get() = customYouTubeVideoTitle ?: buildDefaultYouTubeTitle()

    val effectiveYouTubeDescription: String
        get() = customYouTubeDescription ?: buildDefaultYouTubeDescription()

    fun buildDefaultYouTubeTitle(): String {
        val cleanTitle = title.trim().ifBlank { "Untitled Track" }
        val cleanArtist = artist.trim().ifBlank { "Metrolist" }
        val formatLabel = if (hasActiveLyrics) "Lyric Video" else "Audio Visualizer"
        return "$cleanTitle - $cleanArtist | $formatLabel"
    }

    fun buildDefaultYouTubeDescription(): String {
        val cleanTitle = title.trim().ifBlank { "Untitled Track" }
        val cleanArtist = artist.trim().ifBlank { "Metrolist" }
        val cleanAlbum = albumTitle?.trim().orEmpty()
        val channel = effectiveChannelName
        val formatLabel = if (hasActiveLyrics) "Lyric Video" else "Audio Visualizer"
        val totalSec = (songDurationMs / 1000L).coerceAtLeast(1L)
        val durationStr = "%d:%02d".format(totalSec / 60L, totalSec % 60L)
        val clipStartSec = (clipStartMs / 1000L).coerceAtLeast(0L)
        val clipEndSec = (clipEndMs / 1000L).coerceAtLeast(clipStartSec + 1L)
        val clipRangeStr = "%d:%02d - %d:%02d".format(
            clipStartSec / 60L,
            clipStartSec % 60L,
            clipEndSec / 60L,
            clipEndSec % 60L,
        )

        val lines = mutableListOf<String>()
        lines.add("$cleanTitle — $cleanArtist ($formatLabel)")
        lines.add("")
        lines.add("Credits & Details")
        lines.add("• Track: $cleanTitle")
        lines.add("• Artist: $cleanArtist")
        if (cleanAlbum.isNotEmpty()) lines.add("• Album: $cleanAlbum")
        if (channel.isNotEmpty()) lines.add("• Channel: $channel")
        lines.add("• Format: $formatLabel")
        lines.add(if (isFullMusic) "• Edition: Full Track ($durationStr)" else "• Highlight Clip: $clipRangeStr (Full track: $durationStr)")
        lines.add("")
        if (channel.isNotEmpty()) {
            lines.add("Curated & edited for fans by $channel — subscribe for more lyric edits and audio-reactive visuals.")
            lines.add("")
        }
        val tagTitle = cleanTitle.replace(Regex("[^a-zA-Z0-9]+"), "")
        val tagArtist = cleanArtist.replace(Regex("[^a-zA-Z0-9]+"), "")
        val tags = buildList {
            if (tagTitle.isNotEmpty()) add("#$tagTitle")
            if (tagArtist.isNotEmpty()) add("#$tagArtist")
            add(if (hasActiveLyrics) "#LyricVideo" else "#AudioVisualizer")
            add("#Music")
        }
        lines.add(tags.joinToString(" "))
        return lines.joinToString("\n")
    }

    fun buildCopyAllSummary(): String {
        val cleanTitle = title.trim().ifBlank { "Untitled Track" }
        val cleanArtist = artist.trim().ifBlank { "Metrolist" }
        val cleanAlbum = albumTitle?.trim().orEmpty()
        val channel = effectiveChannelName
        return buildString {
            appendLine("Title: $cleanTitle")
            appendLine("Artist: $cleanArtist")
            if (cleanAlbum.isNotEmpty()) appendLine("Album: $cleanAlbum")
            if (channel.isNotEmpty()) appendLine("Channel: $channel")
            appendLine()
            appendLine("YouTube Title:")
            appendLine(effectiveYouTubeVideoTitle)
            appendLine()
            appendLine("YouTube Description:")
            append(effectiveYouTubeDescription)
        }
    }

    fun buildPlainLyricsText(): String =
        lyrics.joinToString("\n") { it.text.trim() }.trim()

    fun toRenderInput(): ClipRenderInput = ClipRenderInput(
        songId = songId,
        title = title,
        artist = artist,
        albumTitle = albumTitle,
        coverArt = coverArt,
        blurredCoverArt = blurredCoverArt,
        lyrics = lyrics,
        clipStartMs = clipStartMs,
        clipEndMs = clipEndMs,
        songDurationMs = songDurationMs.coerceAtLeast(30_000L),
        theme = selectedTheme,
        customization = customization,
        branding = branding,
        aspectRatio = aspectRatio,
        audioTimeline = audioTimeline,
    )
}

@HiltViewModel
class ClipViewModel @Inject constructor(
    application: Application,
    private val database: MusicDatabase,
    private val lyricsHelper: LyricsHelper,
    @param:DownloadCache private val downloadCache: Cache,
    @param:PlayerCache private val playerCache: Cache,
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ClipStudioUiState())
    val uiState: StateFlow<ClipStudioUiState> = _uiState.asStateFlow()

    private var boundSongId: String? = null
    private var lyricsObserverJob: Job? = null
    private var artworkJob: Job? = null
    private var previewTimelineJob: Job? = null
    private var previewTickerJob: Job? = null
    private var exportJob: Job? = null
    private var thumbnailJob: Job? = null
    private var brandMetaSaveJob: Job? = null
    private var brandLogoSaveJob: Job? = null
    private var wasPlayingBeforeScrub: Boolean = false
    private var lastSeekTriggeredAtMs: Long = 0L

    @Volatile private var userEditedChannelName: Boolean = false
    @Volatile private var userEditedHandle: Boolean = false
    @Volatile private var userEditedPlatform: Boolean = false
    @Volatile private var userEditedLogo: Boolean = false

    init {
        hydrateSavedBranding()
    }

    private fun hydrateSavedBranding() {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            val saved = ClipBrandPersistence.loadBranding(appContext)
            _uiState.update { state ->
                val cur = state.branding
                state.copy(
                    branding = cur.copy(
                        channelName = if (userEditedChannelName) cur.channelName else saved.channelName,
                        handle = if (userEditedHandle) cur.handle else saved.handle,
                        platform = if (userEditedPlatform) cur.platform else saved.platform,
                        logoBitmap = if (userEditedLogo) cur.logoBitmap else saved.logoBitmap,
                        logoUriString = if (userEditedLogo) cur.logoUriString else saved.logoUriString,
                    ),
                )
            }
        }
    }

    fun bindSong(
        metadata: MediaMetadata?,
        playerConnection: PlayerConnection?,
    ) {
        if (playerConnection != null) {
            previewConnectionRef = playerConnection
        }
        if (metadata == null) {
            if (boundSongId != null) {
                boundSongId = null
                _uiState.update { prev ->
                    ClipStudioUiState(branding = prev.branding)
                }
            }
            return
        }
        if (boundSongId == metadata.id) return
        boundSongId = metadata.id

        val rawDurationMs = when {
            metadata.duration > 0 -> metadata.duration * 1000L
            else -> runCatching { playerConnection?.player?.duration ?: 0L }.getOrDefault(0L)
                .takeIf { it > 0L } ?: 180_000L
        }
        val safeDurationMs = rawDurationMs.coerceAtLeast(15_000L)
        val currentPos = runCatching { playerConnection?.player?.currentPosition ?: 0L }
            .getOrDefault(0L)
            .coerceIn(0L, safeDurationMs)

        val defaultMax = min(60_000L, safeDurationMs)
        val initialStart = if (currentPos + 5_000L < safeDurationMs) currentPos else 0L
        val initialEnd = (initialStart + min(25_000L, defaultMax)).coerceAtMost(safeDurationMs)
        val adjustedStart = if (initialEnd - initialStart < 3_000L) {
            max(0L, initialEnd - 3_000L)
        } else {
            initialStart
        }

        _uiState.update { prev ->
            prev.copy(
                songId = metadata.id,
                title = metadata.title,
                artist = metadata.artists.joinToString(", ") { it.name }.ifBlank { "Metrolist" },
                albumTitle = metadata.album?.title,
                thumbnailUrl = metadata.thumbnailUrl,
                songDurationMs = safeDurationMs,
                clipStartMs = adjustedStart,
                clipEndMs = initialEnd,
                maxClipDurationMs = 60_000L,
                isFullMusic = false,
                previewPositionMs = adjustedStart + 1_200L,
                isPreviewPlaying = false,
                coverArt = null,
                blurredCoverArt = null,
                lyrics = emptyList(),
                isLoadingLyrics = true,
                customYouTubeVideoTitle = null,
                customYouTubeDescription = null,
                exportState = ExportState.Idle,
                thumbnailState = ThumbnailState.Idle,
                audioTimeline = null,
            )
        }

        loadArtwork(metadata.thumbnailUrl)
        observeAndFetchLyrics(metadata, safeDurationMs)
        analyzeCachedAudioForPreview(metadata.id, safeDurationMs)
    }

    private fun analyzeCachedAudioForPreview(
        songId: String,
        songDurationMs: Long,
    ) {
        previewTimelineJob?.cancel()
        val appContext = getApplication<Application>()
        previewTimelineJob = viewModelScope.launch(Dispatchers.Default) {
            val tempDir = java.io.File(appContext.cacheDir, "clip_preview_audio")
            val cachedFile = ClipAudioExtractor.copyCachedAudioIfAvailable(
                songId = songId,
                downloadCache = downloadCache,
                playerCache = playerCache,
                workDir = tempDir,
            ) ?: return@launch

            val timeline = try {
                ClipAudioAnalyzer.analyzeAudioFile(
                    sourceAudioFile = cachedFile,
                    clipStartMs = 0L,
                    clipEndMs = songDurationMs.coerceAtLeast(15_000L),
                )
            } finally {
                runCatching { cachedFile.delete() }
            }
            if (timeline != null) {
                _uiState.update { state ->
                    if (state.songId == songId) state.copy(audioTimeline = timeline) else state
                }
            }
        }
    }

    private fun loadArtwork(thumbnailUrl: String?) {
        artworkJob?.cancel()
        if (thumbnailUrl.isNullOrBlank()) return
        val appContext = getApplication<Application>()
        artworkJob = viewModelScope.launch(Dispatchers.IO) {
            val request = ImageRequest.Builder(appContext)
                .data(thumbnailUrl)
                .size(900)
                .allowHardware(false)
                .diskCachePolicy(CachePolicy.ENABLED)
                .networkCachePolicy(CachePolicy.ENABLED)
                .build()
            val result = runCatching { appContext.imageLoader.execute(request) }.getOrNull()
            val rawBitmap = result?.image?.toBitmap() ?: return@launch
            val safeCover = if (rawBitmap.config == Bitmap.Config.HARDWARE) {
                rawBitmap.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                rawBitmap
            }
            val blurred = createFastBlurBitmap(safeCover)
            _uiState.update { state ->
                state.copy(coverArt = safeCover, blurredCoverArt = blurred)
            }
        }
    }

    private fun observeAndFetchLyrics(metadata: MediaMetadata, songDurationMs: Long) {
        lyricsObserverJob?.cancel()
        lyricsObserverJob = viewModelScope.launch {
            var attemptedFetch = false
            database.lyrics(metadata.id).collect { entity ->
                val raw = entity?.lyrics
                if (!raw.isNullOrBlank()) {
                    val processed = withContext(Dispatchers.Default) {
                        ClipLyricsProcessor.processRawLyrics(raw, songDurationMs)
                    }
                    _uiState.update { state ->
                        val activeNearStart = ClipLyricsProcessor.findActiveLine(processed, state.clipStartMs)
                        val previewPos = activeNearStart?.words?.firstOrNull()?.startMs
                            ?: activeNearStart?.startMs
                            ?: state.clipStartMs
                        state.copy(
                            lyrics = processed,
                            isLoadingLyrics = false,
                            previewPositionMs = previewPos.coerceIn(state.clipStartMs, state.clipEndMs),
                        )
                    }
                } else if (!attemptedFetch) {
                    attemptedFetch = true
                    _uiState.update { it.copy(isLoadingLyrics = true) }
                    val fetched = withContext(Dispatchers.IO) {
                        runCatching { lyricsHelper.getLyrics(metadata) }.getOrNull()
                    }
                    if (fetched != null && fetched.lyrics.isNotBlank() && fetched.lyrics != LyricsEntity.LYRICS_NOT_FOUND) {
                        database.query {
                            upsert(
                                LyricsEntity(
                                    id = metadata.id,
                                    lyrics = fetched.lyrics,
                                    provider = fetched.provider,
                                ),
                            )
                        }
                    } else {
                        _uiState.update { it.copy(lyrics = emptyList(), isLoadingLyrics = false) }
                    }
                } else {
                    _uiState.update { it.copy(lyrics = emptyList(), isLoadingLyrics = false) }
                }
            }
        }
    }

    fun setClipRange(
        startMs: Long,
        endMs: Long,
        isDragging: Boolean = false,
        playerConnection: PlayerConnection? = previewConnectionRef,
    ) {
        if (playerConnection != null) previewConnectionRef = playerConnection
        if (isDragging && _uiState.value.isPreviewPlaying) {
            wasPlayingBeforeScrub = true
            previewTickerJob?.cancel()
            previewTickerJob = null
            runCatching { previewConnectionRef?.pause() }
        }

        var committedStart = 0L
        _uiState.update { state ->
            val maxTrack = state.songDurationMs.coerceAtLeast(3_000L)
            val minLen = min(3_000L, maxTrack)
            val maxLen = min(state.maxClipDurationMs, maxTrack).coerceAtLeast(minLen)

            var s = startMs.coerceIn(0L, max(0L, maxTrack - minLen))
            var e = endMs.coerceIn(s + minLen, maxTrack)
            if (e - s > maxLen) {
                if (startMs != state.clipStartMs) {
                    e = (s + maxLen).coerceAtMost(maxTrack)
                } else {
                    s = (e - maxLen).coerceAtLeast(0L)
                }
            }
            committedStart = s
            val coversWholeSong = s <= 250L && e >= maxTrack - 250L
            state.copy(
                clipStartMs = s,
                clipEndMs = e,
                previewPositionMs = s,
                isFullMusic = coversWholeSong && state.isFullMusic,
                isPreviewPlaying = if (isDragging) false else state.isPreviewPlaying,
            )
        }

        if (!isDragging) {
            restartPreviewFrom(committedStart, previewConnectionRef)
        }
    }

    fun commitTrimRange(playerConnection: PlayerConnection? = previewConnectionRef) {
        if (playerConnection != null) previewConnectionRef = playerConnection
        wasPlayingBeforeScrub = false
        val start = _uiState.value.clipStartMs
        restartPreviewFrom(start, previewConnectionRef)
    }

    fun scrubPlayhead(
        positionMs: Long,
        isDragging: Boolean,
        playerConnection: PlayerConnection? = previewConnectionRef,
    ) {
        if (playerConnection != null) previewConnectionRef = playerConnection
        if (isDragging && _uiState.value.isPreviewPlaying) {
            wasPlayingBeforeScrub = true
            previewTickerJob?.cancel()
            previewTickerJob = null
            runCatching { previewConnectionRef?.pause() }
        }

        val state = _uiState.value
        val clamped = positionMs.coerceIn(state.clipStartMs, state.clipEndMs)
        _uiState.update {
            it.copy(
                previewPositionMs = clamped,
                isPreviewPlaying = if (isDragging) false else it.isPreviewPlaying,
            )
        }

        if (!isDragging) {
            val conn = previewConnectionRef
            val shouldResume = wasPlayingBeforeScrub || state.isPreviewPlaying
            wasPlayingBeforeScrub = false
            if (conn != null) {
                if (shouldResume) {
                    startPreview(conn, explicitPositionMs = clamped)
                } else {
                    lastSeekTriggeredAtMs = System.currentTimeMillis()
                    runCatching { conn.seekTo(clamped) }
                }
            }
        }
    }

    fun jumpStartToLyricLine(
        line: ClipLyricLine,
        playerConnection: PlayerConnection? = previewConnectionRef,
    ) {
        if (playerConnection != null) previewConnectionRef = playerConnection
        val state = _uiState.value
        val maxTrack = state.songDurationMs.coerceAtLeast(5_000L)
        val currentLength = state.clipDurationMs.coerceIn(12_000L, state.maxClipDurationMs)
        val newStart = line.startMs.coerceIn(0L, max(0L, maxTrack - 3_000L))
        val newEnd = (newStart + currentLength).coerceAtMost(maxTrack)
        val adjustedStart = if (newEnd - newStart < 3_000L) max(0L, newEnd - 3_000L) else newStart

        _uiState.update {
            it.copy(
                clipStartMs = adjustedStart,
                clipEndMs = newEnd,
                previewPositionMs = adjustedStart,
                isFullMusic = false,
            )
        }
        restartPreviewFrom(adjustedStart, previewConnectionRef)
    }

    fun setMaxClipDuration(
        maxDurationMs: Long,
        playerConnection: PlayerConnection? = previewConnectionRef,
    ) {
        if (playerConnection != null) previewConnectionRef = playerConnection
        var targetStart = 0L
        _uiState.update { state ->
            val maxTrack = state.songDurationMs.coerceAtLeast(10_000L)
            val clampedMax = maxDurationMs.coerceIn(10_000L, max(180_000L, maxTrack))
            val effectiveMax = min(clampedMax, maxTrack)
            val newEnd = (state.clipStartMs + effectiveMax)
                .coerceAtMost(maxTrack)
                .coerceAtLeast(min(maxTrack, state.clipStartMs + 3_000L))
            val adjustedStart = if (newEnd - state.clipStartMs < effectiveMax && maxTrack >= effectiveMax) {
                (newEnd - effectiveMax).coerceAtLeast(0L)
            } else {
                state.clipStartMs
            }
            targetStart = adjustedStart
            state.copy(
                maxClipDurationMs = clampedMax,
                clipStartMs = adjustedStart,
                clipEndMs = newEnd,
                isFullMusic = false,
                previewPositionMs = adjustedStart,
            )
        }
        restartPreviewFrom(targetStart, previewConnectionRef)
    }

    fun selectFullMusic(playerConnection: PlayerConnection? = previewConnectionRef) {
        if (playerConnection != null) previewConnectionRef = playerConnection
        _uiState.update { state ->
            val maxTrack = state.songDurationMs.coerceAtLeast(10_000L)
            state.copy(
                maxClipDurationMs = maxTrack,
                clipStartMs = 0L,
                clipEndMs = maxTrack,
                isFullMusic = true,
                previewPositionMs = 0L,
            )
        }
        restartPreviewFrom(0L, previewConnectionRef)
    }

    fun replayFromClipStart(playerConnection: PlayerConnection? = previewConnectionRef) {
        if (playerConnection != null) previewConnectionRef = playerConnection
        val start = _uiState.value.clipStartMs
        _uiState.update { it.copy(previewPositionMs = start) }
        previewConnectionRef?.let { startPreview(it, explicitPositionMs = start) }
    }

    private fun restartPreviewFrom(
        targetMs: Long,
        playerConnection: PlayerConnection?,
    ) {
        val conn = playerConnection ?: return
        startPreview(conn, explicitPositionMs = targetMs)
    }

    private var previewConnectionRef: PlayerConnection? = null

    fun togglePreviewPlayback(playerConnection: PlayerConnection?) {
        if (playerConnection == null) return
        previewConnectionRef = playerConnection
        val state = _uiState.value
        if (state.isPreviewPlaying) {
            pausePreview(playerConnection)
        } else {
            startPreview(playerConnection)
        }
    }

    private fun startPreview(
        playerConnection: PlayerConnection,
        explicitPositionMs: Long? = null,
    ) {
        val state = _uiState.value
        val seekTarget = explicitPositionMs?.coerceIn(state.clipStartMs, state.clipEndMs)
            ?: if (state.previewPositionMs in state.clipStartMs until (state.clipEndMs - 250L)) {
                state.previewPositionMs
            } else {
                state.clipStartMs
            }

        lastSeekTriggeredAtMs = System.currentTimeMillis()
        playerConnection.seekTo(seekTarget)
        playerConnection.play()
        _uiState.update { it.copy(isPreviewPlaying = true, previewPositionMs = seekTarget) }

        previewTickerJob?.cancel()
        previewTickerJob = viewModelScope.launch {
            while (isActive) {
                val curState = _uiState.value
                val now = System.currentTimeMillis()
                val rawPlayerPos = runCatching { playerConnection.player.currentPosition }
                    .getOrDefault(curState.previewPositionMs)

                // Briefly ignore stale pre-seek ExoPlayer position during initial ~180ms after a seek
                val settleElapsed = now - lastSeekTriggeredAtMs
                if (settleElapsed < 180L && (rawPlayerPos < curState.clipStartMs || rawPlayerPos >= curState.clipEndMs)) {
                    delay(33L)
                    continue
                }

                if (rawPlayerPos < curState.clipStartMs - 150L || rawPlayerPos >= curState.clipEndMs) {
                    lastSeekTriggeredAtMs = System.currentTimeMillis()
                    playerConnection.seekTo(curState.clipStartMs)
                    _uiState.update { it.copy(previewPositionMs = curState.clipStartMs) }
                } else {
                    _uiState.update {
                        it.copy(previewPositionMs = rawPlayerPos.coerceIn(curState.clipStartMs, curState.clipEndMs))
                    }
                }
                delay(25L)
            }
        }
    }

    fun pausePreview(playerConnection: PlayerConnection? = previewConnectionRef) {
        wasPlayingBeforeScrub = false
        previewTickerJob?.cancel()
        previewTickerJob = null
        runCatching { playerConnection?.pause() }
        _uiState.update { it.copy(isPreviewPlaying = false) }
    }

    fun selectTheme(theme: ClipThemeConfig) {
        _uiState.update { it.copy(selectedTheme = theme, thumbnailState = ThumbnailState.Idle) }
    }

    fun setAspectRatio(ratio: AspectRatioOption) {
        _uiState.update { it.copy(aspectRatio = ratio) }
    }

    fun setQuality(quality: VideoQuality) {
        _uiState.update { it.copy(quality = quality) }
    }

    fun setFps(fps: VideoFps) {
        _uiState.update { it.copy(fps = fps) }
    }

    fun setVideoBitrateTier(tier: VideoBitrateTier) {
        _uiState.update { it.copy(videoBitrateTier = tier) }
    }

    fun updateCustomization(transform: (ClipCustomization) -> ClipCustomization) {
        _uiState.update { it.copy(customization = transform(it.customization), thumbnailState = ThumbnailState.Idle) }
    }

    fun resetCustomization() {
        _uiState.update {
            it.copy(
                customization = ClipCustomization(creationMode = it.customization.creationMode),
                thumbnailState = ThumbnailState.Idle,
            )
        }
    }

    fun setCreationMode(mode: ClipCreationMode) = updateCustomization { it.copy(creationMode = mode) }
    fun setBackgroundStyle(style: ClipBackgroundStyle) = updateCustomization { it.copy(backgroundStyle = style) }
    fun setCustomBgColors(primary: Int?, secondary: Int? = null) = updateCustomization {
        it.copy(customBgColorPrimary = primary, customBgColorSecondary = secondary)
    }
    fun setCustomFont(font: ClipFontOption?) = updateCustomization { it.copy(customFont = font) }
    fun setCustomPrimaryTextColor(color: Int?) = updateCustomization { it.copy(customPrimaryTextColor = color) }
    fun setCustomHighlightTextColor(color: Int?) = updateCustomization { it.copy(customHighlightTextColor = color) }
    fun setCustomAccentColor(color: Int?) = updateCustomization { it.copy(customAccentColor = color) }
    fun setCustomAnimation(animation: LyricAnimationStyle?) = updateCustomization { it.copy(customAnimation = animation) }
    fun setCustomLayout(layout: ClipLayoutStyle?) = updateCustomization { it.copy(customLayout = layout) }
    fun setWordByWordOverride(enabled: Boolean?) = updateCustomization { it.copy(wordByWordOverride = enabled) }
    fun setThumbnailStyle(style: ClipThumbnailStyle) = updateCustomization { it.copy(thumbnailStyle = style) }
    fun setThumbnailModeLabel(mode: ClipThumbnailModeLabel) = updateCustomization { it.copy(thumbnailModeLabel = mode) }
    fun setThumbnailPaletteMode(mode: ClipThumbnailPaletteMode) = updateCustomization { it.copy(thumbnailPaletteMode = mode) }
    fun setThumbnailLightingStyle(style: ClipThumbnailLightingStyle) = updateCustomization { it.copy(thumbnailLightingStyle = style) }
    fun setThumbnailShowPlayCta(enabled: Boolean) = updateCustomization { it.copy(thumbnailShowPlayCta = enabled) }
    fun setThumbnailShowSpectrum(enabled: Boolean) = updateCustomization { it.copy(thumbnailShowSpectrum = enabled) }
    fun setThumbnailKickerText(text: String) = updateCustomization { it.copy(thumbnailKickerText = text.take(24)) }
    fun setAudioReactivity(level: AudioReactivityLevel) = updateCustomization { it.copy(audioReactivity = level) }
    fun setVisualizerPattern(pattern: ClipVisualizerPattern) = updateCustomization { it.copy(visualizerPattern = pattern) }

    fun updateTrackTitle(newTitle: String) {
        _uiState.update {
            it.copy(title = newTitle.take(120), thumbnailState = ThumbnailState.Idle)
        }
    }

    fun updateArtistName(newArtist: String) {
        _uiState.update {
            it.copy(artist = newArtist.take(120), thumbnailState = ThumbnailState.Idle)
        }
    }

    fun updateAlbumTitle(newAlbum: String) {
        _uiState.update {
            it.copy(
                albumTitle = newAlbum.take(120).ifBlank { null },
                thumbnailState = ThumbnailState.Idle,
            )
        }
    }

    fun setChannelName(channelName: String) {
        userEditedChannelName = true
        val sanitized = channelName.take(48)
        _uiState.update {
            it.copy(
                branding = it.branding.copy(channelName = sanitized),
                thumbnailState = ThumbnailState.Idle,
            )
        }
        scheduleBrandMetadataPersist(debounced = true)
    }

    fun setCustomYouTubeVideoTitle(videoTitle: String) {
        _uiState.update { it.copy(customYouTubeVideoTitle = videoTitle.take(140)) }
    }

    fun resetYouTubeVideoTitle() {
        _uiState.update { it.copy(customYouTubeVideoTitle = null) }
    }

    fun setCustomYouTubeDescription(description: String) {
        _uiState.update { it.copy(customYouTubeDescription = description.take(2500)) }
    }

    fun resetYouTubeDescription() {
        _uiState.update { it.copy(customYouTubeDescription = null) }
    }

    fun setBrandHandle(handle: String) {
        userEditedHandle = true
        val sanitized = handle.take(36)
        _uiState.update {
            it.copy(
                branding = it.branding.copy(handle = sanitized),
                thumbnailState = ThumbnailState.Idle,
            )
        }
        scheduleBrandMetadataPersist(debounced = true)
    }

    fun setBrandPlatform(platform: SocialPlatform) {
        userEditedPlatform = true
        _uiState.update {
            it.copy(
                branding = it.branding.copy(platform = platform),
                thumbnailState = ThumbnailState.Idle,
            )
        }
        scheduleBrandMetadataPersist(debounced = false)
    }

    private fun scheduleBrandMetadataPersist(debounced: Boolean) {
        val appContext = getApplication<Application>()
        brandMetaSaveJob?.cancel()
        brandMetaSaveJob = viewModelScope.launch {
            if (debounced) delay(160L)
            val latest = _uiState.value.branding
            ClipBrandPersistence.saveBrandMetadata(
                context = appContext,
                channelName = latest.channelName,
                handle = latest.handle,
                platform = latest.platform,
            )
        }
    }

    fun setBrandLogoUri(uri: Uri?) {
        if (uri == null) {
            clearBrandLogo()
            return
        }
        userEditedLogo = true
        val appContext = getApplication<Application>()
        brandLogoSaveJob?.cancel()
        brandLogoSaveJob = viewModelScope.launch {
            val saved = ClipBrandPersistence.saveLogoFromUri(appContext, uri) ?: return@launch
            val (scaled, internalPath) = saved
            _uiState.update {
                it.copy(
                    branding = it.branding.copy(
                        logoBitmap = scaled,
                        logoUriString = internalPath,
                    ),
                    thumbnailState = ThumbnailState.Idle,
                )
            }
        }
    }

    fun clearBrandLogo() {
        userEditedLogo = true
        val appContext = getApplication<Application>()
        brandLogoSaveJob?.cancel()
        _uiState.update {
            it.copy(
                branding = it.branding.copy(
                    logoBitmap = null,
                    logoUriString = null,
                ),
                thumbnailState = ThumbnailState.Idle,
            )
        }
        brandLogoSaveJob = viewModelScope.launch {
            ClipBrandPersistence.clearLogo(appContext)
        }
    }

    fun saveThumbnail() {
        val state = _uiState.value
        if (!state.hasSong || state.thumbnailState is ThumbnailState.Saving) return
        val renderInput = state.toRenderInput()
        val previewTime = state.previewPositionMs
        val appContext = getApplication<Application>()

        thumbnailJob?.cancel()
        thumbnailJob = viewModelScope.launch {
            _uiState.update { it.copy(thumbnailState = ThumbnailState.Saving) }
            try {
                val result = generateAndSaveThumbnail(appContext, renderInput, previewTime)
                _uiState.update { it.copy(thumbnailState = ThumbnailState.Saved(result.uri, result.displayPath)) }
            } catch (_: CancellationException) {
                _uiState.update { it.copy(thumbnailState = ThumbnailState.Idle) }
            } catch (e: ClipExportException) {
                _uiState.update { it.copy(thumbnailState = ThumbnailState.Error(e.message ?: "Failed generating thumbnail.")) }
            } catch (_: Exception) {
                _uiState.update { it.copy(thumbnailState = ThumbnailState.Error("Could not save thumbnail image.")) }
            }
        }
    }

    fun createShareThumbnailIntent(uri: Uri): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${_uiState.value.title} — YouTube Thumbnail")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share YouTube Thumbnail")
    }

    private suspend fun generateAndSaveThumbnail(
        appContext: Application,
        renderInput: ClipRenderInput,
        previewTimeMs: Long,
    ): ExportResult {
        val bmp = withContext(Dispatchers.Default) {
            ClipThumbnailGenerator.renderThumbnailBitmap(
                input = renderInput,
                previewTimeMs = previewTimeMs,
                typefaceCache = ClipTypefaceCache(appContext),
            )
        }
        return try {
            ClipThumbnailGenerator.saveThumbnailToPictures(
                context = appContext,
                bitmap = bmp,
                songTitle = renderInput.title,
            )
        } finally {
            bmp.recycle()
        }
    }

    fun startExport() {
        val state = _uiState.value
        if (!state.hasSong) {
            _uiState.update { it.copy(exportState = ExportState.Error("Play a song first to render a clip.")) }
            return
        }
        if (state.exportState is ExportState.Rendering) return

        pausePreview()
        val renderInput = state.toRenderInput()
        val quality = state.quality
        val fps = state.fps
        val bitrateTier = state.videoBitrateTier
        val appContext = getApplication<Application>()

        exportJob = viewModelScope.launch {
            _uiState.update { it.copy(exportState = ExportState.Rendering(0.02f, "Starting export…")) }
            try {
                val result = ClipVideoExporter.exportClip(
                    context = appContext,
                    input = renderInput,
                    quality = quality,
                    fpsOption = fps,
                    bitrateTier = bitrateTier,
                    database = database,
                    downloadCache = downloadCache,
                    playerCache = playerCache,
                    onProgress = { progress, stage ->
                        _uiState.update {
                            it.copy(exportState = ExportState.Rendering(progress, stage))
                        }
                    },
                )
                val thumbResult = if (renderInput.aspectRatio.isYouTubeFormat) {
                    _uiState.update {
                        it.copy(exportState = ExportState.Rendering(0.96f, "Generating 1280×720 thumbnail…"))
                    }
                    runCatching {
                        generateAndSaveThumbnail(appContext, renderInput, state.previewPositionMs)
                    }.getOrNull()
                } else {
                    null
                }
                _uiState.update {
                    it.copy(
                        exportState = ExportState.Completed(
                            outputUri = result.uri,
                            displayPath = result.displayPath,
                            thumbnailUri = thumbResult?.uri,
                            thumbnailDisplayPath = thumbResult?.displayPath,
                        ),
                        thumbnailState = if (thumbResult != null) {
                            ThumbnailState.Saved(thumbResult.uri, thumbResult.displayPath)
                        } else {
                            it.thumbnailState
                        },
                    )
                }
            } catch (_: CancellationException) {
                _uiState.update { it.copy(exportState = ExportState.Idle) }
            } catch (e: ClipExportException) {
                _uiState.update {
                    it.copy(exportState = ExportState.Error(e.message ?: "Export failed."))
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(exportState = ExportState.Error("Something went wrong while exporting the MP4."))
                }
            }
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        exportJob = null
        _uiState.update { it.copy(exportState = ExportState.Idle) }
    }

    fun dismissExportStatus() {
        _uiState.update { it.copy(exportState = ExportState.Idle) }
    }

    fun createShareIntent(uri: Uri): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${_uiState.value.title} — Metrolist Clip")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share Lyric Clip")
    }

    private fun bestPreviewPositionFor(
        lyrics: List<ClipLyricLine>,
        startMs: Long,
        endMs: Long,
    ): Long {
        val lineInside = lyrics.firstOrNull { it.endMs > startMs + 400L && it.startMs < endMs }
        if (lineInside != null) {
            val mid = (max(startMs, lineInside.startMs) + min(endMs, lineInside.endMs)) / 2L
            return mid.coerceIn(startMs, endMs)
        }
        return (startMs + (endMs - startMs) / 4L).coerceIn(startMs, endMs)
    }

    private fun createFastBlurBitmap(source: Bitmap): Bitmap {
        val tinyW = 40
        val tinyH = 40
        val downscaled = source.scale(tinyW, tinyH)
        val softened = Bitmap.createBitmap(tinyW, tinyH, Bitmap.Config.ARGB_8888)
        val c = Canvas(softened)
        val p = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        c.drawBitmap(downscaled, 0f, 0f, p)
        // Smooth box pass on tiny 40x40 canvas -> upscale smoothly when drawn on full frame
        val pixels = IntArray(tinyW * tinyH)
        softened.getPixels(pixels, 0, tinyW, 0, 0, tinyW, tinyH)
        val out = IntArray(tinyW * tinyH)
        repeat(3) {
            for (y in 0 until tinyH) {
                for (x in 0 until tinyW) {
                    var rSum = 0
                    var gSum = 0
                    var bSum = 0
                    var count = 0
                    for (dy in -2..2) {
                        val ny = (y + dy).coerceIn(0, tinyH - 1)
                        for (dx in -2..2) {
                            val nx = (x + dx).coerceIn(0, tinyW - 1)
                            val px = pixels[ny * tinyW + nx]
                            rSum += (px shr 16) and 0xFF
                            gSum += (px shr 8) and 0xFF
                            bSum += px and 0xFF
                            count++
                        }
                    }
                    out[y * tinyW + x] = (0xFF shl 24) or
                        ((rSum / count) shl 16) or
                        ((gSum / count) shl 8) or
                        (bSum / count)
                }
            }
            System.arraycopy(out, 0, pixels, 0, pixels.size)
        }
        softened.setPixels(pixels, 0, tinyW, 0, 0, tinyW, tinyH)
        if (downscaled !== source) downscaled.recycle()
        return softened
    }

    override fun onCleared() {
        previewTickerJob?.cancel()
        previewTimelineJob?.cancel()
        lyricsObserverJob?.cancel()
        artworkJob?.cancel()
        exportJob?.cancel()
        thumbnailJob?.cancel()
        super.onCleared()
    }
}
