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
        val (pDx, pDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 6f)
        val m = 28f * scale
        val pedestal = RectF(m, m, w - m, h - m)

        ClipDepth3dEffects.drawLayeredDropShadow(canvas, pedestal, 22f * scale, 6f * scale, 9f * scale, 0x77000000)
        canvas.drawRoundRect(pedestal, 22f * scale, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF101015.toInt() })
        ClipDepth3dEffects.drawBeveledMetallicFrame(canvas, pedestal, 22f * scale, scale, 0x3A3022, 0xE5C17B)

        // Recessed vinyl turntable platter + jewel tonearm glow in upper-left stage
        val discCx = w * 0.28f + pDx * 0.35f
        val discCy = h * 0.34f + pDy * 0.35f
        val discR = min(w, h) * 0.22f
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, discCx, discCy, discR * (1.25f + 0.22f * reactive.bass), gold,
            peakAlpha = (38 + 44 * reactive.energy).toInt().coerceIn(28, 96),
        )
        val grooveP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; alpha = 44; style = Paint.Style.STROKE; strokeWidth = 1.4f * scale }
        for (i in 1..4) canvas.drawCircle(discCx, discCy, discR * (0.45f + i * 0.14f), grooveP)
        val armPivotX = discCx + discR * 0.85f
        val armPivotY = discCy - discR * 0.72f
        val armSwing = 0.04f * sin(timeMs * 0.0018).toFloat() + 0.03f * reactive.mid
        val tipX = discCx + discR * (0.34f + armSwing)
        val tipY = discCy + discR * 0.32f
        canvas.drawLine(armPivotX, armPivotY, tipX, tipY, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF8F4EC.toInt(); alpha = 165; strokeWidth = 2.6f * scale; strokeCap = Paint.Cap.ROUND
        })
        canvas.drawCircle(armPivotX, armPivotY, 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold })

        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFF8F4EC.toInt(), gold, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 18f * scale, m + 18f * scale, w - m - 18f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, 0xFFF8F4EC.toInt(),
            lyricPresentation = ClipLyricPresentation.ORBITAL_ARC_STANZA,
            coverShape = ClipCoverShape.ROUNDED_RECT, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, gold, count = 12,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 72)
            },
        )
    }

    fun drawSwissKineticPoster(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val red = 0xFFDC2626.toInt()
        val ink = 0xFF141414.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 22f * scale
        val sheet = RectF(m, m, w - m, h - m)

        ClipDepth3dEffects.drawLayeredDropShadow(canvas, sheet, 2f * scale, 6f * scale, 8f * scale, 0x33000000)
        canvas.drawRect(sheet, Paint().apply { color = 0xFFF5F1E8.toInt() })
        val stripeW = (28f + 16f * reactive.bass) * scale
        canvas.drawRect(m, m, m + stripeW, h - m, Paint().apply { color = red })

        // Bauhaus beat disc & architectural Swiss grid rules
        val discR = (24f + 12f * reactive.beatPulse) * scale
        canvas.drawCircle(m + stripeW + 38f * scale, h * 0.28f - 36f * scale, discR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red; alpha = (180 + 60 * reactive.energy).toInt().coerceIn(160, 245)
        })
        val gridP = Paint().apply { color = ink; alpha = 36; strokeWidth = 1.5f * scale }
        canvas.drawLine(m + stripeW, h * 0.28f, w - m, h * 0.28f, gridP)
        canvas.drawLine(m + stripeW, h * 0.78f, w - m, h * 0.78f, gridP)

        // Kinetic multi-band bar cadence in bottom grid cell
        val barP = Paint().apply { color = ink; alpha = 195 }
        for (i in 0 until 6) {
            val bx = m + stripeW + 18f * scale + i * 16f * scale
            val bh = (8f + 22f * reactive.band(i)) * scale
            canvas.drawRect(bx, h - m - 14f * scale - bh, bx + 9f * scale, h - m - 14f * scale, barP)
        }
        canvas.drawRect(sheet, Paint().apply { color = ink; style = Paint.Style.STROKE; strokeWidth = 3f * scale })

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
        val page = RectF(m, m, w - m, h - m)

        ClipDepth3dEffects.drawLayeredDropShadow(canvas, page, 16f * scale, 5f * scale, 8f * scale, 0x322B1B12)
        canvas.drawRoundRect(page, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFBF6EE.toInt() })
        val lineP = Paint().apply { color = 0x266B4226; strokeWidth = 1.3f * scale }
        var ly = m + 64f * scale
        while (ly < h - m - 24f * scale) {
            canvas.drawLine(m + 20f * scale, ly, w - m - 20f * scale, ly, lineP)
            ly += 40f * scale
        }
        // Espresso cup stain + gentle ripple rings inside coffee stain
        val cupCx = w * 0.18f
        val cupCy = h * 0.80f
        canvas.drawCircle(
            cupCx, cupCy, (46f + 4f * reactive.mid) * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = amber; alpha = 34; style = Paint.Style.STROKE; strokeWidth = 4f * scale },
        )
        ClipAtmosphericEffects.drawWaterRippleRings(
            canvas, cupCx, cupCy, maxRadius = 38f * scale, scale = scale, timeMs = timeMs,
            colorRgb = amber, ringCount = 2, squishY = 0.85f, audioBass = reactive.bass, audioBeat = reactive.beatPulse,
        )
        // Brass journal corner clasps
        val brassP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = amber; alpha = 140; style = Paint.Style.STROKE; strokeWidth = 2.6f * scale }
        canvas.drawLine(m + 10f * scale, h - m, m + 36f * scale, h - m, brassP)
        canvas.drawLine(m, h - m - 10f * scale, m, h - m - 36f * scale, brassP)
        canvas.drawRoundRect(page, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B4226.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.4f * scale })

        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 20f * scale, hdrY, w - m * 2f - 24f * scale, scale, input, espresso, amber, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 14f * scale, hdrY + 20f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, espresso,
            lyricPresentation = ClipLyricPresentation.TYPEWRITER_INK_STAMP,
            coverShape = ClipCoverShape.STAMP, coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = amber, trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * 0.88f, 0f, w * 0.42f, h, w * 0.32f, 0xFFFDE68A.toInt(),
                    peakAlpha = (20 + 22 * reactive.energy).toInt().coerceIn(14, 52),
                )
            },
        )
    }

    fun drawMidnightJazzClub(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val brass = 0xFFF59E0B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val sway = sin(timeMs * 0.0012).toFloat() * w * 0.08f

        // Twin crossed warm jazz stage spotlights + center marquee bloom
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, w * 0.5f, h * 0.16f, w * 0.34f, brass,
            peakAlpha = (40 + 44 * reactive.energy).toInt().coerceIn(28, 98),
        )
        ClipDepth3dEffects.drawLightBeamCone(
            canvas, w * 0.24f, 0f, w * 0.54f + sway, h, w * 0.34f, brass,
            peakAlpha = (32 + 34 * reactive.energy).toInt().coerceIn(24, 78),
        )
        ClipDepth3dEffects.drawLightBeamCone(
            canvas, w * 0.76f, 0f, w * 0.46f - sway, h, w * 0.34f, 0xFFFB7185.toInt(),
            peakAlpha = (24 + 28 * reactive.beatPulse).toInt().coerceIn(18, 64),
        )

        // Burgundy velvet stage curtains with gold tieback cords
        val drapeP = Paint().apply { color = 0xFF450A1B.toInt(); alpha = 225 }
        canvas.drawRect(0f, 0f, 22f * scale, h, drapeP)
        canvas.drawRect(w - 22f * scale, 0f, w, h, drapeP)
        val cordP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = brass; alpha = 155; strokeWidth = 2f * scale }
        canvas.drawLine(0f, h * 0.54f, 24f * scale, h * 0.58f, cordP)
        canvas.drawLine(w, h * 0.54f, w - 24f * scale, h * 0.58f, cordP)

        val m = 28f * scale
        val footY = h - m - 22f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFFFF7ED.toInt(), brass, typeface, 18f)
        val inner = RectF(m + 8f * scale, m + 12f * scale, w - m - 8f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFFFF7ED.toInt(),
            lyricPresentation = ClipLyricPresentation.NEON_MARQUEE_SIGN,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = brass,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, 0xFFFDE68A.toInt(), count = 16,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawScandiFrostStudio(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val ice = 0xFF38BDF8.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 30f * scale
        val frame = RectF(m, m, w - m, h - m)
        val r = 24f * scale

        canvas.drawRoundRect(frame, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x1894A3B8 })
        ClipDepth3dEffects.drawBeveledMetallicFrame(canvas, frame, r, scale, 0x64748B, 0xBAE6FD, alphaScale = 0.78f)
        // Minimalist multi-band studio EQ bars tucked cleanly at bottom margin
        val eqP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ice; strokeCap = Paint.Cap.ROUND; strokeWidth = 3f * scale }
        for (i in 0 until 8) {
            val bx = w * 0.5f + (i - 3.5f) * 18f * scale
            val bh = (6f + 16f * reactive.band(i)) * scale
            eqP.alpha = (115 + 115 * reactive.band(i)).toInt().coerceIn(85, 235)
            canvas.drawLine(bx, h - m - 8f * scale, bx, h - m - 8f * scale - bh, eqP)
        }

        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 16f * scale, hdrY, w - m * 2f - 20f * scale, scale, input, 0xFFF8FAFC.toInt(), ice, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 14f * scale, hdrY + 20f * scale, w - m - 14f * scale, h - m - 26f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.CHAR_CASCADE_REVEAL,
            coverBorderColor = 0xFF7DD3FC.toInt(), trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawSnowOrAshFlakes(
                    fg, w, h, scale, timeMs, 0xFFE0F2FE.toInt(), count = 16, windStrength = 0.7f,
                    audioEnergy = reactive.energy, audioTreble = reactive.treble,
                )
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, frame, r, sweepFrac = ((timeMs % 5200L) / 5200f), alpha = 22)
            },
        )
    }

    fun drawMonochromeZinePress(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val magenta = 0xFFEC4899.toInt()
        val ink = 0xFF09090B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 22f * scale
        val page = RectF(m, m, w - m, h - m)

        ClipDepth3dEffects.drawLayeredDropShadow(canvas, page, 2f * scale, 5f * scale, 7f * scale, 0x44000000)
        canvas.drawRect(page, Paint().apply { color = 0xFFF4F4F5.toInt() })
        // Halftone dot corner cluster pulsing with beat
        val dotP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = magenta; alpha = 68 }
        val step = 22f * scale
        for (r in 0..3) {
            for (c in 0..4) {
                canvas.drawCircle(w - m - 18f * scale - c * step, h - m - 18f * scale - r * step, (3.2f + 2f * reactive.beatPulse) * scale, dotP)
            }
        }
        canvas.drawRect(m, m, w - m, m + (18f + 10f * reactive.beatPulse) * scale, Paint().apply { color = magenta })
        // Left-edge metal zine binding staples
        val stapleP = Paint().apply { color = 0xFF52525B.toInt(); strokeWidth = 3f * scale }
        canvas.drawLine(m - 4f * scale, h * 0.30f, m + 10f * scale, h * 0.30f, stapleP)
        canvas.drawLine(m - 4f * scale, h * 0.70f, m + 10f * scale, h * 0.70f, stapleP)
        canvas.drawRect(page, Paint().apply { color = ink; style = Paint.Style.STROKE; strokeWidth = 3f * scale })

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
        val (pDx, pDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 7f)

        val sunCx = w * 0.5f + pDx * 0.4f
        val sunCy = h * 0.28f + pDy * 0.4f
        val glowR = min(w, h) * (0.48f + 0.08f * reactive.mid)
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, sunCx, sunCy, glowR, terracotta,
            peakAlpha = (56 + 44 * reactive.energy).toInt().coerceIn(42, 118),
        )
        // Parallax Mediterranean terracotta arch silhouette
        val archBg = RectF(w * 0.14f - pDx * 0.3f, h * 0.18f, w * 0.86f - pDx * 0.3f, h * 0.96f)
        canvas.drawRoundRect(archBg, w * 0.36f, w * 0.36f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x26C2410C; style = Paint.Style.STROKE; strokeWidth = 10f * scale
        })
        val m = 28f * scale
        canvas.drawRoundRect(
            RectF(m, m, w - m, h - m), 34f * scale, 34f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = terracotta; alpha = 145; style = Paint.Style.STROKE; strokeWidth = 2.4f * scale },
        )

        val footY = h - m - 24f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFFFF7ED.toInt(), gold, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFFFF7ED.toInt(),
            lyricPresentation = ClipLyricPresentation.ORBITAL_ARC_STANZA,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawAnamorphicLensFlare(
                    fg, sunCx, sunCy, w * (0.34f + 0.12f * reactive.beatPulse), gold,
                    intensity = (0.36f + 0.42f * reactive.beatPulse).coerceIn(0.26f, 0.94f), scale = scale,
                )
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, 0xFFFDE68A.toInt(), count = 14,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawBroadwayMarqueeGold(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFFACC15.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 24f * scale
        val marquee = RectF(m, m, w - m, h - m)

        canvas.drawRoundRect(marquee, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF14100B.toInt() })
        ClipDepth3dEffects.drawBeveledMetallicFrame(canvas, marquee, 16f * scale, scale, 0x92400E, 0xFEF08A)

        // Chasing theater marquee bulbs with luminous outer halos
        val phase = ((timeMs / 240L) % 2L).toInt()
        val bulbP = Paint(Paint.ANTI_ALIAS_FLAG)
        val step = 36f * scale
        var bx = m + 22f * scale
        var idx = 0
        while (bx <= w - m - 22f * scale) {
            val lit = (idx % 2) == phase
            bulbP.color = if (lit) 0xFFFEF08A.toInt() else 0xFF92400E.toInt()
            bulbP.alpha = if (lit) (200 + 55 * reactive.beatPulse).toInt().coerceIn(180, 255) else 120
            if (lit) {
                ClipDepth3dEffects.drawFastGlowOrb(canvas, bx, m + 12f * scale, 12f * scale, gold, peakAlpha = 72)
                ClipDepth3dEffects.drawFastGlowOrb(canvas, bx, h - m - 12f * scale, 12f * scale, gold, peakAlpha = 72)
            }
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
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * 0.22f, h, w * 0.44f, 0f, w * 0.24f, gold,
                    peakAlpha = (20 + 26 * reactive.beatPulse).toInt().coerceIn(14, 58),
                )
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * 0.78f, h, w * 0.56f, 0f, w * 0.24f, gold,
                    peakAlpha = (20 + 26 * reactive.beatPulse).toInt().coerceIn(14, 58),
                )
            },
        )
    }

    fun drawIndigoInkScroll(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val sky = 0xFF60A5FA.toInt()
        val vermilion = 0xFFEF4444.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (pDx, _) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 8f)
        val m = 28f * scale

        // Rising vermilion sun behind ink mountain scroll
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.80f, h * 0.22f, 52f * scale, vermilion, peakAlpha = 54)
        canvas.drawCircle(w * 0.80f, h * 0.22f, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCCEF4444.toInt() })

        // Twin layered parallax indigo wave horizons across bottom third
        for (layer in 0..1) {
            val baseY = h * (0.70f + layer * 0.08f)
            val wave = Path().apply {
                moveTo(0f, baseY)
                cubicTo(
                    w * 0.30f + pDx * (layer + 1) * 0.4f, baseY - h * (0.07f + 0.04f * reactive.mid),
                    w * 0.70f - pDx * 0.4f, baseY + h * (0.07f + 0.04f * reactive.bass),
                    w, baseY,
                )
                lineTo(w, h); lineTo(0f, h); close()
            }
            canvas.drawPath(wave, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (layer == 0) 0x2860A5FA else 0x423B82F6 })
        }
        canvas.drawLine(m, m + 44f * scale, w - m, m + 44f * scale, Paint().apply { color = sky; alpha = 95; strokeWidth = 1.5f * scale })

        // Vermilion Hanko seal stamp in bottom-right corner
        val seal = RectF(w - m - 32f * scale, h - m - 32f * scale, w - m, h - m)
        canvas.drawRoundRect(seal, 4f * scale, 4f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = vermilion; alpha = 210 })
        canvas.drawText("波", seal.centerX(), seal.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF1F5F9.toInt(); textSize = 17f * scale; textAlign = Paint.Align.CENTER; this.typeface = typeface
        })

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
        // Darkroom safelight bloom + contact sheet frame numbers
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, w * 0.16f, barH + 24f * scale, 64f * scale, redMark,
            peakAlpha = (36 + 44 * reactive.beatPulse).toInt().coerceIn(24, 96),
        )
        val idxP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFA1A1AA.toInt(); textSize = 11f * scale; this.typeface = Typeface.MONOSPACE }
        listOf("01A", "02A", "03A", "04A").forEachIndexed { idx, label ->
            canvas.drawText(label, w * (0.14f + idx * 0.23f), h - barH - 14f * scale, idxP)
        }
        val frameRect = RectF(14f * scale, barH + 10f * scale, w - 14f * scale, h - barH - 10f * scale)
        canvas.drawRect(frameRect, Paint().apply {
            color = redMark; alpha = (75 + 75 * reactive.beatPulse).toInt().coerceIn(60, 175)
            style = Paint.Style.STROKE; strokeWidth = 1.8f * scale
        })

        val hdrY = barH + 34f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, 26f * scale, hdrY, w - 52f * scale, scale, input, 0xFFF4F4F5.toInt(), redMark, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(22f * scale, hdrY + 20f * scale, w - 22f * scale, h - barH - 22f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFF4F4F5.toInt(),
            lyricPresentation = ClipLyricPresentation.TYPEWRITER_INK_STAMP,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverBorderColor = redMark,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, frameRect, 4f * scale, sweepFrac = ((timeMs % 4500L) / 4500f), alpha = 22)
            },
        )
    }

    fun drawCrimsonVelvetTheater(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val rose = 0xFFF43F5E.toInt()
        val gold = 0xFFFDE047.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Proscenium footlights glow orbs along bottom edge
        val footGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, h, 0f, h * 0.65f,
                intArrayOf((gold and 0x00FFFFFF) or ((48 + (42 * reactive.energy).toInt()) shl 24), 0x00000000),
                null, Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, h * 0.65f, w, h, footGlow)
        for (i in 0..3) {
            val fx = w * (0.20f + i * 0.20f)
            ClipDepth3dEffects.drawFastGlowOrb(canvas, fx, h - 12f * scale, 34f * scale, gold, peakAlpha = (46 + 38 * reactive.beatPulse).toInt().coerceIn(32, 96))
        }
        // Draped side curtains + upper scalloped gold curtain valance
        val curtainP = Paint().apply { color = 0xFF4C0519.toInt(); alpha = 235 }
        canvas.drawRect(0f, 0f, 22f * scale, h, curtainP)
        canvas.drawRect(w - 22f * scale, 0f, w, h, curtainP)
        val trimP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; alpha = 155; style = Paint.Style.STROKE; strokeWidth = 2.2f * scale }
        canvas.drawArc(RectF(0f, -24f * scale, w * 0.5f, 36f * scale), 0f, 180f, false, trimP)
        canvas.drawArc(RectF(w * 0.5f, -24f * scale, w, 36f * scale), 0f, 180f, false, trimP)

        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFFFF1F2.toInt(), gold, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 8f * scale, hdrY + 20f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFFF1F2.toInt(),
            coverShape = ClipCoverShape.ARCH, coverBorderColor = rose,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.SPOTLIGHT_TICKER_MARQUEE,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, gold, count = 14,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 78)
            },
        )
    }

    fun drawCopperStudioMixer(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val copper = 0xFFF59E0B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 24f * scale
        val console = RectF(m, m, w - m, h - m)

        canvas.drawRoundRect(console, 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1A1410.toInt() })
        ClipDepth3dEffects.drawBeveledMetallicFrame(canvas, console, 18f * scale, scale, 0x78350F, 0xF59E0B)
        // Corner rack bolts
        val boltP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD97706.toInt() }
        listOf(m + 12f * scale to m + 12f * scale, w - m - 12f * scale to m + 12f * scale, m + 12f * scale to h - m - 12f * scale, w - m - 12f * scale to h - m - 12f * scale)
            .forEach { (bx, by) -> canvas.drawCircle(bx, by, 3.6f * scale, boltP) }

        // Backlit amber analog VU meter in top-right + channel fader rail pips
        val vuW = 96f * scale
        val vuH = 54f * scale
        val vuRect = RectF(w - m - vuW - 22f * scale, m + 16f * scale, w - m - 22f * scale, m + 16f * scale + vuH)
        ClipDepth3dEffects.drawFastGlowOrb(canvas, vuRect.centerX(), vuRect.centerY(), vuW * 0.65f, copper, peakAlpha = (48 + 44 * reactive.energy).toInt().coerceIn(36, 108))
        canvas.drawRoundRect(vuRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2D2014.toInt() })
        canvas.drawRoundRect(vuRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = copper; alpha = 175; style = Paint.Style.STROKE; strokeWidth = 1.6f * scale })
        val angleRad = (-135.0 + 90.0 * reactive.energy.toDouble()) * (PI / 180.0)
        val px = vuRect.centerX() + (cos(angleRad) * (vuH * 0.72f)).toFloat()
        val py = vuRect.bottom - 8f * scale + (sin(angleRad) * (vuH * 0.72f)).toFloat()
        canvas.drawLine(vuRect.centerX(), vuRect.bottom - 6f * scale, px, py, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFB923C.toInt(); strokeWidth = 2.2f * scale; strokeCap = Paint.Cap.ROUND })

        val hdrY = m + 36f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 22f * scale, hdrY, w - m * 2f - vuW - 40f * scale, scale, input, 0xFFFEF3C7.toInt(), copper, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 14f * scale, m + vuH + 26f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFFEF3C7.toInt(),
            lyricPresentation = ClipLyricPresentation.SPLIT_DUOTONE_SLICE,
            coverBorderColor = copper, trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, vuRect, 8f * scale, sweepFrac = 0.30f, alpha = 30)
            },
        )
    }
}
