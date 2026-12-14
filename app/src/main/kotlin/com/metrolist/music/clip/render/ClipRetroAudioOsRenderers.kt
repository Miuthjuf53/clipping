package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.SocialPlatform
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipRetroAudioOsRenderers {

    fun drawWindowsXp(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (px, py) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.6f, scale, 12f)
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val skyH = h * 0.62f
            canvas.drawRect(0f, 0f, w, skyH, Paint().apply {
                shader = LinearGradient(0f, 0f, 0f, skyH, 0xFF1A65DC.toInt(), 0xFF89CAFC.toInt(), Shader.TileMode.CLAMP)
            })
            val cloudDrift = sin(timeMs * 0.0005).toFloat() * 18f * scale + px * 0.5f
            val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x6EFFFFFF }
            canvas.drawOval(RectF(w * 0.10f + cloudDrift, h * 0.07f + py * 0.3f, w * 0.42f + cloudDrift, h * 0.17f + py * 0.3f), cloudPaint)
            canvas.drawOval(RectF(w * 0.60f - cloudDrift, h * 0.13f - py * 0.2f, w * 0.92f - cloudDrift, h * 0.24f - py * 0.2f), cloudPaint)
            val hillBack = Path().apply { moveTo(0f, h * 0.58f); quadTo(w * 0.55f, h * 0.44f, w, h * 0.56f); lineTo(w, h); lineTo(0f, h); close() }
            canvas.drawPath(hillBack, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF499E2B.toInt() })
            val hillFront = Path().apply { moveTo(0f, h * 0.66f); quadTo(w * 0.34f, h * 0.54f, w, h * 0.68f); lineTo(w, h); lineTo(0f, h); close() }
            canvas.drawPath(hillFront, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, h * 0.55f, 0f, h, 0xFF69C539.toInt(), 0xFF3A7B1B.toInt(), Shader.TileMode.CLAMP)
            })
        }

        val taskbarH = (58f * scale).coerceAtLeast(38f * scale)
        val winRect = RectF(w * 0.045f, h * 0.05f, w * 0.955f, h - taskbarH - h * 0.03f)
        val radius = 14f * scale
        val titleBarH = 52f * scale

        ClipDepth3dEffects.drawLayeredDropShadow(canvas, winRect, radius, 8f * scale, 10f * scale, 0x4A000000)
        canvas.drawRoundRect(winRect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF3EFE4.toInt() })

        val titleSave = canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(winRect, radius, radius, Path.Direction.CW) })
        val titleRect = RectF(winRect.left, winRect.top, winRect.right, winRect.top + titleBarH)
        canvas.drawRect(titleRect, Paint().apply {
            shader = LinearGradient(titleRect.left, titleRect.top, titleRect.left, titleRect.bottom, intArrayOf(0xFF4C9BFF.toInt(), 0xFF0055EA.toInt(), 0xFF003DB8.toInt()), floatArrayOf(0f, 0.25f, 1f), Shader.TileMode.CLAMP)
        })

        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        val iconSize = 28f * scale
        val iconX = winRect.left + 14f * scale
        val iconY = titleRect.centerY() - iconSize / 2f
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(canvas, logo, RectF(iconX, iconY, iconX + iconSize, iconY + iconSize), circular = false, cornerRadius = 5f * scale, borderColor = Color.WHITE, borderStrokeWidth = 1.5f * scale)
        } else {
            val q = iconSize / 2f - 1.5f * scale
            canvas.drawRect(iconX, iconY, iconX + q, iconY + q, Paint().apply { color = 0xFFFF5E3A.toInt() })
            canvas.drawRect(iconX + q + 3f * scale, iconY, iconX + iconSize, iconY + q, Paint().apply { color = 0xFF66CC33.toInt() })
            canvas.drawRect(iconX, iconY + q + 3f * scale, iconX + q, iconY + iconSize, Paint().apply { color = 0xFF33B5FF.toInt() })
            canvas.drawRect(iconX + q + 3f * scale, iconY + q + 3f * scale, iconX + iconSize, iconY + iconSize, Paint().apply { color = 0xFFFFCC00.toInt() })
        }

        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle)
        val winTitle = if (handle.isNotEmpty()) "$handle — Media Player Classic" else input.theme.headerBadgeText
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 22f * scale; this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val btnW = 28f * scale
        val buttonsRight = winRect.right - 12f * scale
        val maxTitleW = (buttonsRight - 3 * (btnW + 5f * scale) - (iconX + iconSize + 18f * scale)).coerceAtLeast(40f * scale)
        canvas.drawText(ClipRenderPrimitives.ellipsizeText(winTitle, titlePaint, maxTitleW), iconX + iconSize + 12f * scale, titleRect.centerY() + 7f * scale, titlePaint)

        val btnTop = titleRect.centerY() - btnW / 2f
        val closeX = buttonsRight - btnW
        val maxX = closeX - btnW - 5f * scale
        val minX = maxX - btnW - 5f * scale
        val btnBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 1.5f * scale }
        val symPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; strokeWidth = 2.4f * scale; strokeCap = Paint.Cap.ROUND }
        canvas.drawRoundRect(RectF(minX, btnTop, minX + btnW, btnTop + btnW), 5f * scale, 5f * scale, Paint().apply { color = 0xFF2874F0.toInt() }); canvas.drawRoundRect(RectF(minX, btnTop, minX + btnW, btnTop + btnW), 5f * scale, 5f * scale, btnBorder)
        canvas.drawLine(minX + 8f * scale, btnTop + btnW - 8f * scale, minX + btnW - 8f * scale, btnTop + btnW - 8f * scale, symPaint)
        canvas.drawRoundRect(RectF(maxX, btnTop, maxX + btnW, btnTop + btnW), 5f * scale, 5f * scale, Paint().apply { color = 0xFF2874F0.toInt() }); canvas.drawRoundRect(RectF(maxX, btnTop, maxX + btnW, btnTop + btnW), 5f * scale, 5f * scale, btnBorder)
        canvas.drawRect(RectF(maxX + 8f * scale, btnTop + 8f * scale, maxX + btnW - 8f * scale, btnTop + btnW - 8f * scale), Paint(symPaint).apply { style = Paint.Style.STROKE })
        canvas.drawRoundRect(RectF(closeX, btnTop, closeX + btnW, btnTop + btnW), 5f * scale, 5f * scale, Paint().apply { color = 0xFFE34B2D.toInt() }); canvas.drawRoundRect(RectF(closeX, btnTop, closeX + btnW, btnTop + btnW), 5f * scale, 5f * scale, btnBorder)
        canvas.drawLine(closeX + 8f * scale, btnTop + 8f * scale, closeX + btnW - 8f * scale, btnTop + btnW - 8f * scale, symPaint)
        canvas.drawLine(closeX + btnW - 8f * scale, btnTop + 8f * scale, closeX + 8f * scale, btnTop + btnW - 8f * scale, symPaint)

        val menuRect = RectF(winRect.left, titleRect.bottom, winRect.right, titleRect.bottom + 30f * scale)
        canvas.drawRect(menuRect, Paint().apply { color = 0xFFECE9D8.toInt() })
        canvas.drawText("File   View   Play   Lyrics   Help", menuRect.left + 16f * scale, menuRect.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1F2328.toInt(); textSize = 16f * scale; this.typeface = Typeface.SANS_SERIF })
        // Micro equalizer indicator on menu bar right
        for (b in 0..5) {
            val bh = (4f + 14f * reactive.band(b * 2)) * scale
            val bx = menuRect.right - 56f * scale + b * 6.5f * scale
            canvas.drawRect(bx, menuRect.bottom - 5f * scale - bh, bx + 4.5f * scale, menuRect.bottom - 5f * scale, Paint().apply { color = 0xFF0055EA.toInt() })
        }
        canvas.restoreToCount(titleSave)
        canvas.drawRoundRect(winRect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0055EA.toInt(); style = Paint.Style.STROKE; strokeWidth = 4.5f * scale })

        // Taskbar
        val tbTop = h - taskbarH
        canvas.drawRect(0f, tbTop, w, h, Paint().apply { shader = LinearGradient(0f, tbTop, 0f, h, intArrayOf(0xFF3E8CF5.toInt(), 0xFF215ED9.toInt(), 0xFF1941A5.toInt()), null, Shader.TileMode.CLAMP) })
        val startW = 114f * scale
        val startPath = Path().apply { moveTo(0f, tbTop); lineTo(startW - 14f * scale, tbTop); quadTo(startW + 10f * scale, tbTop + taskbarH / 2f, startW - 14f * scale, h); lineTo(0f, h); close() }
        canvas.drawPath(startPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = LinearGradient(0f, tbTop, 0f, h, 0xFF69C645.toInt(), 0xFF2E851A.toInt(), Shader.TileMode.CLAMP) })
        canvas.drawText("start", startW * 0.48f, tbTop + taskbarH * 0.65f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 22f * scale; this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC); textAlign = Paint.Align.CENTER })

        val hasSocial = input.branding.platform != SocialPlatform.NONE
        val trayW = if (hasSocial) 144f * scale else 100f * scale
        val trayRect = RectF(w - trayW, tbTop, w, h)
        canvas.drawRect(trayRect, Paint().apply { shader = LinearGradient(trayRect.left, tbTop, trayRect.left, h, 0xFF1A96EE.toInt(), 0xFF0E6FD0.toInt(), Shader.TileMode.CLAMP) })
        if (hasSocial) ClipRenderPrimitives.drawSocialVectorIcon(canvas, input.branding.platform, trayRect.left + 28f * scale, trayRect.centerY(), 24f * scale, Color.WHITE)
        canvas.drawText(formatClock(timeMs), trayRect.right - 14f * scale, trayRect.centerY() + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 18f * scale; this.typeface = Typeface.SANS_SERIF; textAlign = Paint.Align.RIGHT })

        val taskLeft = startW + 14f * scale
        val taskRight = (trayRect.left - 14f * scale).coerceAtLeast(taskLeft + 60f * scale)
        if (taskRight - taskLeft > 80f * scale) {
            val taskRect = RectF(taskLeft, tbTop + 7f * scale, min(taskLeft + 290f * scale, taskRight), h - 7f * scale)
            canvas.drawRoundRect(taskRect, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1B4BB7.toInt() })
            val labelText = if (handle.isNotEmpty()) handle else "Metrolist Player"
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(labelText, Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 17f * scale }, taskRect.width() - 24f * scale), taskRect.left + 14f * scale, taskRect.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 17f * scale; this.typeface = Typeface.SANS_SERIF })
        }

        val inner = RectF(winRect.left + 18f * scale, menuRect.bottom + 12f * scale, winRect.right - 18f * scale, winRect.bottom - 14f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF111827.toInt(),
            lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY,
            coverBorderColor = 0xFF0055EA.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            coverTiltYDeg = 8f,
        )
    }

    fun drawCassetteTape(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val shell = RectF(w * 0.055f, h * 0.06f, w * 0.945f, h * 0.94f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, shell, 26f * scale, 8f * scale, 12f * scale, 0x55000000)
        canvas.drawRoundRect(shell, 26f * scale, 26f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(shell.left, shell.top, shell.right, shell.bottom, 0xFF2B2E37.toInt(), 0xFF17191F.toInt(), Shader.TileMode.CLAMP)
        })
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, shell, 26f * scale, scale,
            primaryRgb = 0x3D424D, accentRgb = 0x7A8294, sweepFrac = 0.25f, alphaScale = 0.7f,
        )

        val screwP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF8B93A3.toInt() }
        val slotP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF23252C.toInt(); strokeWidth = 1.8f * scale }
        listOf(shell.left + 20f * scale to shell.top + 20f * scale, shell.right - 20f * scale to shell.top + 20f * scale, shell.left + 20f * scale to shell.bottom - 20f * scale, shell.right - 20f * scale to shell.bottom - 20f * scale).forEach { (sx, sy) ->
            canvas.drawCircle(sx, sy, 6.5f * scale, screwP)
            canvas.drawLine(sx - 4f * scale, sy, sx + 4f * scale, sy, slotP)
            canvas.drawLine(sx, sy - 4f * scale, sx, sy + 4f * scale, slotP)
        }

        val label = RectF(shell.left + 26f * scale, shell.top + 30f * scale, shell.right - 26f * scale, shell.bottom - 48f * scale)
        canvas.drawRoundRect(label, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF3E4C8.toInt() })

        val stripeH = 56f * scale
        canvas.drawRoundRect(RectF(label.left, label.top, label.right, label.top + stripeH), 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor })
        canvas.drawRect(label.left, label.top + stripeH - 12f * scale, label.right, label.top + stripeH, Paint().apply { color = 0xFF1F1D1B.toInt() })

        val drawnBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, label.left + 16f * scale, label.top + stripeH * 0.38f, label.width() * 0.68f,
            scale, input, 0xFF1B1917.toInt(), 0xFF1B1917.toInt(), typeface, textSizeSp = 22f,
            align = Paint.Align.LEFT, logoFilter = ClipCoverFilter.SEPIA_WARM, circularLogo = false,
        )
        if (!drawnBrand) {
            canvas.drawText("SIDE A // C-90", label.left + 18f * scale, label.top + 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1B1917.toInt(); textSize = 21f * scale; this.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD) })
        }
        canvas.drawText("HI-FI CrO2", label.right - 16f * scale, label.top + 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1B1917.toInt(); textSize = 15f * scale; this.typeface = Typeface.MONOSPACE; textAlign = Paint.Align.RIGHT })

        val rulePaint = Paint().apply { color = 0x44574F45; strokeWidth = 1.5f * scale }
        var ry = label.top + stripeH + 26f * scale
        while (ry < label.bottom - 20f * scale) { canvas.drawLine(label.left + 18f * scale, ry, label.right - 18f * scale, ry, rulePaint); ry += 38f * scale }

        val winW = min(label.width() * 0.60f, 360f * scale)
        val winH = 60f * scale
        val winRect = RectF(label.centerX() - winW / 2f, label.bottom - winH - 12f * scale, label.centerX() + winW / 2f, label.bottom - 12f * scale)
        canvas.drawRoundRect(winRect, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1D1F26.toInt() })
        val clipDur = (input.clipEndMs - input.clipStartMs).coerceAtLeast(1L)
        val prog = ((timeMs - input.clipStartMs).toFloat() / clipDur).coerceIn(0f, 1f)
        val angle = (timeMs / 1000f) * 140f + reactive.beatPulse * 14f
        listOf((winRect.left + winW * 0.25f) to (1f - prog * 0.35f), (winRect.right - winW * 0.25f) to (0.65f + prog * 0.35f)).forEach { (rx, tapeFactor) ->
            val rcy = winRect.centerY()
            canvas.drawCircle(rx, rcy, (25f * tapeFactor + 2.2f * reactive.bass) * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF3E2723.toInt() })
            val rr = 19f * scale
            canvas.drawCircle(rx, rcy, rr, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFECECEC.toInt() })
            for (s in 0..5) {
                val a = Math.toRadians((angle + s * 60f).toDouble())
                canvas.drawLine(rx, rcy, rx + cos(a).toFloat() * rr, rcy + sin(a).toFloat() * rr, Paint().apply { color = 0xFF23252C.toInt(); strokeWidth = 3f * scale })
            }
            canvas.drawCircle(rx, rcy, 6.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1D1F26.toInt() })
        }
        // Center bridge micro tape-level bars
        for (b in -2..2) {
            val bh = (6f + 22f * reactive.band(b + 5)) * scale
            val bx = winRect.centerX() + b * 6.5f * scale
            canvas.drawRect(bx - 2f * scale, winRect.bottom - 10f * scale - bh, bx + 2f * scale, winRect.bottom - 10f * scale, Paint().apply { color = input.effectiveAccentColor; alpha = 195 })
        }
        ClipDepth3dEffects.drawGlassSpecularOverlay(canvas, winRect, 14f * scale, sweepFrac = ((timeMs % 3600L) / 3600f), alpha = 36)

        val inner = RectF(label.left + 18f * scale, label.top + stripeH + 10f * scale, label.right - 18f * scale, winRect.top - 10f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF1E1B18.toInt(),
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.NOTEBOOK_HIGHLIGHT,
            coverShape = ClipCoverShape.STAMP,
            coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = 0xFF1F1D1B.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            coverRotationDeg = 4f,
            coverTiltYDeg = 0f,
        )
    }

    fun drawVinylTurntable(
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
        val plinth = RectF(w * 0.04f, h * 0.045f, w * 0.96f, h * 0.955f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, plinth, 24f * scale, 8f * scale, 12f * scale, 0x55000000)
        canvas.drawRoundRect(plinth, 24f * scale, 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(plinth.left, plinth.top, plinth.right, plinth.bottom, 0xFF5A3825.toInt(), 0xFF21120A.toInt(), Shader.TileMode.CLAMP)
        })
        val grainPaint = Paint().apply { color = 0x22150A04; strokeWidth = 2f * scale }
        var gy = plinth.top + 18f * scale
        while (gy < plinth.bottom - 14f * scale) { canvas.drawLine(plinth.left + 8f * scale, gy, plinth.right - 8f * scale, gy + 5f * scale, grainPaint); gy += 22f * scale }
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, plinth, 24f * scale, scale,
            primaryRgb = 0x8A5C2E, accentRgb = 0xE8BE75, sweepFrac = 0.25f, alphaScale = 0.9f,
        )

        val platterR = if (isLand) min(plinth.width() * 0.24f, plinth.height() * 0.40f) else min(plinth.width() * 0.30f, plinth.height() * 0.23f)
        val discCx = if (isLand) plinth.left + plinth.width() * 0.27f else plinth.centerX() - 22f * scale
        val discCy = if (isLand) plinth.centerY() - 12f * scale else plinth.top + platterR + 34f * scale

        ClipDepth3dEffects.drawFastGlowOrb(canvas, discCx - platterR * 0.65f, discCy + platterR * 0.55f, platterR * 0.45f, 0xFF5E00, peakAlpha = (45 + 65 * reactive.beatPulse).toInt())
        canvas.drawCircle(discCx + 6f * scale, discCy + 8f * scale, platterR + 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55000000 })
        canvas.drawCircle(discCx, discCy, platterR + 11f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF9EA5B0.toInt() })
        val strobeDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFF5E00.toInt()
            alpha = (180 + 75 * reactive.beatPulse).toInt().coerceIn(160, 255)
        }
        for (d in 0 until 24) {
            val a = Math.toRadians((d * 15f + (timeMs / 40f)).toDouble())
            canvas.drawCircle(
                discCx + cos(a).toFloat() * (platterR + 5.5f * scale),
                discCy + sin(a).toFloat() * (platterR + 5.5f * scale),
                (2f + 1.0f * reactive.beatPulse) * scale,
                strobeDot,
            )
        }
        canvas.drawCircle(discCx, discCy, platterR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E0F12.toInt() })

        val spinDeg = (timeMs / 1000f) * 32f
        val save = canvas.save()
        canvas.rotate(spinDeg, discCx, discCy)
        val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            alpha = (38 + 42 * reactive.treble).toInt().coerceIn(32, 95)
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * scale
        }
        for (r in 1..6) canvas.drawCircle(discCx, discCy, platterR * (0.42f + r * 0.085f), groovePaint)
        val labelR = platterR * 0.36f * (1f + 0.025f * reactive.beatPulse)
        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas, input.coverArt, RectF(discCx - labelR, discCy - labelR, discCx + labelR, discCy + labelR),
            cornerRadius = labelR, borderColor = 0xFFD4A359.toInt(), borderWidth = 2.5f * scale, fallbackColor = input.effectiveAccentColor, shape = ClipCoverShape.CIRCLE,
        )
        canvas.drawCircle(discCx, discCy, 6.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE5E7EB.toInt() })
        canvas.restoreToCount(save)

        val pivotX = discCx + platterR + 24f * scale
        val pivotY = discCy - platterR * 0.72f
        canvas.drawCircle(pivotX, pivotY, 17f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFC5CCD6.toInt() })
        canvas.drawCircle(pivotX, pivotY, 9f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF525866.toInt() })
        val armTipX = discCx + platterR * 0.54f
        val armTipY = discCy + platterR * (0.25f + 0.02f * sin(timeMs * 0.002).toFloat())
        canvas.drawLine(pivotX, pivotY, armTipX, armTipY, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD1D7E0.toInt(); strokeWidth = 7f * scale; strokeCap = Paint.Cap.ROUND })
        canvas.drawRoundRect(RectF(armTipX - 10f * scale, armTipY - 5f * scale, armTipX + 8f * scale, armTipY + 12f * scale), 3f * scale, 3f * scale, Paint().apply { color = 0xFF1F2329.toInt() })

        val plateY = plinth.bottom - 30f * scale
        if (input.branding.hasAnyBranding) {
            val plaqueW = min(plinth.width() * 0.76f, 540f * scale)
            val plaqueRect = RectF(plinth.centerX() - plaqueW / 2f, plateY - 22f * scale, plinth.centerX() + plaqueW / 2f, plateY + 22f * scale)
            canvas.drawRoundRect(plaqueRect, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(plaqueRect.left, plaqueRect.top, plaqueRect.right, plaqueRect.bottom, 0xFFDFB573.toInt(), 0xFFA67832.toInt(), Shader.TileMode.CLAMP)
            })
            canvas.drawCircle(plaqueRect.left + 12f * scale, plateY, 3f * scale, Paint().apply { color = 0xFF3E2712.toInt() })
            canvas.drawCircle(plaqueRect.right - 12f * scale, plateY, 3f * scale, Paint().apply { color = 0xFF3E2712.toInt() })
            ClipRenderPrimitives.drawInlineBranding(canvas, plinth.centerX(), plateY, plaqueW - 44f * scale, scale, input, 0xFF231409.toInt(), 0xFF231409.toInt(), typeface, textSizeSp = 22f)
        } else {
            canvas.drawText(input.theme.headerBadgeText, plinth.centerX(), plateY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD4A359.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER })
        }

        val inner = if (isLand) {
            RectF(discCx + platterR + 48f * scale, plinth.top + 22f * scale, plinth.right - 26f * scale, plateY - 28f * scale)
        } else {
            RectF(plinth.left + 26f * scale, discCy + platterR + 18f * scale, plinth.right - 26f * scale, plateY - 28f * scale)
        }
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF3E7D3.toInt(),
            suppressDefaultCoverCard = true,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            lyricTextShadowColor = 0xAA000000.toInt(),
            foregroundOverlay = { c ->
                c.drawArc(RectF(discCx - platterR, discCy - platterR, discCx + platterR, discCy + platterR), -42f, 22f, true, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x1AFFFFFF })
            },
        )
    }

    fun drawRetroRadio(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val cabinet = RectF(w * 0.045f, h * 0.055f, w * 0.955f, h * 0.945f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, cabinet, 22f * scale, 6f * scale, 10f * scale, 0x55000000)
        canvas.drawRoundRect(cabinet, 22f * scale, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cabinet.left, cabinet.top, cabinet.right, cabinet.bottom, 0xFF4B2B1C.toInt(), 0xFF2B160D.toInt(), Shader.TileMode.CLAMP)
        })
        val face = RectF(cabinet.left + 16f * scale, cabinet.top + 16f * scale, cabinet.right - 16f * scale, cabinet.bottom - 16f * scale)
        canvas.drawRoundRect(face, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(face.left, face.top, face.left, face.bottom, 0xFF1F2329.toInt(), 0xFF121519.toInt(), Shader.TileMode.CLAMP)
        })
        // Woven acoustic speaker grille ribs on background face
        val grillPaint = Paint().apply { color = 0x18D99B4E; strokeWidth = 1.6f * scale }
        var grY = face.top + 106f * scale
        while (grY < face.bottom - 78f * scale) {
            canvas.drawLine(face.left + 12f * scale, grY, face.right - 12f * scale, grY, grillPaint)
            grY += 14f * scale
        }

        val dialRect = RectF(face.left + 18f * scale, face.top + 18f * scale, face.right - 18f * scale, face.top + 92f * scale)
        canvas.drawRoundRect(dialRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(dialRect.left, dialRect.top, dialRect.right, dialRect.bottom, 0xFF3D270C.toInt(), 0xFF6A4514.toInt(), Shader.TileMode.CLAMP)
        })
        ClipDepth3dEffects.drawFastGlowOrb(canvas, dialRect.centerX(), dialRect.centerY(), dialRect.width() * 0.42f, 0xFFB000, peakAlpha = (38 + 48 * reactive.energy).toInt())
        canvas.drawRoundRect(dialRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD99B4E.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale })

        val freqPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFDDA1.toInt(); textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER }
        listOf("88", "92", "96", "100", "104", "108").forEachIndexed { idx, freq ->
            val fx = dialRect.left + 38f * scale + (dialRect.width() - 76f * scale) * (idx / 5f)
            canvas.drawText(freq, fx, dialRect.top + 32f * scale, freqPaint)
            canvas.drawLine(fx, dialRect.top + 40f * scale, fx, dialRect.top + 56f * scale, Paint().apply { color = 0xAAFFDDA1.toInt(); strokeWidth = 2f * scale })
        }
        val nx = dialRect.left + 32f * scale + (dialRect.width() - 64f * scale) * (0.34f + 0.48f * reactive.intensity + 0.06f * sin(timeMs * 0.0012).toFloat()).coerceIn(0.05f, 0.95f)
        ClipDepth3dEffects.drawFastNeonLine(canvas, nx, dialRect.top + 10f * scale, nx, dialRect.bottom - 10f * scale, 0xFFFF3B30.toInt(), (3.2f + 1.0f * reactive.beatPulse) * scale, glowIntensity = 0.7f + 0.4f * reactive.beatPulse)

        val ctrlY = face.bottom - 44f * scale
        listOf(face.left + 44f * scale to (-0.6f + reactive.bass * 0.5f), face.right - 44f * scale to (0.5f + reactive.treble * 0.6f)).forEach { (kx, angle) ->
            canvas.drawCircle(kx, ctrlY, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(kx - 20f * scale, ctrlY - 20f * scale, kx + 20f * scale, ctrlY + 20f * scale, 0xFFE5E7EB.toInt(), 0xFF9CA3AF.toInt(), Shader.TileMode.CLAMP)
            })
            canvas.drawCircle(kx, ctrlY, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF4B5563.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale })
            canvas.drawLine(kx, ctrlY, kx + cos(angle.toDouble()).toFloat() * 14f * scale, ctrlY + sin(angle.toDouble()).toFloat() * 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1F2329.toInt(); strokeWidth = 2.6f * scale; strokeCap = Paint.Cap.ROUND })
        }
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(canvas, face.centerX(), ctrlY, face.width() - 140f * scale, scale, input, 0xFFFFDDA1.toInt(), 0xFFFF7A2F.toInt(), typeface, textSizeSp = 22f)
        if (!drewBrand) {
            canvas.drawText(input.theme.footerBadgeText, face.centerX(), ctrlY + 6f * scale, Paint(freqPaint).apply { textSize = 19f * scale })
        }

        val inner = RectF(face.left + 18f * scale, dialRect.bottom + 14f * scale, face.right - 18f * scale, ctrlY - 28f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFFDDA1.toInt(),
            lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY,
            coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFFD99B4E.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            foregroundOverlay = { c -> ClipDepth3dEffects.drawGlassSpecularOverlay(c, dialRect, 10f * scale, 0.40f, alpha = 34) },
        )
    }

    fun drawHolographicCd(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        val jewel = RectF(w * 0.055f, h * 0.055f, w * 0.945f, h * 0.945f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, jewel, 18f * scale, 8f * scale, 12f * scale, 0x55000000)
        canvas.drawRoundRect(jewel, 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC121728.toInt() })
        val spineW = 44f * scale
        val spine = RectF(jewel.left, jewel.top, jewel.left + spineW, jewel.bottom)
        canvas.drawRoundRect(spine, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33FFFFFF })
        val ribPaint = Paint().apply { color = 0x36FFFFFF; strokeWidth = 2f * scale }
        var ry = jewel.top + 14f * scale
        while (ry < jewel.bottom - 14f * scale) { canvas.drawLine(spine.left + 6f * scale, ry, spine.right - 6f * scale, ry, ribPaint); ry += 12f * scale }

        val cdR = if (isLand) min(jewel.width() * 0.22f, jewel.height() * 0.39f) else min(jewel.width() * 0.28f, jewel.height() * 0.22f)
        val cdCx = if (isLand) spine.right + jewel.width() * 0.25f else (spine.right + jewel.right) / 2f
        val cdCy = if (isLand) jewel.centerY() - 10f * scale else jewel.top + cdR + 28f * scale

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        ClipDepth3dEffects.drawFastGlowOrb(canvas, cdCx, cdCy, cdR * 1.28f, 0x7DD3FC, peakAlpha = (48 + 48 * reactive.energy).toInt())
        val rotDeg = (timeMs / 1000f) * 45f + reactive.treble * 16f
        val save = canvas.save()
        canvas.rotate(rotDeg, cdCx, cdCy)
        val sweep = SweepGradient(cdCx, cdCy, intArrayOf(0xFFE2E8F0.toInt(), 0xFF7DD3FC.toInt(), 0xFFF472B6.toInt(), 0xFFFDE047.toInt(), 0xFF67E8F9.toInt(), 0xFFE2E8F0.toInt()), null)
        canvas.drawCircle(cdCx, cdCy, cdR * (1f + 0.03f * reactive.beatPulse), Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = sweep })
        val artR = cdR * 0.44f
        ClipRenderPrimitives.drawCoverBitmapStyled(canvas, input.coverArt, RectF(cdCx - artR, cdCy - artR, cdCx + artR, cdCy + artR), cornerRadius = artR, borderColor = 0xAAFFFFFF.toInt(), borderWidth = 2f * scale, shape = ClipCoverShape.CIRCLE)
        canvas.drawCircle(cdCx, cdCy, cdR * 0.14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0F172A.toInt() })
        canvas.drawCircle(cdCx, cdCy, cdR * 0.16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x99FFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale })
        canvas.restoreToCount(save)
        ClipDepth3dEffects.drawAnamorphicLensFlare(canvas, cdCx + cdR * 0.45f, cdCy - cdR * 0.45f, cdR * 1.4f, 0x7DD3FC, intensity = 0.45f + 0.4f * reactive.treble, scale = scale)

        val hypeY = jewel.bottom - 28f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, (spine.right + jewel.right) / 2f, hypeY, jewel.width() - spineW - 40f * scale,
            scale, input, 0xFF0F172A.toInt(), 0xFF0F172A.toInt(), typeface, textSizeSp = 21f,
            pillBgColor = 0xEE7DD3FC.toInt(), pillBorderColor = Color.WHITE,
        )
        if (!drewBrand) {
            canvas.drawText(input.theme.headerBadgeText, (spine.right + jewel.right) / 2f, hypeY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF7DD3FC.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER })
        }

        val inner = if (isLand) {
            RectF(cdCx + cdR + 34f * scale, jewel.top + 22f * scale, jewel.right - 22f * scale, hypeY - 26f * scale)
        } else {
            RectF(spine.right + 20f * scale, cdCy + cdR + 18f * scale, jewel.right - 20f * scale, hypeY - 24f * scale)
        }
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF8FAFC.toInt(),
            suppressDefaultCoverCard = true,
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            foregroundOverlay = { c ->
                val sweepFrac = ((timeMs % 4000L) / 4000f)
                ClipDepth3dEffects.drawGlassSpecularOverlay(c, jewel, 18f * scale, sweepFrac, alpha = (34 + 34 * reactive.treble).toInt().coerceIn(28, 76))
                ClipDepth3dEffects.drawBeveledMetallicFrame(c, jewel, 18f * scale, scale, primaryRgb = 0x7DD3FC, accentRgb = 0xF472B6, sweepFrac = sweepFrac, alphaScale = 0.72f + 0.28f * reactive.beatPulse)
            },
        )
    }

    private fun formatClock(timeMs: Long): String {
        val totalMin = (12 * 60 + (timeMs / 1000L / 60L).toInt()) % (24 * 60)
        val hh = ((totalMin / 60) % 12).let { if (it == 0) 12 else it }
        val mm = totalMin % 60
        val amPm = if (totalMin < 12 * 60) "AM" else "PM"
        return String.format("%d:%02d %s", hh, mm, amPm)
    }
}
