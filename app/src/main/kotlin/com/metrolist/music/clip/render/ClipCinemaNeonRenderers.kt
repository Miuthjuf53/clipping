package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipCinemaNeonRenderers {

    fun drawNeonSynthwave(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val horizonY = h * 0.62f
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            ClipAtmosphericEffects.drawTwinklingStars(canvas, w, horizonY * 0.85f, scale, timeMs, 0xFFE2E8F0.toInt(), count = 24, includeShootingStar = false)
            val sunR = min(w, h) * 0.24f
            val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    w / 2f, horizonY - sunR, w / 2f, horizonY + sunR * 0.2f,
                    0xFFFFE600.toInt(), 0xFFFF2A9D.toInt(), Shader.TileMode.CLAMP,
                )
            }
            canvas.save()
            canvas.clipRect(0f, 0f, w, horizonY)
            canvas.drawCircle(w / 2f, horizonY - sunR * 0.16f, sunR, sunPaint)
            val cutPaint = Paint().apply { color = input.effectiveBgPrimary }
            for (i in 1..6) {
                val cy = horizonY - sunR * (0.10f * i)
                canvas.drawRect(w / 2f - sunR, cy, w / 2f + sunR, cy + (3.2f * i) * scale, cutPaint)
            }
            canvas.restore()

            // Wireframe mountain silhouettes along horizon
            val mtnPath = Path().apply {
                moveTo(0f, horizonY)
                lineTo(w * 0.14f, horizonY - 64f * scale)
                lineTo(w * 0.28f, horizonY - 22f * scale)
                lineTo(w * 0.44f, horizonY - 52f * scale)
                lineTo(w * 0.56f, horizonY)
                lineTo(w * 0.72f, horizonY - 76f * scale)
                lineTo(w * 0.88f, horizonY - 30f * scale)
                lineTo(w, horizonY)
                close()
            }
            canvas.drawPath(mtnPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC0D0522.toInt() })
            canvas.drawPath(mtnPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF00F5FF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale
            })

            val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xAAFF2A9D.toInt(); strokeWidth = 2.4f * scale
            }
            canvas.drawLine(0f, horizonY, w, horizonY, gridPaint)
            val scroll = ((timeMs % 1200L) / 1200f)
            for (i in 0..8) {
                val t = ((i + scroll) / 9f)
                val y = horizonY + (h - horizonY) * (t * t)
                canvas.drawLine(0f, y, w, y, gridPaint)
            }
            for (i in -6..6) {
                canvas.drawLine(w / 2f + i * (w * 0.06f), horizonY, w / 2f + i * (w * 0.28f), h, gridPaint)
            }
        }

        // Open cardless neon laser top/bottom framing hairlines + native horizon sign-off
        val pad = 34f * scale
        val neonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00F5FF.toInt(); strokeWidth = 2.5f * scale
            setShadowLayer(12f * scale, 0f, 0f, 0xFF00F5FF.toInt())
        }
        canvas.drawLine(pad, pad, w - pad, pad, neonPaint)

        val footY = h - pad - 14f * scale
        ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w - pad * 2f, scale, input,
            Color.WHITE, 0xFFFF2A9D.toInt(), typeface, textSizeSp = 24f, drawSideRules = true,
            ruleColor = 0xFF00F5FF.toInt(), shadowColor = 0xDD000000.toInt(),
        )
        if (!input.branding.hasAnyBranding) {
            canvas.drawText(input.theme.headerBadgeText, w / 2f, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF00F5FF.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
                setShadowLayer(10f * scale, 0f, 0f, 0xFF00F5FF.toInt())
            })
        }

        val inner = RectF(pad + 10f * scale, pad + 22f * scale, w - pad - 10f * scale, footY - 30f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = 0xFF00F5FF.toInt(),
            lyricTextShadowColor = 0xCC060214.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawCinematicCity(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            canvas.drawCircle(w * 0.5f, h * 0.52f, min(w, h) * 0.28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55FFD166.toInt() })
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
                    val blinkOn = ((timeMs / 550L + idx) % 2L) == 0L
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

        // Warm drifting golden city bokeh orbs
        val bokehPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x2AFFD166 }
        for (i in 0..8) {
            val bx = ((i * 173 + (timeMs / 40L).toInt()) % 1000) / 1000f * w
            val by = h * (0.20f + (i % 5) * 0.14f) + sin(timeMs * 0.002 + i).toFloat() * 14f * scale
            canvas.drawCircle(bx, by, (10f + (i % 3) * 8f) * scale, bokehPaint)
        }

        // Cardless open sky + crisp golden editorial credit line at bottom
        val pad = 36f * scale
        val footY = h - pad - 10f * scale
        ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w - pad * 2f, scale, input,
            0xFFFFE8B3.toInt(), input.effectiveAccentColor, typeface, textSizeSp = 23f,
            drawSideRules = true, shadowColor = 0xCC000000.toInt(),
        )

        val inner = RectF(pad, pad + 14f * scale, w - pad, footY - 30f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFF7E6.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = 0xAAFFD166.toInt(),
            lyricTextShadowColor = 0xCC09040E.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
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

        val scratchX = filmFrame.left + ((timeMs * 13 % 100) / 100f) * filmFrame.width()
        if ((timeMs / 180L) % 3L == 0L) {
            canvas.drawLine(scratchX, filmFrame.top + 8f * scale, scratchX + 2f * scale, filmFrame.bottom - 8f * scale, Paint().apply {
                color = 0x22FCE8C3; strokeWidth = 1.5f * scale
            })
        }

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

        val inner = RectF(filmFrame.left + 22f * scale, filmFrame.top + 20f * scale, filmFrame.right - 22f * scale, slateY - 24f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFCEFD9.toInt(),
            coverFilter = ClipCoverFilter.SEPIA_WARM, forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawVaporwave(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val horizonY = h * 0.68f
            val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x88FFFFFF.toInt(); strokeWidth = 2.4f * scale }
            canvas.drawRect(0f, horizonY, w, h, Paint().apply { color = 0x66190934 })
            val scroll = ((timeMs % 1600L) / 1600f)
            for (i in 0..7) {
                val t = (i + scroll) / 8f
                val y = horizonY + (h - horizonY) * (t * t)
                canvas.drawLine(0f, y, w, y, gridPaint)
            }
            for (i in -6..6) {
                canvas.drawLine(w / 2f + i * w * 0.05f, horizonY, w / 2f + i * w * 0.25f, h, gridPaint)
            }
            // Retro checkered marble orb floating top-right
            val orbR = 54f * scale
            val orbY = h * 0.14f + sin(timeMs * 0.002).toFloat() * 10f * scale
            canvas.drawCircle(w * 0.84f, orbY, orbR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(w * 0.8f, orbY - orbR, w * 0.9f, orbY + orbR, 0xFF00F5D4.toInt(), 0xFFFF6EC7.toInt(), Shader.TileMode.CLAMP)
            })
        }

        val win = RectF(w * 0.06f, h * 0.065f, w * 0.94f, h * 0.935f)
        canvas.drawRect(win.left + 10f * scale, win.top + 10f * scale, win.right + 10f * scale, win.bottom + 10f * scale, Paint().apply { color = 0x55000000 })
        canvas.drawRect(win, Paint().apply { color = 0xE6D8D0E4.toInt() })
        canvas.drawRect(win, Paint().apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 3f * scale })

        val barH = 48f * scale
        canvas.drawRect(win.left + 4f * scale, win.top + 4f * scale, win.right - 4f * scale, win.top + barH, Paint().apply {
            shader = LinearGradient(win.left, win.top, win.right, win.top, 0xFF7B2CBF.toInt(), 0xFF00BBF9.toInt(), Shader.TileMode.CLAMP)
        })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, win.left + 16f * scale, win.top + barH / 2f + 2f * scale, win.width() - 60f * scale,
            scale, input, Color.WHITE, 0xFFFFE600.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("DREAMWARE_95.EXE", win.left + 16f * scale, win.top + barH / 2f + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = 19f * scale; this.typeface = typeface
            })
        }

        val inner = RectF(win.left + 22f * scale, win.top + barH + 16f * scale, win.right - 22f * scale, win.bottom - 20f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF1F1235.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.VHS_CHROMATIC, forceLandscapeSideBySide = w > h * 1.18f,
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
        val tearY = ((timeMs / 18L) % h.toInt().coerceAtLeast(100)).toFloat()
        canvas.drawRect(0f, tearY, w, tearY + 12f * scale, Paint().apply { color = 0x1AFFFFFF })

        val m = 28f * scale
        val bLen = 44f * scale
        val bracketP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xDDFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale
        }
        canvas.drawLine(m, m, m + bLen, m, bracketP); canvas.drawLine(m, m, m, m + bLen, bracketP)
        canvas.drawLine(w - m, m, w - m - bLen, m, bracketP); canvas.drawLine(w - m, m, w - m, m + bLen, bracketP)
        canvas.drawLine(m, h - m, m + bLen, h - m, bracketP); canvas.drawLine(m, h - m, m, h - m - bLen, bracketP)
        canvas.drawLine(w - m, h - m, w - m - bLen, h - m, bracketP); canvas.drawLine(w - m, h - m, w - m, h - m - bLen, bracketP)

        val blink = ((timeMs / 450L) % 2L) == 0L
        if (blink) {
            canvas.drawCircle(m + 24f * scale, m + 30f * scale, 9f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF2E43.toInt() })
        }
        val osdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 22f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
            setShadowLayer(4f * scale, 2f * scale, 2f * scale, 0xCC000000.toInt())
        }
        canvas.drawText("REC", m + 42f * scale, m + 38f * scale, osdPaint)
        canvas.drawText("SP // Hi-Fi", w - m - 16f * scale, m + 38f * scale, Paint(osdPaint).apply { textAlign = Paint.Align.RIGHT })

        val totalSec = (timeMs / 1000L).coerceAtLeast(0L)
        val frames = ((timeMs % 1000L) / 33L).toInt().coerceIn(0, 29)
        val tc = String.format("00:%02d:%02d:%02d", totalSec / 60L, totalSec % 60L, frames)
        canvas.drawText(tc, m + 16f * scale, h - m - 16f * scale, osdPaint)

        ClipRenderPrimitives.drawInlineBranding(
            canvas, w - m - 16f * scale, h - m - 24f * scale, w * 0.58f, scale, input,
            Color.WHITE, 0xFF3BF4FB.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.RIGHT, circularLogo = false,
            shadowColor = 0xCC000000.toInt(),
        )

        val inner = RectF(m + 20f * scale, m + 56f * scale, w - m - 20f * scale, h - m - 50f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.VHS_CHROMATIC, forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawNeonBarSign(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val mortar = Paint().apply { color = 0x2A000000; strokeWidth = 2f * scale }
            val brickH = 44f * scale
            val brickW = 92f * scale
            var by = 0f
            var row = 0
            while (by < h) {
                canvas.drawLine(0f, by, w, by, mortar)
                var bx = if (row % 2 == 0) 0f else brickW / 2f
                while (bx < w) {
                    canvas.drawLine(bx, by, bx, by + brickH, mortar)
                    bx += brickW
                }
                by += brickH
                row++
            }
        }

        val chainP = Paint().apply { color = 0xFF52525B.toInt(); strokeWidth = 4f * scale }
        val sign = RectF(w * 0.06f, h * 0.085f, w * 0.94f, h * 0.92f)
        canvas.drawLine(sign.left + 80f * scale, 0f, sign.left + 80f * scale, sign.top, chainP)
        canvas.drawLine(sign.right - 80f * scale, 0f, sign.right - 80f * scale, sign.top, chainP)

        // Glowing double neon tube frame
        val pulse = 0.85f + 0.15f * sin(timeMs * 0.005).toFloat()
        canvas.drawRoundRect(sign, 30f * scale, 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFF2E93.toInt(); alpha = (230 * pulse).toInt(); style = Paint.Style.STROKE; strokeWidth = 5f * scale
            setShadowLayer(18f * scale, 0f, 0f, 0xFFFF2E93.toInt())
        })
        val innerTube = RectF(sign.left + 12f * scale, sign.top + 12f * scale, sign.right - 12f * scale, sign.bottom - 12f * scale)
        canvas.drawRoundRect(innerTube, 22f * scale, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF38BDF8.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
            setShadowLayer(10f * scale, 0f, 0f, 0xFF38BDF8.toInt())
        })

        // Neon tube marquee directly on the brick inside sign (no dark pill!)
        val marqY = innerTube.top + 34f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, innerTube.centerX(), marqY, innerTube.width() - 48f * scale, scale, input,
            0xFFFDF2F8.toInt(), 0xFFFF2E93.toInt(), typeface, textSizeSp = 24f,
            shadowColor = 0xFFFF2E93.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("★ OPEN LATE ★", innerTube.centerX(), marqY + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFF2E93.toInt(); textSize = 24f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
                setShadowLayer(14f * scale, 0f, 0f, 0xFFFF2E93.toInt())
            })
        }

        val inner = RectF(innerTube.left + 26f * scale, marqY + 26f * scale, innerTube.right - 26f * scale, innerTube.bottom - 22f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFF8FAFC.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFF38BDF8.toInt(),
            lyricTextShadowColor = 0xCC0A0310.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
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
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val lightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x18FFFFFF }
            val step = 76f * scale
            var i = -h
            while (i < w + h) {
                val slat = Path().apply {
                    moveTo(i, 0f); lineTo(i + 28f * scale, 0f)
                    lineTo(i - h * 0.45f + 28f * scale, h); lineTo(i - h * 0.45f, h); close()
                }
                canvas.drawPath(slat, lightPaint)
                i += step
            }
            ClipAtmosphericEffects.drawSmokeWisps(canvas, w, h, scale, timeMs, 0xFFD4D4D8.toInt())
        }

        // Art-deco silver perimeter hairlines directly over moody frame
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

        val inner = RectF(innerF.left + 24f * scale, innerF.top + 22f * scale, innerF.right - 24f * scale, creditY - 26f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFAFAFA.toInt(),
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverShape = ClipCoverShape.ARCH,
            coverBorderColor = 0xFFD4D4D8.toInt(), lyricTextShadowColor = 0xDD000000.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawKaraokeBar(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val sweep = sin(timeMs * 0.0025).toFloat()
        val spotA = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x26FF2A9D }
        val spotB = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x2600F5FF }
        val beamA = Path().apply {
            moveTo(w * 0.2f, 0f); lineTo(w * (0.45f + sweep * 0.2f), h); lineTo(w * (0.05f + sweep * 0.2f), h); close()
        }
        val beamB = Path().apply {
            moveTo(w * 0.8f, 0f); lineTo(w * (0.95f - sweep * 0.2f), h); lineTo(w * (0.55f - sweep * 0.2f), h); close()
        }
        canvas.drawPath(beamA, spotA)
        canvas.drawPath(beamB, spotB)

        val stage = RectF(w * 0.05f, h * 0.055f, w * 0.95f, h * 0.945f)
        val bar = RectF(stage.left, stage.top, stage.right, stage.top + 56f * scale)
        canvas.drawRoundRect(bar, 28f * scale, 28f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC1B0A38.toInt() })
        canvas.drawRoundRect(bar, 28f * scale, 28f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00F5FF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, bar.left + 20f * scale, bar.centerY(), bar.width() * 0.64f, scale, input,
            Color.WHITE, 0xFFFFE600.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
        )
        if (!drewBrand) {
            canvas.drawText("★ KTV VIP LOUNGE", bar.left + 22f * scale, bar.centerY() + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFE600.toInt(); textSize = 20f * scale; this.typeface = typeface
            })
        }
        canvas.drawText("SCORE 99", bar.right - 22f * scale, bar.centerY() + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00F5FF.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(stage.left + 18f * scale, bar.bottom + 18f * scale, stage.right - 18f * scale, stage.bottom - 14f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA, forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawMissionControl(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val hud = RectF(w * 0.045f, h * 0.05f, w * 0.955f, h * 0.95f)
        canvas.drawRoundRect(hud, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xA8040B16.toInt() })
        canvas.drawRoundRect(hud, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF38BDF8.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })

        val radR = min(hud.width(), hud.height()) * 0.30f
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x2638BDF8; style = Paint.Style.STROKE; strokeWidth = 1.8f * scale }
        canvas.drawCircle(hud.centerX(), hud.centerY(), radR, ringP)
        canvas.drawCircle(hud.centerX(), hud.centerY(), radR * 0.65f, ringP)
        val sweepRad = Math.toRadians(((timeMs / 16f) % 360f).toDouble())
        canvas.drawLine(
            hud.centerX(), hud.centerY(),
            hud.centerX() + cos(sweepRad).toFloat() * radR,
            hud.centerY() + sin(sweepRad).toFloat() * radR,
            Paint().apply { color = 0x5538BDF8; strokeWidth = 2.5f * scale }
        )

        val topBar = RectF(hud.left + 16f * scale, hud.top + 14f * scale, hud.right - 16f * scale, hud.top + 58f * scale)
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, topBar.left + 8f * scale, topBar.centerY(), topBar.width() * 0.66f, scale, input,
            0xFFBAE6FD.toInt(), 0xFF38BDF8.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT,
        )
        if (!drewBrand) {
            canvas.drawText("ORBITAL // STS-2026", topBar.left + 10f * scale, topBar.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF38BDF8.toInt(); textSize = 18f * scale; this.typeface = typeface
            })
        }
        canvas.drawText("ALT 418 KM", topBar.right - 10f * scale, topBar.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF22C55E.toInt(); textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(hud.left + 22f * scale, topBar.bottom + 14f * scale, hud.right - 22f * scale, hud.bottom - 18f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFE0F2FE.toInt(),
            coverFilter = ClipCoverFilter.CYAN_BLUEPRINT, coverShape = ClipCoverShape.HEXAGON,
            coverBorderColor = 0xFF38BDF8.toInt(), forceLandscapeSideBySide = w > h * 1.18f,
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
        val mattePaint = Paint().apply { color = Color.BLACK }
        canvas.drawRect(0f, 0f, w, barH, mattePaint)
        canvas.drawRect(0f, h - barH, w, h, mattePaint)

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, w / 2f, barH / 2f, w * 0.82f, scale, input,
            0xFFE4E4E7.toInt(), 0xFFFFD166.toInt(), typeface, textSizeSp = 22f,
        )
        if (!drewBrand) {
            canvas.drawText("ANAMORPHIC 2.39:1 // DOLBY SOUND", w / 2f, barH / 2f + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFA1A1AA.toInt(); textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(w * 0.07f, barH + 16f * scale, w * 0.93f, h - barH - 16f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA, forceLandscapeSideBySide = w > h * 1.18f,
        )
    }
}
