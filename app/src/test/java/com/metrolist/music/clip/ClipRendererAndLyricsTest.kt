package com.metrolist.music.clip

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.metrolist.music.clip.model.AspectRatioOption
import com.metrolist.music.clip.model.ClipBranding
import com.metrolist.music.clip.model.ClipCreationMode
import com.metrolist.music.clip.model.ClipCustomization
import com.metrolist.music.clip.model.ClipLyricsProcessor
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.ClipThumbnailLightingStyle
import com.metrolist.music.clip.model.ClipThumbnailModeLabel
import com.metrolist.music.clip.model.ClipThumbnailStyle
import com.metrolist.music.clip.model.SocialPlatform
import com.metrolist.music.clip.model.VideoBitrateTier
import com.metrolist.music.clip.model.VideoQuality
import com.metrolist.music.clip.render.ClipFrameRenderer
import com.metrolist.music.clip.render.ClipTypefaceCache
import com.metrolist.music.clip.theme.ClipThemes
import com.metrolist.music.clip.viewmodel.ClipStudioUiState
import com.metrolist.music.constants.AudioQuality
import com.metrolist.music.db.entities.LyricsEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ClipRendererAndLyricsTest {

    @Test
    fun `line lyrics split evenly across words when word timestamps are absent`() {
        val raw = """
            [00:10.00]One two three four
            [00:14.00]Next line here
        """.trimIndent()

        val lines = ClipLyricsProcessor.processRawLyrics(raw, songDurationMs = 60_000L)
        assertEquals(2, lines.size)

        val firstLine = lines[0]
        assertEquals(10_000L, firstLine.startMs)
        assertEquals(14_000L, firstLine.endMs)
        assertEquals(4, firstLine.words.size)
        assertEquals(10_000L, firstLine.words[0].startMs)
        assertEquals(11_000L, firstLine.words[1].startMs)
        assertEquals(12_000L, firstLine.words[2].startMs)
        assertEquals(13_000L, firstLine.words[3].startMs)
        assertEquals(14_000L, firstLine.words[3].endMs)
    }

    @Test
    fun `missing lyrics return empty list for cover-art fallback`() {
        assertTrue(ClipLyricsProcessor.processRawLyrics(null, 60_000L).isEmpty())
        assertTrue(ClipLyricsProcessor.processRawLyrics(LyricsEntity.LYRICS_NOT_FOUND, 60_000L).isEmpty())
    }

    @Test
    fun `all 142 themes and mood categories are unique and well-populated`() {
        assertEquals(142, ClipThemes.all.size)
        assertEquals(142, ClipThemes.all.map { it.id }.toSet().size)
        assertEquals(142, ClipThemes.all.map { it.frameStyle }.toSet().size)

        ClipThemeMood.entries
            .filter { it != ClipThemeMood.ALL }
            .forEach { mood ->
                val count = ClipThemes.all.count { it.mood == mood }
                assertTrue("Mood $mood should have at least 5 themes (was $count)", count >= 5)
            }
    }

    @Test
    fun `aspect ratio dimensions are always even for H264 encoding`() {
        AspectRatioOption.entries.forEach { ratio ->
            VideoQuality.entries.forEach { quality ->
                val (w, h) = ratio.dimensions(quality)
                assertEquals(0, w % 2)
                assertEquals(0, h % 2)
                assertTrue(w > 0 && h > 0)
            }
        }
    }

    @Test
    fun `all 142 themes render cleanly across all aspect ratios and lyric modes`() {
        val appContext = ApplicationProvider.getApplicationContext<android.app.Application>()
        val typefaceCache = ClipTypefaceCache(appContext)

        val cover = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.MAGENTA)
        }
        val logo = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.CYAN)
        }

        val lyrics = ClipLyricsProcessor.processRawLyrics(
            "[00:05.00]Neon lights across the skyline glowing bright\n[00:09.00]Dancing through the night",
            songDurationMs = 45_000L,
        )

        ClipThemes.all.forEachIndexed { index, theme ->
            AspectRatioOption.entries.forEach { ratio ->
                val (w, h) = ratio.dimensions(VideoQuality.HD_720)
                val frameW = w / 4
                val frameH = h / 4

                val bmpWithLyrics = Bitmap.createBitmap(frameW, frameH, Bitmap.Config.ARGB_8888)
                ClipFrameRenderer.drawFrame(
                    canvas = Canvas(bmpWithLyrics),
                    width = frameW,
                    height = frameH,
                    input = ClipRenderInput(
                        songId = "song_${index}_${ratio.name}",
                        title = "Midnight Drive",
                        artist = "Synthwave Artist",
                        albumTitle = "After Hours",
                        coverArt = cover,
                        blurredCoverArt = cover,
                        lyrics = lyrics,
                        clipStartMs = 4_000L,
                        clipEndMs = 18_000L,
                        songDurationMs = 45_000L,
                        theme = theme,
                        customization = ClipCustomization(wordByWordOverride = index % 2 == 0),
                        branding = ClipBranding(
                            handle = "@metrolist",
                            platform = SocialPlatform.INSTAGRAM,
                            logoBitmap = logo,
                        ),
                        aspectRatio = ratio,
                    ),
                    timeMs = 6_200L,
                    typefaceCache = typefaceCache,
                )

                val bmpInstrumental = Bitmap.createBitmap(frameW, frameH, Bitmap.Config.ARGB_8888)
                ClipFrameRenderer.drawFrame(
                    canvas = Canvas(bmpInstrumental),
                    width = frameW,
                    height = frameH,
                    input = ClipRenderInput(
                        songId = "inst_${index}_${ratio.name}",
                        title = "Instrumental Echo",
                        artist = "Metrolist",
                        albumTitle = null,
                        coverArt = cover,
                        blurredCoverArt = cover,
                        lyrics = emptyList(),
                        clipStartMs = 0L,
                        clipEndMs = 15_000L,
                        songDurationMs = 45_000L,
                        theme = theme,
                        customization = ClipCustomization(wordByWordOverride = index % 2 != 0),
                        branding = ClipBranding(),
                        aspectRatio = ratio,
                    ),
                    timeMs = 4_500L,
                    typefaceCache = typefaceCache,
                )

                bmpWithLyrics.recycle()
                bmpInstrumental.recycle()
            }
        }

        cover.recycle()
        logo.recycle()
    }

    @Test
    fun `all 142 redesigned themes exhibit diverse lyric presentations and foreground depth overlays`() {
        val appContext = ApplicationProvider.getApplicationContext<android.app.Application>()
        val typefaceCache = ClipTypefaceCache(appContext)
        val lyrics = ClipLyricsProcessor.processRawLyrics(
            "[00:05.00]Neon lights across the skyline glowing bright\n[00:09.00]Dancing through the night",
            songDurationMs = 45_000L,
        )
        val presentationsUsed = mutableSetOf<com.metrolist.music.clip.render.ClipLyricPresentation>()
        val trackStylesUsed = mutableSetOf<com.metrolist.music.clip.render.ClipTrackInfoStyle>()
        var foregroundCount = 0
        var customTrackRectCount = 0

        ClipThemes.all.forEachIndexed { index, theme ->
            val bmp = Bitmap.createBitmap(270, 480, Bitmap.Config.ARGB_8888)
            val region = com.metrolist.music.clip.render.ClipThemeBackdropRenderer.drawBackdropAndFrame(
                canvas = Canvas(bmp),
                w = 270f,
                h = 480f,
                scale = 0.25f,
                input = ClipRenderInput(
                    songId = "div_$index",
                    title = "Midnight Drive",
                    artist = "Synthwave Artist",
                    albumTitle = "After Hours",
                    coverArt = null,
                    blurredCoverArt = null,
                    lyrics = lyrics,
                    clipStartMs = 4_000L,
                    clipEndMs = 18_000L,
                    songDurationMs = 45_000L,
                    theme = theme,
                    customization = ClipCustomization(),
                    branding = ClipBranding(handle = "@metrolist", platform = SocialPlatform.INSTAGRAM),
                    aspectRatio = AspectRatioOption.REELS_9_16,
                ),
                timeMs = 6_200L,
                typeface = typefaceCache.get(theme.font),
            )
            presentationsUsed.add(region.lyricPresentation)
            trackStylesUsed.add(region.trackInfoStyle)
            if (region.foregroundOverlay != null) foregroundCount++
            if (region.trackInfoRect != null) customTrackRectCount++
            bmp.recycle()
        }

        assertTrue(
            "Expected >= 22 distinct lyric presentations, found ${presentationsUsed.size}: $presentationsUsed",
            presentationsUsed.size >= 22,
        )
        val expectedKineticModes = listOf(
            com.metrolist.music.clip.render.ClipLyricPresentation.CHAR_CASCADE_REVEAL,
            com.metrolist.music.clip.render.ClipLyricPresentation.ORBITAL_ARC_STANZA,
            com.metrolist.music.clip.render.ClipLyricPresentation.KINETIC_STACKED_POSTER,
            com.metrolist.music.clip.render.ClipLyricPresentation.CHROMATIC_ECHO_TRAIL,
            com.metrolist.music.clip.render.ClipLyricPresentation.SPOTLIGHT_TICKER_MARQUEE,
            com.metrolist.music.clip.render.ClipLyricPresentation.NEON_MARQUEE_SIGN,
            com.metrolist.music.clip.render.ClipLyricPresentation.TYPEWRITER_INK_STAMP,
            com.metrolist.music.clip.render.ClipLyricPresentation.SPLIT_DUOTONE_SLICE,
        )
        expectedKineticModes.forEach { mode ->
            assertTrue("Expected kinetic presentation $mode to be used by themes", mode in presentationsUsed)
        }
        assertTrue(
            "Expected >= 5 distinct track info styles, found ${trackStylesUsed.size}: $trackStylesUsed",
            trackStylesUsed.size >= 5,
        )
        assertTrue(
            "Expected >= 25 themes with foreground depth overlays, found $foregroundCount",
            foregroundCount >= 25,
        )
        assertTrue(
            "Expected >= 45 themes with bespoke trackInfoRect layouts, found $customTrackRectCount",
            customTrackRectCount >= 45,
        )
    }

    @Test
    fun `youtube 16_9 format produces standard HD and Full HD dimensions and renders full music visualizer`() {
        val appContext = ApplicationProvider.getApplicationContext<android.app.Application>()
        val typefaceCache = ClipTypefaceCache(appContext)

        assertTrue(AspectRatioOption.LANDSCAPE_16_9.isYouTubeFormat)
        assertEquals(1280 to 720, AspectRatioOption.LANDSCAPE_16_9.dimensions(VideoQuality.HD_720))
        assertEquals(1920 to 1080, AspectRatioOption.LANDSCAPE_16_9.dimensions(VideoQuality.FHD_1080))

        val cover = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.BLUE)
        }
        val logo = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.YELLOW)
        }

        // Test full-length 4m15s track (255_000ms) in YouTube 16:9 music-only mode across representative themes
        val fullDurationMs = 255_000L
        ClipThemes.all.forEachIndexed { index, theme ->
            val bmp = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888)
            ClipFrameRenderer.drawFrame(
                canvas = Canvas(bmp),
                width = 320,
                height = 180,
                input = ClipRenderInput(
                    songId = "yt_full_$index",
                    title = "Ocean Horizon",
                    artist = "Metrolist Live",
                    albumTitle = "Instrumental Sessions",
                    coverArt = cover,
                    blurredCoverArt = cover,
                    lyrics = emptyList(),
                    clipStartMs = 0L,
                    clipEndMs = fullDurationMs,
                    songDurationMs = fullDurationMs,
                    theme = theme,
                    customization = ClipCustomization(),
                    branding = ClipBranding(
                        handle = "@metrolistyt",
                        platform = SocialPlatform.YOUTUBE,
                        logoBitmap = logo,
                    ),
                    aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
                ),
                timeMs = 142_500L,
                typefaceCache = typefaceCache,
            )
            bmp.recycle()
        }

        cover.recycle()
        logo.recycle()
    }

    @Test
    fun `promotional thumbnail generator creates 1280x720 images across all 142 themes and 26 poster styles`() {
        val appContext = ApplicationProvider.getApplicationContext<android.app.Application>()
        val typefaceCache = ClipTypefaceCache(appContext)

        val cover = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.RED)
        }
        val logo = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.GREEN)
        }
        val lyrics = ClipLyricsProcessor.processRawLyrics(
            "[00:04.00]Golden echoes across the midnight skyline\n[00:08.00]Stay until dawn",
            songDurationMs = 60_000L,
        )

        ClipThemes.all.forEachIndexed { index, theme ->
            val input = ClipRenderInput(
                songId = "thumb_$index",
                title = "Midnight Skylines",
                artist = "Metrolist Collective",
                albumTitle = "Nocturne",
                coverArt = cover,
                blurredCoverArt = cover,
                lyrics = if (index % 2 == 0) lyrics else emptyList(),
                clipStartMs = 2_000L,
                clipEndMs = 32_000L,
                songDurationMs = 60_000L,
                theme = theme,
                customization = ClipCustomization(),
                branding = ClipBranding(
                    channelName = "Nightwave Sounds",
                    handle = "@metrolist",
                    platform = SocialPlatform.YOUTUBE,
                    logoBitmap = logo,
                ),
                aspectRatio = AspectRatioOption.SQUARE,
            )
            val bmp = com.metrolist.music.clip.export.ClipThumbnailGenerator.renderThumbnailBitmap(
                input = input,
                previewTimeMs = 5_000L,
                typefaceCache = typefaceCache,
            )
            assertEquals(1280, bmp.width)
            assertEquals(720, bmp.height)
            bmp.recycle()
        }

        // Verify each explicit ClipThumbnailStyle poster composition renders cleanly at 1280x720
        assertEquals(26, ClipThumbnailStyle.entries.size)
        ClipThumbnailStyle.entries.forEach { thumbStyle ->
            val input = ClipRenderInput(
                songId = "thumb_style_${thumbStyle.name}",
                title = "Starlight Avenue",
                artist = "Synth Collective",
                albumTitle = "Horizon EP",
                coverArt = cover,
                blurredCoverArt = cover,
                lyrics = lyrics,
                clipStartMs = 0L,
                clipEndMs = 30_000L,
                songDurationMs = 195_000L,
                theme = ClipThemes.all.first(),
                customization = ClipCustomization(thumbnailStyle = thumbStyle),
                branding = ClipBranding(channelName = "Velvet Audio FM", logoBitmap = logo),
                aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            )
            val bmp = com.metrolist.music.clip.export.ClipThumbnailGenerator.renderThumbnailBitmap(
                input = input,
                previewTimeMs = 5_000L,
                typefaceCache = typefaceCache,
            )
            assertEquals(1280, bmp.width)
            assertEquals(720, bmp.height)
            bmp.recycle()
        }

        // Verify all ThumbnailModeLabel badges render without "Official"
        ClipThumbnailModeLabel.entries.forEach { modeLabel ->
            val badgeLyrics = modeLabel.resolveBadgeText(hasLyrics = true)
            val badgeViz = modeLabel.resolveBadgeText(hasLyrics = false)
            assertTrue(!badgeLyrics.contains("Official", ignoreCase = true))
            assertTrue(!badgeViz.contains("Official", ignoreCase = true))
            assertTrue(badgeLyrics.isNotBlank() && badgeViz.isNotBlank())

            val input = ClipRenderInput(
                songId = "thumb_badge_${modeLabel.name}",
                title = "Neon Horizon",
                artist = "Velvet Pulse",
                albumTitle = "Midnight Deluxe",
                coverArt = cover,
                blurredCoverArt = cover,
                lyrics = lyrics,
                clipStartMs = 0L,
                clipEndMs = 30_000L,
                songDurationMs = 195_000L,
                theme = ClipThemes.all.last(),
                customization = ClipCustomization(
                    thumbnailStyle = ClipThumbnailStyle.WAVEFORM_STAGE_BANNER,
                    thumbnailModeLabel = modeLabel,
                ),
                branding = ClipBranding(channelName = "Nightwave FM", logoBitmap = logo),
                aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            )
            val bmp = com.metrolist.music.clip.export.ClipThumbnailGenerator.renderThumbnailBitmap(
                input = input,
                previewTimeMs = 5_000L,
                typefaceCache = typefaceCache,
            )
            assertEquals(1280, bmp.width)
            assertEquals(720, bmp.height)
            bmp.recycle()
        }

        cover.recycle()
        logo.recycle()
    }

    @Test
    fun `ui state builds editable and copyable youtube metadata summaries accurately`() {
        val lyrics = ClipLyricsProcessor.processRawLyrics(
            "[00:05.00]First line here\n[00:10.00]Second line here",
            songDurationMs = 185_000L,
        )
        val state = ClipStudioUiState(
            songId = "song_1",
            title = "Neon Echoes",
            artist = "Luna Ray",
            albumTitle = "Afterglow",
            songDurationMs = 185_000L,
            lyrics = lyrics,
            branding = ClipBranding(channelName = "Luna Vibes TV"),
        )

        assertEquals("Luna Vibes TV", state.effectiveChannelName)
        assertEquals("Neon Echoes - Luna Ray | Lyric Video", state.effectiveYouTubeVideoTitle)
        assertTrue(state.effectiveYouTubeDescription.contains("Credits & Details"))
        assertTrue(state.effectiveYouTubeDescription.contains("• Track: Neon Echoes"))
        assertTrue(state.effectiveYouTubeDescription.contains("• Artist: Luna Ray"))
        assertTrue(state.effectiveYouTubeDescription.contains("• Album: Afterglow"))
        assertTrue(state.effectiveYouTubeDescription.contains("• Channel: Luna Vibes TV"))
        assertTrue(state.effectiveYouTubeDescription.contains("• Highlight Clip: 0:00 - 0:30 (Full track: 3:05)"))
        assertTrue(!state.effectiveYouTubeDescription.contains("Official", ignoreCase = true))
        assertEquals("First line here\nSecond line here", state.buildPlainLyricsText())

        val fullTrackState = state.copy(isFullMusic = true)
        assertTrue(fullTrackState.effectiveYouTubeDescription.contains("• Edition: Full Track (3:05)"))
        assertTrue(!fullTrackState.effectiveYouTubeDescription.contains("Official", ignoreCase = true))

        val customized = state.copy(customYouTubeVideoTitle = "Custom Title Override")
        assertEquals("Custom Title Override", customized.effectiveYouTubeVideoTitle)
        assertTrue(customized.buildCopyAllSummary().contains("Custom Title Override"))

        val instrumentalState = state.copy(lyrics = emptyList())
        assertEquals("Neon Echoes - Luna Ray | Audio Visualizer", instrumentalState.effectiveYouTubeVideoTitle)
        assertTrue(!instrumentalState.effectiveYouTubeVideoTitle.contains("Official", ignoreCase = true))
        assertTrue(!instrumentalState.effectiveYouTubeDescription.contains("Official", ignoreCase = true))
    }

    @Test
    fun `cover palette extractor, thumbnail controls and export helpers work reliably without Official branding`() {
        val appContext = ApplicationProvider.getApplicationContext<android.app.Application>()
        val typefaceCache = ClipTypefaceCache(appContext)

        // Synthetic 64x64 vibrant cover bitmap
        val vibrantCover = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val c = Canvas(vibrantCover)
        c.drawColor(Color.rgb(20, 14, 34))
        val accentPaint = android.graphics.Paint().apply { color = Color.rgb(245, 72, 138) }
        c.drawRect(8f, 8f, 44f, 44f, accentPaint)
        val extracted = com.metrolist.music.clip.export.ClipCoverPaletteExtractor.extract(vibrantCover)
        assertTrue(Color.alpha(extracted.vibrant) == 255)
        assertTrue(Color.alpha(extracted.deepShadow) == 255)
        assertTrue(Color.alpha(extracted.brightHighlight) == 255)

        val fallback = com.metrolist.music.clip.export.ClipCoverPaletteExtractor.extract(
            bitmap = null,
            fallbackAccent = 0xFF38BDF8.toInt(),
        )
        assertTrue(Color.alpha(fallback.vibrant) == 255)

        // Kicker label sanitization strips "official" and preserves custom creator hooks
        val sanitizedInput = ClipRenderInput(
            songId = "kicker_1",
            title = "Midnight Glow",
            artist = "Nova",
            albumTitle = null,
            coverArt = vibrantCover,
            blurredCoverArt = vibrantCover,
            lyrics = emptyList(),
            clipStartMs = 0L,
            clipEndMs = 30_000L,
            songDurationMs = 120_000L,
            theme = ClipThemes.all.last(),
            customization = ClipCustomization(thumbnailKickerText = "Official Studio Session"),
            branding = ClipBranding(channelName = "Aura Edits"),
            aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
        )
        val resolvedKicker = com.metrolist.music.clip.export.ClipThumbnailKit.resolveKickerLabel(sanitizedInput)
        assertEquals("STUDIO SESSION", resolvedKicker)
        assertTrue(!resolvedKicker.contains("OFFICIAL", ignoreCase = true))

        // Render across all ClipThumbnailPaletteMode values and CTA/spectrum toggles
        com.metrolist.music.clip.model.ClipThumbnailPaletteMode.entries.forEachIndexed { idx, paletteMode ->
            val bmp = com.metrolist.music.clip.export.ClipThumbnailGenerator.renderThumbnailBitmap(
                input = sanitizedInput.copy(
                    customization = ClipCustomization(
                        thumbnailStyle = ClipThumbnailStyle.FULL_BLEED_CINEMA,
                        thumbnailPaletteMode = paletteMode,
                        thumbnailShowPlayCta = idx % 2 == 0,
                        thumbnailShowSpectrum = idx % 2 == 1,
                        thumbnailKickerText = "Fan Lyric Edit",
                    ),
                ),
                previewTimeMs = 4_000L,
                typefaceCache = typefaceCache,
            )
            assertEquals(1280, bmp.width)
            assertEquals(720, bmp.height)
            bmp.recycle()
        }

        // Export audio & timeline validation helpers
        val emptyFile = java.io.File(appContext.cacheDir, "empty_probe_test.m4a").apply { writeText("too_short") }
        assertTrue(!com.metrolist.music.clip.export.ClipAudioExtractor.isValidAudioFile(emptyFile))
        emptyFile.delete()

        val sparseTimeline = com.metrolist.music.clip.model.ClipAudioTimeline(
            startMs = 0L,
            stepMs = 1000,
            estimatedBpm = 120f,
            trackEnergyBias = 0.5f,
            samples = listOf(
                com.metrolist.music.clip.model.ClipAudioSample(0L, 0.5f, 0.5f, 0.5f, 0.5f, 0.2f, 0.2f, FloatArray(8) { 0.5f }),
                com.metrolist.music.clip.model.ClipAudioSample(5_000L, 0.5f, 0.5f, 0.5f, 0.5f, 0.2f, 0.2f, FloatArray(8) { 0.5f }),
                com.metrolist.music.clip.model.ClipAudioSample(10_000L, 0.5f, 0.5f, 0.5f, 0.5f, 0.2f, 0.2f, FloatArray(8) { 0.5f }),
                com.metrolist.music.clip.model.ClipAudioSample(15_000L, 0.5f, 0.5f, 0.5f, 0.5f, 0.2f, 0.2f, FloatArray(8) { 0.5f }),
            ),
        )
        assertTrue(com.metrolist.music.clip.export.ClipVideoExporter.timelineCoversClip(sparseTimeline, 0L, 15_000L))
        assertTrue(!com.metrolist.music.clip.export.ClipVideoExporter.timelineCoversClip(sparseTimeline, 0L, 30_000L))

        vibrantCover.recycle()
    }

    @Test
    fun `borderless light themes under album blur and luminous themes resolve dark lyric stage contrast`() {
        val appContext = ApplicationProvider.getApplicationContext<android.app.Application>()
        val typefaceCache = ClipTypefaceCache(appContext)
        val lyrics = ClipLyricsProcessor.processRawLyrics(
            "[00:05.00]Glowing contrast line\n[00:09.00]Crystal clear typography",
            songDurationMs = 30_000L,
        )
        val cover = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.DKGRAY)
        }

        val borderlessLightIds = listOf(
            "minimal_clean",
            "polaroid_wall",
            "swiss_brutalist",
            "botanical_herbarium",
            "risograph_duotone",
            "ukiyo_woodblock",
            "watercolor_wash",
            "cherry_blossom_spring",
        )
        borderlessLightIds.forEach { id ->
            val theme = ClipThemes.byId(id)
            val input = ClipRenderInput(
                songId = "blur_$id",
                title = "Album Blur Check",
                artist = "Artist",
                albumTitle = null,
                coverArt = cover,
                blurredCoverArt = cover,
                lyrics = lyrics,
                clipStartMs = 0L,
                clipEndMs = 15_000L,
                songDurationMs = 30_000L,
                theme = theme,
                customization = ClipCustomization(
                    backgroundStyle = com.metrolist.music.clip.model.ClipBackgroundStyle.ALBUM_BLUR,
                ),
                branding = ClipBranding(handle = "@fanpage"),
                aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            )
            assertTrue(
                "Borderless theme $id with ALBUM_BLUR should use dark lyric stage",
                com.metrolist.music.clip.render.ClipRenderPrimitives.isLyricStageDark(input),
            )
            val bmp = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888)
            ClipFrameRenderer.drawFrame(Canvas(bmp), 320, 180, input, 6_000L, typefaceCache)
            bmp.recycle()
        }

        val luminousIds = listOf(
            "prism_caustic_glass",
            "velvet_stage_spotlight",
            "lantern_river_night",
            "moonlit_tidepool",
            "neon_rain_puddle",
            "opal_aurora_pearl",
            "solar_halo_corona",
            "amber_laser_grid",
        )
        luminousIds.forEach { id ->
            val theme = ClipThemes.byId(id)
            val input = ClipRenderInput(
                songId = "lum_$id",
                title = "Luminous Stage",
                artist = "Artist",
                albumTitle = null,
                coverArt = cover,
                blurredCoverArt = cover,
                lyrics = lyrics,
                clipStartMs = 0L,
                clipEndMs = 15_000L,
                songDurationMs = 30_000L,
                theme = theme,
                customization = ClipCustomization(),
                branding = ClipBranding(handle = "@lum"),
                aspectRatio = AspectRatioOption.SQUARE,
            )
            assertTrue(
                "Luminous theme $id should resolve dark lyric stage",
                com.metrolist.music.clip.render.ClipRenderPrimitives.isLyricStageDark(input),
            )
        }
        cover.recycle()
    }

    @Test
    fun `cover art shape paths stay strictly bounded within cover rect`() {
        val dst = android.graphics.RectF(100f, 120f, 300f, 320f)
        val pathBounds = android.graphics.RectF()
        com.metrolist.music.clip.render.ClipCoverShape.entries.forEach { shape ->
            val path = com.metrolist.music.clip.render.ClipRenderPrimitives.createCoverShapePath(dst, shape, 16f)
            path.computeBounds(pathBounds, true)
            assertTrue("Shape $shape left out of bounds: ${pathBounds.left}", pathBounds.left >= dst.left - 1f)
            assertTrue("Shape $shape top out of bounds: ${pathBounds.top}", pathBounds.top >= dst.top - 1f)
            assertTrue("Shape $shape right out of bounds: ${pathBounds.right}", pathBounds.right <= dst.right + 1f)
            assertTrue("Shape $shape bottom out of bounds: ${pathBounds.bottom}", pathBounds.bottom <= dst.bottom + 1f)
            assertTrue("Shape $shape collapsed", pathBounds.width() > 50f && pathBounds.height() > 50f)
        }
    }

    @Test
    fun `creation mode visualizer only suppresses lyrics cleanly while keeping synced lyrics intact`() {
        val appContext = ApplicationProvider.getApplicationContext<android.app.Application>()
        val typefaceCache = ClipTypefaceCache(appContext)
        val lyrics = ClipLyricsProcessor.processRawLyrics(
            "[00:05.00]Golden horizon burning bright\n[00:09.00]Into the midnight skyline",
            songDurationMs = 180_000L,
        )
        val cover = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(30, 80, 180))
        }

        val lyricsModeState = ClipStudioUiState(
            songId = "mode_test_1",
            title = "Horizon Drive",
            artist = "Metrolist",
            albumTitle = "Afterglow",
            songDurationMs = 180_000L,
            coverArt = cover,
            blurredCoverArt = cover,
            lyrics = lyrics,
            customization = ClipCustomization(creationMode = ClipCreationMode.LYRICS_VIDEO),
            branding = ClipBranding(channelName = "Pulse Music"),
        )
        assertTrue(lyricsModeState.hasActiveLyrics)
        assertTrue(lyricsModeState.effectiveYouTubeVideoTitle.endsWith("| Lyric Video"))
        assertTrue(lyricsModeState.effectiveYouTubeDescription.contains("#LyricVideo"))

        val vizModeState = lyricsModeState.copy(
            customization = lyricsModeState.customization.copy(creationMode = ClipCreationMode.VISUALIZER_ONLY),
        )
        // Stored synced lyrics must stay intact when switching to Visualizer Only
        assertEquals(2, vizModeState.lyrics.size)
        assertFalse(vizModeState.hasActiveLyrics)
        assertTrue(vizModeState.effectiveYouTubeVideoTitle.endsWith("| Audio Visualizer"))
        assertTrue(vizModeState.effectiveYouTubeDescription.contains("#AudioVisualizer"))

        val vizInput = vizModeState.toRenderInput()
        assertFalse(vizInput.showLyrics)
        assertTrue(vizInput.isVisualizerOnly)
        assertTrue(com.metrolist.music.clip.export.ClipThumbnailKit.isVisualizerMode(vizInput))
        assertEquals("SOUNDWAVE MIX", com.metrolist.music.clip.export.ClipThumbnailKit.formatModeTag(vizInput))

        // Switching back immediately restores synced lyrics
        val restoredState = vizModeState.copy(
            customization = vizModeState.customization.copy(creationMode = ClipCreationMode.LYRICS_VIDEO),
        )
        assertTrue(restoredState.hasActiveLyrics)
        assertTrue(restoredState.toRenderInput().showLyrics)

        // Frame renderer in VISUALIZER_ONLY with lyrics present must match empty-lyrics visualizer rendering
        val vizBmpFromLyrics = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888)
        val vizBmpFromEmpty = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888)
        val vizCanvasFromLyrics = Canvas(vizBmpFromLyrics)
        val vizCanvasFromEmpty = Canvas(vizBmpFromEmpty)
        ClipFrameRenderer.drawFrame(
            vizCanvasFromLyrics,
            320,
            180,
            vizInput.copy(aspectRatio = AspectRatioOption.LANDSCAPE_16_9),
            timeMs = 6_200L,
            typefaceCache = typefaceCache,
        )
        ClipFrameRenderer.drawFrame(
            vizCanvasFromEmpty,
            320,
            180,
            vizInput.copy(lyrics = emptyList(), aspectRatio = AspectRatioOption.LANDSCAPE_16_9),
            timeMs = 6_200L,
            typefaceCache = typefaceCache,
        )
        assertEquals(
            org.robolectric.shadows.ShadowCanvas.visualize(vizCanvasFromEmpty),
            org.robolectric.shadows.ShadowCanvas.visualize(vizCanvasFromLyrics),
        )

        // Thumbnail layouts render cleanly under all 4 lighting styles in both Lyric and Visualizer-Only modes
        ClipThumbnailLightingStyle.entries.forEach { lighting ->
            listOf(
                ClipThumbnailStyle.NEON_BILLBOARD_MARQUEE,
                ClipThumbnailStyle.ALBUM_CENTERSTAGE_GLOW,
                ClipThumbnailStyle.MAGAZINE_COVER_EDITION,
                ClipThumbnailStyle.STUDIO_MIXER_DECK,
                ClipThumbnailStyle.ANALOG_TAPE_REEL_HERO,
                ClipThumbnailStyle.LYRIC_QUOTE_POSTER,
            ).forEach { style ->
                val bmp = com.metrolist.music.clip.export.ClipThumbnailGenerator.renderThumbnailBitmap(
                    input = vizInput.copy(
                        customization = vizInput.customization.copy(
                            thumbnailStyle = style,
                            thumbnailLightingStyle = lighting,
                        ),
                    ),
                    previewTimeMs = 6_000L,
                    typefaceCache = typefaceCache,
                )
                assertEquals(1280, bmp.width)
                assertEquals(720, bmp.height)
                bmp.recycle()
            }
        }

        vizBmpFromLyrics.recycle()
        vizBmpFromEmpty.recycle()
        cover.recycle()
    }

    @Test
    fun `audio and video export helpers enforce high quality bitrate, stereo alignment and accurate timing`() {
        assertEquals(
            AudioQuality.HIGH,
            com.metrolist.music.clip.export.ClipAudioExtractor.resolveExportAudioQuality(),
        )

        val balanced30 = VideoQuality.HD_720.bitrateFor(30, VideoBitrateTier.BALANCED)
        val high30 = VideoQuality.HD_720.bitrateFor(30, VideoBitrateTier.HIGH)
        val studio60 = VideoQuality.HD_720.bitrateFor(60, VideoBitrateTier.STUDIO)
        assertTrue(balanced30 < high30 && high30 < studio60)

        val ytHigh = com.metrolist.music.clip.export.ClipVideoExporter.computeTargetVideoBitrate(
            quality = VideoQuality.FHD_1080,
            fps = 60,
            tier = VideoBitrateTier.STUDIO,
            isYouTubeFormat = true,
        )
        assertTrue(ytHigh in 2_000_000..28_000_000)

        assertEquals(30, com.metrolist.music.clip.export.ClipVideoExporter.computeExpectedFrameCount(1_000L, 30))
        assertEquals(1800, com.metrolist.music.clip.export.ClipVideoExporter.computeExpectedFrameCount(30_000L, 60))
        val pts0 = com.metrolist.music.clip.export.ClipVideoExporter.computeVideoPtsNs(0, 30)
        val pts1 = com.metrolist.music.clip.export.ClipVideoExporter.computeVideoPtsNs(1, 30)
        assertEquals(0L, pts0)
        assertTrue(pts1 > pts0)

        val audioCandidates = com.metrolist.music.clip.export.ClipVideoExporter.resolveAudioBitrateCandidates()
        assertEquals(320_000, audioCandidates.first())

        assertEquals(8, com.metrolist.music.clip.export.ClipVideoExporter.alignPcmByteLength(11, channels = 2))
        assertEquals(12, com.metrolist.music.clip.export.ClipVideoExporter.alignPcmByteLength(15, channels = 3))

        // Float PCM (+1.0f, -1.0f) -> little-endian 16-bit (+32767, -32767)
        val maxFloatBits = java.lang.Float.floatToRawIntBits(1.0f)
        val minFloatBits = java.lang.Float.floatToRawIntBits(-1.0f)
        val floatBytes = byteArrayOf(
            (maxFloatBits and 0xFF).toByte(),
            ((maxFloatBits ushr 8) and 0xFF).toByte(),
            ((maxFloatBits ushr 16) and 0xFF).toByte(),
            ((maxFloatBits ushr 24) and 0xFF).toByte(),
            (minFloatBits and 0xFF).toByte(),
            ((minFloatBits ushr 8) and 0xFF).toByte(),
            ((minFloatBits ushr 16) and 0xFF).toByte(),
            ((minFloatBits ushr 24) and 0xFF).toByte(),
        )
        val pcm16 = com.metrolist.music.clip.export.ClipVideoExporter.convertFloatPcmTo16BitLe(floatBytes, 0, floatBytes.size)
        assertEquals(4, pcm16.size)
        val sample0 = ((pcm16[1].toInt() shl 8) or (pcm16[0].toInt() and 0xFF)).toShort().toInt()
        val sample1 = ((pcm16[3].toInt() shl 8) or (pcm16[2].toInt() and 0xFF)).toShort().toInt()
        assertEquals(32767, sample0)
        assertEquals(-32767, sample1)

        // 4-channel PCM-16 frame downmixes to 4 bytes (2ch stereo)
        val fourCh = ByteArray(8) { idx -> if (idx % 2 == 0) 0x00 else 0x10 }
        val downmixed = com.metrolist.music.clip.export.ClipVideoExporter.downmixMultichannelPcm16ToStereo(fourCh, channels = 4)
        assertEquals(4, downmixed.size)
    }
}
