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
import kotlin.math.min
import kotlin.math.sin

internal object ClipRetroHandheldRenderers {

    fun drawNokiaLcd(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        val bodyRect = if (isLand) RectF(w * 0.04f, h * 0.045f, w * 0.96f, h * 0.955f) else RectF(w * 0.065f, h * 0.045f, w * 0.935f, h * 0.955f)

        ClipDepth3dEffects.drawLayeredDropShadow(canvas, bodyRect, 58f * scale, 8f * scale, 12f * scale, 0x66000000)
        canvas.drawRoundRect(
            bodyRect, 58f * scale, 58f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(bodyRect.left, bodyRect.top, bodyRect.right, bodyRect.bottom, 0xFF475368.toInt(), 0xFF1B212D.toInt(), Shader.TileMode.CLAMP)
            },
        )
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, bodyRect, 58f * scale, scale,
            primaryRgb = 0x424C5E, accentRgb = 0xAEB8C9, sweepFrac = 0.28f, alphaScale = 0.9f,
        )

        for (i in -2..2) {
            val sx = w / 2f + i * 14f * scale
            val sy = bodyRect.top + 26f * scale
            canvas.drawCircle(sx, sy + 1f * scale, 3.8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55FFFFFF })
            canvas.drawCircle(sx, sy, 3.4f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E1219.toInt() })
        }

        val silverFrame = RectF(bodyRect.left + 26f * scale, bodyRect.top + 48f * scale, bodyRect.right - 26f * scale, bodyRect.bottom - (if (isLand) 46f else 124f) * scale)
        canvas.drawRoundRect(silverFrame, 32f * scale, 32f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(silverFrame.left, silverFrame.top, silverFrame.left, silverFrame.bottom, 0xFFEEF2F8.toInt(), 0xFF8C97AA.toInt(), Shader.TileMode.CLAMP)
        })
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, silverFrame, 32f * scale, scale,
            primaryRgb = 0x939DAE, accentRgb = 0xFFFFFF, sweepFrac = 0.34f, alphaScale = 0.65f,
        )
        canvas.drawText("CELL 3310", silverFrame.centerX(), silverFrame.top + 23f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1E2430.toInt(); textSize = 16f * scale; this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER; letterSpacing = 0.16f
        })

        val lcdRect = RectF(silverFrame.left + 16f * scale, silverFrame.top + 32f * scale, silverFrame.right - 16f * scale, silverFrame.bottom - 18f * scale)
        canvas.drawRoundRect(lcdRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.theme.surfaceColor })
        canvas.drawRoundRect(lcdRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x33132A12; style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inkColor = 0xFF132A12.toInt()
        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = inkColor; textSize = 21f * scale; this.typeface = typeface }
        val activeBars = (reactive.intensity * 3.9f + 0.5f).toInt().coerceIn(0, 3)
        for (b in 0..3) {
            val bx = lcdRect.left + 12f * scale + b * 7f * scale
            val bh = (6f + b * 4f) * scale
            canvas.drawRect(bx, lcdRect.top + 32f * scale - bh, bx + 4.5f * scale, lcdRect.top + 32f * scale, Paint().apply {
                color = inkColor; alpha = if (b <= activeBars) 255 else 70
            })
        }
        val batRect = RectF(lcdRect.right - 36f * scale, lcdRect.top + 14f * scale, lcdRect.right - 12f * scale, lcdRect.top + 30f * scale)
        canvas.drawRect(batRect, Paint().apply { color = inkColor; style = Paint.Style.STROKE; strokeWidth = 2.2f * scale })
        val batSegs = (1 + (reactive.intensity * 2.9f).toInt()).coerceIn(1, 3)
        for (s in 0 until batSegs) {
            val sx = batRect.left + 3f * scale + s * 6f * scale
            canvas.drawRect(sx, batRect.top + 3f * scale, sx + 4.2f * scale, batRect.bottom - 3f * scale, Paint().apply { color = inkColor })
        }

        val hasBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, lcdRect.centerX(), lcdRect.top + 24f * scale, lcdRect.width() - 104f * scale, scale, input,
            inkColor, inkColor, typeface, textSizeSp = 21f, logoFilter = ClipCoverFilter.MONOCHROME_GREEN, circularLogo = false,
        )
        if (!hasBrand) {
            canvas.drawText(input.theme.headerBadgeText, lcdRect.centerX(), lcdRect.top + 30f * scale, Paint(inkPaint).apply { textAlign = Paint.Align.CENTER })
        }
        canvas.drawLine(lcdRect.left + 8f * scale, lcdRect.top + 42f * scale, lcdRect.right - 8f * scale, lcdRect.top + 42f * scale, Paint().apply { color = 0x55142A12; strokeWidth = 1.8f * scale })

        val softY = lcdRect.bottom - 10f * scale
        // Stepped monochrome micro-meter flanking softkeys
        val meterSlots = 5
        val meterSteps = (reactive.intensity * meterSlots).toInt().coerceIn(0, meterSlots)
        for (m in 0 until meterSlots) {
            val mx = lcdRect.left + 12f * scale + m * 7f * scale
            canvas.drawRect(mx, softY - 12f * scale, mx + 4.5f * scale, softY - 1f * scale, Paint().apply {
                color = inkColor; alpha = if (m < meterSteps) 235 else 52
            })
        }
        canvas.drawText("Menu", lcdRect.centerX(), softY, Paint(inkPaint).apply { textAlign = Paint.Align.CENTER })
        canvas.drawText("Back", lcdRect.right - 12f * scale, softY, Paint(inkPaint).apply { textAlign = Paint.Align.RIGHT })

        if (!isLand) {
            val navW = 148f * scale
            val navH = 38f * scale
            val navY = silverFrame.bottom + 22f * scale
            val navRect = RectF(w / 2f - navW / 2f, navY, w / 2f + navW / 2f, navY + navH)
            ClipDepth3dEffects.drawLayeredDropShadow(canvas, navRect, 18f * scale, 0f, 3f * scale, 0x33000000)
            canvas.drawRoundRect(navRect, 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(navRect.left, navRect.top, navRect.left, navRect.bottom, 0xFFEBF1F9.toInt(), 0xFF7D8BA2.toInt(), Shader.TileMode.CLAMP)
            })
            val leftKey = RectF(navRect.left - 84f * scale, navY + 6f * scale, navRect.left - 24f * scale, navY + navH - 4f * scale)
            val rightKey = RectF(navRect.right + 24f * scale, navY + 6f * scale, navRect.right + 84f * scale, navY + navH - 4f * scale)
            canvas.drawRoundRect(leftKey, 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B778D.toInt() })
            canvas.drawRoundRect(rightKey, 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B778D.toInt() })
            // Green call & red end-call tactile accent strips
            canvas.drawLine(leftKey.centerX() - 10f * scale, leftKey.centerY(), leftKey.centerX() + 10f * scale, leftKey.centerY(), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF4ADE80.toInt(); strokeWidth = 3f * scale; strokeCap = Paint.Cap.ROUND })
            canvas.drawLine(rightKey.centerX() - 10f * scale, rightKey.centerY(), rightKey.centerX() + 10f * scale, rightKey.centerY(), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF87171.toInt(); strokeWidth = 3f * scale; strokeCap = Paint.Cap.ROUND })
        }

        val inner = RectF(lcdRect.left + 12f * scale, lcdRect.top + 48f * scale, lcdRect.right - 12f * scale, lcdRect.bottom - 34f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = inkColor,
            lyricPresentation = ClipLyricPresentation.TERMINAL_LOG_STREAM,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.MONOCHROME_PIXEL,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverFilter = ClipCoverFilter.MONOCHROME_GREEN,
            coverBorderColor = inkColor,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            foregroundOverlay = { c ->
                val pixelPaint = Paint().apply { color = 0x160F2A14; strokeWidth = 1f }
                val step = 10f * scale
                var px = lcdRect.left + step
                while (px < lcdRect.right) { c.drawLine(px, lcdRect.top, px, lcdRect.bottom, pixelPaint); px += step }
                var py = lcdRect.top + step
                while (py < lcdRect.bottom) { c.drawLine(lcdRect.left, py, lcdRect.right, py, pixelPaint); py += step }
                ClipDepth3dEffects.drawGlassSpecularOverlay(c, lcdRect, 10f * scale, 0.25f, alpha = 28)
            },
        )
    }

    fun drawRetroArcade(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (px, py) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.7f, scale, 10f)
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.24f + px, h * 0.26f + py, min(w, h) * (0.34f + 0.06f * reactive.bass), 0xFF2A9D, peakAlpha = (42 + 34 * reactive.energy).toInt())
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.78f - px, h * 0.72f - py, min(w, h) * (0.36f + 0.06f * reactive.treble), 0x00F5FF, peakAlpha = (40 + 32 * reactive.treble).toInt())

        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 40) {
            val depth = 0.5f + (i % 3) * 0.45f
            val sx = (((i * 193 + (timeMs / (28L - (i % 3) * 6L)).toInt() * ((i % 3) + 1)) % 1000) / 1000f * w + px * depth + w) % w
            val sy = (((i * 317) % 1000) / 1000f * h + py * depth * 0.5f + h) % h
            starPaint.color = when {
                i % 5 == 0 -> input.effectiveAccentColor
                i % 4 == 0 -> 0xCC00F5FF.toInt()
                else -> 0x88FFFFFF.toInt()
            }
            val sz = (2.6f + (i % 3) * 1.4f + reactive.beatPulse * 1.1f) * scale
            canvas.drawRect(sx, sy, sx + sz, sy + sz, starPaint)
        }

        val inset = 22f * scale
        val topHud = RectF(inset, inset, w - inset, inset + 58f * scale)
        canvas.drawRoundRect(topHud, 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xD40D0A24.toInt() })
        val hudPath = Path().apply { addRoundRect(topHud, 12f * scale, 12f * scale, Path.Direction.CW) }
        ClipDepth3dEffects.drawFastNeonPath(
            canvas, hudPath, input.effectiveAccentColor,
            coreWidth = (2.6f + 0.9f * reactive.beatPulse) * scale,
            glowIntensity = 0.7f + 0.5f * reactive.beatPulse,
        )

        val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFE600.toInt(); textSize = 21f * scale; this.typeface = typeface }
        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle)
        val p1Label = if (handle.isNotEmpty()) "1UP $handle" else "1UP PLAYER"
        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        var leftCursor = topHud.left + 14f * scale
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(
                canvas, logo, RectF(leftCursor, topHud.centerY() - 16f * scale, leftCursor + 32f * scale, topHud.centerY() + 16f * scale),
                circular = false, cornerRadius = 4f * scale, borderColor = 0xFFFFE600.toInt(), borderStrokeWidth = 1.6f * scale,
            )
            leftCursor += 40f * scale
        }
        canvas.drawText(ClipRenderPrimitives.ellipsizeText(p1Label, hudPaint, topHud.width() * 0.56f), leftCursor, topHud.centerY() + 7f * scale, hudPaint)

        val score = 10000 + ((timeMs / 80L) % 89000L)
        canvas.drawText("HI $score", topHud.right - 14f * scale, topHud.centerY() + 7f * scale, Paint(hudPaint).apply { color = 0xFF00F5FF.toInt(); textAlign = Paint.Align.RIGHT })

        val barCount = 18
        val eqW = w - inset * 2f
        val eqSlot = eqW / barCount
        for (i in 0 until barCount) {
            val band = reactive.band(i)
            val quantized = ((band * 6f).toInt() / 6f).coerceIn(0.12f, 1f)
            val bh = (10f + 42f * quantized + 10f * reactive.beatPulse) * scale
            val bx = inset + i * eqSlot
            val barColor = if (i % 2 == 0) 0xFF00F5FF.toInt() else 0xFFFF2A9D.toInt()
            canvas.drawRect(bx, h - inset - bh, bx + eqSlot * 0.68f, h - inset, Paint().apply { color = barColor })
            // Floating pixel peak cap
            val capY = h - inset - bh - (5f + 4f * reactive.treble) * scale
            canvas.drawRect(bx, capY, bx + eqSlot * 0.68f, capY + 3f * scale, Paint().apply { color = 0xFFFFE600.toInt() })
        }

        val inner = RectF(inset + 16f * scale, topHud.bottom + 14f * scale, w - inset - 16f * scale, h - inset - 54f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF00F5FF.toInt(),
            lyricPresentation = ClipLyricPresentation.KARAOKE_BOUNCING_STAGE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = 0xFFFFE600.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            lyricTextShadowColor = 0xCC060318.toInt(),
            foregroundOverlay = { c ->
                val scan = Paint().apply { color = 0x1A000000; strokeWidth = 1.5f }
                var sy = 0f
                while (sy < h) { c.drawLine(0f, sy, w, sy, scan); sy += 7f * scale }
                ClipDepth3dEffects.drawCornerVignette(c, w, h, strengthAlpha = 65)
            },
        )
    }

    fun drawCrtCabinet(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val outer = RectF(w * 0.045f, h * 0.05f, w * 0.955f, h * 0.95f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, outer, 30f * scale, 6f * scale, 10f * scale, 0x55000000)
        canvas.drawRoundRect(outer, 30f * scale, 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(outer.left, outer.top, outer.right, outer.bottom, 0xFF2B303A.toInt(), 0xFF181B21.toInt(), Shader.TileMode.CLAMP)
        })
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, outer, 30f * scale, scale,
            primaryRgb = 0x3E4552, accentRgb = 0x8F98A8, sweepFrac = 0.30f, alphaScale = 0.85f,
        )

        val crt = RectF(outer.left + 26f * scale, outer.top + 26f * scale, outer.right - 26f * scale, outer.bottom - 58f * scale)
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        canvas.drawRoundRect(crt, 28f * scale, 28f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(crt.centerX(), crt.centerY(), crt.width() * 0.72f, 0xFF2B1804.toInt(), 0xFF090401.toInt(), Shader.TileMode.CLAMP)
        })

        val scopeTop = crt.top + 16f * scale
        val scopeBot = scopeTop + 44f * scale
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, crt.centerX(), (scopeTop + scopeBot) * 0.5f,
            crt.width() * 0.34f, input.effectiveAccentColor,
            peakAlpha = (38 + 48 * reactive.energy + 28 * reactive.beatPulse).toInt().coerceIn(24, 130),
        )
        val wavePath = Path()
        for (i in 0..42) {
            val t = i / 42f
            val band = reactive.band(i)
            val amp = (6f + 14f * reactive.energy + 8f * band) * scale
            val x = crt.left + 20f * scale + (crt.width() - 40f * scale) * t
            val y = (scopeTop + scopeBot) / 2f + sin(t * 14.0 + timeMs * 0.009).toFloat() * amp
            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        ClipDepth3dEffects.drawFastNeonPath(
            canvas = canvas,
            path = wavePath,
            color = input.effectiveHighlightTextColor,
            coreWidth = (2.5f + 0.9f * reactive.beatPulse) * scale,
            glowIntensity = 0.75f + 0.65f * reactive.energy + 0.35f * reactive.beatPulse,
        )

        // Ventilation louver slots beside power LED
        val slotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E1015.toInt(); strokeWidth = 2.4f * scale; strokeCap = Paint.Cap.ROUND }
        for (s in 0..4) {
            val sx = outer.right - 72f * scale - s * 10f * scale
            canvas.drawLine(sx, outer.bottom - 35f * scale, sx, outer.bottom - 20f * scale, slotPaint)
        }

        val ledOn = ((timeMs / 450L) % 2L) == 0L || reactive.beatPulse > 0.55f
        val ledCx = outer.right - 38f * scale
        val ledCy = outer.bottom - 28f * scale
        if (ledOn) {
            ClipDepth3dEffects.drawFastGlowOrb(canvas, ledCx, ledCy, 16f * scale, 0xFF9F1C, peakAlpha = 120)
        }
        canvas.drawCircle(ledCx, ledCy, 6.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (ledOn) 0xFFFF9F1C.toInt() else 0xFF6E3B00.toInt()
        })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, outer.left + 32f * scale, outer.bottom - 28f * scale, outer.width() * 0.65f,
            scale, input, 0xFFE5A94C.toInt(), 0xFFFFB000.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.AMBER_PHOSPHOR, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("PHOSPHOR CRT-84", outer.left + 32f * scale, outer.bottom - 20f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFCC8B38.toInt(); textSize = 20f * scale; this.typeface = typeface
            })
        }

        val inner = RectF(crt.left + 20f * scale, scopeBot + 10f * scale, crt.right - 20f * scale, crt.bottom - 18f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = input.effectiveHighlightTextColor,
            lyricPresentation = ClipLyricPresentation.TERMINAL_LOG_STREAM,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverFilter = ClipCoverFilter.AMBER_PHOSPHOR,
            coverBorderColor = 0xFFFF9F1C.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            coverRotationDeg = 0f,
            coverTiltYDeg = -14f,
            foregroundOverlay = { c ->
                val scan = Paint().apply { color = 0x28000000; strokeWidth = 1.6f }
                var sy = crt.top + 8f * scale
                while (sy < crt.bottom - 8f * scale) { c.drawLine(crt.left + 6f * scale, sy, crt.right - 6f * scale, sy, scan); sy += 6f * scale }
                ClipDepth3dEffects.drawGlassSpecularOverlay(c, crt, 28f * scale, 0.22f, alpha = 34)
                val crtPath = Path().apply { addRoundRect(crt, 28f * scale, 28f * scale, Path.Direction.CW) }
                ClipDepth3dEffects.drawFastNeonPath(c, crtPath, 0xAAFF9F1C.toInt(), 2.6f * scale, glowIntensity = 0.55f + 0.35f * reactive.energy)
            },
        )
    }

    fun drawGameBoy(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val shell = RectF(w * 0.055f, h * 0.05f, w * 0.945f, h * 0.95f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, shell, 36f * scale, 7f * scale, 10f * scale, 0x48000000)
        canvas.drawRoundRect(shell, 26f * scale, 52f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(shell.left, shell.top, shell.right, shell.bottom, 0xFFE3DEC8.toInt(), 0xFFC8C2B0.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawRoundRect(shell, 26f * scale, 52f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFA29B8A.toInt(); style = Paint.Style.STROKE; strokeWidth = 4f * scale })

        val lensBot = if (isLand) shell.bottom - 28f * scale else shell.bottom - 120f * scale
        val lens = RectF(shell.left + 26f * scale, shell.top + 26f * scale, shell.right - 26f * scale, lensBot)
        canvas.drawRoundRect(lens, 16f * scale, 36f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(lens.left, lens.top, lens.right, lens.bottom, 0xFF666B76.toInt(), 0xFF4B4F58.toInt(), Shader.TileMode.CLAMP)
        })

        val stripeY = lens.top + 22f * scale
        canvas.drawLine(lens.left + 20f * scale, stripeY, lens.right - 20f * scale, stripeY, Paint().apply { color = 0xFF7B2145.toInt(); strokeWidth = 3f * scale })
        canvas.drawLine(lens.left + 20f * scale, stripeY + 7f * scale, lens.right - 20f * scale, stripeY + 7f * scale, Paint().apply { color = 0xFF283566.toInt(); strokeWidth = 3f * scale })
        canvas.drawText("DOT MATRIX STEREO", lens.centerX(), stripeY + 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE5E7EB.toInt(); textSize = 12f * scale; this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER
        })
        val batLedX = lens.left + 22f * scale
        val batLedY = lens.centerY() - 30f * scale
        ClipDepth3dEffects.drawFastGlowOrb(canvas, batLedX, batLedY, (12f + 5f * reactive.beatPulse) * scale, 0xFF2E43, peakAlpha = (110 + 75 * reactive.energy).toInt())
        canvas.drawCircle(batLedX, batLedY, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF2E43.toInt() })

        val lcd = RectF(lens.left + 42f * scale, stripeY + 34f * scale, lens.right - 24f * scale, lens.bottom - 22f * scale)
        canvas.drawRect(lcd, Paint().apply { color = input.theme.surfaceColor })

        val darkInk = 0xFF0F380F.toInt()
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, lcd.centerX(), lcd.top + 22f * scale, lcd.width() - 24f * scale,
            scale, input, darkInk, darkInk, typeface, textSizeSp = 19f, logoFilter = ClipCoverFilter.MONOCHROME_OLIVE, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText(input.theme.headerBadgeText, lcd.centerX(), lcd.top + 27f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = darkInk; textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }
        canvas.drawLine(lcd.left + 10f * scale, lcd.top + 40f * scale, lcd.right - 10f * scale, lcd.top + 40f * scale, Paint().apply { color = darkInk; strokeWidth = 2f * scale })

        if (!isLand) {
            val ctrlCy = (lens.bottom + shell.bottom) / 2f
            val dCx = shell.left + 94f * scale
            canvas.drawRect(dCx - 28f * scale, ctrlCy - 8f * scale, dCx + 32f * scale, ctrlCy + 12f * scale, Paint().apply { color = 0x44000000 })
            canvas.drawRect(dCx - 8f * scale, ctrlCy - 28f * scale, dCx + 12f * scale, ctrlCy + 32f * scale, Paint().apply { color = 0x44000000 })
            canvas.drawRect(dCx - 30f * scale, ctrlCy - 10f * scale, dCx + 30f * scale, ctrlCy + 10f * scale, Paint().apply { color = 0xFF2B2D32.toInt() })
            canvas.drawRect(dCx - 10f * scale, ctrlCy - 30f * scale, dCx + 10f * scale, ctrlCy + 30f * scale, Paint().apply { color = 0xFF2B2D32.toInt() })
            canvas.drawCircle(dCx, ctrlCy, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1A1C20.toInt() })
            val abPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF8C1D40.toInt() }
            val abHi = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55FFFFFF }
            val bX = shell.right - 110f * scale; val bY = ctrlCy + 10f * scale
            val aX = shell.right - 64f * scale; val aY = ctrlCy - 12f * scale
            canvas.drawCircle(bX, bY, 18f * scale, abPaint); canvas.drawCircle(bX - 5f * scale, bY - 5f * scale, 4f * scale, abHi)
            canvas.drawCircle(aX, aY, 18f * scale, abPaint); canvas.drawCircle(aX - 5f * scale, aY - 5f * scale, 4f * scale, abHi)
            // Speaker diagonal slots in bottom right corner
            val spkP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x885D616B.toInt(); strokeWidth = 3f * scale; strokeCap = Paint.Cap.ROUND }
            for (s in 0..3) {
                val sx = shell.right - 46f * scale + s * 8f * scale
                canvas.drawLine(sx, shell.bottom - 18f * scale, sx + 10f * scale, shell.bottom - 34f * scale, spkP)
            }
        }

        val inner = RectF(lcd.left + 12f * scale, lcd.top + 46f * scale, lcd.right - 12f * scale, lcd.bottom - 12f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = darkInk,
            lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.MONOCHROME_PIXEL,
            coverFilter = ClipCoverFilter.MONOCHROME_OLIVE,
            coverBorderColor = darkInk,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverTiltYDeg = 0f,
            foregroundOverlay = { c -> ClipDepth3dEffects.drawGlassSpecularOverlay(c, lcd, 4f * scale, 0.30f, alpha = 26) },
        )
    }

    fun drawMp3ClickWheel(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val body = RectF(w * 0.06f, h * 0.045f, w * 0.94f, h * 0.955f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, body, 40f * scale, 8f * scale, 12f * scale, 0x45000000)
        canvas.drawRoundRect(body, 40f * scale, 40f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(body.left, body.top, body.right, body.bottom, 0xFFF6F9FC.toInt(), 0xFFC5CDD8.toInt(), Shader.TileMode.CLAMP)
        })
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, body, 40f * scale, scale,
            primaryRgb = 0x9AA3B2, accentRgb = 0xFFFFFF, sweepFrac = 0.25f, alphaScale = 0.85f,
        )

        val screenRect: RectF
        val wheelCx: Float
        val wheelCy: Float
        val wheelR: Float
        if (isLand) {
            screenRect = RectF(body.left + 26f * scale, body.top + 26f * scale, body.left + body.width() * 0.62f, body.bottom - 26f * scale)
            wheelCx = (screenRect.right + body.right) / 2f
            wheelCy = body.centerY()
            wheelR = min((body.right - screenRect.right) * 0.40f, body.height() * 0.36f)
        } else {
            val wheelAreaH = min(body.height() * 0.33f, 275f * scale)
            screenRect = RectF(body.left + 26f * scale, body.top + 24f * scale, body.right - 26f * scale, body.bottom - wheelAreaH - 20f * scale)
            wheelCx = body.centerX()
            wheelCy = (screenRect.bottom + body.bottom) / 2f
            wheelR = min(wheelAreaH * 0.44f, body.width() * 0.24f)
        }

        canvas.drawRoundRect(screenRect, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF181D26.toInt() })
        val lcd = RectF(screenRect.left + 8f * scale, screenRect.top + 8f * scale, screenRect.right - 8f * scale, screenRect.bottom - 8f * scale)
        canvas.drawRoundRect(lcd, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })

        val barH = 38f * scale
        canvas.drawRect(lcd.left, lcd.top, lcd.right, lcd.top + barH, Paint().apply {
            shader = LinearGradient(lcd.left, lcd.top, lcd.left, lcd.top + barH, 0xFFEDF2F8.toInt(), 0xFFD2DBE6.toInt(), Shader.TileMode.CLAMP)
        })
        ClipRenderPrimitives.drawInlineBranding(
            canvas, lcd.left + 12f * scale, lcd.top + barH / 2f, lcd.width() - 88f * scale, scale, input,
            0xFF111827.toInt(), 0xFF2563EB.toInt(), typeface, textSizeSp = 20f, align = Paint.Align.LEFT,
        )
        if (!input.branding.hasAnyBranding) {
            canvas.drawText("▶ Now Playing", lcd.left + 14f * scale, lcd.top + 25f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF111827.toInt(); textSize = 18f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
            })
        }
        // Mini 4-bar equalizer next to battery indicator
        for (b in 0..3) {
            val bh = (4f + 12f * reactive.band(b * 3)) * scale
            val bx = lcd.right - 64f * scale + b * 6f * scale
            canvas.drawRect(bx, lcd.top + 26f * scale - bh, bx + 4f * scale, lcd.top + 26f * scale, Paint().apply { color = input.effectiveAccentColor })
        }
        val bat = RectF(lcd.right - 34f * scale, lcd.top + 11f * scale, lcd.right - 10f * scale, lcd.top + 26f * scale)
        canvas.drawRect(bat, Paint().apply { color = 0xFF22C55E.toInt() })
        canvas.drawRect(bat, Paint().apply { color = 0xFF4B5563.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.5f * scale })

        val dur = (input.clipEndMs - input.clipStartMs).coerceAtLeast(1L)
        val prog = ((timeMs - input.clipStartMs).toFloat() / dur).coerceIn(0f, 1f)
        val scrubY = lcd.bottom - 18f * scale
        val scrubLeft = lcd.left + 18f * scale
        val scrubFillRight = scrubLeft + (lcd.width() - 36f * scale) * prog
        canvas.drawRoundRect(RectF(scrubLeft, scrubY, lcd.right - 18f * scale, scrubY + 7f * scale), 4f * scale, 4f * scale, Paint().apply { color = 0xFFE2E8F0.toInt() })
        canvas.drawRoundRect(RectF(scrubLeft, scrubY, scrubFillRight, scrubY + 7f * scale), 4f * scale, 4f * scale, Paint().apply { color = input.effectiveAccentColor })
        ClipDepth3dEffects.drawFastGlowOrb(canvas, scrubFillRight, scrubY + 3.5f * scale, (10f + 4f * reactive.beatPulse) * scale, input.effectiveAccentColor, peakAlpha = 115)

        canvas.drawCircle(wheelCx, wheelCy, wheelR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(wheelCx - wheelR, wheelCy - wheelR, wheelCx + wheelR, wheelCy + wheelR, 0xFFEDF0F5.toInt(), 0xFFD4DBE5.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(wheelCx, wheelCy, wheelR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFB0B8C5.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale })
        canvas.drawCircle(wheelCx, wheelCy, wheelR * 0.35f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFDFEFF.toInt() })
        canvas.drawCircle(wheelCx, wheelCy, wheelR * 0.35f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFCBD5E1.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.5f * scale })
        val wheelLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF64748B.toInt(); textSize = (wheelR * 0.14f).coerceAtLeast(11f * scale)
            this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("MENU", wheelCx, wheelCy - wheelR * 0.62f, wheelLabelPaint)
        canvas.drawText("►❚❚", wheelCx, wheelCy + wheelR * 0.72f, wheelLabelPaint)
        canvas.drawText("◄◄", wheelCx - wheelR * 0.66f, wheelCy + 4f * scale, wheelLabelPaint)
        canvas.drawText("►►", wheelCx + wheelR * 0.66f, wheelCy + 4f * scale, wheelLabelPaint)

        val inner = RectF(lcd.left + 14f * scale, lcd.top + barH + 8f * scale, lcd.right - 14f * scale, scrubY - 12f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF111827.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            coverTiltYDeg = 6f,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            foregroundOverlay = { c -> ClipDepth3dEffects.drawGlassSpecularOverlay(c, lcd, 10f * scale, 0.35f, alpha = 30) },
        )
    }
}
