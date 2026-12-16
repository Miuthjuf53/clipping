package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipReactiveFrame
import com.metrolist.music.clip.model.ClipVisualizerPattern
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

internal object ClipVisualizerPatterns {

    fun resolvePattern(
        requested: ClipVisualizerPattern,
        frameStyle: ClipFrameStyle,
    ): ClipVisualizerPattern {
        if (requested != ClipVisualizerPattern.AUTO) return requested
        return when (frameStyle) {
            ClipFrameStyle.NOKIA_LCD,
            ClipFrameStyle.RETRO_ARCADE,
            ClipFrameStyle.GAME_BOY,
            ClipFrameStyle.TERMINAL_HACKER,
            ClipFrameStyle.MATRIX_MAINFRAME,
            ClipFrameStyle.BROADCAST_TELETEXT_90S,
            ClipFrameStyle.MP3_CLICK_WHEEL,
            ClipFrameStyle.ETCH_A_SKETCH,
            -> ClipVisualizerPattern.PIXEL_MATRIX

            ClipFrameStyle.CASSETTE_TAPE,
            ClipFrameStyle.VINYL_TURNTABLE,
            ClipFrameStyle.RETRO_RADIO,
            ClipFrameStyle.FM_BROADCAST_DECK,
            ClipFrameStyle.CASSETTE_WALKMAN_CHROME,
            ClipFrameStyle.COPPER_STUDIO_MIXER,
            ClipFrameStyle.AMBER_TAPE_REEL_70S,
            ClipFrameStyle.ANALOG_VU_CONSOLE,
            ClipFrameStyle.RETRO_CASSETTE_DECK_HI_FI,
            ClipFrameStyle.JUKEBOX_NEON_CHROME,
            ClipFrameStyle.CAR_DASHBOARD_NIGHT,
            ClipFrameStyle.OBSIDIAN_VINYL_GALLERY,
            ClipFrameStyle.VINTAGE_FILM,
            ClipFrameStyle.ANALOG_DARKROOM_RED,
            ClipFrameStyle.SILVER_GELATIN_CONTACT,
            -> ClipVisualizerPattern.ANALOG_VU_DECK

            ClipFrameStyle.NEON_SYNTHWAVE,
            ClipFrameStyle.VAPORWAVE,
            ClipFrameStyle.VAPOR_PALM_RESORT,
            ClipFrameStyle.AMBER_LASER_GRID,
            ClipFrameStyle.QUANTUM_WIREFRAME_VOID,
            ClipFrameStyle.HOLO_GRID_SCANNER,
            ClipFrameStyle.LASER_CHAMBER_VIOLET,
            ClipFrameStyle.ACID_RAVE_STROBE,
            ClipFrameStyle.CYBER_MECHA_COCKPIT_V2,
            ClipFrameStyle.ANIME_MECHA_HUD,
            ClipFrameStyle.BLUEPRINT,
            ClipFrameStyle.TOPOGRAPHIC_GOLD_CONTOUR,
            ClipFrameStyle.FIREWATCH_TOPO,
            ClipFrameStyle.MISSION_CONTROL,
            ClipFrameStyle.DESERT_MIRAGE_HEAT,
            -> ClipVisualizerPattern.HORIZON_TERRAIN

            ClipFrameStyle.SOLAR_ECLIPSE,
            ClipFrameStyle.SOLAR_HALO_CORONA,
            ClipFrameStyle.OBSIDIAN_ECLIPSE_RING,
            ClipFrameStyle.CELESTIAL_ORRERY_BLUE,
            ClipFrameStyle.HOLO_SPHERE_MATRIX,
            ClipFrameStyle.PRISM_ORBITAL_RING,
            ClipFrameStyle.DISCO_MIRROR_BALL,
            ClipFrameStyle.TAROT_MYSTIC,
            ClipFrameStyle.HOLOGRAPHIC_CD,
            ClipFrameStyle.ABYSSAL_SONAR_RADAR,
            ClipFrameStyle.AURORA_CRYSTAL_CATHEDRAL,
            ClipFrameStyle.KALEIDOSCOPE_PRISM,
            ClipFrameStyle.ART_DECO_GOLD,
            -> ClipVisualizerPattern.RADIAL_ORBITAL

            ClipFrameStyle.SYNTH_OSCILLOSCOPE,
            ClipFrameStyle.CRT_CABINET,
            ClipFrameStyle.VHS_CAMCORDER,
            ClipFrameStyle.NEURAL_SYNAPSE_WEB,
            ClipFrameStyle.CHROMATIC_LIQUID_MERCURY,
            ClipFrameStyle.LIQUID_CHROME_Y3K,
            ClipFrameStyle.BIOLUMINESCENT_ABYSS,
            ClipFrameStyle.AURORA_BOREALIS,
            ClipFrameStyle.MOONLIT_TIDEPOOL,
            ClipFrameStyle.RAINY_WINDOW_BLUES,
            ClipFrameStyle.RAINY_SUBWAY_REFLECTION,
            ClipFrameStyle.VELVET_MIDNIGHT_RAIN,
            ClipFrameStyle.INDIGO_INK_SCROLL,
            ClipFrameStyle.LIQUID_AMBER_LAVA,
            -> ClipVisualizerPattern.OSCILLOSCOPE_RIBBON

            ClipFrameStyle.STARLIGHT_SERENADE,
            ClipFrameStyle.GALAXY_NEBULA,
            ClipFrameStyle.FIREFLY_MEADOW_DUSK,
            ClipFrameStyle.CHERRY_BLOSSOM_SPRING,
            ClipFrameStyle.ROSE_PETAL_VELVET,
            ClipFrameStyle.CANDLELIGHT_DINNER,
            ClipFrameStyle.LOVE_LETTER_WAX,
            ClipFrameStyle.GOLDEN_HOUR_DREAM,
            ClipFrameStyle.LANTERN_RIVER_NIGHT,
            ClipFrameStyle.PASTEL_CLOUDS_DAYDREAM,
            ClipFrameStyle.OPAL_AURORA_PEARL,
            ClipFrameStyle.FADED_MEMORY_ASH,
            ClipFrameStyle.WATERCOLOR_WASH,
            ClipFrameStyle.TERRACOTTA_SUN_VILLA,
            -> ClipVisualizerPattern.PARTICLE_CONSTELLATION

            ClipFrameStyle.PRISM_CAUSTIC_GLASS,
            ClipFrameStyle.FROSTED_GLASS_PRISM,
            ClipFrameStyle.HOLO_PRISM_SHATTER,
            ClipFrameStyle.FROSTED_WINTER_GLASS,
            ClipFrameStyle.SCANDI_FROST_STUDIO,
            ClipFrameStyle.EMERALD_GLASS_ATRIUM,
            ClipFrameStyle.STAINED_GLASS,
            ClipFrameStyle.BAUHAUS_KINETIC_PRIMARY,
            ClipFrameStyle.SWISS_KINETIC_POSTER,
            ClipFrameStyle.KINETIC_SWISS_TYPE_RED,
            ClipFrameStyle.CYBER_KATANA_SLASH,
            ClipFrameStyle.HYPER_POP_CAPSULE,
            ClipFrameStyle.GLITCH_DATAMOSH,
            ClipFrameStyle.CYBER_HEX_SWARM,
            -> ClipVisualizerPattern.PRISM_SHARDS

            else -> ClipVisualizerPattern.SPECTRUM_BARS
        }
    }

    fun drawPattern(
        pattern: ClipVisualizerPattern,
        canvas: Canvas,
        stageRect: RectF,
        scale: Float,
        timeMs: Long,
        progress: Float,
        reactive: ClipReactiveFrame,
        seed: Int,
        primary: Int,
        accent: Int,
        highlight: Int,
        typeface: Typeface,
        isYouTube: Boolean,
        isGlowStyle: Boolean,
        isRomantic: Boolean,
    ) {
        when (pattern) {
            ClipVisualizerPattern.AUTO,
            ClipVisualizerPattern.SPECTRUM_BARS,
            -> drawSpectrumCurtain(
                canvas, stageRect, scale, timeMs, progress, reactive, seed,
                primary, accent, highlight, isYouTube, isGlowStyle, isRomantic,
            )

            ClipVisualizerPattern.RADIAL_ORBITAL -> drawRadialOrbitalMandala(
                canvas, stageRect, scale, timeMs, progress, reactive,
                primary, accent, highlight, isYouTube,
            )

            ClipVisualizerPattern.OSCILLOSCOPE_RIBBON -> drawOscilloscopeLissajous(
                canvas, stageRect, scale, timeMs, reactive, seed,
                primary, accent, highlight,
            )

            ClipVisualizerPattern.HORIZON_TERRAIN -> drawHorizonTerrainGrid(
                canvas, stageRect, scale, timeMs, reactive,
                primary, accent, highlight,
            )

            ClipVisualizerPattern.ANALOG_VU_DECK -> drawAnalogVuDeck(
                canvas, stageRect, scale, timeMs, reactive,
                primary, accent, highlight, typeface,
            )

            ClipVisualizerPattern.PARTICLE_CONSTELLATION -> drawParticleConstellation(
                canvas, stageRect, scale, timeMs, reactive, seed,
                primary, accent, highlight,
            )

            ClipVisualizerPattern.PIXEL_MATRIX -> drawPixelMatrixEqualizer(
                canvas, stageRect, scale, timeMs, progress, reactive,
                primary, accent, highlight, isYouTube,
            )

            ClipVisualizerPattern.PRISM_SHARDS -> drawPrismMirrorShards(
                canvas, stageRect, scale, timeMs, progress, reactive,
                primary, accent, highlight, isYouTube,
            )
        }
    }

    private fun drawSpectrumCurtain(
        canvas: Canvas,
        stageRect: RectF,
        scale: Float,
        timeMs: Long,
        progress: Float,
        reactive: ClipReactiveFrame,
        seed: Int,
        primary: Int,
        accent: Int,
        highlight: Int,
        isYouTube: Boolean,
        isGlowStyle: Boolean,
        isRomantic: Boolean,
    ) {
        val startX = stageRect.left
        val width = stageRect.width()
        val centerAxisY = stageRect.centerY()
        val maxHalfAmp = (stageRect.height() * 0.46f).coerceIn(18f * scale, if (isYouTube) 96f * scale else 78f * scale)
        val beat = reactive.beatPulse

        // Flowing harmonic wave ribbon behind bars
        drawHarmonicWaveRibbon(
            canvas = canvas,
            startX = startX,
            width = width,
            centerY = centerAxisY,
            maxAmp = maxHalfAmp * (0.78f + 0.18f * reactive.dropIntensity),
            scale = scale,
            timeMs = timeMs,
            bass = maxOf(reactive.bass, reactive.subBass),
            mid = maxOf(reactive.mid, reactive.presence * 0.9f),
            treble = reactive.treble,
            beat = beat,
            seed = seed,
            accent = accent,
            highlight = highlight,
            isRomantic = isRomantic,
        )

        if (reactive.dropIntensity > 0.2f || beat > 0.48f) {
            val haloStrength = maxOf(reactive.dropIntensity, (beat - 0.48f) * 1.35f).coerceIn(0f, 1f)
            ClipDepth3dEffects.drawFastGlowOrb(
                canvas = canvas,
                cx = stageRect.centerX(),
                cy = centerAxisY,
                radius = width * (0.30f + 0.14f * haloStrength),
                colorRgb = accent,
                peakAlpha = (48 * haloStrength).toInt().coerceIn(10, 68),
            )
        }

        // Centerline horizon rule
        canvas.drawLine(
            startX,
            centerAxisY,
            startX + width,
            centerAxisY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primary
                alpha = 46
                strokeWidth = 1.4f * scale
            },
        )

        val barCount = if (isYouTube) 44 else 32
        val slotW = width / barCount
        val barW = (slotW * 0.54f).coerceAtLeast(2.4f * scale)
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val barGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val peakPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val barRect = RectF()
        val glowRect = RectF()

        for (i in 0 until barCount) {
            val norm = i.toFloat() / (barCount - 1).coerceAtLeast(1)
            val bandEnergy = sampleInterpolatedBand(reactive.bands, norm)
            val microRipple = 0.84f + 0.16f * abs(sin(timeMs * 0.0042 + i * 0.65)).toFloat()
            val edgeTaper = 0.36f + 0.64f * sin(norm * PI).toFloat().pow(0.45f)
            val energyMix = (bandEnergy * 0.80f + beat * 0.20f) * microRipple * edgeTaper
            val amplitude = (5f * scale + (maxHalfAmp - 5f * scale) * energyMix).coerceIn(5f * scale, maxHalfAmp)

            val bx = startX + i * slotW + (slotW - barW) * 0.5f
            val isPlayed = norm <= progress
            val barColor = if (isPlayed) highlight else accent
            val barAlpha = if (isPlayed) 246 else 142

            if (isGlowStyle && isPlayed) {
                val expand = (2.6f + 2.4f * reactive.accentPulse) * scale
                glowRect.set(bx - expand, centerAxisY - amplitude - expand, bx + barW + expand, centerAxisY + amplitude + expand)
                barGlowPaint.color = accent
                barGlowPaint.alpha = (46 + (40 * reactive.accentPulse).toInt()).coerceIn(24, 98)
                canvas.drawRoundRect(glowRect, (barW + expand) * 0.5f, (barW + expand) * 0.5f, barGlowPaint)
            }

            barPaint.shader = LinearGradient(
                bx,
                centerAxisY - amplitude,
                bx,
                centerAxisY + amplitude,
                intArrayOf(
                    withAlpha(highlight, barAlpha),
                    withAlpha(barColor, barAlpha),
                    withAlpha(highlight, barAlpha),
                ),
                null,
                Shader.TileMode.CLAMP,
            )
            barRect.set(bx, centerAxisY - amplitude, bx + barW, centerAxisY + amplitude)
            canvas.drawRoundRect(barRect, barW / 2f, barW / 2f, barPaint)

            val peakGap = (4f + 6.5f * beat) * scale
            val peakY = (centerAxisY - amplitude - peakGap).coerceAtLeast(stageRect.top + 2f * scale)
            peakPaint.color = highlight
            peakPaint.alpha = if (isPlayed) 235 else 115
            canvas.drawCircle(bx + barW / 2f, peakY, (barW * 0.36f).coerceAtLeast(1.8f * scale), peakPaint)
        }
    }

    private fun drawRadialOrbitalMandala(
        canvas: Canvas,
        stageRect: RectF,
        scale: Float,
        timeMs: Long,
        progress: Float,
        reactive: ClipReactiveFrame,
        primary: Int,
        accent: Int,
        highlight: Int,
        isYouTube: Boolean,
    ) {
        val cx = stageRect.centerX()
        val cy = stageRect.centerY()
        val maxR = (min(stageRect.width(), stageRect.height()) * 0.47f).coerceAtLeast(28f * scale)
        val beat = reactive.beatPulse
        val baseR = maxR * (0.44f + 0.06f * reactive.subBass + 0.04f * beat)

        // Core bloom
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas,
            cx,
            cy,
            maxR * (0.76f + 0.16f * reactive.accentPulse),
            accent,
            (55 + 70 * reactive.accentPulse).toInt().coerceIn(30, 145),
        )

        // Outer progress sweep ring + counter-rotating dashed orbital ring
        val rotSlow = (timeMs * 0.018f) % 360f
        val rotFast = -(timeMs * 0.032f + reactive.groovePhase * 45f) % 360f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        ringPaint.color = withAlpha(primary, 65)
        ringPaint.strokeWidth = 2.0f * scale
        canvas.drawCircle(cx, cy, baseR, ringPaint)

        // Dashed outer compass orbit
        val outerR = maxR * (0.90f + 0.05f * beat)
        ringPaint.color = withAlpha(accent, (125 + 85 * reactive.presence).toInt().coerceIn(90, 225))
        ringPaint.strokeWidth = 1.8f * scale
        ringPaint.pathEffect = DashPathEffect(floatArrayOf(10f * scale, 7f * scale), rotSlow)
        canvas.drawCircle(cx, cy, outerR, ringPaint)
        ringPaint.pathEffect = null

        // Progress arc along inner halo
        val arcRect = RectF(cx - baseR * 0.86f, cy - baseR * 0.86f, cx + baseR * 0.86f, cy + baseR * 0.86f)
        ringPaint.color = highlight
        ringPaint.strokeWidth = 3.2f * scale
        ringPaint.strokeCap = Paint.Cap.ROUND
        canvas.drawArc(arcRect, -90f, 360f * progress, false, ringPaint)

        // 48 mirrored radial spectrum petals/spokes
        val spokeCount = if (isYouTube) 52 else 40
        val spokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        val angleStep = (2.0 * PI / spokeCount)
        val spinRad = rotFast * (PI / 180.0) * 0.25

        for (i in 0 until spokeCount) {
            val angle = spinRad + i * angleStep
            val norm = (i % (spokeCount / 2)).toFloat() / (spokeCount / 2f)
            val band = sampleInterpolatedBand(reactive.bands, norm)
            val len = (5f * scale + (maxR - baseR) * (0.34f + 0.66f * band) * (0.65f + 0.35f * beat))
                .coerceIn(4f * scale, maxR * 0.56f)
            val x0 = cx + cos(angle).toFloat() * (baseR - len * 0.16f)
            val y0 = cy + sin(angle).toFloat() * (baseR - len * 0.16f)
            val x1 = cx + cos(angle).toFloat() * (baseR + len * 0.84f)
            val y1 = cy + sin(angle).toFloat() * (baseR + len * 0.84f)

            spokePaint.color = if (i % 4 == 0) highlight else accent
            spokePaint.alpha = (120 + (125 * band).toInt()).coerceIn(90, 245)
            spokePaint.strokeWidth = (if (i % 4 == 0) 3.1f else 2.1f) * scale
            canvas.drawLine(x0, y0, x1, y1, spokePaint)

            if (i % 6 == 0) {
                canvas.drawCircle(x1, y1, (2.2f + 1.8f * beat) * scale, spokePaint)
            }
        }

        // Inner harmonic polygon crystal synced to mid + subBass
        val sides = 6
        val polyPath = Path()
        val polyR = baseR * (0.48f + 0.16f * reactive.subBass + 0.10f * beat)
        for (s in 0 until sides) {
            val a = -rotSlow * (PI / 180.0) + s * (2.0 * PI / sides)
            val px = cx + cos(a).toFloat() * polyR
            val py = cy + sin(a).toFloat() * polyR
            if (s == 0) polyPath.moveTo(px, py) else polyPath.lineTo(px, py)
        }
        polyPath.close()
        ClipDepth3dEffects.drawFastNeonPath(
            canvas = canvas,
            path = polyPath,
            color = highlight,
            coreWidth = 2.0f * scale,
            glowIntensity = 0.7f + 0.6f * reactive.accentPulse,
        )
    }

    private fun drawOscilloscopeLissajous(
        canvas: Canvas,
        stageRect: RectF,
        scale: Float,
        timeMs: Long,
        reactive: ClipReactiveFrame,
        seed: Int,
        primary: Int,
        accent: Int,
        highlight: Int,
    ) {
        // Subtle phosphor calibration box & crosshairs
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = withAlpha(primary, 48)
            strokeWidth = 1.2f * scale
        }
        canvas.drawRoundRect(stageRect, 14f * scale, 14f * scale, framePaint)

        val cols = 8
        val rows = 4
        framePaint.alpha = 26
        for (c in 1 until cols) {
            val x = stageRect.left + stageRect.width() * (c / cols.toFloat())
            canvas.drawLine(x, stageRect.top, x, stageRect.bottom, framePaint)
        }
        for (r in 1 until rows) {
            val y = stageRect.top + stageRect.height() * (r / rows.toFloat())
            canvas.drawLine(stageRect.left, y, stageRect.right, y, framePaint)
        }
        framePaint.alpha = 52
        canvas.drawLine(stageRect.left, stageRect.centerY(), stageRect.right, stageRect.centerY(), framePaint)
        canvas.drawLine(stageRect.centerX(), stageRect.top, stageRect.centerX(), stageRect.bottom, framePaint)

        // Central Lissajous XY phase loop
        val lissaR = min(stageRect.width(), stageRect.height()) * (0.34f + 0.08f * reactive.beatPulse)
        val lissaPath = Path()
        val pts = 72
        val freqX = 3.0
        val freqY = 2.0
        val phaseShift = timeMs * 0.0018 + reactive.bass * 1.4
        for (i in 0..pts) {
            val t = i * (2.0 * PI / pts)
            val mod = 0.85f + 0.22f * sampleInterpolatedBand(reactive.bands, (i % 16) / 15f)
            val lx = stageRect.centerX() + sin(freqX * t + phaseShift).toFloat() * lissaR * mod
            val ly = stageRect.centerY() + sin(freqY * t).toFloat() * lissaR * 0.84f * mod
            if (i == 0) lissaPath.moveTo(lx, ly) else lissaPath.lineTo(lx, ly)
        }
        ClipDepth3dEffects.drawFastNeonPath(
            canvas = canvas,
            path = lissaPath,
            color = withAlpha(accent, 185),
            coreWidth = 1.8f * scale,
            glowIntensity = 0.6f + 0.55f * reactive.accentPulse,
        )

        // Dual phosphor oscilloscope waveforms across width
        val steps = 64
        val traceA = Path()
        val traceB = Path()
        val ampMax = stageRect.height() * 0.38f
        val seedPhase = (seed % 11) * 0.4
        for (i in 0..steps) {
            val u = i.toFloat() / steps
            val x = stageRect.left + u * stageRect.width()
            val env = sin(u * PI).toFloat().pow(0.45f)
            val bandVal = sampleInterpolatedBand(reactive.bands, u)
            val w1 = sin(u * 14.0 + timeMs * 0.0065 + seedPhase).toFloat() * (0.35f + 0.65f * reactive.bass) +
                cos(u * 29.0 - timeMs * 0.0045).toFloat() * (0.2f + 0.5f * reactive.mid)
            val w2 = cos(u * 19.0 - timeMs * 0.0078).toFloat() * (0.3f + 0.65f * reactive.treble) +
                sin(u * 7.0 + timeMs * 0.0032).toFloat() * (0.25f + 0.55f * bandVal)
            val y1 = stageRect.centerY() + w1 * ampMax * env * (0.45f + 0.55f * bandVal)
            val y2 = stageRect.centerY() + w2 * ampMax * 0.72f * env * (0.40f + 0.55f * reactive.presence)
            if (i == 0) {
                traceA.moveTo(x, y1)
                traceB.moveTo(x, y2)
            } else {
                traceA.lineTo(x, y1)
                traceB.lineTo(x, y2)
            }
        }
        ClipDepth3dEffects.drawFastNeonPath(
            canvas = canvas,
            path = traceB,
            color = withAlpha(accent, 175),
            coreWidth = 1.9f * scale,
            glowIntensity = 0.65f + 0.5f * reactive.treble,
        )
        ClipDepth3dEffects.drawFastNeonPath(
            canvas = canvas,
            path = traceA,
            color = highlight,
            coreWidth = 2.6f * scale,
            glowIntensity = 0.85f + 0.7f * reactive.beatPulse,
        )
    }

    private fun drawHorizonTerrainGrid(
        canvas: Canvas,
        stageRect: RectF,
        scale: Float,
        timeMs: Long,
        reactive: ClipReactiveFrame,
        primary: Int,
        accent: Int,
        highlight: Int,
    ) {
        val horizonY = stageRect.top + stageRect.height() * 0.52f
        val save = canvas.save()
        canvas.clipRect(stageRect)

        // Sliced synth sun/moon behind mountain skyline
        val sunR = min(stageRect.width() * 0.20f, stageRect.height() * 0.42f) * (1f + 0.08f * reactive.beatPulse)
        val sunCx = stageRect.centerX()
        val sunCy = horizonY - sunR * 0.24f
        ClipDepth3dEffects.drawFastGlowOrb(canvas, sunCx, sunCy, sunR * 1.85f, accent, (65 + 75 * reactive.accentPulse).toInt().coerceIn(35, 160))

        val sunSave = canvas.save()
        val sunClip = Path().apply { addCircle(sunCx, sunCy, sunR, Path.Direction.CW) }
        canvas.clipPath(sunClip)
        canvas.drawRect(
            sunCx - sunR,
            sunCy - sunR,
            sunCx + sunR,
            horizonY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    sunCx, sunCy - sunR, sunCx, horizonY,
                    highlight, accent, Shader.TileMode.CLAMP,
                )
            },
        )
        // Retro horizontal blinds slices in lower half of sun
        val slicePaint = Paint().apply { color = Color.BLACK; alpha = 155 }
        for (s in 0 until 4) {
            val sy = sunCy + s * (sunR * 0.22f)
            val sh = (2.5f + s * 1.4f) * scale
            canvas.drawRect(sunCx - sunR, sy, sunCx + sunR, sy + sh, slicePaint)
        }
        canvas.restoreToCount(sunSave)

        // Audio-deformed ridge mountain range along horizon
        val ridgePath = Path().apply { moveTo(stageRect.left, horizonY) }
        val cols = 28
        for (i in 0..cols) {
            val u = i.toFloat() / cols
            val x = stageRect.left + u * stageRect.width()
            val edgeEnv = sin(u * PI).toFloat().pow(0.55f)
            val band = sampleInterpolatedBand(reactive.bands, abs(u * 2f - 1f))
            val ridgeH = stageRect.height() * (0.08f + 0.28f * band + 0.08f * reactive.beatPulse) * edgeEnv
            ridgePath.lineTo(x, horizonY - ridgeH)
        }
        ridgePath.lineTo(stageRect.right, horizonY)
        ridgePath.close()
        canvas.drawPath(
            ridgePath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(primary, 36)
                style = Paint.Style.FILL
            },
        )
        ClipDepth3dEffects.drawFastNeonPath(
            canvas = canvas,
            path = ridgePath,
            color = highlight,
            coreWidth = 1.9f * scale,
            glowIntensity = 0.7f + 0.6f * reactive.beatPulse,
        )

        // Receding 3D perspective floor grid in lower half
        val floorPhase = (timeMs * (0.0014f + 0.001f * reactive.energy)) % 1f
        ClipDepth3dEffects.drawPerspectiveHorizonGrid(
            canvas = canvas,
            w = stageRect.width(),
            h = stageRect.bottom,
            horizonY = horizonY,
            bottomY = stageRect.bottom,
            phase = floorPhase,
            lineColor = accent,
            accentColor = highlight,
            columns = 12,
            rows = 7,
            audioEnergy = reactive.energy,
            audioBeat = reactive.beatPulse,
        )
        canvas.restoreToCount(save)
    }

    private fun drawAnalogVuDeck(
        canvas: Canvas,
        stageRect: RectF,
        scale: Float,
        timeMs: Long,
        reactive: ClipReactiveFrame,
        primary: Int,
        accent: Int,
        highlight: Int,
        typeface: Typeface,
    ) {
        val gap = 12f * scale
        val meterW = ((stageRect.width() - gap) * 0.5f).coerceAtLeast(60f * scale)
        val meterH = (stageRect.height() * 0.72f).coerceIn(58f * scale, 138f * scale)
        val meterTop = stageRect.top + (stageRect.height() - meterH) * 0.36f

        val leftRect = RectF(stageRect.left, meterTop, stageRect.left + meterW, meterTop + meterH)
        val rightRect = RectF(stageRect.left + meterW + gap, meterTop, stageRect.right, meterTop + meterH)

        val levelL = (0.16f + 0.56f * reactive.bass + 0.28f * reactive.mid + 0.16f * reactive.beatPulse).coerceIn(0f, 1f)
        val levelR = (0.16f + 0.52f * reactive.mid + 0.34f * reactive.treble + 0.16f * reactive.beatPulse).coerceIn(0f, 1f)

        drawSingleVuMeter(canvas, leftRect, scale, levelL, "L • CH1", primary, accent, highlight, typeface)
        drawSingleVuMeter(canvas, rightRect, scale, levelR, "R • CH2", primary, accent, highlight, typeface)

        // Stereo LED ladder strip underneath both meters
        val stripTop = meterTop + meterH + 10f * scale
        val stripH = 8f * scale
        if (stripTop + stripH < stageRect.bottom) {
            val leds = 18
            val ledSlot = stageRect.width() / leds
            val ledW = (ledSlot * 0.65f).coerceAtLeast(3f * scale)
            val ledPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val activeCount = (reactive.energy * leds + reactive.beatPulse * 4f).toInt().coerceIn(2, leds)
            for (i in 0 until leds) {
                val lx = stageRect.left + i * ledSlot + (ledSlot - ledW) * 0.5f
                val isLit = i < activeCount
                ledPaint.color = when {
                    i >= leds - 3 -> 0xFFFF4D6D.toInt()
                    i >= leds - 7 -> highlight
                    else -> accent
                }
                ledPaint.alpha = if (isLit) 235 else 42
                canvas.drawRoundRect(RectF(lx, stripTop, lx + ledW, stripTop + stripH), 2f * scale, 2f * scale, ledPaint)
            }
        }

        // Tiny spinning tape hub indicator centered between meters
        val reelR = 11f * scale
        val reelY = meterTop + meterH * 0.5f
        val reelAngle = (timeMs * 0.14f) % 360f
        if (gap >= 10f * scale) {
            val rCx = stageRect.centerX()
            val hubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = highlight
                style = Paint.Style.STROKE
                strokeWidth = 1.6f * scale
            }
            canvas.drawCircle(rCx, reelY, reelR, hubPaint)
            for (s in 0 until 3) {
                val a = (reelAngle + s * 120f) * (PI / 180.0)
                canvas.drawLine(
                    rCx,
                    reelY,
                    rCx + cos(a).toFloat() * reelR * 0.85f,
                    reelY + sin(a).toFloat() * reelR * 0.85f,
                    hubPaint,
                )
            }
        }
    }

    private fun drawSingleVuMeter(
        canvas: Canvas,
        rect: RectF,
        scale: Float,
        level01: Float,
        channelLabel: String,
        primary: Int,
        accent: Int,
        highlight: Int,
        typeface: Typeface,
    ) {
        val radius = 12f * scale
        // Warm backlit dial housing
        canvas.drawRoundRect(
            rect,
            radius,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    withAlpha(accent, 42), withAlpha(primary, 20), Shader.TileMode.CLAMP,
                )
            },
        )
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas = canvas,
            rect = rect,
            cornerRadius = radius,
            scale = scale,
            primaryRgb = primary,
            accentRgb = accent,
            alphaScale = 0.85f,
        )

        val pivotX = rect.centerX()
        val pivotY = rect.bottom - 10f * scale
        val arcR = min(rect.width() * 0.42f, rect.height() * 0.72f)
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

        // Scale ticks from -55 deg to +55 deg (around -90 top)
        val ticks = 11
        for (i in 0 until ticks) {
            val u = i / (ticks - 1f)
            val deg = -142f + u * 104f
            val rad = deg * (PI / 180.0)
            val isRedZone = u >= 0.75f
            tickPaint.color = if (isRedZone) 0xFFFF5252.toInt() else primary
            tickPaint.alpha = if (isRedZone) 215 else 155
            tickPaint.strokeWidth = (if (i % 2 == 0) 2.2f else 1.3f) * scale
            val r0 = arcR * (if (i % 2 == 0) 0.78f else 0.84f)
            val r1 = arcR * 0.96f
            canvas.drawLine(
                pivotX + cos(rad).toFloat() * r0,
                pivotY + sin(rad).toFloat() * r0,
                pivotX + cos(rad).toFloat() * r1,
                pivotY + sin(rad).toFloat() * r1,
                tickPaint,
            )
        }

        // Needle
        val needleDeg = -142f + level01.coerceIn(0f, 1f) * 104f
        val needleRad = needleDeg * (PI / 180.0)
        val nx = pivotX + cos(needleRad).toFloat() * (arcR * 0.92f)
        val ny = pivotY + sin(needleRad).toFloat() * (arcR * 0.92f)
        ClipDepth3dEffects.drawFastNeonLine(
            canvas = canvas,
            x1 = pivotX,
            y1 = pivotY,
            x2 = nx,
            y2 = ny,
            color = if (level01 > 0.78f) 0xFFFF5A5F.toInt() else highlight,
            coreWidth = 2.2f * scale,
            glowIntensity = 0.65f + 0.45f * level01,
        )
        canvas.drawCircle(pivotX, pivotY, 4.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            alpha = 185
            textSize = 10.5f * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(channelLabel, rect.centerX(), rect.top + 16f * scale, labelPaint)
    }

    private fun drawParticleConstellation(
        canvas: Canvas,
        stageRect: RectF,
        scale: Float,
        timeMs: Long,
        reactive: ClipReactiveFrame,
        seed: Int,
        primary: Int,
        accent: Int,
        highlight: Int,
    ) {
        val nodeCount = 22
        val xs = FloatArray(nodeCount)
        val ys = FloatArray(nodeCount)
        val energies = FloatArray(nodeCount)

        for (i in 0 until nodeCount) {
            val u = (i * 0.618034f + abs(seed % 17) * 0.05f) % 1f
            val baseX = stageRect.left + (0.06f + 0.88f * u) * stageRect.width()
            val baseY = stageRect.top + (0.10f + 0.80f * ((i * 0.371f + 0.14f) % 1f)) * stageRect.height()
            val band = sampleInterpolatedBand(reactive.bands, u)
            val orbitR = (10f + 16f * band + 8f * reactive.beatPulse) * scale
            val speed = (0.0011 + (i % 4) * 0.00035) * (1.0 + 0.4 * reactive.energy)
            xs[i] = (baseX + cos(timeMs * speed + i * 1.3).toFloat() * orbitR).coerceIn(stageRect.left + 8f, stageRect.right - 8f)
            ys[i] = (baseY + sin(timeMs * speed * 0.9 + i * 2.1).toFloat() * orbitR * 0.75f).coerceIn(stageRect.top + 8f, stageRect.bottom - 8f)
            energies[i] = band
        }

        // Constellation filament web
        val linkThreshold = min(stageRect.width(), stageRect.height()) * 0.56f
        val linkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        for (i in 0 until nodeCount) {
            for (j in i + 1 until nodeCount) {
                val dx = xs[j] - xs[i]
                val dy = ys[j] - ys[i]
                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                if (dist < linkThreshold) {
                    val prox = 1f - dist / linkThreshold
                    val linkEnergy = (energies[i] + energies[j]) * 0.5f + reactive.beatPulse * 0.35f
                    linkPaint.color = if ((i + j) % 2 == 0) accent else highlight
                    linkPaint.alpha = (prox * (65f + 125f * linkEnergy)).toInt().coerceIn(14, 210)
                    linkPaint.strokeWidth = (1.1f + 1.5f * prox * (0.4f + linkEnergy)) * scale
                    canvas.drawLine(xs[i], ys[i], xs[j], ys[j], linkPaint)
                }
            }
        }

        // Luminous star nodes
        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until nodeCount) {
            val e = energies[i]
            val r = (3.0f + 5.0f * e + 2.5f * reactive.beatPulse) * scale
            ClipDepth3dEffects.drawFastGlowOrb(
                canvas,
                xs[i],
                ys[i],
                r * 3.1f,
                if (i % 3 == 0) highlight else accent,
                (65 + 95 * e + 45 * reactive.beatPulse).toInt().coerceIn(35, 195),
            )
            corePaint.color = if (i % 3 == 0) primary else highlight
            corePaint.alpha = 235
            canvas.drawCircle(xs[i], ys[i], r * 0.65f, corePaint)
        }
    }

    private fun drawPixelMatrixEqualizer(
        canvas: Canvas,
        stageRect: RectF,
        scale: Float,
        timeMs: Long,
        progress: Float,
        reactive: ClipReactiveFrame,
        primary: Int,
        accent: Int,
        highlight: Int,
        isYouTube: Boolean,
    ) {
        val cols = if (isYouTube) 32 else 22
        val slotW = stageRect.width() / cols
        val blockW = (slotW * 0.72f).coerceAtLeast(3f * scale)
        val blockH = 5.5f * scale
        val gapY = 2.8f * scale
        val maxRows = ((stageRect.height() * 0.92f) / (blockH + gapY)).toInt().coerceIn(6, 18)
        val baseY = stageRect.bottom - 4f * scale
        val pxPaint = Paint()

        // Dim pixel matrix backgrid
        pxPaint.color = primary
        pxPaint.alpha = 22
        for (c in 0 until cols) {
            val bx = stageRect.left + c * slotW + (slotW - blockW) * 0.5f
            for (r in 0 until maxRows) {
                val by = baseY - (r + 1) * (blockH + gapY)
                canvas.drawRect(bx, by, bx + blockW, by + blockH, pxPaint)
            }
        }

        // Active quantized LED bricks + floating peak-hold caps
        for (c in 0 until cols) {
            val u = c.toFloat() / (cols - 1).coerceAtLeast(1)
            val band = sampleInterpolatedBand(reactive.bands, u)
            val wobble = 0.88f + 0.12f * sin(timeMs * 0.005 + c * 0.9).toFloat()
            val litRows = ((band * 0.82f + reactive.beatPulse * 0.22f) * wobble * maxRows)
                .toInt()
                .coerceIn(1, maxRows)
            val bx = stageRect.left + c * slotW + (slotW - blockW) * 0.5f
            val isPlayed = u <= progress

            for (r in 0 until litRows) {
                val by = baseY - (r + 1) * (blockH + gapY)
                val rowFrac = r.toFloat() / maxRows
                pxPaint.color = when {
                    rowFrac > 0.78f -> highlight
                    isPlayed -> accent
                    else -> primary
                }
                pxPaint.alpha = when {
                    rowFrac > 0.78f -> 248
                    isPlayed -> 232
                    else -> 150
                }
                canvas.drawRect(bx, by, bx + blockW, by + blockH, pxPaint)
            }

            // Floating peak cap 1-2 cells above
            val capRow = (litRows + 1).coerceAtMost(maxRows - 1)
            val capY = baseY - (capRow + 1) * (blockH + gapY)
            pxPaint.color = highlight
            pxPaint.alpha = if (isPlayed) 240 else 145
            canvas.drawRect(bx, capY, bx + blockW, capY + blockH * 0.75f, pxPaint)
        }
    }

    private fun drawPrismMirrorShards(
        canvas: Canvas,
        stageRect: RectF,
        scale: Float,
        timeMs: Long,
        progress: Float,
        reactive: ClipReactiveFrame,
        primary: Int,
        accent: Int,
        highlight: Int,
        isYouTube: Boolean,
    ) {
        val count = if (isYouTube) 26 else 18
        val slotW = stageRect.width() / count
        val centerY = stageRect.centerY()
        val maxAmp = stageRect.height() * 0.45f
        val drift = sin(timeMs * 0.002).toFloat() * 4f * scale

        // Background diagonal prism refraction rays
        ClipDepth3dEffects.drawLightBeamCone(
            canvas,
            stageRect.left + stageRect.width() * 0.25f,
            stageRect.top,
            stageRect.centerX() + drift * 2f,
            stageRect.bottom,
            stageRect.width() * 0.22f,
            accent,
            (28 + 34 * reactive.accentPulse).toInt().coerceIn(20, 75),
        )
        ClipDepth3dEffects.drawLightBeamCone(
            canvas,
            stageRect.right - stageRect.width() * 0.25f,
            stageRect.top,
            stageRect.centerX() - drift * 2f,
            stageRect.bottom,
            stageRect.width() * 0.20f,
            highlight,
            (24 + 30 * reactive.treble).toInt().coerceIn(18, 70),
        )

        val shardPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.4f * scale
        }

        for (i in 0 until count) {
            val u = i.toFloat() / (count - 1).coerceAtLeast(1)
            val band = sampleInterpolatedBand(reactive.bands, abs(u * 2f - 1f))
            val amp = (10f * scale + (maxAmp - 10f * scale) * (band * 0.78f + reactive.beatPulse * 0.24f))
                .coerceIn(8f * scale, maxAmp)
            val cx = stageRect.left + (i + 0.5f) * slotW
            val halfW = (slotW * 0.42f).coerceAtLeast(5f * scale)
            val skew = ((i % 3) - 1) * 3f * scale + reactive.treble * 4f * scale

            val diamond = Path().apply {
                moveTo(cx + skew, centerY - amp)
                lineTo(cx + halfW, centerY)
                lineTo(cx - skew, centerY + amp)
                lineTo(cx - halfW, centerY)
                close()
            }

            val isPlayed = u <= progress
            shardPaint.shader = LinearGradient(
                cx, centerY - amp, cx, centerY + amp,
                intArrayOf(
                    withAlpha(highlight, if (isPlayed) 225 else 130),
                    withAlpha(accent, if (isPlayed) 165 else 85),
                    withAlpha(highlight, if (isPlayed) 225 else 130),
                ),
                null,
                Shader.TileMode.CLAMP,
            )
            canvas.drawPath(diamond, shardPaint)

            edgePaint.color = if (isPlayed) primary else accent
            edgePaint.alpha = if (isPlayed) 190 else 95
            canvas.drawPath(diamond, edgePaint)
        }
    }

    private fun sampleInterpolatedBand(bands: FloatArray, position01: Float): Float {
        if (bands.isEmpty()) return 0.25f
        val pos = position01.coerceIn(0f, 1f) * (bands.size - 1)
        val idx0 = pos.toInt().coerceIn(0, bands.lastIndex)
        val idx1 = (idx0 + 1).coerceAtMost(bands.lastIndex)
        val frac = pos - idx0
        return bands[idx0] * (1f - frac) + bands[idx1] * frac
    }

    private fun drawHarmonicWaveRibbon(
        canvas: Canvas,
        startX: Float,
        width: Float,
        centerY: Float,
        maxAmp: Float,
        scale: Float,
        timeMs: Long,
        bass: Float,
        mid: Float,
        treble: Float,
        beat: Float,
        seed: Int,
        accent: Int,
        highlight: Int,
        isRomantic: Boolean,
    ) {
        val steps = 28
        val topPath = Path()
        val mirrorPath = Path()
        val stepX = width / steps

        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = startX + i * stepX
            val edgeEnv = sin(t * PI).toFloat().pow(0.7f)
            val lowHarm = sin(timeMs * 0.0032 + t * 5.5 + (seed % 7)).toFloat() * (0.35f + 0.65f * bass)
            val midHarm = cos(timeMs * 0.0024 - t * 11.2).toFloat() * (0.35f + 0.65f * mid)
            val highHarm = sin(timeMs * 0.0052 + t * 19.0).toFloat() * (0.25f + 0.55f * treble)
            val yWave = lowHarm * 0.48f + midHarm * 0.34f + highHarm * 0.18f
            val amp = yWave * maxAmp * edgeEnv * (0.58f + 0.48f * maxOf(beat, mid))
            val yTop = centerY - abs(amp)
            val yBot = centerY + abs(amp) * 0.72f
            if (i == 0) {
                topPath.moveTo(x, centerY)
                mirrorPath.moveTo(x, centerY)
            } else {
                topPath.lineTo(x, yTop)
                mirrorPath.lineTo(x, yBot)
            }
        }
        topPath.lineTo(startX + width, centerY)
        mirrorPath.lineTo(startX + width, centerY)

        val fillRibbon = Path().apply {
            addPath(topPath)
            lineTo(startX + width, centerY)
            close()
        }
        canvas.drawPath(
            fillRibbon,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    startX,
                    centerY - maxAmp,
                    startX,
                    centerY,
                    withAlpha(highlight, if (isRomantic) 88 else 62),
                    withAlpha(accent, 12),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawPath(
            topPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = highlight
                alpha = ((if (isRomantic) 160 else 118) + (55 * beat).toInt()).coerceIn(85, 240)
                style = Paint.Style.STROKE
                strokeWidth = (2.1f + 0.85f * beat) * scale
            },
        )
        canvas.drawPath(
            mirrorPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                alpha = (88 + (48 * mid).toInt()).coerceIn(60, 175)
                style = Paint.Style.STROKE
                strokeWidth = 1.6f * scale
            },
        )
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return (color and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)
    }
}
