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
        val (px, _) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.55f, scale, 14f)
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.5f, h * 0.52f, kotlin.math.min(w, h) * (0.42f + 0.06f * reactive.bass), 0xFFD166, peakAlpha = (72 + 45 * reactive.energy).toInt())
            // Distant misty skyline plane
            val farPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAA170E24.toInt() }
            val farHeights = floatArrayOf(0.22f, 0.16f, 0.28f, 0.20f, 0.34f, 0.25f, 0.31f, 0.19f)
            val fbw = w / farHeights.size
            farHeights.forEachIndexed { idx, hf ->
                val l = idx * fbw + px * 0.35f
                canvas.drawRect(l, h * 0.88f - h * hf, l + fbw + 2f, h, farPaint)
            }
            val bldgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF09050E.toInt() }
            val winPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAAFFD166.toInt() }
            val beaconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF3B30.toInt() }
            val baseLine = h * 0.88f
            val heights = floatArrayOf(0.14f, 0.24f, 0.12f, 0.30f, 0.18f, 0.26f, 0.15f, 0.24f, 0.16f, 0.20f)
            val bw = w / heights.size
            heights.forEachIndexed { idx, hf ->
                val left = idx * bw + px * 0.7f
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
                ClipAtmosphericEffects.drawVolumetricDustMotes(fg, w, h, scale, timeMs, 0xFFD166, count = 18, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse)
                ClipDepth3dEffects.drawAnamorphicLensFlare(fg, w * 0.5f, h * 0.52f, w * 0.72f, 0xFFD166, intensity = 0.32f + 0.35f * reactive.beatPulse, scale = scale)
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

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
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
                // Optical film soundtrack waveform running inside left frame edge
                val optP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x88D9B277.toInt(); strokeWidth = 2f * scale }
                val optX = filmFrame.left + 8f * scale
                for (i in 0 until 24) {
                    val y = filmFrame.top + 24f * scale + (filmFrame.height() - 48f * scale) * (i / 24f)
                    val amp = (2f + 7f * reactive.band(i)) * scale
                    fg.drawLine(optX, y, optX + amp, y, optP)
                }
                val scratchX = filmFrame.left + ((timeMs * 13 % 100) / 100f) * filmFrame.width()
                if ((timeMs / 180L) % 3L == 0L) {
                    fg.drawLine(scratchX, filmFrame.top + 8f * scale, scratchX + 2f * scale, filmFrame.bottom - 8f * scale, Paint().apply {
                        color = 0x2EECE8C3; strokeWidth = 1.6f * scale
                    })
                }
                ClipDepth3dEffects.drawFastGlowOrb(fg, w * 0.5f, h * 0.5f, w * 0.55f, 0xD99B4E, peakAlpha = (14 + 22 * reactive.beatPulse).toInt())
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
                val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
                val tearY = ((timeMs / 18L) % h.toInt().coerceAtLeast(100)).toFloat()
                fg.drawRect(0f, tearY, w, tearY + (10f + 8f * reactive.beatPulse) * scale, Paint().apply { color = 0x22FFFFFF })
                fg.drawRect(0f, tearY + 3f * scale, w, tearY + 5f * scale, Paint().apply { color = 0x3300F5FF })

                val bLen = 44f * scale
                val bracketP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xDDFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale
                }
                fg.drawLine(m, m, m + bLen, m, bracketP); fg.drawLine(m, m, m, m + bLen, bracketP)
                fg.drawLine(w - m, m, w - m - bLen, m, bracketP); fg.drawLine(w - m, m, w - m, m + bLen, bracketP)
                fg.drawLine(m, h - m, m + bLen, h - m, bracketP); fg.drawLine(m, h - m, m, h - m - bLen, bracketP)
                fg.drawLine(w - m, h - m, w - m - bLen, h - m, bracketP); fg.drawLine(w - m, h - m, w - m, h - m - bLen, bracketP)

                val blink = ((timeMs / 450L) % 2L) == 0L || reactive.beatPulse > 0.6f
                if (blink) {
                    ClipDepth3dEffects.drawFastGlowOrb(fg, m + 24f * scale, m + 30f * scale, 18f * scale, 0xFF2E43, peakAlpha = 110)
                    fg.drawCircle(m + 24f * scale, m + 30f * scale, 9f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF2E43.toInt() })
                }
                val osdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE; textSize = 22f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
                }
                ClipRenderPrimitives.drawTextWithFastShadow(fg, "REC", m + 42f * scale, m + 38f * scale, osdPaint, 0xCC000000.toInt(), dyPx = 2f * scale, dxPx = 2f * scale)
                ClipRenderPrimitives.drawTextWithFastShadow(fg, "SP // Hi-Fi", w - m - 16f * scale, m + 38f * scale, Paint(osdPaint).apply { textAlign = Paint.Align.RIGHT }, 0xCC000000.toInt(), dyPx = 2f * scale, dxPx = 2f * scale)

                val totalSec = (timeMs / 1000L).coerceAtLeast(0L)
                val frames = ((timeMs % 1000L) / 33L).toInt().coerceIn(0, 29)
                val tc = String.format("00:%02d:%02d:%02d", totalSec / 60L, totalSec % 60L, frames)
                ClipRenderPrimitives.drawTextWithFastShadow(fg, tc, m + 16f * scale, h - m - 16f * scale, osdPaint, 0xCC000000.toInt(), dyPx = 2f * scale, dxPx = 2f * scale)
                // Audio L/R level meter above timecode
                for (b in 0..7) {
                    val active = reactive.intensity > (b / 8f)
                    fg.drawRect(m + 18f * scale + b * 11f * scale, h - m - 48f * scale, m + 26f * scale + b * 11f * scale, h - m - 42f * scale, Paint().apply {
                        color = if (!active) 0x44FFFFFF else if (b >= 6) 0xFFFF3B30.toInt() else 0xFF4ADE80.toInt()
                    })
                }

                ClipRenderPrimitives.drawInlineBranding(
                    fg, w - m - 16f * scale, h - m - 24f * scale, w * 0.54f, scale, input,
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
                    ClipDepth3dEffects.drawLightBeamCone(
                        fg, w * 0.12f, 0f, w * 0.68f, h, w * (0.28f + 0.08f * reactive.bass), 0xE4E4E7,
                        peakAlpha = (24 + 28 * reactive.beatPulse).toInt(),
                    )
                    ClipAtmosphericEffects.drawSmokeWisps(fg, w, h, scale, timeMs, 0xFFD4D4D8.toInt(), audioEnergy = reactive.energy, audioBeat = reactive.beatPulse)
                    ClipAtmosphericEffects.drawVolumetricDustMotes(fg, w, h, scale, timeMs, 0xE4E4E7, count = 14, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse)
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
                val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
                ClipDepth3dEffects.drawAnamorphicLensFlare(fg, w * 0.5f, barH + 14f * scale, w * 0.65f, 0xFFD166, intensity = 0.28f + 0.32f * reactive.energy, scale = scale)
                ClipAtmosphericEffects.drawVolumetricDustMotes(fg, w, h, scale, timeMs, 0xFFD166, count = 12, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse)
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
