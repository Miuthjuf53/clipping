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
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.PI
import kotlin.math.cos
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
        val sheet = RectF(w * 0.06f, h * 0.055f, w * 0.94f, h * 0.945f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, sheet, 12f * scale, 7f * scale, 9f * scale, 0x442C141A)
        canvas.drawRoundRect(sheet, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.theme.surfaceColor
        })
        val innerGold = RectF(sheet.left + 12f * scale, sheet.top + 12f * scale, sheet.right - 12f * scale, sheet.bottom - 12f * scale)
        canvas.drawRoundRect(innerGold, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xAAC59B5F.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale
        })

        // Faint envelope flap V-crease + delicate ruled letter lines
        val creasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x268B5E3C; style = Paint.Style.STROKE; strokeWidth = 1.5f * scale
        }
        val flapPath = Path().apply {
            moveTo(innerGold.left, innerGold.top)
            lineTo(innerGold.centerX(), innerGold.top + 88f * scale)
            lineTo(innerGold.right, innerGold.top)
        }
        canvas.drawPath(flapPath, creasePaint)

        val ruleP = Paint().apply { color = 0x188B5E3C; strokeWidth = 1.1f * scale }
        var ry = innerGold.top + 140f * scale
        while (ry < innerGold.bottom - 95f * scale) {
            canvas.drawLine(innerGold.left + 20f * scale, ry, innerGold.right - 20f * scale, ry, ruleP)
            ry += 44f * scale
        }

        // Crimson embossed wax seal bottom-right with audio-reactive gold shimmer
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val sealR = (34f + 2.5f * reactive.beatPulse) * scale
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
        // Fast layered drop shadow beneath wax seal
        canvas.save()
        canvas.translate(3f * scale, 4f * scale)
        canvas.drawPath(waxRing, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x442E0810 })
        canvas.restore()
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, sealCx, sealCy, sealR * 1.45f, 0xFFC59B5F.toInt(),
            peakAlpha = (44 + 48 * reactive.beatPulse).toInt().coerceIn(32, 100),
        )
        canvas.drawPath(waxRing, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = crimson })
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

        val inner = RectF(innerGold.left + 18f * scale, innerGold.top + 30f * scale, innerGold.right - 18f * scale, sealCy - 36f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF3A1A21.toInt(),
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            coverShape = ClipCoverShape.STAMP,
            coverFilter = ClipCoverFilter.ROMANTIC_SOFT,
            coverBorderColor = 0xFFC59B5F.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
            coverRotationDeg = 5f,
            coverTiltYDeg = -10f,
            foregroundOverlay = { fg ->
                if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
                    ClipAtmosphericEffects.drawBokehHearts(
                        fg, w, h, scale, timeMs, 0xFFD9778A.toInt(), count = 8,
                        audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                    )
                }
            },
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
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val sheenR = maxOf(w, h) * (0.65f + 0.07f * reactive.energy)
            val coreA = (0x64 + (0x2E * reactive.energy).toInt()).coerceIn(0x50, 0xA0)
            canvas.drawCircle(
                w * 0.5f, h * 0.38f, sheenR,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        w * 0.5f, h * 0.38f, sheenR,
                        intArrayOf((coreA shl 24) or 0x00881337, 0x224C0519, 0x00000000),
                        floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP,
                    )
                },
            )
        }

        val m = 34f * scale
        val b = 42f * scale
        val goldP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFEAB308.toInt(); alpha = (170 + 60 * reactive.beatPulse).toInt().coerceIn(150, 240)
            style = Paint.Style.STROKE; strokeWidth = 2.2f * scale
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

        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 30f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFFF1F2.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            coverOnRight = true,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            coverShape = ClipCoverShape.HEART,
            coverFilter = ClipCoverFilter.ROMANTIC_SOFT,
            coverBorderColor = 0xFFFDA4AF.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            coverTiltYDeg = 0f,
            lyricTextShadowColor = 0xCC19020B.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawFallingPetals(
                    fg, w, h, scale, timeMs,
                    petalColor = 0xFFE11D48.toInt(), highlightColor = 0xFFFDA4AF.toInt(), count = 18, speedMultiplier = 0.85f,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 75)
            },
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
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val flickerL = sin(timeMs * 0.011).toFloat() * (3f + 2f * reactive.energy) * scale
        val flickerR = cos(timeMs * 0.013).toFloat() * (3f + 2f * reactive.energy) * scale
        drawPillarCandle(canvas, w * 0.11f, h * 0.90f, 22f * scale, 64f * scale, flickerL, scale, flameScale = 1f + 0.18f * reactive.energy)
        drawPillarCandle(canvas, w * 0.89f, h * 0.90f, 22f * scale, 52f * scale, flickerR, scale, flameScale = 1f + 0.18f * reactive.energy)

        val footY = h - 34f * scale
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

        val inner = RectF(w * 0.08f, 36f * scale, w * 0.92f, footY - 32f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFFF8E7.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            coverShape = ClipCoverShape.ARCH,
            coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = 0xFFFFCA7A.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricTextShadowColor = 0xDD1A0B05.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawCandleGlowAndEmbers(
                    fg, w, h, scale, timeMs, 0xFFFFB74D.toInt(), emberCount = 18,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 95)
            },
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
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (moonDx, moonDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 4f)
        val moonCx = w * 0.14f + moonDx
        val moonCy = h * 0.11f + moonDy
        val moonR = 26f * scale
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, moonCx, moonCy, moonR * (2.3f + 0.45f * reactive.energy), 0xFFFEF08A.toInt(),
            peakAlpha = (68 + 52 * reactive.beatPulse).toInt().coerceIn(50, 128),
        )
        val crescent = Path().apply {
            addCircle(moonCx, moonCy, moonR, Path.Direction.CW)
            op(
                Path().apply { addCircle(moonCx + moonR * 0.42f, moonCy - moonR * 0.22f, moonR * 0.84f, Path.Direction.CW) },
                Path.Op.DIFFERENCE,
            )
        }
        canvas.drawPath(crescent, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFEF3C7.toInt() })

        val (hillDx, _) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.35f, scale, 7f)
        val hill = Path().apply {
            moveTo(0f, h * 0.89f)
            quadTo(w * 0.35f + hillDx, h * 0.84f, w * 0.68f + hillDx * 0.5f, h * 0.88f)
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

        val inner = RectF(34f * scale, 46f * scale, w - 34f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.PERSPECTIVE_HORIZON_SCROLL,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            coverShape = ClipCoverShape.CIRCLE,
            coverFilter = ClipCoverFilter.ROMANTIC_SOFT,
            coverBorderColor = 0xFFC7D2FE.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverRotationDeg = 0f,
            coverTiltYDeg = -12f,
            lyricAlign = Paint.Align.CENTER,
            lyricTextShadowColor = 0xDD07081C.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawTwinklingStars(
                    fg, w, h * 0.86f, scale, timeMs, 0xFFE0E7FF.toInt(), count = 48, includeShootingStar = true,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
            },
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

        val pad = 30f * scale
        canvas.drawRoundRect(
            RectF(pad, pad, w - pad, h - pad), 18f * scale, 18f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x88FFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.8f * scale
            },
        )

        val darkBg = ClipRenderPrimitives.isBackgroundDark(input)
        val footY = h - pad - 20f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w - pad * 2.4f, scale, input,
            if (darkBg) 0xFFF8FAFC.toInt() else 0xFF501830.toInt(),
            if (darkBg) 0xFFF472B6.toInt() else 0xFFDB2777.toInt(),
            typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xAAEC4899.toInt(),
            shadowColor = if (darkBg) 0xAA000000.toInt() else 0x55FFFFFF,
        )
        if (!drewBrand) {
            canvas.drawText("✿ SAKURA SEASON ✿", w / 2f, footY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (darkBg) 0xFFFBCFE8.toInt() else 0xFF9D174D.toInt()
                textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(pad + 18f * scale, pad + 34f * scale, w - pad - 18f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = if (darkBg) 0xFFF8FAFC.toInt() else 0xFF431328.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            coverOnRight = true,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            coverShape = ClipCoverShape.CIRCLE,
            coverFilter = ClipCoverFilter.ROMANTIC_SOFT,
            coverBorderColor = 0xFFFFFFFF.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverTiltYDeg = 8f,
            coverRotationDeg = 3f,
            lyricTextShadowColor = if (darkBg) 0xCC000000.toInt() else 0x44FFFFFF,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawFallingPetals(
                    fg, w, h, scale, timeMs,
                    petalColor = 0xFFF9A8D4.toInt(), highlightColor = 0xFFFCE7F3.toInt(), count = 20, speedMultiplier = 0.78f,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
            },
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

    private fun drawPillarCandle(canvas: Canvas, cx: Float, bottomY: Float, cw: Float, ch: Float, sway: Float, scale: Float, flameScale: Float = 1f) {
        val body = RectF(cx - cw / 2f, bottomY - ch, cx + cw / 2f, bottomY)
        canvas.drawRoundRect(body, 5f * scale, 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(body.left, body.top, body.right, body.top, 0xFFFFE0B2.toInt(), 0xFFD7A86E.toInt(), Shader.TileMode.CLAMP)
        })
        val wickTop = body.top - 7f * scale
        canvas.drawLine(cx, body.top, cx, wickTop, Paint().apply { color = 0xFF3E2723.toInt(); strokeWidth = 2f * scale })
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, cx + sway * 0.6f, wickTop - 12f * scale * flameScale, 26f * scale * flameScale, 0xFFFF9800.toInt(),
            peakAlpha = (95 + 35 * (flameScale - 1f).coerceAtLeast(0f)).toInt().coerceIn(80, 145),
        )
        val flame = Path().apply {
            moveTo(cx, wickTop)
            cubicTo(cx - 8f * scale * flameScale, wickTop - 8f * scale * flameScale, cx - 5f * scale * flameScale + sway, wickTop - 18f * scale * flameScale, cx + sway, wickTop - 24f * scale * flameScale)
            cubicTo(cx + 5f * scale * flameScale + sway, wickTop - 18f * scale * flameScale, cx + 8f * scale * flameScale, wickTop - 8f * scale * flameScale, cx, wickTop)
            close()
        }
        canvas.drawPath(flame, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFCA28.toInt() })
        canvas.drawCircle(cx + sway * 0.35f, wickTop - 9f * scale * flameScale, 3.2f * scale * flameScale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFF8E1.toInt(); alpha = 215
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
