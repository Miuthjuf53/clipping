package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.min
import kotlin.math.sin

internal object ClipSadRenderers {

    fun drawRainyWindowBlues(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val mistPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, h * 0.5f, maxOf(w, h) * 0.65f,
                intArrayOf(0x00000000, 0x2293C5FD, 0x4A0F172A),
                floatArrayOf(0.55f, 0.85f, 1f), Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, mistPaint)

        val pad = 26f * scale
        canvas.drawRect(
            RectF(pad, pad, w - pad, h - pad),
            Paint().apply { color = 0x4464748B; style = Paint.Style.STROKE; strokeWidth = 3f * scale },
        )

        val sillY = h - pad - 20f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, sillY, w - pad * 2.4f, scale, input,
            0xFFE0F2FE.toInt(), 0xFF7DD3FC.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0x667DD3FC, shadowColor = 0xCC060D1A.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("RAIN ON THE GLASS // 11:42 PM", w / 2f, sillY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF93C5FD.toInt(); alpha = 185; textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(pad + 18f * scale, pad + 20f * scale, w - pad - 18f * scale, sillY - 26f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF0F9FF.toInt(),
            coverShape = ClipCoverShape.ARCH,
            coverFilter = ClipCoverFilter.COLD_BLUE_SAD,
            coverBorderColor = 0x88BAE6FD.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawWaterRippleRings(
                    fg, w * 0.28f, h * 0.84f, maxRadius = 46f * scale, scale = scale, timeMs = timeMs,
                    colorRgb = 0xFF7DD3FC.toInt(), ringCount = 3, audioBass = reactive.bass, audioBeat = reactive.beatPulse,
                )
                ClipAtmosphericEffects.drawRainStreaksAndDroplets(
                    fg, w, h, scale, timeMs, streakColor = 0xFFBAE6FD.toInt(), count = 34, drawGlassBeads = true,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
            },
        )
    }

    fun drawBrokenNeonHeart(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val flicker = if (((timeMs / 170L) % 19L) == 0L) 0.40f else (0.76f + 0.14f * sin(timeMs * 0.006).toFloat() + 0.24f * reactive.beatPulse)
        val heartCx = w * 0.5f
        val heartCy = h * 0.52f
        val hs = min(w, h) * (0.34f + 0.025f * reactive.bass)

        val leftHalf = Path().apply {
            moveTo(heartCx - 6f * scale, heartCy + hs * 0.42f)
            cubicTo(heartCx - hs * 0.95f, heartCy - hs * 0.12f, heartCx - hs * 0.55f, heartCy - hs * 0.88f, heartCx - 5f * scale, heartCy - hs * 0.30f)
            lineTo(heartCx - 16f * scale, heartCy - hs * 0.05f)
            lineTo(heartCx - 2f * scale, heartCy + hs * 0.16f)
            close()
        }
        val rightHalf = Path().apply {
            moveTo(heartCx + 8f * scale, heartCy + hs * 0.42f)
            cubicTo(heartCx + hs * 0.95f, heartCy - hs * 0.12f, heartCx + hs * 0.55f, heartCy - hs * 0.88f, heartCx + 6f * scale, heartCy - hs * 0.30f)
            lineTo(heartCx - 5f * scale, heartCy - hs * 0.05f)
            lineTo(heartCx + 10f * scale, heartCy + hs * 0.16f)
            close()
        }
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, heartCx - hs * 0.28f, heartCy, hs * 0.85f, 0xFFFF2E7E.toInt(),
            peakAlpha = (38 * flicker + 28 * reactive.beatPulse).toInt().coerceIn(18, 90),
        )
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, heartCx + hs * 0.28f, heartCy, hs * 0.85f, 0xFF38BDF8.toInt(),
            peakAlpha = (34 + 26 * reactive.treble).toInt().coerceIn(20, 84),
        )
        ClipDepth3dEffects.drawFastNeonPath(
            canvas, leftHalf, 0xFFFF2E7E.toInt(), coreWidth = 4.2f * scale,
            glowIntensity = (0.72f * flicker + 0.5f * reactive.beatPulse).coerceIn(0.3f, 1.35f),
        )
        ClipDepth3dEffects.drawFastNeonPath(
            canvas, rightHalf, 0xFF38BDF8.toInt(), coreWidth = 4.2f * scale,
            glowIntensity = (0.70f + 0.45f * reactive.treble).coerceIn(0.35f, 1.30f),
        )

        val footY = h - 36f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.84f, scale, input,
            0xFFFCE7F3.toInt(), 0xFFFF2E7E.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFF38BDF8.toInt(), shadowColor = 0xFFFF2E7E.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("HEARTBREAK // STATIC", w / 2f, footY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFF472B6.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(34f * scale, 36f * scale, w - 34f * scale, footY - 32f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFDF2F8.toInt(),
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverFilter = ClipCoverFilter.COLD_BLUE_SAD,
            coverBorderColor = 0xFFFF2E7E.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            coverRotationDeg = -3f,
            coverTiltYDeg = 0f,
            lyricAlign = Paint.Align.CENTER,
            lyricTextShadowColor = 0xCC090212.toInt(),
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 95)
            },
        )
    }

    fun drawMidnightLofiRoom(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val winRect = RectF(w * 0.72f, h * 0.05f, w * 0.94f, h * 0.26f)
        canvas.drawRect(winRect, Paint().apply { color = 0x660F172A })
        canvas.drawRect(winRect, Paint().apply { color = 0xFF334155.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale })
        canvas.drawLine(winRect.centerX(), winRect.top, winRect.centerX(), winRect.bottom, Paint().apply { color = 0xFF334155.toInt(); strokeWidth = 2f * scale })
        canvas.drawLine(winRect.left, winRect.centerY(), winRect.right, winRect.centerY(), Paint().apply { color = 0xFF334155.toInt(); strokeWidth = 2f * scale })

        val deskY = h - 54f * scale
        canvas.drawRect(0f, deskY, w, h, Paint().apply { color = 0x991C1410.toInt() })
        canvas.drawLine(0f, deskY, w, deskY, Paint().apply { color = 0x55F59E0B; strokeWidth = 2f * scale })

        val blinkColon = if (((timeMs / 500L) % 2L) == 0L) ":" else " "
        canvas.drawText("02${blinkColon}34 AM", 30f * scale, deskY + 34f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF59E0B.toInt(); textSize = 18f * scale; this.typeface = Typeface.MONOSPACE
        })

        ClipRenderPrimitives.drawInlineBranding(
            canvas, w - 30f * scale, deskY + 27f * scale, w * 0.58f, scale, input,
            0xFFFDE68A.toInt(), 0xFFF59E0B.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.RIGHT,
            shadowColor = 0xAA000000.toInt(),
        )

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(30f * scale, 42f * scale, w - 30f * scale, deskY - 22f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFEF3C7.toInt(),
            lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY,
            coverOnRight = false,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = 0x88F59E0B.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            coverTiltYDeg = 10f,
            lyricTextShadowColor = 0xCC0D0906.toInt(),
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * 0.14f, h * 0.10f, w * 0.34f, deskY,
                    w * 0.38f, 0xF59E0B, peakAlpha = (30 + 28 * reactive.energy + 16 * reactive.beatPulse).toInt().coerceIn(24, 82),
                )
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, deskY, scale, timeMs, 0xFFFDE68A.toInt(), count = 18,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawFadedMemoryAsh(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val pad = 34f * scale
        canvas.drawRect(
            RectF(pad, pad, w - pad, h - pad),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x55CBD5E1; style = Paint.Style.STROKE; strokeWidth = 1.6f * scale
                pathEffect = DashPathEffect(floatArrayOf(12f * scale, 8f * scale), 0f)
            },
        )

        val footY = h - pad - 18f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w - pad * 2.4f, scale, input,
            0xFFE2E8F0.toInt(), 0xFF94A3B8.toInt(), typeface, textSizeSp = 22f,
            drawSideRules = true, ruleColor = 0x7794A3B8, shadowColor = 0xCC0F1115.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("ARCHIVE MEMORY // FADED", w / 2f, footY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF94A3B8.toInt(); textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(pad + 18f * scale, pad + 22f * scale, w - pad - 18f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF1F5F9.toInt(),
            coverShape = ClipCoverShape.STAMP,
            coverFilter = ClipCoverFilter.FADED_MEMORY,
            coverBorderColor = 0xFFCBD5E1.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            coverRotationDeg = -4f,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawSmokeWisps(
                    fg, w, h, scale, timeMs, 0xFFCBD5E1.toInt(),
                    audioEnergy = reactive.energy,
                )
                val ashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE2E8F0.toInt() }
                for (i in 0 until 20) {
                    val x = ((i * 0.17f + sin(timeMs * 0.0009 + i).toFloat() * 0.04f + 1f) % 1f) * w
                    val y = ((1f - ((timeMs * 0.00003f + i * 0.13f) % 1f))) * h
                    ashPaint.alpha = (70 + (i % 5) * 22 + (40 * reactive.energy).toInt()).coerceIn(50, 215)
                    fg.drawCircle(x, y, (1.5f + (i % 3)) * scale, ashPaint)
                }
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 95)
            },
        )
    }
}
