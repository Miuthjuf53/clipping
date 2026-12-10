package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipExperimentalWaveARenderers {

    fun drawKaleidoscopePrism(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val cx = w / 2f
        val cy = h / 2f
        val maxR = min(w, h) * 0.72f
        val rot = (timeMs / 1000f) * 18f

        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            canvas.drawCircle(
                cx, cy, maxR * 1.15f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = SweepGradient(
                        cx, cy,
                        intArrayOf(
                            0xFF4C1D95.toInt(), 0xFFDB2777.toInt(), 0xFF06B6D4.toInt(),
                            0xFFF59E0B.toInt(), 0xFF7C3AED.toInt(), 0xFF4C1D95.toInt(),
                        ),
                        null,
                    )
                }
            )
        }

        // Full-bleed rotating stained crystal shards + open translucent scrim (no boxy rectangle!)
        val petalCount = 12
        val save = canvas.save()
        canvas.rotate(rot, cx, cy)
        val facetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x88FFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale
        }
        val colors = intArrayOf(0x3CF472B6, 0x3C38BDF8, 0x3CFACC15, 0x3CA78BFA)
        for (i in 0 until petalCount) {
            val a1 = Math.toRadians((i * 360.0 / petalCount))
            val a2 = Math.toRadians(((i + 1) * 360.0 / petalCount))
            val midA = (a1 + a2) / 2.0
            val rOuter = maxR * (0.78f + 0.12f * sin(timeMs * 0.002 + i).toFloat())
            val shard = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + cos(a1).toFloat() * rOuter * 0.72f, cy + sin(a1).toFloat() * rOuter * 0.72f)
                lineTo(cx + cos(midA).toFloat() * rOuter, cy + sin(midA).toFloat() * rOuter)
                lineTo(cx + cos(a2).toFloat() * rOuter * 0.72f, cy + sin(a2).toFloat() * rOuter * 0.72f)
                close()
            }
            facetPaint.color = colors[i % colors.size]
            canvas.drawPath(shard, facetPaint)
            canvas.drawPath(shard, edgePaint)
        }
        canvas.restoreToCount(save)
        canvas.drawColor(0x52090418)

        val footY = h - 38f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, cx, footY, w * 0.84f, scale, input,
            Color.WHITE, 0xFF67E8F9.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFFF472B6.toInt(), shadowColor = 0xCC000000.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("◇ REFRACTION PRISM ◇", cx, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF67E8F9.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(40f * scale, 40f * scale, w - 40f * scale, footY - 32f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = 0xFFF472B6.toInt(),
            lyricTextShadowColor = 0xCC060212.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawMatrixMainframe(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val chars = listOf("0", "1", "A", "F", "X", "9", "3", "Z", "E", "7", "λ", "Ω")
        val cols = 22
        val colW = w / cols
        val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.MONOSPACE; textSize = 19f * scale
        }
        for (c in 0 until cols) {
            val speed = 0.08f + (c % 5) * 0.032f
            val headY = ((timeMs * speed + c * 137f) % (h + 220f * scale)) - 40f * scale
            for (trail in 0..9) {
                val ty = headY - trail * 22f * scale
                if (ty < 0f || ty > h) continue
                rainPaint.color = if (trail == 0) 0xFFD9FFE2.toInt() else 0xFF00FF66.toInt()
                rainPaint.alpha = (230 - trail * 24).coerceIn(20, 230)
                val glyph = chars[(c * 7 + trail + (timeMs / 140L).toInt()) % chars.size]
                canvas.drawText(glyph, c * colW + 4f * scale, ty, rainPaint)
            }
        }
        canvas.drawColor(0x88010A04.toInt())

        val hdrY = 44f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, 28f * scale, hdrY, w * 0.68f, scale, input,
            0xFF86EFAC.toInt(), 0xFF00FF66.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.MONOCHROME_GREEN, circularLogo = false, shadowColor = 0xFF002B11.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("MAINFRAME // NODE_09", 28f * scale, hdrY + 6f * scale, Paint(rainPaint).apply {
                color = 0xFF00FF66.toInt(); alpha = 230
            })
        }
        canvas.drawText("SYNC OK", w - 28f * scale, hdrY + 6f * scale, Paint(rainPaint).apply {
            color = 0xFF22C55E.toInt(); alpha = 220; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(32f * scale, hdrY + 28f * scale, w - 32f * scale, h - 28f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFD9FFE2.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.MATRIX_PHOSPHOR,
            coverFilter = ClipCoverFilter.MONOCHROME_GREEN, coverShape = ClipCoverShape.HEXAGON,
            coverBorderColor = 0xFF00FF66.toInt(), forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawThermalInfrared(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            canvas.drawCircle(
                w * (0.35f + 0.12f * sin(timeMs * 0.0012).toFloat()),
                h * 0.35f, min(w, h) * 0.45f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(w * 0.4f, h * 0.35f, min(w, h) * 0.45f, 0xAAFF4500.toInt(), 0x00120438, Shader.TileMode.CLAMP)
                }
            )
            canvas.drawCircle(
                w * 0.70f, h * 0.72f, min(w, h) * 0.38f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(w * 0.7f, h * 0.72f, min(w, h) * 0.38f, 0x88FF007F.toInt(), 0x00120438, Shader.TileMode.CLAMP)
                }
            )
        }

        val m = 24f * scale
        val hudP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCCFFF7AE.toInt(); strokeWidth = 2.4f * scale; style = Paint.Style.STROKE }
        canvas.drawRect(m, m, w - m, h - m, Paint(hudP).apply { alpha = 100; strokeWidth = 1.5f * scale })
        val crossSize = 18f * scale
        canvas.drawCircle(w / 2f, h * 0.5f, 36f * scale, Paint(hudP).apply { alpha = 75 })
        canvas.drawLine(w / 2f - crossSize, h * 0.5f, w / 2f + crossSize, h * 0.5f, Paint(hudP).apply { alpha = 85 })
        canvas.drawLine(w / 2f, h * 0.5f - crossSize, w / 2f, h * 0.5f + crossSize, Paint(hudP).apply { alpha = 85 })

        val barW = 14f * scale
        val barRect = RectF(w - m - barW - 10f * scale, h * 0.25f, w - m - 10f * scale, h * 0.75f)
        canvas.drawRoundRect(barRect, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                barRect.left, barRect.top, barRect.left, barRect.bottom,
                intArrayOf(0xFFFFF799.toInt(), 0xFFFF5E00.toInt(), 0xFF9D0066.toInt(), 0xFF150445.toInt()),
                null, Shader.TileMode.CLAMP
            )
        })
        val tempReadout = String.format("%.1f°C", 36.4f + 2.1f * sin(timeMs * 0.002).toFloat())
        canvas.drawText("PEAK $tempReadout", w - m - 12f * scale, m + 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFF799.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        ClipRenderPrimitives.drawInlineBranding(
            canvas, m + 12f * scale, m + 26f * scale, w * 0.58f, scale, input,
            0xFFFFF799.toInt(), 0xFFFF5E00.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.THERMAL_HEAT, shadowColor = 0xCC000000.toInt(),
        )

        val inner = RectF(m + 18f * scale, m + 52f * scale, barRect.left - 16f * scale, h - m - 18f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFF799.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW, coverFilter = ClipCoverFilter.THERMAL_HEAT,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFFFF5E00.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawPunkZineRansom(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val sheet = RectF(w * 0.055f, h * 0.055f, w * 0.945f, h * 0.945f)
        canvas.drawRect(sheet.left + 10f * scale, sheet.top + 10f * scale, sheet.right + 10f * scale, sheet.bottom + 10f * scale, Paint().apply { color = 0xFF111111.toInt() })

        val save = canvas.save()
        canvas.rotate(-1.1f, sheet.centerX(), sheet.centerY())
        canvas.drawRect(sheet, Paint().apply { color = input.theme.surfaceColor })

        val tapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xEEFFE600.toInt() }
        canvas.save()
        canvas.rotate(-22f, sheet.left + 40f * scale, sheet.top + 20f * scale)
        canvas.drawRect(sheet.left - 14f * scale, sheet.top + 8f * scale, sheet.left + 96f * scale, sheet.top + 36f * scale, tapePaint)
        canvas.restore()

        canvas.save()
        canvas.rotate(-18f, sheet.right - 40f * scale, sheet.bottom - 20f * scale)
        canvas.drawRect(sheet.right - 96f * scale, sheet.bottom - 36f * scale, sheet.right + 14f * scale, sheet.bottom - 8f * scale, tapePaint)
        canvas.restore()

        val cutTop = RectF(sheet.left + 46f * scale, sheet.top + 18f * scale, sheet.right - 24f * scale, sheet.top + 66f * scale)
        canvas.drawRect(cutTop, Paint().apply { color = 0xFF111111.toInt() })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, cutTop.centerX(), cutTop.centerY(), cutTop.width() - 24f * scale, scale, input,
            0xFFFFE600.toInt(), 0xFFFF1E56.toInt(), typeface, textSizeSp = 22f,
            logoFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("ZINE // VOL. 01 // NO FUTURE", cutTop.centerX(), cutTop.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFE600.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }
        canvas.restoreToCount(save)

        val inner = RectF(sheet.left + 26f * scale, cutTop.bottom + 18f * scale, sheet.right - 26f * scale, sheet.bottom - 28f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF111111.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.RANSOM_CUTOUT,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverShape = ClipCoverShape.STAMP,
            coverBorderColor = 0xFF111111.toInt(), forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawLiquidChromeY3k(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val phase = timeMs * 0.0018
        val blobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, intArrayOf(0xFFFFFFFF.toInt(), 0xFFA5B4FC.toInt(), 0xFF38BDF8.toInt(), 0xFF1E293B.toInt()), null, Shader.TileMode.MIRROR)
        }
        val b1x = w * (0.22f + 0.08f * sin(phase).toFloat())
        val b1y = h * (0.20f + 0.06f * cos(phase * 1.3).toFloat())
        canvas.drawOval(RectF(b1x - 140f * scale, b1y - 84f * scale, b1x + 140f * scale, b1y + 84f * scale), Paint(blobPaint).apply { alpha = 125 })

        val b2x = w * (0.78f - 0.08f * cos(phase * 0.9).toFloat())
        val b2y = h * (0.82f - 0.06f * sin(phase * 1.1).toFloat())
        canvas.drawOval(RectF(b2x - 160f * scale, b2y - 94f * scale, b2x + 160f * scale, b2y + 94f * scale), Paint(blobPaint).apply { alpha = 115 })

        // Cardless metallic cyber-sigil stars + curved metallic top/bottom horizon arcs
        drawFourPointStar(canvas, 44f * scale, 44f * scale, 18f * scale, 0xFFE2E8F0.toInt())
        drawFourPointStar(canvas, w - 44f * scale, 44f * scale, 18f * scale, 0xFFE2E8F0.toInt())

        val topY = 46f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, topY, w - 130f * scale, scale, input,
            0xFFF8FAFC.toInt(), 0xFF38BDF8.toInt(), typeface, textSizeSp = 22f,
            drawSideRules = true, ruleColor = 0xFFCBD5E1.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("Y3K // CHROME LIQUID", w / 2f, topY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFE2E8F0.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(34f * scale, topY + 32f * scale, w - 34f * scale, h - 32f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = 0xFFE2E8F0.toInt(),
            lyricTextShadowColor = 0xAA080B14.toInt(), forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawMangaSpeedPanel(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val page = RectF(w * 0.045f, h * 0.045f, w * 0.955f, h * 0.955f)
        canvas.drawRect(page, Paint().apply { color = 0xFFFAFAFA.toInt() })
        val speedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x2A111111; strokeWidth = 2.5f * scale }
        val pulse = ((timeMs / 120L) % 4).toInt()
        for (i in 0 until 36) {
            val rad = Math.toRadians((i * 10 + pulse * 2).toDouble())
            val innerR = min(w, h) * 0.34f
            val outerR = min(w, h) * 0.72f
            canvas.drawLine(
                w / 2f + cos(rad).toFloat() * innerR, h / 2f + sin(rad).toFloat() * innerR,
                w / 2f + cos(rad).toFloat() * outerR, h / 2f + sin(rad).toFloat() * outerR,
                speedPaint,
            )
        }

        val ink = 0xFF111111.toInt()
        canvas.drawRect(page, Paint().apply { color = ink; style = Paint.Style.STROKE; strokeWidth = 6f * scale })
        val topGutterY = page.top + 60f * scale
        canvas.drawLine(page.left, topGutterY, page.right, topGutterY, Paint().apply { color = ink; strokeWidth = 4.5f * scale })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, page.left + 16f * scale, (page.top + topGutterY) / 2f, page.width() * 0.64f, scale, input,
            ink, 0xFFDC2626.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("SHONEN VOL. 01", page.left + 18f * scale, page.top + 38f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ink; textSize = 20f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
            })
        }
        canvas.drawText("BAM!!", page.right - 20f * scale, page.top + 40f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFDC2626.toInt(); textSize = 24f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(page.left + 24f * scale, topGutterY + 18f * scale, page.right - 24f * scale, page.bottom - 20f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = ink,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverBorderColor = ink,
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawBioluminescentAbyss(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 16) {
            val seed = i * 97
            val ox = ((seed * 13) % 1000) / 1000f * w + sin(timeMs * 0.0015 + i).toFloat() * 18f * scale
            val oy = (h - ((timeMs * 0.04f + seed * 3) % (h + 80f * scale)))
            val r = (4f + (i % 4) * 4f) * scale
            orbPaint.color = if (i % 3 == 0) 0x66A855F7 else 0x6600F5D4
            canvas.drawCircle(ox, oy, r * 2.2f, orbPaint)
            orbPaint.color = if (i % 3 == 0) 0xFFE9D5FF.toInt() else 0xFF99F6E4.toInt()
            canvas.drawCircle(ox, oy, r * 0.65f, orbPaint)
        }

        // Translucent glowing jellyfish floating with swaying tentacles (open cardless abyss!)
        val jellyX = w * 0.82f
        val jellyY = h * (0.24f + 0.04f * sin(timeMs * 0.002).toFloat())
        canvas.drawArc(RectF(jellyX - 42f * scale, jellyY - 34f * scale, jellyX + 42f * scale, jellyY + 26f * scale), 180f, 180f, true, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x4400F5D4
        })
        val tendrilP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x44A855F7; style = Paint.Style.STROKE; strokeWidth = 2.5f * scale }
        for (t in -2..2) {
            val tx = jellyX + t * 13f * scale
            canvas.drawLine(tx, jellyY, tx + sin(timeMs * 0.003 + t).toFloat() * 8f * scale, jellyY + 46f * scale, tendrilP)
        }

        val footY = h - 38f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, 34f * scale, footY, w * 0.65f, scale, input,
            0xFFCCFBF1.toInt(), 0xFF00F5D4.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
            shadowColor = 0xCC010A14.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("DEPTH 4,200M // SONAR", 34f * scale, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF2DD4BF.toInt(); textSize = 18f * scale; this.typeface = typeface
            })
        }
        canvas.drawText("O2 98%", w - 34f * scale, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA855F7.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(34f * scale, 36f * scale, w - 34f * scale, footY - 30f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFE6FFFA.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFF00F5D4.toInt(),
            lyricTextShadowColor = 0xCC010812.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawSolarEclipse(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val cx = w * 0.5f
        val cy = h * 0.36f
        val discR = min(w, h) * 0.22f

        ClipAtmosphericEffects.drawTwinklingStars(canvas, w, h, scale, timeMs, 0xFFFEF3C7.toInt(), count = 28, includeShootingStar = false)

        canvas.drawCircle(
            cx, cy, discR * 2.15f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx, cy, discR * 2.15f,
                    intArrayOf(0xFFFFFBEB.toInt(), 0xCCF59E0B.toInt(), 0x55EA580C.toInt(), 0x00000000),
                    floatArrayOf(0.45f, 0.55f, 0.72f, 1f), Shader.TileMode.CLAMP
                )
            }
        )
        canvas.drawCircle(cx, cy, discR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF050508.toInt() })
        val glintA = Math.toRadians(-35.0 + 6.0 * sin(timeMs * 0.001))
        drawFourPointStar(canvas, cx + cos(glintA).toFloat() * discR, cy + sin(glintA).toFloat() * discR, 26f * scale, 0xFFFFFBEB.toInt())

        // Cardless celestial observatory footer signature
        val footY = h - 38f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.84f, scale, input,
            0xFFFEF3C7.toInt(), 0xFFF59E0B.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFFF59E0B.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("TOTALITY // CORONA OBSERVATORY", w / 2f, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFCD34D.toInt(); textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(36f * scale, 36f * scale, w - 36f * scale, footY - 30f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFFBEB.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFFF59E0B.toInt(),
            lyricTextShadowColor = 0xCC050508.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawSynthOscilloscope(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val rack = RectF(w * 0.045f, h * 0.05f, w * 0.955f, h * 0.95f)
        canvas.drawRoundRect(rack, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(rack.left, rack.top, rack.right, rack.bottom, 0xFF1A1D24.toInt(), 0xFF0E1015.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawRoundRect(rack, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF475569.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })

        val boltP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF94A3B8.toInt() }
        listOf(
            rack.left + 18f * scale to rack.top + 18f * scale,
            rack.right - 18f * scale to rack.top + 18f * scale,
            rack.left + 18f * scale to rack.bottom - 18f * scale,
            rack.right - 18f * scale to rack.bottom - 18f * scale,
        ).forEach { (bx, by) -> canvas.drawCircle(bx, by, 6f * scale, boltP) }

        val scope = RectF(rack.left + 26f * scale, rack.top + 32f * scale, rack.right - 26f * scale, rack.top + 110f * scale)
        canvas.drawRoundRect(scope, 8f * scale, 8f * scale, Paint().apply { color = 0xFF06140E.toInt() })
        canvas.drawRoundRect(scope, 8f * scale, 8f * scale, Paint().apply { color = 0xFF10B981.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale })
        val waveA = Path()
        val waveB = Path()
        for (i in 0..48) {
            val t = i / 48f
            val x = scope.left + 10f * scale + (scope.width() - 20f * scale) * t
            val y1 = scope.centerY() + sin(t * 12.0 + timeMs * 0.008).toFloat() * 24f * scale
            val y2 = scope.centerY() + cos(t * 18.0 - timeMs * 0.011).toFloat() * 16f * scale
            if (i == 0) { waveA.moveTo(x, y1); waveB.moveTo(x, y2) } else { waveA.lineTo(x, y1); waveB.lineTo(x, y2) }
        }
        canvas.drawPath(waveB, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x8838BDF8.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale })
        canvas.drawPath(waveA, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF34D399.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.8f * scale
            setShadowLayer(6f * scale, 0f, 0f, 0xFF34D399.toInt())
        })

        val jackY = rack.bottom - 34f * scale
        canvas.drawCircle(rack.left + 44f * scale, jackY, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEAB308.toInt() })
        canvas.drawCircle(rack.right - 44f * scale, jackY, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEC4899.toInt() })
        val cablePath = Path().apply {
            moveTo(rack.left + 44f * scale, jackY)
            quadTo(rack.centerX(), rack.bottom + 8f * scale, rack.right - 44f * scale, jackY)
        }
        canvas.drawPath(cablePath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x88EC4899.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f * scale; strokeCap = Paint.Cap.ROUND
        })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, rack.centerX(), jackY, rack.width() - 140f * scale, scale, input,
            0xFFE2E8F0.toInt(), 0xFF34D399.toInt(), typeface, textSizeSp = 21f,
            pillBgColor = 0xCC1E293B.toInt(), pillBorderColor = 0xFF34D399.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("VCO-1 // EURORACK SYNTH", rack.centerX(), jackY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF94A3B8.toInt(); textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(rack.left + 26f * scale, scope.bottom + 14f * scale, rack.right - 26f * scale, jackY - 26f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFECFDF5.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW, coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFF34D399.toInt(), forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawTarotMystic(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val card = RectF(w * 0.065f, h * 0.05f, w * 0.935f, h * 0.95f)
        val gold = 0xFFEAB308.toInt()
        canvas.drawRoundRect(card, 24f * scale, 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E0B22.toInt() })
        canvas.drawRoundRect(card, 24f * scale, 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold; style = Paint.Style.STROKE; strokeWidth = 3.5f * scale
        })
        val innerBorder = RectF(card.left + 12f * scale, card.top + 12f * scale, card.right - 12f * scale, card.bottom - 12f * scale)
        canvas.drawRoundRect(innerBorder, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x88EAB308.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale
        })

        val save = canvas.save()
        canvas.rotate((timeMs / 1000f) * 8f, card.centerX(), card.centerY())
        val geoR = min(card.width(), card.height()) * 0.28f
        val geoP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x22EAB308; style = Paint.Style.STROKE; strokeWidth = 1.8f * scale }
        canvas.drawCircle(card.centerX(), card.centerY(), geoR, geoP)
        canvas.drawCircle(card.centerX(), card.centerY(), geoR * 0.72f, geoP)
        drawFourPointStar(canvas, card.centerX(), card.centerY(), geoR * 0.95f, 0x1AEAB308)
        canvas.restoreToCount(save)

        canvas.drawText("☾  XXI • THE MELODY  ☽", card.centerX(), innerBorder.top + 32f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold; textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
        })

        val footY = innerBorder.bottom - 26f * scale
        ClipRenderPrimitives.drawSignatureBranding(
            canvas, card.centerX(), footY, innerBorder.width() - 36f * scale, scale, input,
            0xFFFEF3C7.toInt(), gold, typeface, textSizeSp = 22f, drawSideRules = true, ruleColor = gold,
        )

        val inner = RectF(innerBorder.left + 22f * scale, innerBorder.top + 48f * scale, innerBorder.right - 22f * scale, footY - 26f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFEF3C7.toInt(),
            coverFilter = ClipCoverFilter.SEPIA_WARM, coverShape = ClipCoverShape.ARCH,
            coverBorderColor = gold, forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    private fun drawFourPointStar(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val p = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.22f, cy - r * 0.22f)
            lineTo(cx + r, cy)
            lineTo(cx + r * 0.22f, cy + r * 0.22f)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.22f, cy + r * 0.22f)
            lineTo(cx - r, cy)
            lineTo(cx - r * 0.22f, cy - r * 0.22f)
            close()
        }
        canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }
}
