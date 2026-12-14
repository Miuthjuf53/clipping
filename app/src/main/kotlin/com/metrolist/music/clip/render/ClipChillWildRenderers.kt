package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.min
import kotlin.math.sin

internal object ClipChillWildRenderers {

    fun drawAuroraBorealis(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val ridge = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.89f)
            lineTo(w * 0.18f, h * 0.82f)
            lineTo(w * 0.36f, h * 0.88f)
            lineTo(w * 0.56f, h * 0.81f)
            lineTo(w * 0.78f, h * 0.87f)
            lineTo(w * 0.92f, h * 0.83f)
            lineTo(w, h * 0.88f)
            lineTo(w, h); close()
        }
        canvas.drawPath(ridge, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAA040B16.toInt() })

        val footY = h - 32f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.84f, scale, input,
            0xFFCCFBF1.toInt(), 0xFF2DD4BF.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFF5EEAD4.toInt(), shadowColor = 0xCC030712.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("68°N // POLAR LIGHTS", w / 2f, footY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF5EEAD4.toInt(); textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(34f * scale, 34f * scale, w - 34f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF0FDFA.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFF5EEAD4.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricTextShadowColor = 0xCC040914.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawTwinklingStars(
                    fg, w, h * 0.75f, scale, timeMs, 0xFFE2E8F0.toInt(), count = 32, includeShootingStar = false,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
                ClipAtmosphericEffects.drawAuroraWaves(
                    fg, w, h, scale, timeMs, 0xFF2DD4BF.toInt(), 0xFFA855F7.toInt(),
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawGoldenHourDream(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val footY = h - 34f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.84f, scale, input,
            0xFFFFFBEB.toInt(), 0xFFF59E0B.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFFFEF3C7.toInt(), shadowColor = 0x9978350F.toInt(),
        )
        if (!drewBrand) {
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas, "☀ GOLDEN HOUR // 6:48 PM", w / 2f, footY + 5f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFEF3C7.toInt(); textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
                },
                shadowColor = 0x8878350F.toInt(), dxPx = 0f, dyPx = 2f * scale,
            )
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(34f * scale, 36f * scale, w - 34f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            coverShape = ClipCoverShape.ARCH,
            coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = 0xFFFEF3C7.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverRotationDeg = 4f,
            coverTiltYDeg = -10f,
            lyricTextShadowColor = 0xAA78350F.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawSunflareAndDust(
                    fg, w, h, scale, timeMs, 0xFFFDE68A.toInt(),
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
                ClipDepth3dEffects.drawAnamorphicLensFlare(
                    fg, w * 0.62f, h * 0.30f, w * (0.28f + 0.14f * reactive.energy), 0xFFFDE68A.toInt(),
                    intensity = (0.45f + 0.5f * reactive.beatPulse).coerceIn(0.3f, 1.0f), scale = scale,
                )
            },
        )
    }

    fun drawDiscoMirrorBall(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val ballR = (34f + 3f * reactive.beatPulse) * scale
        val ballCx = w * 0.5f
        val ballCy = 46f * scale
        canvas.drawLine(ballCx, 0f, ballCx, ballCy - ballR, Paint().apply { color = 0xFFCBD5E1.toInt(); strokeWidth = 2.5f * scale })
        canvas.drawCircle(ballCx, ballCy, ballR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                ballCx - ballR * 0.3f, ballCy - ballR * 0.3f, ballR * 1.4f,
                intArrayOf(Color.WHITE, 0xFF94A3B8.toInt(), 0xFF334155.toInt()),
                null, Shader.TileMode.CLAMP,
            )
        })
        val facetSpin = ((timeMs / 80L) % 6L).toInt()
        val tileP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        for (row in -2..2) {
            for (col in -2..2) {
                val fx = ballCx + col * 10f * scale
                val fy = ballCy + row * 10f * scale
                if ((fx - ballCx) * (fx - ballCx) + (fy - ballCy) * (fy - ballCy) <= (ballR * 0.82f) * (ballR * 0.82f)) {
                    tileP.alpha = if ((row + col + facetSpin) % 3 == 0) (210 + 45 * reactive.beatPulse).toInt().coerceAtMost(255) else 95
                    canvas.drawRect(fx - 3f * scale, fy - 3f * scale, fx + 3f * scale, fy + 3f * scale, tileP)
                }
            }
        }

        val footY = h - 34f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.84f, scale, input,
            Color.WHITE, 0xFFE879F9.toInt(), typeface, textSizeSp = 24f,
            drawSideRules = true, ruleColor = 0xFF38BDF8.toInt(), shadowColor = 0xFFE879F9.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("✦ STUDIO DISCO // 124 BPM ✦", w / 2f, footY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFF0ABFC.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(32f * scale, ballCy + ballR + 12f * scale, w - 32f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFFE879F9.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricTextShadowColor = 0xCC0C0318.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawDiscoRaysAndSparkles(
                    fg, w, h, scale, timeMs, primaryColor = 0xFFE879F9.toInt(), accentColor = 0xFF38BDF8.toInt(),
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
            },
        )
    }

    fun drawChalkboardCafe(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val smudgeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x0FFFFFFF; strokeWidth = 22f * scale; strokeCap = Paint.Cap.ROUND }
        canvas.drawLine(w * 0.14f, h * 0.25f, w * 0.44f, h * 0.18f, smudgeP)
        canvas.drawLine(w * 0.56f, h * 0.72f, w * 0.88f, h * 0.65f, smudgeP)

        val frameW = 24f * scale
        val board = RectF(frameW, frameW, w - frameW, h - frameW)
        canvas.drawRect(board, Paint().apply {
            color = 0xFF784B2A.toInt(); style = Paint.Style.STROKE; strokeWidth = frameW * 1.4f
        })
        canvas.drawRect(
            RectF(board.left + 14f * scale, board.top + 14f * scale, board.right - 14f * scale, board.bottom - 14f * scale),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x88E2E8F0.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale
                pathEffect = DashPathEffect(floatArrayOf(10f * scale, 6f * scale), 0f)
            },
        )

        val ledgeY = board.bottom - 34f * scale
        canvas.drawRoundRect(RectF(board.left + 32f * scale, ledgeY + 14f * scale, board.left + 64f * scale, ledgeY + 22f * scale), 3f * scale, 3f * scale, Paint().apply { color = 0xFFF8FAFC.toInt() })
        canvas.drawRoundRect(RectF(board.left + 72f * scale, ledgeY + 14f * scale, board.left + 98f * scale, ledgeY + 22f * scale), 3f * scale, 3f * scale, Paint().apply { color = 0xFFFDE047.toInt() })

        // Chalk soundwave doodle & reactive notes along chalkboard lower edge
        val chalkWave = Path()
        val waveLeft = board.left + 120f * scale
        val waveRight = board.right - 36f * scale
        val waveY = ledgeY + 18f * scale
        for (i in 0..24) {
            val f = i / 24f
            val px = waveLeft + (waveRight - waveLeft) * f
            val amp = (2.5f + 8.5f * reactive.energy) * sin(f * 14f + timeMs * 0.005f).toFloat() * scale
            if (i == 0) chalkWave.moveTo(px, waveY + amp) else chalkWave.lineTo(px, waveY + amp)
        }
        canvas.drawPath(chalkWave, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x99F8FAFC.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale
        })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, board.centerX(), ledgeY - 4f * scale, board.width() - 48f * scale, scale, input,
            0xFFF8FAFC.toInt(), 0xFFFDE047.toInt(), typeface, textSizeSp = 23f, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("☕ TODAY'S SPECIAL • ACOUSTIC", board.centerX(), ledgeY + 2f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFDE047.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(board.left + 22f * scale, board.top + 24f * scale, board.right - 22f * scale, ledgeY - 26f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES,
            coverOnRight = false,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CHALK_HANDWRITTEN,
            coverShape = ClipCoverShape.STAMP,
            coverBorderColor = 0xFFFEF9C3.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            coverTiltYDeg = 8f,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, 0xFFFEF9C3.toInt(), count = 12,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawGalaxyNebula(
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
            val nebR = maxOf(w, h) * (0.62f + 0.08f * reactive.bass)
            val nebCoreA = (0x52 + (0x38 * reactive.energy).toInt()).coerceIn(0x40, 0x98)
            canvas.drawCircle(
                w * 0.30f, h * 0.34f, nebR,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(w * 0.30f, h * 0.34f, nebR, intArrayOf((nebCoreA shl 24) or 0x00C026D3, 0x224F46E5, 0x00000000), null, Shader.TileMode.CLAMP)
                },
            )
            val cyanA = (0x40 + (0x34 * reactive.treble).toInt()).coerceIn(0x30, 0x82)
            canvas.drawCircle(
                w * 0.72f, h * 0.66f, nebR * 0.85f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(w * 0.72f, h * 0.66f, nebR * 0.85f, intArrayOf((cyanA shl 24) or 0x0006B6D4, 0x00000000), null, Shader.TileMode.CLAMP)
                },
            )
        }

        val save = canvas.save()
        canvas.rotate(-18f, w * 0.5f, h * 0.5f)
        canvas.drawOval(
            RectF(w * 0.08f, h * 0.34f, w * 0.92f, h * 0.66f),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF38BDF8.toInt()
                alpha = (46 + 48 * reactive.beatPulse).toInt().coerceIn(36, 110)
                style = Paint.Style.STROKE
                strokeWidth = 2.2f * scale
            },
        )
        canvas.restoreToCount(save)

        val footY = h - 34f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.84f, scale, input,
            0xFFF0ABFC.toInt(), 0xFF38BDF8.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFF818CF8.toInt(), shadowColor = 0xCC02030A.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("SECTOR M-42 // DEEP NEBULA", w / 2f, footY + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF67E8F9.toInt(); textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(34f * scale, 36f * scale, w - 34f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.PERSPECTIVE_HORIZON_SCROLL,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFF38BDF8.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverTiltYDeg = 0f,
            lyricAlign = Paint.Align.CENTER,
            lyricTextShadowColor = 0xCC040314.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawTwinklingStars(
                    fg, w, h, scale, timeMs, Color.WHITE, count = 52, includeShootingStar = true,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
            },
        )
    }

    fun drawCyberBillboardTokyo(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val signW = 36f * scale
        val leftSign = RectF(16f * scale, h * 0.14f, 16f * scale + signW, h * 0.78f)
        val rightSign = RectF(w - 16f * scale - signW, h * 0.18f, w - 16f * scale, h * 0.82f)
        canvas.drawRoundRect(leftSign, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC090D16.toInt() })
        canvas.drawRoundRect(leftSign, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFF006E.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.4f * scale
        })
        canvas.drawRoundRect(rightSign, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC090D16.toInt() })
        canvas.drawRoundRect(rightSign, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00F5D4.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.4f * scale
        })

        val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 18f * scale; textAlign = Paint.Align.CENTER; this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val glyphsL = listOf("音", "楽", "夜", "光", "響", "夢")
        val glyphsR = listOf("シ", "ブ", "ヤ", "電", "脳", "波")
        glyphsL.forEachIndexed { idx, ch ->
            glyphPaint.color = if ((idx + (timeMs / 350L).toInt()) % 3 == 0) 0xFFFFBE0B.toInt() else 0xFFFF006E.toInt()
            canvas.drawText(ch, leftSign.centerX(), leftSign.top + 38f * scale + idx * 46f * scale, glyphPaint)
        }
        glyphsR.forEachIndexed { idx, ch ->
            glyphPaint.color = if ((idx + (timeMs / 420L).toInt()) % 3 == 0) Color.WHITE else 0xFF00F5D4.toInt()
            canvas.drawText(ch, rightSign.centerX(), rightSign.top + 38f * scale + idx * 46f * scale, glyphPaint)
        }

        val topMarq = RectF(leftSign.right + 16f * scale, 26f * scale, rightSign.left - 16f * scale, 78f * scale)
        canvas.drawRoundRect(topMarq, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xD80A0F1E.toInt() })
        canvas.drawRoundRect(topMarq, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00F5D4.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale
        })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, topMarq.centerX(), topMarq.centerY(), topMarq.width() - 24f * scale, scale, input,
            Color.WHITE, 0xFFFF006E.toInt(), typeface, textSizeSp = 22f, circularLogo = false,
            shadowColor = 0xFF00F5D4.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("SHIBUYA // 2099 LIVE", topMarq.centerX(), topMarq.centerY() + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF00F5D4.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(leftSign.right + 12f * scale, topMarq.bottom + 14f * scale, rightSign.left - 12f * scale, h - 28f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.VERTICAL_TOKYO_NEON,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.VHS_CHROMATIC,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = 0xFFFF006E.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricTextShadowColor = 0xCC04060D.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawRainStreaksAndDroplets(
                    fg, w, h, scale, timeMs, 0xFF38BDF8.toInt(), count = 24, drawGlassBeads = false,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
            },
        )
    }

    fun drawEmbroideredDenim(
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
            val twillP = Paint().apply {
                color = 0x1693C5FD
                alpha = (22 + 18 * reactive.energy).toInt().coerceIn(18, 48)
                strokeWidth = 2.4f * scale
            }
            var offset = -h
            val step = 18f * scale
            while (offset < w + h) {
                canvas.drawLine(offset, 0f, offset + h * 0.65f, h, twillP)
                offset += step
            }
        }

        val seam = 26f * scale
        val stitchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF59E0B.toInt()
            alpha = (205 + 50 * reactive.beatPulse).toInt().coerceIn(190, 255)
            style = Paint.Style.STROKE; strokeWidth = 2.6f * scale
            pathEffect = DashPathEffect(floatArrayOf(12f * scale, 7f * scale), 0f)
        }
        canvas.drawRoundRect(RectF(seam, seam, w - seam, h - seam), 20f * scale, 20f * scale, stitchPaint)
        canvas.drawRoundRect(RectF(seam + 8f * scale, seam + 8f * scale, w - seam - 8f * scale, h - seam - 8f * scale), 16f * scale, 16f * scale, stitchPaint)

        val rivetP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD97706.toInt() }
        val rivetRing = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFDE68A.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale }
        val corners = listOf(seam + 20f * scale to seam + 20f * scale, w - seam - 20f * scale to seam + 20f * scale, seam + 20f * scale to h - seam - 20f * scale, w - seam - 20f * scale to h - seam - 20f * scale)
        corners.forEach { (rx, ry) ->
            canvas.drawCircle(rx, ry, (7f + 1.2f * reactive.beatPulse) * scale, rivetP)
            canvas.drawCircle(rx, ry, 4f * scale, rivetRing)
        }

        val patchW = min(w * 0.62f, 360f * scale)
        val patchH = 48f * scale
        val patchRect = RectF(w / 2f - patchW / 2f, h - seam - patchH - 12f * scale, w / 2f + patchW / 2f, h - seam - 12f * scale)
        canvas.drawRoundRect(patchRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFB45309.toInt() })
        canvas.drawRoundRect(
            RectF(patchRect.left + 4f * scale, patchRect.top + 4f * scale, patchRect.right - 4f * scale, patchRect.bottom - 4f * scale),
            6f * scale, 6f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFDE68A.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale
                pathEffect = DashPathEffect(floatArrayOf(6f * scale, 4f * scale), 0f)
            },
        )
        // Stitched thread soundwave accents flanking the leather patch
        val threadP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFBBF24.toInt(); strokeWidth = 2.4f * scale; strokeCap = Paint.Cap.ROUND
        }
        val midY = patchRect.centerY()
        for (i in 0 until 6) {
            val barH = (5f + 12f * reactive.band(i)) * scale
            val lx = patchRect.left - 14f * scale - i * 8f * scale
            val rx = patchRect.right + 14f * scale + i * 8f * scale
            if (lx > seam + 26f * scale) canvas.drawLine(lx, midY - barH, lx, midY + barH, threadP)
            if (rx < w - seam - 26f * scale) canvas.drawLine(rx, midY - barH, rx, midY + barH, threadP)
        }
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, patchRect.centerX(), patchRect.centerY(), patchRect.width() - 24f * scale, scale, input,
            0xFFFFFBEB.toInt(), 0xFFFDE68A.toInt(), typeface, textSizeSp = 21f,
            logoFilter = ClipCoverFilter.SEPIA_WARM, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("LOT 501 // SELVEDGE", patchRect.centerX(), patchRect.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFEF3C7.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(seam + 20f * scale, seam + 20f * scale, w - seam - 20f * scale, patchRect.top - 16f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFEF3C7.toInt(),
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            coverOnRight = true,
            coverShape = ClipCoverShape.STAMP,
            coverBorderColor = 0xFFF59E0B.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            coverTiltYDeg = 8f,
            coverRotationDeg = -3f,
            lyricTextShadowColor = 0xCC0F172A.toInt(),
        )
    }
}
