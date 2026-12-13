package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipEditorialCinemaRenderers {

    fun drawObsidianVinylGallery(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFE5C17B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 28f * scale
        // Museum gallery dark pedestal card
        canvas.drawRoundRect(
            RectF(m, m, w - m, h - m), 22f * scale, 22f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF101015.toInt() },
        )
        canvas.drawRoundRect(
            RectF(m, m, w - m, h - m), 22f * scale, 22f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = gold; alpha = (110 + 90 * reactive.energy).toInt().coerceIn(80, 220)
                style = Paint.Style.STROKE; strokeWidth = 2f * scale
            },
        )
        // Spinning subtle vinyl halo ring in upper stage
        val discCx = w * 0.28f
        val discCy = h * 0.34f
        val discR = min(w, h) * 0.22f
        val grooveP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; alpha = 34; style = Paint.Style.STROKE; strokeWidth = 1.4f * scale }
        for (i in 1..4) canvas.drawCircle(discCx, discCy, discR * (0.45f + i * 0.14f), grooveP)

        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFF8F4EC.toInt(), gold, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 18f * scale, m + 18f * scale, w - m - 18f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, 0xFFF8F4EC.toInt(),
            lyricPresentation = ClipLyricPresentation.ORBITAL_ARC_STANZA,
            coverShape = ClipCoverShape.ROUNDED_RECT, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawSwissKineticPoster(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val red = 0xFFDC2626.toInt()
        val ink = 0xFF141414.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 22f * scale
        // Crisp ivory poster sheet
        canvas.drawRect(m, m, w - m, h - m, Paint().apply { color = 0xFFF5F1E8.toInt() })
        // Bold Swiss crimson vertical banner stripe
        val stripeW = (28f + 16f * reactive.bass) * scale
        canvas.drawRect(m, m, m + stripeW, h - m, Paint().apply { color = red })
        // Swiss architectural grid lines
        val gridP = Paint().apply { color = ink; alpha = 32; strokeWidth = 1.5f * scale }
        canvas.drawLine(m + stripeW, h * 0.28f, w - m, h * 0.28f, gridP)
        canvas.drawLine(m + stripeW, h * 0.78f, w - m, h * 0.78f, gridP)
        canvas.drawRect(m, m, w - m, h - m, Paint().apply { color = ink; style = Paint.Style.STROKE; strokeWidth = 3f * scale })

        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w - m - 16f * scale, hdrY, w * 0.65f, scale, input, ink, red, typeface, 18f, Paint.Align.RIGHT)
        val inner = RectF(m + stripeW + 14f * scale, hdrY + 20f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, ink,
            lyricPresentation = ClipLyricPresentation.KINETIC_STACKED_POSTER, coverOnRight = true,
            coverBorderColor = ink, trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
        )
    }

    fun drawParisianCafeJournal(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val espresso = 0xFF2B1B12.toInt()
        val amber = 0xFFB45309.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 26f * scale
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFBF6EE.toInt() })
        // Faint notebook ink rules
        val lineP = Paint().apply { color = 0x266B4226; strokeWidth = 1.3f * scale }
        var ly = m + 64f * scale
        while (ly < h - m - 24f * scale) {
            canvas.drawLine(m + 20f * scale, ly, w - m - 20f * scale, ly, lineP)
            ly += 40f * scale
        }
        // Subtle coffee cup ring watermark
        canvas.drawCircle(
            w * 0.18f, h * 0.80f, (48f + 4f * reactive.mid) * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = amber; alpha = 28; style = Paint.Style.STROKE; strokeWidth = 4f * scale },
        )
        canvas.drawRoundRect(
            RectF(m, m, w - m, h - m), 16f * scale, 16f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B4226.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.4f * scale },
        )

        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 20f * scale, hdrY, w - m * 2f - 24f * scale, scale, input, espresso, amber, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 14f * scale, hdrY + 20f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, espresso,
            lyricPresentation = ClipLyricPresentation.TYPEWRITER_INK_STAMP,
            coverShape = ClipCoverShape.STAMP, coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = amber, trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
        )
    }

    fun drawMidnightJazzClub(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val brass = 0xFFF59E0B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Warm spotlight cone from top
        val cone = Path().apply {
            moveTo(w * 0.36f, 0f); lineTo(w * 0.64f, 0f); lineTo(w * 0.92f, h); lineTo(w * 0.08f, h); close()
        }
        canvas.drawPath(
            cone,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    w * 0.5f, 0f, w * 0.5f, h,
                    intArrayOf((brass and 0x00FFFFFF) or ((42 + (46 * reactive.energy).toInt()) shl 24), 0x00000000),
                    null, Shader.TileMode.CLAMP,
                )
            },
        )
        // Burgundy velvet curtain strips
        val drapeP = Paint().apply { color = 0xFF450A1B.toInt(); alpha = 225 }
        canvas.drawRect(0f, 0f, 20f * scale, h, drapeP)
        canvas.drawRect(w - 20f * scale, 0f, w, h, drapeP)

        val m = 28f * scale
        val footY = h - m - 22f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFFFF7ED.toInt(), brass, typeface, 18f)
        val inner = RectF(m + 8f * scale, m + 12f * scale, w - m - 8f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFFFF7ED.toInt(),
            lyricPresentation = ClipLyricPresentation.NEON_MARQUEE_SIGN,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = brass,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawScandiFrostStudio(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val ice = 0xFF38BDF8.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 30f * scale
        canvas.drawRoundRect(
            RectF(m, m, w - m, h - m), 24f * scale, 24f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x2494A3B8; style = Paint.Style.STROKE; strokeWidth = 2f * scale },
        )
        // Clean acoustic pulse hairline near bottom
        val waveW = w * 0.44f
        val barP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ice; alpha = (110 + 110 * reactive.mid).toInt().coerceIn(90, 230); strokeWidth = 2.6f * scale; strokeCap = Paint.Cap.ROUND }
        canvas.drawLine(w * 0.5f - waveW * (0.4f + 0.5f * reactive.energy), h - m - 10f * scale, w * 0.5f + waveW * (0.4f + 0.5f * reactive.energy), h - m - 10f * scale, barP)

        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 16f * scale, hdrY, w - m * 2f - 20f * scale, scale, input, 0xFFF8FAFC.toInt(), ice, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 14f * scale, hdrY + 20f * scale, w - m - 14f * scale, h - m - 22f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.CHAR_CASCADE_REVEAL,
            coverBorderColor = 0xFF7DD3FC.toInt(), trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawMonochromeZinePress(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val magenta = 0xFFEC4899.toInt()
        val ink = 0xFF09090B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 22f * scale
        canvas.drawRect(m, m, w - m, h - m, Paint().apply { color = 0xFFF4F4F5.toInt() })
        // Halftone edge accent strip
        canvas.drawRect(m, m, w - m, m + (18f + 10f * reactive.beatPulse) * scale, Paint().apply { color = magenta })
        canvas.drawRect(m, m, w - m, h - m, Paint().apply { color = ink; style = Paint.Style.STROKE; strokeWidth = 3f * scale })

        val hdrY = m + 42f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w - m * 2f - 20f * scale, scale, input, ink, magenta, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, hdrY + 20f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, ink,
            lyricPresentation = ClipLyricPresentation.SPLIT_DUOTONE_SLICE,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverBorderColor = ink,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
        )
    }

    fun drawTerracottaSunVilla(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val terracotta = 0xFFFB923C.toInt()
        val gold = 0xFFFBBF24.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Sunburst warm glow behind villa arch
        val glowR = min(w, h) * (0.48f + 0.08f * reactive.mid)
        canvas.drawCircle(
            w * 0.5f, h * 0.30f, glowR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(w * 0.5f, h * 0.30f, glowR, intArrayOf(0x48FDBA74, 0x00000000), null, Shader.TileMode.CLAMP)
            },
        )
        val m = 28f * scale
        canvas.drawRoundRect(
            RectF(m, m, w - m, h - m), 34f * scale, 34f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = terracotta; alpha = 135; style = Paint.Style.STROKE; strokeWidth = 2.4f * scale },
        )

        val footY = h - m - 24f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFFFF7ED.toInt(), gold, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFFFF7ED.toInt(),
            lyricPresentation = ClipLyricPresentation.ORBITAL_ARC_STANZA,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawBroadwayMarqueeGold(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFFACC15.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 24f * scale
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF14100B.toInt() })
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; style = Paint.Style.STROKE; strokeWidth = 3f * scale })

        // Chasing theater marquee bulbs around top & bottom perimeter
        val phase = ((timeMs / 240L) % 2L).toInt()
        val bulbP = Paint(Paint.ANTI_ALIAS_FLAG)
        val step = 36f * scale
        var bx = m + 22f * scale
        var idx = 0
        while (bx <= w - m - 22f * scale) {
            val lit = (idx % 2) == phase
            bulbP.color = if (lit) 0xFFFEF08A.toInt() else 0xFF92400E.toInt()
            bulbP.alpha = if (lit) (200 + 55 * reactive.beatPulse).toInt().coerceIn(180, 255) else 120
            canvas.drawCircle(bx, m + 12f * scale, 4.2f * scale, bulbP)
            canvas.drawCircle(bx, h - m - 12f * scale, 4.2f * scale, bulbP)
            bx += step
            idx++
        }

        val hdrY = m + 38f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFFEFCE8.toInt(), gold, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, hdrY + 20f * scale, w - m - 14f * scale, h - m - 26f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFEFCE8.toInt(),
            coverBorderColor = gold, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricPresentation = ClipLyricPresentation.NEON_MARQUEE_SIGN,
        )
    }

    fun drawIndigoInkScroll(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val sky = 0xFF60A5FA.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 28f * scale
        // Flowing ink wave horizon across bottom third
        val wave = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.30f, h * (0.64f - 0.04f * reactive.mid), w * 0.70f, h * (0.80f + 0.04f * reactive.bass), w, h * 0.70f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        canvas.drawPath(wave, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x3360A5FA })
        canvas.drawLine(m, m + 44f * scale, w - m, m + 44f * scale, Paint().apply { color = sky; alpha = 85; strokeWidth = 1.5f * scale })

        val hdrY = m + 24f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 10f * scale, hdrY, w - m * 2f, scale, input, 0xFFF1F5F9.toInt(), sky, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, m + 56f * scale, w - m - 8f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFF1F5F9.toInt(),
            lyricPresentation = ClipLyricPresentation.CHAR_CASCADE_REVEAL,
            coverOnRight = true, coverShape = ClipCoverShape.STAMP,
            coverBorderColor = 0xFF93C5FD.toInt(), trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawSilverGelatinContact(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val redMark = 0xFFEF4444.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val barH = 26f * scale
        val filmP = Paint().apply { color = Color.BLACK }
        canvas.drawRect(0f, 0f, w, barH, filmP)
        canvas.drawRect(0f, h - barH, w, h, filmP)
        val holeP = Paint().apply { color = 0x88E4E4E7.toInt() }
        var sx = 18f * scale
        while (sx < w - 18f * scale) {
            canvas.drawRoundRect(RectF(sx, 6f * scale, sx + 14f * scale, barH - 6f * scale), 3f * scale, 3f * scale, holeP)
            canvas.drawRoundRect(RectF(sx, h - barH + 6f * scale, sx + 14f * scale, h - 6f * scale), 3f * scale, 3f * scale, holeP)
            sx += 34f * scale
        }
        // Grease pencil red proof pulse along frame
        canvas.drawRect(14f * scale, barH + 10f * scale, w - 14f * scale, h - barH - 10f * scale, Paint().apply {
            color = redMark; alpha = (75 + 75 * reactive.beatPulse).toInt().coerceIn(60, 175)
            style = Paint.Style.STROKE; strokeWidth = 1.8f * scale
        })

        val hdrY = barH + 34f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, 26f * scale, hdrY, w - 52f * scale, scale, input, 0xFFF4F4F5.toInt(), redMark, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(22f * scale, hdrY + 20f * scale, w - 22f * scale, h - barH - 18f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFF4F4F5.toInt(),
            lyricPresentation = ClipLyricPresentation.TYPEWRITER_INK_STAMP,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverBorderColor = redMark,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
        )
    }

    fun drawCrimsonVelvetTheater(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val rose = 0xFFF43F5E.toInt()
        val gold = 0xFFFDE047.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Footlights glow along bottom proscenium
        val footGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, h, 0f, h * 0.65f,
                intArrayOf((gold and 0x00FFFFFF) or ((48 + (42 * reactive.energy).toInt()) shl 24), 0x00000000),
                null, Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, h * 0.65f, w, h, footGlow)
        // Side velvet proscenium drapes
        val curtainP = Paint().apply { color = 0xFF4C0519.toInt(); alpha = 235 }
        canvas.drawRect(0f, 0f, 22f * scale, h, curtainP)
        canvas.drawRect(w - 22f * scale, 0f, w, h, curtainP)

        val m = 28f * scale
        val hdrY = m + 24f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFFFF1F2.toInt(), gold, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 8f * scale, hdrY + 20f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFFF1F2.toInt(),
            coverShape = ClipCoverShape.ARCH, coverBorderColor = rose,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.SPOTLIGHT_TICKER_MARQUEE,
        )
    }

    fun drawCopperStudioMixer(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val copper = 0xFFF59E0B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 24f * scale
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1A1410.toInt() })
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = copper; style = Paint.Style.STROKE; strokeWidth = 2.4f * scale })

        // Analog VU meter arc in top right corner
        val vuW = 92f * scale
        val vuH = 54f * scale
        val vuRect = RectF(w - m - vuW - 18f * scale, m + 16f * scale, w - m - 18f * scale, m + 16f * scale + vuH)
        canvas.drawRoundRect(vuRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2D2014.toInt() })
        canvas.drawRoundRect(vuRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = copper; alpha = 155; style = Paint.Style.STROKE; strokeWidth = 1.6f * scale })
        val angleRad = (-135.0 + 90.0 * reactive.energy.toDouble()) * (PI / 180.0)
        val px = vuRect.centerX() + (cos(angleRad) * (vuH * 0.72f)).toFloat()
        val py = vuRect.bottom - 8f * scale + (sin(angleRad) * (vuH * 0.72f)).toFloat()
        canvas.drawLine(vuRect.centerX(), vuRect.bottom - 6f * scale, px, py, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFB923C.toInt(); strokeWidth = 2.2f * scale; strokeCap = Paint.Cap.ROUND })

        val hdrY = m + 36f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 20f * scale, hdrY, w - m * 2f - vuW - 32f * scale, scale, input, 0xFFFEF3C7.toInt(), copper, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 14f * scale, m + vuH + 26f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFFEF3C7.toInt(),
            lyricPresentation = ClipLyricPresentation.SPLIT_DUOTONE_SLICE,
            coverBorderColor = copper, trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
        )
    }
}
