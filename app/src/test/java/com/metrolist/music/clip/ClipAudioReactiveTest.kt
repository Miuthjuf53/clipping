package com.metrolist.music.clip

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.metrolist.music.clip.export.ClipAudioAnalyzer
import com.metrolist.music.clip.model.AspectRatioOption
import com.metrolist.music.clip.model.AudioReactivityLevel
import com.metrolist.music.clip.model.AudioReactivityMode
import com.metrolist.music.clip.model.ClipAudioSample
import com.metrolist.music.clip.model.ClipAudioTimeline
import com.metrolist.music.clip.model.ClipBranding
import com.metrolist.music.clip.model.ClipCustomization
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLyricsProcessor
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipVisualizerPattern
import com.metrolist.music.clip.model.SocialPlatform
import com.metrolist.music.clip.render.ClipAudioReactiveEngine
import com.metrolist.music.clip.render.ClipFrameRenderer
import com.metrolist.music.clip.render.ClipThemeAudioProfileRegistry
import com.metrolist.music.clip.render.ClipTypefaceCache
import com.metrolist.music.clip.theme.ClipThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.shadows.ShadowCanvas
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

@RunWith(RobolectricTestRunner::class)
class ClipAudioReactiveTest {

    @Test
    fun `audio analyzer separates bass kicks mids treble shimmer and silence with bounded metrics`() {
        val sampleRate = 44_100
        val totalSeconds = 6
        val pcm = FloatArray(sampleRate * totalSeconds)

        for (i in pcm.indices) {
            val t = i.toDouble() / sampleRate
            pcm[i] = when {
                // 0.0..1.5s: near silence
                t < 1.5 -> 0.0005f * sin(2.0 * PI * 200.0 * t).toFloat()
                // 1.5..3.0s: 70 Hz kick drum bursts every 0.5s (120 BPM)
                t < 3.0 -> {
                    val beatTime = (t - 1.5) % 0.5
                    val env = exp(-beatTime * 11.0).toFloat()
                    0.85f * env * sin(2.0 * PI * 70.0 * t).toFloat()
                }
                // 3.0..4.5s: 720 Hz vocal/mid tone
                t < 4.5 -> 0.70f * sin(2.0 * PI * 720.0 * t).toFloat()
                // 4.5..6.0s: 5200 Hz hi-hat shimmer
                else -> 0.70f * sin(2.0 * PI * 5200.0 * t).toFloat()
            }
        }

        val timeline = ClipAudioAnalyzer.analyzePcmSamples(
            monoSamples = pcm,
            sampleRate = sampleRate,
            startMs = 0L,
        )

        assertTrue("Expected ~300 samples at 50 Hz, got ${timeline.samples.size}", timeline.samples.size >= 290)
        assertTrue("Estimated BPM should be within valid bounds", timeline.estimatedBpm in 64f..176f)

        // All samples bounded [0, 1] and finite
        timeline.samples.forEach { s ->
            assertTrue(!s.bass.isNaN() && s.bass in 0f..1f)
            assertTrue(!s.mid.isNaN() && s.mid in 0f..1f)
            assertTrue(!s.treble.isNaN() && s.treble in 0f..1f)
            assertTrue(!s.energy.isNaN() && s.energy in 0f..1f)
            assertTrue(!s.beatPulse.isNaN() && s.beatPulse in 0f..1f)
            assertTrue(!s.onsetFlux.isNaN() && s.onsetFlux in 0f..1f)
            assertTrue(!s.subBass.isNaN() && s.subBass in 0f..1f)
            assertTrue(!s.presence.isNaN() && s.presence in 0f..1f)
            assertTrue(!s.brightness.isNaN() && s.brightness in 0f..1f)
            assertTrue(!s.sectionEnergy.isNaN() && s.sectionEnergy in 0f..1f)
            assertTrue(!s.dropIntensity.isNaN() && s.dropIntensity in 0f..1f)
            assertEquals(8, s.bands.size)
            s.bands.forEach { b -> assertTrue(!b.isNaN() && b in 0f..1f) }
        }

        // Quiet region should stay very low
        val quietSample = timeline.sampleAt(700L)
        assertNotNull(quietSample)
        assertTrue("Quiet energy should be < 0.15, was ${quietSample!!.energy}", quietSample.energy < 0.15f)

        // Kick drum section: peak bass and beatPulse should spike strongly
        val kickSamples = timeline.samples.filter { it.timeMs in 1500L..2900L }
        val maxKickBass = kickSamples.maxOf { it.bass }
        val maxKickBeat = kickSamples.maxOf { it.beatPulse }
        val avgKickTreble = kickSamples.map { it.treble }.average().toFloat()
        assertTrue("Kick bass peak should be strong ($maxKickBass)", maxKickBass > 0.55f)
        assertTrue("Kick beat pulse should trigger ($maxKickBeat)", maxKickBeat > 0.40f)
        assertTrue("Kick bass ($maxKickBass) should exceed treble ($avgKickTreble)", maxKickBass > avgKickTreble + 0.25f)

        // Mid vocal section: mid dominates bass & treble
        val midSample = timeline.sampleAt(3_800L)!!
        assertTrue("Mid (${midSample.mid}) should dominate bass (${midSample.bass})", midSample.mid > midSample.bass + 0.25f)
        assertTrue("Mid (${midSample.mid}) should dominate treble (${midSample.treble})", midSample.mid > midSample.treble + 0.25f)

        // Treble shimmer section: treble dominates bass & mid
        val trebleSample = timeline.sampleAt(5_200L)!!
        assertTrue("Treble (${trebleSample.treble}) should dominate bass (${trebleSample.bass})", trebleSample.treble > trebleSample.bass + 0.25f)
        assertTrue("Treble (${trebleSample.treble}) should dominate mid (${trebleSample.mid})", trebleSample.treble > trebleSample.mid + 0.25f)

        // Interpolation between samples produces smooth midpoint
        val interp = timeline.sampleAt(3_810L)!!
        assertEquals(3_810L, interp.timeMs)
        assertTrue(interp.mid in 0.4f..1f)
    }

    @Test
    fun `all 142 themes map to distinct aesthetic audio profiles and pixel themes quantize cleanly`() {
        assertEquals(142, ClipFrameStyle.entries.size)
        val modesSeen = mutableSetOf<AudioReactivityMode>()
        ClipFrameStyle.entries.forEach { style ->
            val profile = ClipThemeAudioProfileRegistry.profileFor(style)
            modesSeen.add(profile.mode)
            assertTrue(profile.bassWeight > 0f && profile.midWeight > 0f && profile.trebleWeight > 0f)
            assertTrue(profile.beatPunchScale > 0f)
        }
        assertEquals(AudioReactivityMode.entries.toSet(), modesSeen)

        assertEquals(AudioReactivityMode.LUMINOUS_PULSE, ClipThemeAudioProfileRegistry.profileFor(ClipFrameStyle.NEON_SYNTHWAVE).mode)
        assertEquals(AudioReactivityMode.WARM_BREATHE, ClipThemeAudioProfileRegistry.profileFor(ClipFrameStyle.ROSE_PETAL_VELVET).mode)
        assertEquals(AudioReactivityMode.ATMOSPHERIC_DRIFT, ClipThemeAudioProfileRegistry.profileFor(ClipFrameStyle.RAINY_WINDOW_BLUES).mode)
        assertEquals(AudioReactivityMode.ANALOG_MECHANICAL, ClipThemeAudioProfileRegistry.profileFor(ClipFrameStyle.VINYL_TURNTABLE).mode)
        assertEquals(AudioReactivityMode.PIXEL_STEPPED, ClipThemeAudioProfileRegistry.profileFor(ClipFrameStyle.NOKIA_LCD).mode)
        assertEquals(AudioReactivityMode.EDITORIAL_TACTILE, ClipThemeAudioProfileRegistry.profileFor(ClipFrameStyle.NEWSPAPER).mode)

        // Pixel stepped quantization produces exact grid steps for Nokia LCD (steppedLevels = 5)
        val timeline = syntheticTimeline()
        val pixelInput = buildTestInput(
            theme = ClipThemes.byId("nokia_phone"),
            timeline = timeline,
            reactivity = AudioReactivityLevel.AUTO,
        )
        val pixelFrame = ClipAudioReactiveEngine.sampleForTheme(pixelInput, timeMs = 1_450L)
        assertEquals(AudioReactivityMode.PIXEL_STEPPED, pixelFrame.mode)
        val quantizedProduct = pixelFrame.intensity * 5f
        assertTrue(
            "Expected quantized intensity multiple of 0.2, was ${pixelFrame.intensity}",
            kotlin.math.abs(quantizedProduct - kotlin.math.round(quantizedProduct)) < 0.001f,
        )
    }

    @Test
    fun `audio reactive engine scales with reactivity level contrasts quiet vs peak and honors OFF`() {
        val timeline = syntheticTimeline()
        val theme = ClipThemes.byId("neon_synthwave")

        val offFrame = ClipAudioReactiveEngine.sampleForTheme(
            buildTestInput(theme, timeline, AudioReactivityLevel.OFF),
            timeMs = 2_000L,
        )
        assertFalse(offFrame.hasMotion())
        assertEquals(0f, offFrame.bass, 0.0001f)
        assertEquals(0f, offFrame.beatPulse, 0.0001f)
        assertEquals(0f, offFrame.intensity, 0.0001f)

        val quietFrame = ClipAudioReactiveEngine.sampleForTheme(
            buildTestInput(theme, timeline, AudioReactivityLevel.AUTO),
            timeMs = 400L,
        )
        val peakSubtle = ClipAudioReactiveEngine.sampleForTheme(
            buildTestInput(theme, timeline, AudioReactivityLevel.SUBTLE),
            timeMs = 2_000L,
        )
        val peakAuto = ClipAudioReactiveEngine.sampleForTheme(
            buildTestInput(theme, timeline, AudioReactivityLevel.AUTO),
            timeMs = 2_000L,
        )
        val peakIntense = ClipAudioReactiveEngine.sampleForTheme(
            buildTestInput(theme, timeline, AudioReactivityLevel.INTENSE),
            timeMs = 2_000L,
        )

        assertTrue(peakAuto.isRealAudioSynced)
        assertTrue("Beat peak intensity (${peakAuto.intensity}) must far exceed quiet (${quietFrame.intensity})", peakAuto.intensity > quietFrame.intensity + 0.35f)
        assertTrue("Beat pulse (${peakAuto.beatPulse}) must exceed quiet (${quietFrame.beatPulse})", peakAuto.beatPulse > quietFrame.beatPulse + 0.40f)
        assertTrue("SUBTLE <= AUTO <= INTENSE", peakSubtle.energy <= peakAuto.energy && peakAuto.energy <= peakIntense.energy)

        // Fallback mode without timeline still produces rhythmic values when not OFF
        val fallbackFrame = ClipAudioReactiveEngine.sampleForTheme(
            buildTestInput(theme, timeline = null, reactivity = AudioReactivityLevel.AUTO),
            timeMs = 6_200L,
        )
        assertFalse(fallbackFrame.isRealAudioSynced)
        assertTrue(fallbackFrame.hasMotion())
    }

    @Test
    fun `all 142 themes render with audio timeline across quiet and beat peaks in lyric and instrumental modes`() {
        val appContext = ApplicationProvider.getApplicationContext<Application>()
        val typefaceCache = ClipTypefaceCache(appContext)
        val timeline = syntheticTimeline()

        val cover = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(90, 40, 180))
        }
        val lyrics = ClipLyricsProcessor.processRawLyrics(
            "[00:00.20]Quiet twilight settles in\n[00:01.80]Drop hits hard beneath neon skies",
            songDurationMs = 10_000L,
        )

        var themesWithReactiveLyricDrawDelta = 0
        var themesWithReactiveInstrumentalDrawDelta = 0

        ClipThemes.all.forEachIndexed { idx, theme ->
            val baseInput = ClipRenderInput(
                songId = "ar_lyr_$idx",
                title = "Pulse Driver",
                artist = "Metrolist",
                albumTitle = "Spectrum",
                coverArt = cover,
                blurredCoverArt = cover,
                lyrics = lyrics,
                clipStartMs = 0L,
                clipEndMs = 4_000L,
                songDurationMs = 10_000L,
                theme = theme,
                customization = ClipCustomization(audioReactivity = AudioReactivityLevel.DYNAMIC),
                branding = ClipBranding(channelName = "Pulse TV", handle = "@pulse", platform = SocialPlatform.YOUTUBE),
                aspectRatio = if (idx % 2 == 0) AspectRatioOption.REELS_9_16 else AspectRatioOption.LANDSCAPE_16_9,
                audioTimeline = timeline,
            )

            // Verify engine produces distinct reactive response for every single theme
            val quietSample = ClipAudioReactiveEngine.sampleForTheme(baseInput, timeMs = 400L)
            val beatSample = ClipAudioReactiveEngine.sampleForTheme(baseInput, timeMs = 2_000L)
            assertTrue("Theme ${theme.id} should be real-audio-synced", beatSample.isRealAudioSynced)
            assertTrue("Theme ${theme.id} beat intensity (${beatSample.intensity}) > quiet (${quietSample.intensity})", beatSample.intensity > quietSample.intensity)

            val w = if (baseInput.aspectRatio.isYouTubeFormat) 320 else 180
            val h = if (baseInput.aspectRatio.isYouTubeFormat) 180 else 320

            // Compare identical timestamp t=2000ms with Reactivity OFF vs INTENSE (isolates pure audio reactivity)
            val offBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val intenseBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val offCanvas = Canvas(offBmp)
            val intenseCanvas = Canvas(intenseBmp)
            ClipFrameRenderer.drawFrame(
                offCanvas,
                w,
                h,
                baseInput.copy(customization = ClipCustomization(audioReactivity = AudioReactivityLevel.OFF)),
                timeMs = 2_000L,
                typefaceCache = typefaceCache,
            )
            ClipFrameRenderer.drawFrame(
                intenseCanvas,
                w,
                h,
                baseInput.copy(customization = ClipCustomization(audioReactivity = AudioReactivityLevel.INTENSE)),
                timeMs = 2_000L,
                typefaceCache = typefaceCache,
            )
            val offSig = canvasSignature(offCanvas)
            val intenseSig = canvasSignature(intenseCanvas)
            assertTrue("Theme ${theme.id} should render canvas commands", intenseSig.isNotBlank())
            if (offSig != intenseSig) {
                themesWithReactiveLyricDrawDelta++
            }
            offBmp.recycle()
            intenseBmp.recycle()

            // Instrumental mode check at quiet vs beat peak AND OFF vs INTENSE
            val instOffBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val instIntenseBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val instOffCanvas = Canvas(instOffBmp)
            val instIntenseCanvas = Canvas(instIntenseBmp)
            ClipFrameRenderer.drawFrame(
                instOffCanvas,
                w,
                h,
                baseInput.copy(
                    lyrics = emptyList(),
                    customization = ClipCustomization(audioReactivity = AudioReactivityLevel.OFF),
                ),
                timeMs = 2_000L,
                typefaceCache = typefaceCache,
            )
            ClipFrameRenderer.drawFrame(
                instIntenseCanvas,
                w,
                h,
                baseInput.copy(
                    lyrics = emptyList(),
                    customization = ClipCustomization(audioReactivity = AudioReactivityLevel.INTENSE),
                ),
                timeMs = 2_000L,
                typefaceCache = typefaceCache,
            )
            if (canvasSignature(instOffCanvas) != canvasSignature(instIntenseCanvas)) {
                themesWithReactiveInstrumentalDrawDelta++
            }
            instOffBmp.recycle()
            instIntenseBmp.recycle()
        }

        cover.recycle()

        assertEquals(
            "Expected all 142 themes in lyric mode to change canvas output with audio reactivity",
            142,
            themesWithReactiveLyricDrawDelta,
        )
        assertEquals(
            "Expected all 142 themes in instrumental mode to change canvas output with audio reactivity",
            142,
            themesWithReactiveInstrumentalDrawDelta,
        )
    }

    @Test
    fun `all ClipVisualizerPattern modes render distinctly and respond to audio intensity`() {
        val appContext = ApplicationProvider.getApplicationContext<Application>()
        val typefaceCache = ClipTypefaceCache(appContext)
        val timeline = syntheticTimeline()
        val cover = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(40, 120, 210))
        }
        val baseTheme = ClipThemes.byId("neon_synthwave")
        val patternSigs = mutableSetOf<String>()

        ClipVisualizerPattern.entries.forEach { pattern ->
            val offBmp = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888)
            val intenseBmp = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888)
            val offCanvas = Canvas(offBmp)
            val intenseCanvas = Canvas(intenseBmp)

            val commonInput = ClipRenderInput(
                songId = "viz_${pattern.name}",
                title = "Instrumental Pulse",
                artist = "Metrolist",
                albumTitle = "Visualizer Sessions",
                coverArt = cover,
                blurredCoverArt = cover,
                lyrics = emptyList(),
                clipStartMs = 0L,
                clipEndMs = 4_000L,
                songDurationMs = 10_000L,
                theme = baseTheme,
                customization = ClipCustomization(
                    visualizerPattern = pattern,
                    audioReactivity = AudioReactivityLevel.OFF,
                ),
                branding = ClipBranding(channelName = "Pulse FM"),
                aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
                audioTimeline = timeline,
            )

            ClipFrameRenderer.drawFrame(offCanvas, 320, 180, commonInput, timeMs = 2_000L, typefaceCache = typefaceCache)
            ClipFrameRenderer.drawFrame(
                intenseCanvas,
                320,
                180,
                commonInput.copy(
                    customization = ClipCustomization(
                        visualizerPattern = pattern,
                        audioReactivity = AudioReactivityLevel.INTENSE,
                    ),
                ),
                timeMs = 2_000L,
                typefaceCache = typefaceCache,
            )

            val offSig = canvasSignature(offCanvas)
            val intenseSig = canvasSignature(intenseCanvas)
            assertTrue("Pattern $pattern should emit drawing commands", intenseSig.isNotBlank())
            assertTrue("Pattern $pattern should react visibly between OFF and INTENSE", offSig != intenseSig)
            if (pattern != ClipVisualizerPattern.AUTO) {
                patternSigs.add(intenseSig)
            }

            offBmp.recycle()
            intenseBmp.recycle()
        }

        cover.recycle()
        assertEquals(
            "Expected all 8 explicit visualizer patterns to produce distinct visual outputs",
            ClipVisualizerPattern.entries.count { it != ClipVisualizerPattern.AUTO },
            patternSigs.size,
        )
    }

    private fun syntheticTimeline(): ClipAudioTimeline {
        val samples = (0..200).map { i ->
            val timeMs = i * 20L
            val isPeak = timeMs in 1_800L..2_400L
            val isQuiet = timeMs < 1_000L
            val bass = when {
                isQuiet -> 0.06f
                isPeak -> 0.92f
                else -> 0.44f
            }
            val mid = when {
                isQuiet -> 0.08f
                isPeak -> 0.78f
                else -> 0.46f
            }
            val treble = when {
                isQuiet -> 0.05f
                isPeak -> 0.85f
                else -> 0.36f
            }
            val energy = (bass * 0.4f + mid * 0.35f + treble * 0.25f)
            val beat = when {
                isQuiet -> 0.02f
                isPeak -> 0.95f
                else -> 0.25f
            }
            ClipAudioSample(
                timeMs = timeMs,
                bass = bass,
                mid = mid,
                treble = treble,
                energy = energy,
                beatPulse = beat,
                onsetFlux = if (isPeak) 0.85f else 0.12f,
                bands = FloatArray(8) { b ->
                    when {
                        b <= 1 -> bass
                        b <= 4 -> mid
                        else -> treble
                    }
                },
            )
        }
        return ClipAudioTimeline(
            startMs = 0L,
            stepMs = 20,
            estimatedBpm = 124f,
            trackEnergyBias = 0.55f,
            samples = samples,
        )
    }

    private fun buildTestInput(
        theme: com.metrolist.music.clip.theme.ClipThemeConfig,
        timeline: ClipAudioTimeline?,
        reactivity: AudioReactivityLevel,
    ): ClipRenderInput = ClipRenderInput(
        songId = "song_ar_unit",
        title = "Signal Heart",
        artist = "Metrolist",
        albumTitle = "Test LP",
        coverArt = null,
        blurredCoverArt = null,
        lyrics = emptyList(),
        clipStartMs = 0L,
        clipEndMs = 4_000L,
        songDurationMs = 10_000L,
        theme = theme,
        customization = ClipCustomization(audioReactivity = reactivity),
        branding = ClipBranding(),
        aspectRatio = AspectRatioOption.SQUARE,
        audioTimeline = timeline,
    )

    private fun canvasSignature(canvas: Canvas): String {
        val sc = Shadows.shadowOf(canvas)
        val sb = StringBuilder(2048)
        sb.append(ShadowCanvas.visualize(canvas))
        sb.append("|C=").append(sc.circlePaintHistoryCount)
        for (i in 0 until sc.circlePaintHistoryCount) {
            val e = sc.getDrawnCircle(i)
            sb.append('(').append(e.centerX).append(',').append(e.centerY).append(',').append(e.radius)
                .append(',').append(e.paint.alpha).append(',').append(e.paint.color)
                .append(',').append(e.paint.strokeWidth).append(')')
        }
        sb.append("|L=").append(sc.linePaintHistoryCount)
        for (i in 0 until sc.linePaintHistoryCount) {
            val e = sc.getDrawnLine(i)
            sb.append('(').append(e.startX).append(',').append(e.startY).append(',')
                .append(e.stopX).append(',').append(e.stopY)
                .append(',').append(e.paint.alpha).append(',').append(e.paint.strokeWidth).append(')')
        }
        sb.append("|R=").append(sc.rectPaintHistoryCount)
        for (i in 0 until sc.rectPaintHistoryCount) {
            val e = sc.getDrawnRect(i)
            sb.append('(').append(e.left).append(',').append(e.top).append(',')
                .append(e.right).append(',').append(e.bottom)
                .append(',').append(e.paint.alpha).append(',').append(e.paint.color).append(')')
        }
        sb.append("|RR=").append(sc.roundRectPaintHistoryCount)
        for (i in 0 until sc.roundRectPaintHistoryCount) {
            val e = sc.getDrawnRoundRect(i)
            sb.append('(').append(e.left).append(',').append(e.top).append(',')
                .append(e.right).append(',').append(e.bottom)
                .append(',').append(e.paint.alpha).append(',').append(e.paint.strokeWidth).append(')')
        }
        sb.append("|P=").append(sc.pathPaintHistoryCount)
        for (i in 0 until sc.pathPaintHistoryCount) {
            val p = sc.getDrawnPathPaint(i)
            sb.append('(').append(p.alpha).append(',').append(p.strokeWidth).append(')')
        }
        return sb.toString()
    }
}
