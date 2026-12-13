package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipAtmosphericArtRenderers {

    fun drawAnalogDarkroomRed(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val red = 0xFFEF4444.toInt()
        val dimRed = 0xFF991B1B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val lampR = maxOf(w, h) * (0.48f + 0.14f * reactive.bass)
        canvas.drawCircle(
            w * 0.5f, h * 0.18f, lampR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(w * 0.5f, h * 0.18f, lampR, intArrayOf(0x66DC2626, 0x00000000), null, Shader.TileMode.CLAMP)
            },
        )
        val m = 28f * scale
        // Film sprocket margin strips along left & right
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF3F0B0D.toInt() }
        val step = 36f * scale
        var sy = m
        while (sy < h - m) {
            canvas.drawRoundRect(RectF(m * 0.35f, sy, m * 0.85f, sy + 18f * scale), 3f * scale, 3f * scale, holePaint)
            canvas.drawRoundRect(RectF(w - m * 0.85f, sy, w - m * 0.35f, sy + 18f * scale), 3f * scale, 3f * scale, holePaint)
            sy += step
        }
        canvas.drawRect(m, m, w - m, h - m, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dimRed; style = Paint.Style.STROKE; strokeWidth = 2f * scale })
        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.72f, scale, input, 0xFFFEE2E2.toInt(), red, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFEE2E2.toInt(),
            coverShape = ClipCoverShape.STAMP, coverFilter = ClipCoverFilter.SEPIA_WARM, coverBorderColor = red,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG, lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
        )
    }

    fun drawRainySubwayReflection(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val cyan = input.effectiveAccentColor
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Subtle tiled subway grid in upper background
        val tilePaint = Paint().apply { color = 0x1A7DD3FC; strokeWidth = 1f * scale }
        val tileStep = 44f * scale
        var x = 0f
        while (x < w) { canvas.drawLine(x, 0f, x, h * 0.62f, tilePaint); x += tileStep }
        var y = 0f
        while (y < h * 0.62f) { canvas.drawLine(0f, y, w, y, tilePaint); y += tileStep }
        // Rainy reflection bands at bottom
        for (i in 0 until 12) {
            val rx = ((i * 137 + timeMs * 0.02).toInt() % w.toInt()).toFloat()
            val ry = h * (0.64f + (i % 4) * 0.08f)
            val rw = (36f + (i % 3) * 28f + 22f * reactive.bass) * scale
            canvas.drawRoundRect(
                RectF(rx, ry, rx + rw, ry + 3f * scale), 1.5f * scale, 1.5f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cyan; alpha = (48 + 70 * reactive.treble).toInt().coerceIn(30, 145) },
            )
        }
        val m = 26f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFE2E8F0.toInt(), cyan, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 24f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFE2E8F0.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            coverFilter = ClipCoverFilter.COLD_BLUE_SAD, coverBorderColor = cyan, trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawDesertMirageHeat(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val amber = 0xFFFBBF24.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Desert sun disc + layered dunes
        val sunR = min(w, h) * (0.16f + 0.04f * reactive.bass)
        canvas.drawCircle(
            w * 0.5f, h * 0.30f, sunR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(w * 0.5f, h * 0.30f, sunR, intArrayOf(0xFFFDE68A.toInt(), 0xCCEA580C.toInt(), 0x00000000), null, Shader.TileMode.CLAMP)
            },
        )
        for (layer in 0 until 3) {
            val baseH = h * (0.62f + layer * 0.11f)
            val path = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseH)
                var px = 0f
                while (px <= w + 24f) {
                    val py = baseH + sin(px * 0.005 + layer * 1.4 + timeMs * 0.0004).toFloat() * (18f + 10f * reactive.energy) * scale
                    lineTo(px, py)
                    px += 24f
                }
                lineTo(w, h)
                close()
            }
            val tone = when (layer) { 0 -> 0x997C2D12.toInt(); 1 -> 0xBB431407.toInt(); else -> 0xDD270B03.toInt() }
            canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tone })
        }
        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFFFF7ED.toInt(), amber, typeface, 18f, true, amber)
        val inner = RectF(m + 8f * scale, hdrY + 24f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFFFF7ED.toInt(),
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON, coverShape = ClipCoverShape.ARCH,
            coverFilter = ClipCoverFilter.SEPIA_WARM, coverBorderColor = amber, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
        )
    }

    fun drawAbyssalSonarRadar(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val teal = 0xFF2DD4BF.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val cx = w * 0.5f
        val cy = h * 0.5f
        val maxR = min(w, h) * 0.44f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f * scale }
        for (i in 1..4) {
            ringPaint.color = teal
            ringPaint.alpha = (42 + 40 * reactive.bass).toInt().coerceIn(30, 110)
            canvas.drawCircle(cx, cy, maxR * (i / 4f) * (1f + 0.04f * reactive.beatPulse), ringPaint)
        }
        val sweepAngle = (timeMs * 0.08) % 360.0
        val sweepRad = Math.toRadians(sweepAngle)
        canvas.drawLine(
            cx, cy, cx + cos(sweepRad).toFloat() * maxR, cy + sin(sweepRad).toFloat() * maxR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = teal; strokeWidth = 2.4f * scale; alpha = 185 },
        )
        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFCCFBF1.toInt(), teal, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFCCFBF1.toInt(),
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK, coverOnRight = false,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = teal, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawMonolithObsidianGold(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFD4AF37.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 28f * scale
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(m, m, w - m, h - m, intArrayOf(gold, 0xFFFDE68A.toInt(), gold), null, Shader.TileMode.CLAMP)
            style = Paint.Style.STROKE
            strokeWidth = (2.2f + 1.1f * reactive.beatPulse) * scale
        }
        canvas.drawRect(m, m, w - m, h - m, framePaint)
        canvas.drawRect(m + 8f * scale, m + 8f * scale, w - m - 8f * scale, h - m - 8f * scale, Paint().apply { color = gold; alpha = 85; style = Paint.Style.STROKE; strokeWidth = 1f * scale })
        val hdrY = m + 36f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFFAF5E4.toInt(), gold, typeface, 20f, true, gold)
        val inner = RectF(m + 20f * scale, hdrY + 28f * scale, w - m - 20f * scale, h - m - 22f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFAF5E4.toInt(),
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = gold, trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
        )
    }

    fun drawBauhausKineticPrimary(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val black = 0xFF111827.toInt()
        val red = 0xFFDC2626.toInt()
        val yellow = 0xFFEAB308.toInt()
        val blue = 0xFF2563EB.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val pulse = 1f + 0.14f * reactive.beatPulse
        canvas.drawCircle(w * 0.86f, h * 0.14f, 44f * scale * pulse, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = yellow; alpha = 215 })
        canvas.drawRect(0f, h * 0.82f, w * 0.18f, h, Paint().apply { color = red; alpha = 215 })
        canvas.drawRect(w * 0.18f, h * 0.90f, w * 0.42f, h, Paint().apply { color = blue; alpha = 215 })
        val m = 28f * scale
        canvas.drawRect(m, m, w - m, h - m, Paint().apply { color = black; style = Paint.Style.STROKE; strokeWidth = 3f * scale })
        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 16f * scale, hdrY, w - m * 2f - 48f * scale, scale, input, black, red, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 14f * scale, hdrY + 24f * scale, w - m - 14f * scale, h - m - 16f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, black,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE, coverOnRight = true,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = black, trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
        )
    }

    fun drawAlabasterGalleryPlinth(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val ink = 0xFF1C1917.toInt()
        val bronze = 0xFFB45309.toInt()
        val m = 34f * scale
        canvas.drawRect(m, m, w - m, h - m, Paint().apply { color = 0xFFD6D3D1.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale })
        val plaqueY = h - m - 32f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, plaqueY, w * 0.68f, scale, input, ink, bronze, typeface, 18f, true, bronze)
        val inner = RectF(m + 18f * scale, m + 18f * scale, w - m - 18f * scale, plaqueY - 22f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, ink,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE, coverShape = ClipCoverShape.ARCH,
            coverBorderColor = 0xFF78716C.toInt(), trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverRotationDeg = 0f, coverTiltYDeg = 0f,
        )
    }

    fun drawBrutalConcreteTape(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val hazard = 0xFFFACC15.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Top & bottom hazard stripe bars
        val stripeH = 18f * scale
        val stripePaint = Paint().apply { color = hazard; alpha = (185 + 65 * reactive.beatPulse).toInt().coerceIn(160, 255) }
        var sx = -stripeH
        while (sx < w + stripeH) {
            val p = Path().apply {
                moveTo(sx, 0f); lineTo(sx + 16f * scale, 0f); lineTo(sx + 6f * scale, stripeH); lineTo(sx - 10f * scale, stripeH); close()
            }
            canvas.drawPath(p, stripePaint)
            sx += 28f * scale
        }
        val m = 26f * scale
        val footY = h - m - 22f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 10f * scale, footY, w - m * 2f, scale, input, 0xFFFAFAFA.toInt(), hazard, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, stripeH + 14f * scale, w - m - 8f * scale, footY - 20f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFFAFAFA.toInt(),
            lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH, coverShape = ClipCoverShape.STAMP,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverBorderColor = hazard, trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE,
        )
    }

    fun drawPastelCloudsDaydream(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val pink = 0xFFF9A8D4.toInt()
        val sky = 0xFF93C5FD.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val drift = sin(timeMs * 0.0007).toFloat() * 18f * scale
        for (i in 0 until 5) {
            val cx = w * (0.14f + i * 0.19f) + drift * (if (i % 2 == 0) 1f else -1f)
            val cy = h * (0.20f + (i % 3) * 0.25f)
            val cr = (95f + (i % 2) * 35f + 16f * reactive.energy) * scale
            canvas.drawCircle(
                cx, cy, cr,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(cx, cy, cr, intArrayOf(if (i % 2 == 0) 0x55F9A8D4 else 0x5593C5FD, 0x00000000), null, Shader.TileMode.CLAMP)
                },
            )
        }
        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFFFFBFE.toInt(), pink, typeface, 18f, false, sky)
        val inner = RectF(m + 8f * scale, hdrY + 24f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFFFBFE.toInt(),
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = pink, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricPresentation = ClipLyricPresentation.KARAOKE_BOUNCING_STAGE,
        )
    }

    fun drawVelvetMidnightRain(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val rose = 0xFFFB7185.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rose; strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 22) {
            val rx = ((i * 89 + 40) % w.toInt()).toFloat()
            val fall = ((timeMs * (0.28f + (i % 4) * 0.05f) + i * 71f) % h)
            rainPaint.alpha = (45 + 65 * reactive.treble).toInt().coerceIn(30, 140)
            rainPaint.strokeWidth = 1.4f * scale
            canvas.drawLine(rx, fall, rx - 3f * scale, fall + 20f * scale, rainPaint)
        }
        val m = 28f * scale
        val footY = h - m - 24f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, footY, w * 0.74f, scale, input, 0xFFFFF1F2.toInt(), rose, typeface, 18f, true, rose)
        val inner = RectF(m + 10f * scale, m + 16f * scale, w - m - 10f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFFFF1F2.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, coverOnRight = false,
            coverShape = ClipCoverShape.HEART, coverFilter = ClipCoverFilter.ROMANTIC_SOFT, coverBorderColor = rose,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT, lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
        )
    }

    fun drawFireflyMeadowDusk(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val firefly = 0xFFFDE047.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        for (i in 0 until 18) {
            val fx = w * ((i * 0.137f + sin(timeMs * 0.0008 + i).toFloat() * 0.04f) % 1f)
            val fy = h * ((0.18f + i * 0.091f + cos(timeMs * 0.0009 + i * 1.3).toFloat() * 0.03f) % 0.85f)
            val pulse = 0.4f + 0.6f * abs(sin(timeMs * 0.003 + i * 1.1)).toFloat()
            val r = (4f + 4f * reactive.treble) * scale * pulse
            canvas.drawCircle(
                fx, fy, r * 2.4f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(fx, fy, r * 2.4f, intArrayOf(0xAAFEF08A.toInt(), 0x00000000), null, Shader.TileMode.CLAMP)
                },
            )
            canvas.drawCircle(fx, fy, r * 0.55f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = firefly })
        }
        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFECFCCB.toInt(), firefly, typeface, 18f, true, 0xFF84CC16.toInt())
        val inner = RectF(m + 10f * scale, hdrY + 24f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFECFCCB.toInt(),
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES, coverShape = ClipCoverShape.ARCH,
            coverBorderColor = 0xFFA3E635.toInt(), trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawFrostedWinterGlass(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val ice = 0xFFBAE6FD.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 26f * scale
        val frostFrame = RectF(m, m, w - m, h - m)
        canvas.drawRoundRect(
            frostFrame, 24f * scale, 24f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x16E0F2FE },
        )
        canvas.drawRoundRect(
            frostFrame, 24f * scale, 24f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ice
                alpha = (110 + 70 * reactive.treble).toInt().coerceIn(85, 210)
                style = Paint.Style.STROKE
                strokeWidth = 2f * scale
                pathEffect = DashPathEffect(floatArrayOf(12f * scale, 6f * scale), 0f)
            },
        )
        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.72f, scale, input, 0xFFF0F9FF.toInt(), ice, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 20f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFF0F9FF.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, coverShape = ClipCoverShape.ROUNDED_RECT,
            coverFilter = ClipCoverFilter.COLD_BLUE_SAD, coverBorderColor = ice, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
        )
    }
}
