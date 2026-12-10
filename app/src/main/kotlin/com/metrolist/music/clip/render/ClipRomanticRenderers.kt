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
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipRomanticRenderers {

    fun drawLoveLetterWax(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            ClipAtmosphericEffects.drawBokehHearts(canvas, w, h, scale, timeMs, 0xFFD9778A.toInt(), count = 10)
        }

        // Cream stationery sheet with faint deckled shadow & subtle envelope V-fold crease
        val sheet = RectF(w * 0.06f, h * 0.055f, w * 0.94f, h * 0.945f)
        canvas.drawRoundRect(
            RectF(sheet.left + 8f * scale, sheet.top + 10f * scale, sheet.right + 8f * scale, sheet.bottom + 10f * scale),
            12f * scale, 12f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x362C141A },
        )
        canvas.drawRoundRect(sheet, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.theme.surfaceColor
        })
        val innerGold = RectF(sheet.left + 12f * scale, sheet.top + 12f * scale, sheet.right - 12f * scale, sheet.bottom - 12f * scale)
        canvas.drawRoundRect(innerGold, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xAAC59B5F.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale
        })

        // Faint envelope flap V-crease at top of stationery
        val creasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x268B5E3C; style = Paint.Style.STROKE; strokeWidth = 1.5f * scale
        }
        val flapPath = Path().apply {
            moveTo(innerGold.left, innerGold.top)
            lineTo(innerGold.centerX(), innerGold.top + 88f * scale)
            lineTo(innerGold.right, innerGold.top)
        }
        canvas.drawPath(flapPath, creasePaint)

        // Crimson embossed wax seal at bottom-right (holds logo bitmap or heart crest)
        val sealR = 34f * scale
        val sealCx = innerGold.right - 48f * scale
        val sealCy = innerGold.bottom - 44f * scale
        val crimson = 0xFF9E1B32.toInt()
        val waxRing = Path()
        for (i in 0 until 16) {
            val angle = i * (2.0 * PI / 16.0)
            val wobble = 1f + 0.08f * sin(i * 3.0).toFloat()
            val px = sealCx + cos(angle).toFloat() * sealR * wobble
            val py = sealCy + sin(angle).toFloat() * sealR * wobble
            if (i == 0) waxRing.moveTo(px, py) else waxRing.lineTo(px, py)
        }
        waxRing.close()
        canvas.drawPath(waxRing, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimson
            setShadowLayer(8f * scale, 2f * scale, 3f * scale, 0x552E0810)
        })
        canvas.drawCircle(sealCx, sealCy, sealR * 0.72f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF781023.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale
        })
        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(
                canvas, logo,
                RectF(sealCx - 17f * scale, sealCy - 17f * scale, sealCx + 17f * scale, sealCy + 17f * scale),
                circular = true, filter = ClipCoverFilter.ROMANTIC_SOFT, alpha = 225,
            )
        } else {
            drawTinyHeart(canvas, sealCx, sealCy + 2f * scale, 13f * scale, 0xFFFBE9E7.toInt())
        }

        // Handwritten letter sign-off next to wax seal
        val signY = sealCy
        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle)
        val signText = if (handle.isNotEmpty()) "Yours, $handle" else "With all my love"
        val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF4A252D.toInt(); textSize = 23f * scale
            this.typeface = Typeface.create(typeface, Typeface.ITALIC)
            textAlign = Paint.Align.RIGHT
        }
        if (input.branding.hasAnyBranding && handle.isNotEmpty()) {
            ClipRenderPrimitives.drawInlineBranding(
                canvas, sealCx - sealR - 16f * scale, signY, innerGold.width() * 0.70f, scale, input,
                0xFF4A252D.toInt(), crimson, typeface, textSizeSp = 22f, align = Paint.Align.RIGHT,
                logoFilter = ClipCoverFilter.ROMANTIC_SOFT, shadowColor = null,
            )
        } else {
            canvas.drawText(signText, sealCx - sealR - 18f * scale, signY + 7f * scale, signPaint)
        }

        val inner = RectF(innerGold.left + 22f * scale, innerGold.top + 38f * scale, innerGold.right - 22f * scale, sealCy - 38f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF3A1A21.toInt(),
            coverFilter = ClipCoverFilter.ROMANTIC_SOFT, coverShape = ClipCoverShape.STAMP,
            coverBorderColor = 0xFFC59B5F.toInt(), lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawRosePetalVelvet(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val sheenR = maxOf(w, h) * 0.65f
            canvas.drawCircle(
                w * 0.5f, h * 0.38f, sheenR,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        w * 0.5f, h * 0.38f, sheenR,
                        intArrayOf(0x66881337, 0x224C0519, 0x00000000),
                        floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP,
                    )
                },
            )
        }
        ClipAtmosphericEffects.drawFallingPetals(
            canvas, w, h, scale, timeMs,
            petalColor = 0xFFE11D48.toInt(), highlightColor = 0xFFFDA4AF.toInt(), count = 20, speedMultiplier = 0.85f,
        )

        // Delicate gold corner filigree brackets (cardless open velvet frame)
        val m = 34f * scale
        val b = 42f * scale
        val goldP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFEAB308.toInt(); alpha = 180; style = Paint.Style.STROKE; strokeWidth = 2.2f * scale
        }
        canvas.drawLine(m, m, m + b, m, goldP); canvas.drawLine(m, m, m, m + b, goldP)
        canvas.drawLine(w - m, m, w - m - b, m, goldP); canvas.drawLine(w - m, m, w - m, m + b, goldP)
        canvas.drawLine(m, h - m, m + b, h - m, goldP); canvas.drawLine(m, h - m, m, h - m - b, goldP)
        canvas.drawLine(w - m, h - m, w - m - b, h - m, goldP); canvas.drawLine(w - m, h - m, w - m, h - m - b, goldP)

        val footY = h - m - 16f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w - m * 2.4f, scale, input,
            0xFFFFE4E6.toInt(), 0xFFFDA4AF.toInt(), typeface, textSizeSp = 24f,
            drawSideRules = true, ruleColor = 0xFFEAB308.toInt(), shadowColor = 0xCC1E030D.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("❦ VELVET ROMANCE ❦", w / 2f, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFECDD3.toInt(); alpha = 195; textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 32f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFF1F2.toInt(),
            coverFilter = ClipCoverFilter.ROMANTIC_SOFT, coverShape = ClipCoverShape.HEART,
            coverBorderColor = 0xFFFDA4AF.toInt(), coverBorderWidthDp = 3f,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            lyricTextShadowColor = 0xCC19020B.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawCandlelightDinner(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        ClipAtmosphericEffects.drawCandleGlowAndEmbers(canvas, w, h, scale, timeMs, 0xFFFFB74D.toInt(), emberCount = 20)

        // Two glowing tabletop pillar candles anchoring bottom corners
        val flickerL = sin(timeMs * 0.011).toFloat() * 3f * scale
        val flickerR = cos(timeMs * 0.013).toFloat() * 3f * scale
        drawPillarCandle(canvas, w * 0.11f, h * 0.90f, 22f * scale, 64f * scale, flickerL, scale)
        drawPillarCandle(canvas, w * 0.89f, h * 0.90f, 22f * scale, 52f * scale, flickerR, scale)

        // Subtle warm tablecloth horizon line & signature keepsake menu line
        val footY = h - 36f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.62f, scale, input,
            0xFFFFF3E0.toInt(), 0xFFFFB74D.toInt(), typeface, textSizeSp = 22f,
            drawSideRules = true, ruleColor = 0xAAFFB74D.toInt(), shadowColor = 0xDD140804.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("CANDLELIGHT // TABLE FOR TWO", w / 2f, footY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFCC80.toInt(); alpha = 190; textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(w * 0.08f, 38f * scale, w * 0.92f, footY - 34f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFF8E7.toInt(),
            coverFilter = ClipCoverFilter.SEPIA_WARM, coverShape = ClipCoverShape.ARCH,
            coverBorderColor = 0xFFFFCA7A.toInt(), lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            lyricTextShadowColor = 0xDD1A0B05.toInt(), forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawStarlightSerenade(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        ClipAtmosphericEffects.drawTwinklingStars(canvas, w, h, scale, timeMs, 0xFFE0E7FF.toInt(), count = 52, includeShootingStar = true)

        // Crescent moon upper-right corner
        val moonCx = w * 0.85f
        val moonCy = h * 0.12f
        val moonR = 28f * scale
        val moonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFEF3C7.toInt()
            setShadowLayer(18f * scale, 0f, 0f, 0xAAFEF08A.toInt())
        }
        val crescent = Path().apply {
            addCircle(moonCx, moonCy, moonR, Path.Direction.CW)
            op(
                Path().apply { addCircle(moonCx + moonR * 0.42f, moonCy - moonR * 0.22f, moonR * 0.84f, Path.Direction.CW) },
                Path.Op.DIFFERENCE,
            )
        }
        canvas.drawPath(crescent, moonPaint)

        // Soft distant hillside horizon curve
        val hill = Path().apply {
            moveTo(0f, h * 0.89f)
            quadTo(w * 0.35f, h * 0.84f, w * 0.68f, h * 0.88f)
            quadTo(w * 0.86f, h * 0.90f, w, h * 0.86f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        canvas.drawPath(hill, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x88090B1A.toInt() })

        val footY = h - 34f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.82f, scale, input,
            0xFFE0E7FF.toInt(), 0xFFA5B4FC.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0x88A5B4FC.toInt(), shadowColor = 0xCC060718.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("✦ UNDER THE SAME SKY ✦", w / 2f, footY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFC7D2FE.toInt(); textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(36f * scale, 38f * scale, w - 36f * scale, footY - 32f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFF8FAFC.toInt(),
            coverFilter = ClipCoverFilter.ROMANTIC_SOFT, coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFFC7D2FE.toInt(), lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            lyricTextShadowColor = 0xDD07081C.toInt(), forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawCherryBlossomSpring(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        // Ink sakura branch sweeping from top-left edge with 5-petal blossoms
        val branchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF4A2535.toInt(); style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeWidth = 6f * scale
        }
        val branch = Path().apply {
            moveTo(-10f, h * 0.14f)
            quadTo(w * 0.16f, h * 0.11f, w * 0.34f, h * 0.045f)
        }
        canvas.drawPath(branch, branchPaint)
        drawSakuraCluster(canvas, w * 0.11f, h * 0.12f, 18f * scale)
        drawSakuraCluster(canvas, w * 0.23f, h * 0.085f, 15f * scale)
        drawSakuraCluster(canvas, w * 0.33f, h * 0.052f, 13f * scale)

        ClipAtmosphericEffects.drawFallingPetals(
            canvas, w, h, scale, timeMs,
            petalColor = 0xFFF9A8D4.toInt(), highlightColor = 0xFFFCE7F3.toInt(), count = 22, speedMultiplier = 0.78f,
        )

        // Delicate ivory silk frame hairline + crimson woodblock seal + plum signature
        val pad = 30f * scale
        canvas.drawRoundRect(
            RectF(pad, pad, w - pad, h - pad), 18f * scale, 18f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x88FFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.8f * scale
            },
        )

        val footY = h - pad - 20f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w - pad * 2.4f, scale, input,
            0xFF501830.toInt(), 0xFFDB2777.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xAAEC4899.toInt(), shadowColor = 0x55FFFFFF,
        )
        if (!drewBrand) {
            canvas.drawText("✿ SAKURA SEASON ✿", w / 2f, footY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF9D174D.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(pad + 18f * scale, pad + 34f * scale, w - pad - 18f * scale, footY - 30f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF431328.toInt(),
            coverFilter = ClipCoverFilter.ROMANTIC_SOFT, coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFFFFFFFF.toInt(), coverBorderWidthDp = 3.2f,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            lyricTextShadowColor = 0x44FFFFFF, forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    private fun drawTinyHeart(canvas: Canvas, cx: Float, cy: Float, s: Float, color: Int) {
        val path = Path().apply {
            moveTo(cx, cy + s * 0.45f)
            cubicTo(cx - s * 0.9f, cy - s * 0.1f, cx - s * 0.5f, cy - s * 0.85f, cx, cy - s * 0.30f)
            cubicTo(cx + s * 0.5f, cy - s * 0.85f, cx + s * 0.9f, cy - s * 0.1f, cx, cy + s * 0.45f)
            close()
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    private fun drawPillarCandle(canvas: Canvas, cx: Float, bottomY: Float, cw: Float, ch: Float, sway: Float, scale: Float) {
        val body = RectF(cx - cw / 2f, bottomY - ch, cx + cw / 2f, bottomY)
        canvas.drawRoundRect(body, 5f * scale, 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(body.left, body.top, body.right, body.top, 0xFFFFE0B2.toInt(), 0xFFD7A86E.toInt(), Shader.TileMode.CLAMP)
        })
        val wickTop = body.top - 7f * scale
        canvas.drawLine(cx, body.top, cx, wickTop, Paint().apply { color = 0xFF3E2723.toInt(); strokeWidth = 2f * scale })
        val flame = Path().apply {
            moveTo(cx, wickTop)
            cubicTo(cx - 8f * scale, wickTop - 8f * scale, cx - 5f * scale + sway, wickTop - 18f * scale, cx + sway, wickTop - 24f * scale)
            cubicTo(cx + 5f * scale + sway, wickTop - 18f * scale, cx + 8f * scale, wickTop - 8f * scale, cx, wickTop)
            close()
        }
        canvas.drawPath(flame, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFCA28.toInt(); setShadowLayer(14f * scale, 0f, 0f, 0xFFFF9800.toInt())
        })
    }

    private fun drawSakuraCluster(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFBCFE8.toInt(); alpha = 230 }
        for (i in 0 until 5) {
            val a = i * (2.0 * PI / 5.0)
            val px = cx + cos(a).toFloat() * r * 0.52f
            val py = cy + sin(a).toFloat() * r * 0.52f
            canvas.drawCircle(px, py, r * 0.42f, petalPaint)
        }
        canvas.drawCircle(cx, cy, r * 0.24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDB2777.toInt() })
    }
}
