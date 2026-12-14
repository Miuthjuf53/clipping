package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.min
import kotlin.math.sin

internal object ClipPrintTechRenderers {

    fun drawBlueprint(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (px, py) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.5f, scale, 8f)
        val minorPaint = Paint().apply { color = 0x1AFFFFFF; strokeWidth = 1f }
        val majorPaint = Paint().apply { color = 0x3AFFFFFF; strokeWidth = 1.6f * scale }
        val step = 32f * scale
        var gx = 0f; var col = 0
        while (gx < w) { canvas.drawLine(gx, 0f, gx, h, if (col % 4 == 0) majorPaint else minorPaint); gx += step; col++ }
        var gy = 0f; var row = 0
        while (gy < h) { canvas.drawLine(0f, gy, w, gy, if (row % 4 == 0) majorPaint else minorPaint); gy += step; row++ }

        val compassP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x447DD3FC; style = Paint.Style.STROKE; strokeWidth = (2f + 0.8f * reactive.beatPulse) * scale
            pathEffect = DashPathEffect(floatArrayOf(12f * scale, 6f * scale), (timeMs / 25f))
        }
        val compCx = w * 0.18f + px; val compCy = h * 0.22f + py
        val compR = min(w, h) * (0.28f + 0.025f * reactive.bass)
        canvas.drawCircle(compCx, compCy, compR, compassP)
        canvas.drawCircle(compCx, compCy, compR * 0.62f, Paint(compassP).apply { alpha = 45 })

        val sheet = RectF(22f * scale, 22f * scale, w - 22f * scale, h - 22f * scale)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xEEFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale }
        canvas.drawRect(sheet, linePaint)
        canvas.drawRect(RectF(sheet.left + 8f * scale, sheet.top + 8f * scale, sheet.right - 8f * scale, sheet.bottom - 8f * scale), Paint(linePaint).apply { strokeWidth = 1.2f * scale; alpha = 150 })
        // Engineering audio telemetry trace at bottom-left sheet margin
        for (i in 0 until 10) {
            val bx = sheet.left + 22f * scale + i * 11f * scale
            val bh = (6f + 22f * reactive.band(i * 2)) * scale
            canvas.drawLine(bx, sheet.bottom - 20f * scale, bx, sheet.bottom - 20f * scale - bh, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x997DD3FC.toInt(); strokeWidth = 3f * scale })
        }

        val tbW = min(sheet.width() * 0.68f, 480f * scale)
        val tbH = 56f * scale
        val tb = RectF(sheet.right - 8f * scale - tbW, sheet.bottom - 8f * scale - tbH, sheet.right - 8f * scale, sheet.bottom - 8f * scale)
        canvas.drawRect(tb, Paint().apply { color = 0xDD0A2E54.toInt() })
        canvas.drawRect(tb, linePaint)
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, tb.centerX(), tb.centerY(), tb.width() - 24f * scale, scale, input,
            Color.WHITE, 0xFF7DD3FC.toInt(), typeface, textSizeSp = 21f, logoFilter = ClipCoverFilter.CYAN_BLUEPRINT, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("DWG NO. A-101 // SCALE 1:1", tb.centerX(), tb.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFBAE6FD.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER })
        }

        val inner = RectF(sheet.left + 20f * scale, sheet.top + 28f * scale, sheet.right - 20f * scale, tb.top - 12f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.TERMINAL_LOG_STREAM,
            coverShape = ClipCoverShape.HEXAGON,
            coverFilter = ClipCoverFilter.CYAN_BLUEPRINT,
            coverBorderColor = 0xFF7DD3FC.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            coverTiltYDeg = 0f,
            foregroundOverlay = { c ->
                val dashP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x557DD3FC; strokeWidth = 1.4f * scale; pathEffect = DashPathEffect(floatArrayOf(8f * scale, 6f * scale), 0f) }
                c.drawLine(sheet.left + 24f * scale, sheet.top + 28f * scale, sheet.right - 24f * scale, sheet.top + 28f * scale, dashP)
            },
        )
    }

    fun drawChatApp(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val phone = RectF(w * 0.055f, h * 0.05f, w * 0.945f, h * 0.95f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, phone, 32f * scale, 6f * scale, 10f * scale, 0x3A000000)
        canvas.drawRoundRect(phone, 32f * scale, 32f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.theme.surfaceColor })
        ClipDepth3dEffects.drawBeveledMetallicFrame(canvas, phone, 32f * scale, scale, primaryRgb = 0xCBD5E1, accentRgb = 0xFFFFFF, alphaScale = 0.75f)

        val topBarH = 76f * scale
        val save = canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(phone, 32f * scale, 32f * scale, Path.Direction.CW) })
        canvas.drawRect(phone.left, phone.top, phone.right, phone.top + topBarH, Paint().apply { color = Color.WHITE })
        canvas.drawLine(phone.left, phone.top + topBarH, phone.right, phone.top + topBarH, Paint().apply { color = 0xFFE2E8F0.toInt(); strokeWidth = 1.8f * scale })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, phone.left + 22f * scale, phone.top + topBarH * 0.40f, phone.width() - 96f * scale,
            scale, input, 0xFF0F172A.toInt(), input.effectiveAccentColor, typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
        )
        if (!drewBrand) {
            canvas.drawText("Lyric Thread", phone.left + 24f * scale, phone.top + 38f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0F172A.toInt(); textSize = 22f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD) })
        }
        // Live voice-message waveform bars on top bar right
        for (v in 0..4) {
            val vh = (6f + 16f * reactive.band(v * 3)) * scale
            val vx = phone.right - 56f * scale + v * 7f * scale
            canvas.drawRoundRect(RectF(vx, phone.top + topBarH * 0.5f - vh * 0.5f, vx + 4f * scale, phone.top + topBarH * 0.5f + vh * 0.5f), 2f * scale, 2f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor })
        }
        canvas.drawCircle(phone.left + 28f * scale, phone.top + topBarH - 16f * scale, (5f + 1.2f * reactive.beatPulse) * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF22C55E.toInt() })
        canvas.drawText("Active now • Listening together", phone.left + 40f * scale, phone.top + topBarH - 11f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF64748B.toInt(); textSize = 15f * scale; this.typeface = typeface })

        val compRect = RectF(phone.left + 18f * scale, phone.bottom - 52f * scale, phone.right - 18f * scale, phone.bottom - 14f * scale)
        val typingRect = RectF(phone.left + 22f * scale, compRect.top - 32f * scale, phone.left + 88f * scale, compRect.top - 8f * scale)
        canvas.drawRoundRect(typingRect, 13f * scale, 13f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE2E8F0.toInt() })
        for (d in 0..2) {
            val bounce = (sin(timeMs * 0.008 - d * 0.9).toFloat().coerceAtLeast(0f) * 4f + 2f * reactive.beatPulse) * scale
            canvas.drawCircle(typingRect.left + 19f * scale + d * 14f * scale, typingRect.centerY() - bounce, 3.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF64748B.toInt() })
        }
        canvas.drawRoundRect(compRect, 20f * scale, 20f * scale, Paint().apply { color = Color.WHITE })
        canvas.drawRoundRect(compRect, 20f * scale, 20f * scale, Paint().apply { color = 0xFFD8DEE9.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.5f * scale })
        canvas.drawText("Message...", compRect.left + 18f * scale, compRect.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF94A3B8.toInt(); textSize = 17f * scale; this.typeface = typeface })
        canvas.drawCircle(compRect.right - 20f * scale, compRect.centerY(), (14f + 1.5f * reactive.beatPulse) * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor })
        canvas.restoreToCount(save)

        val inner = RectF(phone.left + 18f * scale, phone.top + topBarH + 10f * scale, phone.right - 18f * scale, typingRect.top - 8f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF0F172A.toInt(),
            lyricPresentation = ClipLyricPresentation.CHAT_CONVERSATION_STACK,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CHAT_BUBBLE,
            coverShape = ClipCoverShape.CIRCLE,
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
        )
    }

    fun drawSplitFlap(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val board = RectF(w * 0.045f, h * 0.055f, w * 0.955f, h * 0.945f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, board, 16f * scale, 6f * scale, 10f * scale, 0x55000000)
        canvas.drawRoundRect(board, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF15181E.toInt() })
        ClipDepth3dEffects.drawBeveledMetallicFrame(canvas, board, 16f * scale, scale, primaryRgb = 0x3F4654, accentRgb = 0x94A3B8, alphaScale = 0.78f)

        val hdrRect = RectF(board.left + 14f * scale, board.top + 14f * scale, board.right - 14f * scale, board.top + 62f * scale)
        canvas.drawRoundRect(hdrRect, 8f * scale, 8f * scale, Paint().apply { color = 0xFF0D0F13.toInt() })
        canvas.drawLine(hdrRect.left + 4f * scale, hdrRect.centerY(), hdrRect.right - 4f * scale, hdrRect.centerY(), Paint().apply { color = 0x55000000; strokeWidth = 1.5f * scale })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, hdrRect.left + 14f * scale, hdrRect.centerY(), hdrRect.width() * 0.56f, scale, input,
            0xFFFFD166.toInt(), 0xFFFFD166.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("DEPARTURES", hdrRect.left + 16f * scale, hdrRect.centerY() + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFD166.toInt(); textSize = 20f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD) })
        }
        val blink = ((timeMs / 650L) % 2L) == 0L || reactive.beatPulse > 0.5f
        val ledCol = if (blink) 0xFF22C55E.toInt() else 0xFFFFD166.toInt()
        ClipDepth3dEffects.drawFastGlowOrb(canvas, hdrRect.right - 120f * scale, hdrRect.centerY(), (12f + 5f * reactive.beatPulse) * scale, ledCol, peakAlpha = 125)
        canvas.drawCircle(hdrRect.right - 120f * scale, hdrRect.centerY(), 4.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ledCol })
        canvas.drawText(if (blink) "BOARDING" else "GATE A12", hdrRect.right - 14f * scale, hdrRect.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ledCol; textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(board.left + 18f * scale, hdrRect.bottom + 12f * scale, board.right - 18f * scale, board.bottom - 18f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF3F4F6.toInt(),
            lyricPresentation = ClipLyricPresentation.SPLIT_FLAP_BOARD_GRID,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SPLIT_FLAP_TILES,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawTerminalHacker(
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
            val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF00FF66.toInt(); textSize = 18f * scale; this.typeface = typeface }
            val glyphs = listOf("0", "1", "λ", "§", ">", "$", "#")
            val cols = 14
            val stepX = w / cols
            for (c in 0 until cols) {
                val base = ((timeMs / (88L - (c % 3) * 14L) + c * 7) % 18).toInt()
                for (t in 0..2) {
                    glyphPaint.alpha = (54 - t * 15 + (reactive.beatPulse * 24).toInt()).coerceIn(14, 96)
                    canvas.drawText(glyphs[(c + base + t) % glyphs.size], stepX * c + 10f * scale, (((base - t + 18) % 18) / 18f) * h, glyphPaint)
                }
            }
        }

        val term = RectF(w * 0.05f, h * 0.055f, w * 0.95f, h * 0.945f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, term, 14f * scale, 6f * scale, 10f * scale, 0x55000000)
        canvas.drawRoundRect(term, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.theme.surfaceColor })
        ClipDepth3dEffects.drawFastNeonPath(canvas, Path().apply { addRoundRect(term, 14f * scale, 14f * scale, Path.Direction.CW) }, input.theme.borderColor, 2.2f * scale, glowIntensity = 0.55f + 0.4f * reactive.energy)

        val barH = 44f * scale
        canvas.drawRect(term.left + 2f * scale, term.top + 2f * scale, term.right - 2f * scale, term.top + barH, Paint().apply { color = 0xFF0A140D.toInt() })
        canvas.drawCircle(term.left + 22f * scale, term.top + barH / 2f, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF5F56.toInt() })
        canvas.drawCircle(term.left + 42f * scale, term.top + barH / 2f, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFBD2E.toInt() })
        canvas.drawCircle(term.left + 62f * scale, term.top + barH / 2f, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF27C93F.toInt() })

        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(canvas, logo, RectF(term.right - 40f * scale, term.top + 9f * scale, term.right - 14f * scale, term.top + 35f * scale), circular = false, cornerRadius = 4f * scale, filter = ClipCoverFilter.MONOCHROME_GREEN)
        }
        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle).removePrefix("@")
        val prompt = if (handle.isNotEmpty()) "$handle@metrolist:~$ play" else "root@metrolist:~$ play --sync"
        val promptPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveHighlightTextColor; textSize = 19f * scale; this.typeface = typeface }
        canvas.drawText(ClipRenderPrimitives.ellipsizeText(prompt, promptPaint, term.width() - 120f * scale), term.left + 18f * scale, term.top + barH + 26f * scale, promptPaint)
        for (b in 0..5) {
            val bh = (4f + 12f * reactive.band(b * 3)) * scale
            val bx = term.right - 72f * scale + b * 8f * scale
            canvas.drawRect(bx, term.top + barH + 26f * scale - bh, bx + 5f * scale, term.top + barH + 26f * scale, Paint().apply { color = input.effectiveHighlightTextColor })
        }

        val inner = RectF(term.left + 18f * scale, term.top + barH + 40f * scale, term.right - 18f * scale, term.bottom - 18f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = input.effectiveHighlightTextColor,
            lyricPresentation = ClipLyricPresentation.TERMINAL_LOG_STREAM,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.MATRIX_PHOSPHOR,
            coverShape = ClipCoverShape.HEXAGON,
            coverFilter = ClipCoverFilter.MONOCHROME_GREEN,
            coverBorderColor = 0xFF00FF66.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            coverRotationDeg = 0f,
            coverTiltYDeg = -10f,
            foregroundOverlay = { c -> ClipDepth3dEffects.drawCornerVignette(c, w, h, strengthAlpha = 60) },
        )
    }
}
