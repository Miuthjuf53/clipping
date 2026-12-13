package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.sin

internal object ClipFilmStageRenderers {

    fun drawCinematicCity(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val moonA = (0x50 + (0x38 * reactive.energy).toInt()).coerceIn(0x40, 0x92)
            canvas.drawCircle(
                w * 0.5f, h * 0.52f,
                kotlin.math.min(w, h) * (0.28f + 0.04f * reactive.bass),
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = (moonA shl 24) or 0x00FFD166 },
            )
            val bldgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF09050E.toInt() }
            val winPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAAFFD166.toInt() }
            val beaconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF3B30.toInt() }
            val baseLine = h * 0.88f
            val heights = floatArrayOf(0.14f, 0.24f, 0.12f, 0.30f, 0.18f, 0.26f, 0.15f, 0.24f, 0.16f, 0.20f)
            val bw = w / heights.size
            heights.forEachIndexed { idx, hf ->
                val left = idx * bw
                val top = baseLine - h * hf
                canvas.drawRect(left, top, left + bw + 2f, h, bldgPaint)
                if (idx == 3 || idx == 5) {
                    val blinkOn = ((timeMs / 550L + idx) % 2L) == 0L || reactive.beatPulse > 0.5f
                    canvas.drawLine(left + bw * 0.5f, top - 18f * scale, left + bw * 0.5f, top, bldgPaint)
                    if (blinkOn) {
                        canvas.drawCircle(left + bw * 0.5f, top - 18f * scale, 3.5f * scale, beaconPaint)
                    }
                }
                if (idx % 2 == 1) {
                    var wy = top + 16f * scale
                    while (wy < baseLine - 20f * scale) {
                        canvas.drawRect(left + bw * 0.25f, wy, left + bw * 0.42f, wy + 8f * scale, winPaint)
                        canvas.drawRect(left + bw * 0.58f, wy, left + bw * 0.75f, wy + 8f * scale, winPaint)
                        wy += 22f * scale
                    }
                }
            }
        }

        val pad = 34f * scale
        val topCreditY = pad + 18f * scale
        ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, topCreditY, w - pad * 2f, scale, input,
            0xFFFFE8B3.toInt(), input.effectiveAccentColor, typeface, textSizeSp = 22f,
            drawSideRules = true, shadowColor = 0xCC000000.toInt(),
        )

        val inner = RectF(pad, topCreditY + 26f * scale, w - pad, h - pad - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFFF7E6.toInt(),
            coverShape = ClipCoverShape.ARCH,
            coverBorderColor = 0xAAFFD166.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.SUBTITLE_WIDESCREEN_CINEMA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA,
            coverTiltXDeg = 6f,
            foregroundOverlay = { fg ->
                val bokehPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFFD166.toInt()
                    alpha = (46 + 44 * reactive.energy).toInt().coerceIn(36, 108)
                }
                for (i in 0..8) {
                    val bx = ((i * 173 + (timeMs / 40L).toInt()) % 1000) / 1000f * w
                    val by = h * (0.18f + (i % 5) * 0.16f) + sin(timeMs * 0.002 + i).toFloat() * 14f * scale
                    fg.drawCircle(bx, by, (10f + (i % 3) * 8f + 4f * reactive.beatPulse) * scale, bokehPaint)
                }
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 85)
            },
        )
    }

    fun drawVintageFilm(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val strip = RectF(w * 0.04f, 0f, w * 0.96f, h)
        canvas.drawRect(strip, Paint().apply { color = 0xEE181410.toInt() })

        val railW = 46f * scale
        val holeW = 22f * scale
        val holeH = 30f * scale
        val pitch = 52f * scale
        val scrollOffset = ((timeMs / 25L) % pitch.toInt()).toFloat()
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0A0806.toInt() }
        var sy = -pitch + scrollOffset
        while (sy < h + pitch) {
            canvas.drawRoundRect(RectF(strip.left + 12f * scale, sy, strip.left + 12f * scale + holeW, sy + holeH), 4f * scale, 4f * scale, holePaint)
            canvas.drawRoundRect(RectF(strip.right - 12f * scale - holeW, sy, strip.right - 12f * scale, sy + holeH), 4f * scale, 4f * scale, holePaint)
            sy += pitch
        }

        val filmFrame = RectF(strip.left + railW + 10f * scale, h * 0.06f, strip.right - railW - 10f * scale, h * 0.94f)
        canvas.drawRoundRect(filmFrame, 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF282018.toInt() })
        canvas.drawRoundRect(filmFrame, 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD9B277.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })

        canvas.drawText("CINE 400 // 24A", filmFrame.left + 16f * scale, filmFrame.top - 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD99B4E.toInt(); textSize = 15f * scale; this.typeface = Typeface.MONOSPACE
        })

        val slateY = filmFrame.bottom - 26f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, filmFrame.centerX(), slateY, filmFrame.width() - 40f * scale, scale, input,
            0xFFF3DEC0.toInt(), 0xFFD99B4E.toInt(), typeface, textSizeSp = 22f,
            logoFilter = ClipCoverFilter.SEPIA_WARM,
        )
        if (!drewBrand) {
            canvas.drawText(input.theme.footerBadgeText, filmFrame.centerX(), slateY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFD99B4E.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(filmFrame.left + 18f * scale, filmFrame.top + 18f * scale, filmFrame.right - 18f * scale, slateY - 22f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFCEFD9.toInt(),
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            coverOnRight = false,
            coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverShape = ClipCoverShape.STAMP,
            coverBorderColor = 0xFFD9B277.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
            coverTiltYDeg = 8f,
            coverRotationDeg = -2.5f,
            foregroundOverlay = { fg ->
                val scratchX = filmFrame.left + ((timeMs * 13 % 100) / 100f) * filmFrame.width()
                if ((timeMs / 180L) % 3L == 0L) {
                    fg.drawLine(scratchX, filmFrame.top + 8f * scale, scratchX + 2f * scale, filmFrame.bottom - 8f * scale, Paint().apply {
                        color = 0x2EECE8C3; strokeWidth = 1.6f * scale
                    })
                }
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 95)
            },
        )
    }

    fun drawVhsCamcorder(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val m = 28f * scale
        val inner = RectF(m + 20f * scale, m + 56f * scale, w - m - 20f * scale, h - m - 52f * scale)

        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            suppressCoverCard = true,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.SUBTITLE_WIDESCREEN_CINEMA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.VHS_CHROMATIC,
            foregroundOverlay = { fg ->
                val tearY = ((timeMs / 18L) % h.toInt().coerceAtLeast(100)).toFloat()
                fg.drawRect(0f, tearY, w, tearY + 12f * scale, Paint().apply { color = 0x22FFFFFF })

                val bLen = 44f * scale
                val bracketP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xDDFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale
                }
                fg.drawLine(m, m, m + bLen, m, bracketP); fg.drawLine(m, m, m, m + bLen, bracketP)
                fg.drawLine(w - m, m, w - m - bLen, m, bracketP); fg.drawLine(w - m, m, w - m, m + bLen, bracketP)
                fg.drawLine(m, h - m, m + bLen, h - m, bracketP); fg.drawLine(m, h - m, m, h - m - bLen, bracketP)
                fg.drawLine(w - m, h - m, w - m - bLen, h - m, bracketP); fg.drawLine(w - m, h - m, w - m, h - m - bLen, bracketP)

                val blink = ((timeMs / 450L) % 2L) == 0L
                if (blink) {
                    fg.drawCircle(m + 24f * scale, m + 30f * scale, 9f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF2E43.toInt() })
                }
                val osdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE; textSize = 22f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    setShadowLayer(4f * scale, 2f * scale, 2f * scale, 0xCC000000.toInt())
                }
                fg.drawText("REC", m + 42f * scale, m + 38f * scale, osdPaint)
                fg.drawText("SP // Hi-Fi", w - m - 16f * scale, m + 38f * scale, Paint(osdPaint).apply { textAlign = Paint.Align.RIGHT })

                val totalSec = (timeMs / 1000L).coerceAtLeast(0L)
                val frames = ((timeMs % 1000L) / 33L).toInt().coerceIn(0, 29)
                val tc = String.format("00:%02d:%02d:%02d", totalSec / 60L, totalSec % 60L, frames)
                fg.drawText(tc, m + 16f * scale, h - m - 16f * scale, osdPaint)

                ClipRenderPrimitives.drawInlineBranding(
                    fg, w - m - 16f * scale, h - m - 24f * scale, w * 0.58f, scale, input,
                    Color.WHITE, 0xFF3BF4FB.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.RIGHT, circularLogo = false,
                    shadowColor = 0xCC000000.toInt(),
                )
            },
        )
    }

    fun drawFilmNoir(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val frame = RectF(w * 0.055f, h * 0.055f, w * 0.945f, h * 0.945f)
        canvas.drawRect(frame, Paint().apply { color = 0xFFD4D4D8.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale })
        val innerF = RectF(frame.left + 10f * scale, frame.top + 10f * scale, frame.right - 10f * scale, frame.bottom - 10f * scale)
        canvas.drawRect(innerF, Paint().apply { color = 0x66D4D4D8; style = Paint.Style.STROKE; strokeWidth = 1.2f * scale })

        val creditY = innerF.bottom - 26f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, innerF.centerX(), creditY, innerF.width() - 36f * scale, scale, input,
            0xFFF4F4F5.toInt(), 0xFFE4E4E7.toInt(), typeface, textSizeSp = 22f,
            drawSideRules = true, ruleColor = 0xFFA1A1AA.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("REEL NO. 04 // MONOCHROME", innerF.centerX(), creditY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFA1A1AA.toInt(); textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(innerF.left + 20f * scale, innerF.top + 20f * scale, innerF.right - 20f * scale, creditY - 24f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFAFAFA.toInt(),
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            coverOnRight = true,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST,
            coverShape = ClipCoverShape.ARCH,
            coverBorderColor = 0xFFD4D4D8.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverTiltYDeg = -10f,
            coverRotationDeg = 2f,
            lyricTextShadowColor = 0xDD000000.toInt(),
            foregroundOverlay = { fg ->
                if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
                    val lightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x18FFFFFF }
                    val step = 76f * scale
                    var i = -h
                    while (i < w + h) {
                        val slat = Path().apply {
                            moveTo(i, 0f); lineTo(i + 28f * scale, 0f)
                            lineTo(i - h * 0.45f + 28f * scale, h); lineTo(i - h * 0.45f, h); close()
                        }
                        fg.drawPath(slat, lightPaint)
                        i += step
                    }
                    ClipAtmosphericEffects.drawSmokeWisps(fg, w, h, scale, timeMs, 0xFFD4D4D8.toInt(), audioEnergy = reactive.energy)
                }
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 115)
            },
        )
    }

    fun drawMovieSubtitle(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val bg = input.blurredCoverArt ?: input.coverArt
            if (bg != null && !bg.isRecycled) {
                ClipRenderPrimitives.drawAlbumBlurBackground(canvas, w, h, bg, input.effectiveBgPrimary, scrimAlpha = 135)
            }
        }

        val barH = (h * 0.11f).coerceIn(54f * scale, 132f * scale)
        val inner = RectF(w * 0.07f, barH + 16f * scale, w * 0.93f, h - barH - 16f * scale)

        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = 0x66FFD166,
            suppressCoverCard = false,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.SUBTITLE_WIDESCREEN_CINEMA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA,
            coverTiltXDeg = 8f,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 90)
                val mattePaint = Paint().apply { color = Color.BLACK }
                fg.drawRect(0f, 0f, w, barH, mattePaint)
                fg.drawRect(0f, h - barH, w, h, mattePaint)
                val drewBrand = ClipRenderPrimitives.drawInlineBranding(
                    fg, w / 2f, barH / 2f, w * 0.82f, scale, input,
                    0xFFE4E4E7.toInt(), 0xFFFFD166.toInt(), typeface, textSizeSp = 22f,
                )
                if (!drewBrand) {
                    fg.drawText("ANAMORPHIC 2.39:1 // DOLBY SOUND", w / 2f, barH / 2f + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFFA1A1AA.toInt(); textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
                    })
                }
            },
        )
    }
}
