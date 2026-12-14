package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipPrintPaperRenderers {

    fun drawTypewriterPaper(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val sheet = RectF(w * 0.06f, h * 0.055f, w * 0.94f, h * 0.945f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, sheet, 6f * scale, 8f * scale, 10f * scale, 0x3A000000)
        canvas.drawRoundRect(sheet, 4f * scale, 4f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.theme.surfaceColor })

        val marginX = sheet.left + 56f * scale
        canvas.drawLine(marginX, sheet.top + 16f * scale, marginX, sheet.bottom - 16f * scale, Paint().apply { color = 0x55B91C1C; strokeWidth = 1.8f * scale })
        val holeColor = if (ClipRenderPrimitives.isBackgroundDark(input)) 0xAA0F172A.toInt() else 0x33000000
        for (hIdx in 0..2) {
            val hy = sheet.top + sheet.height() * (0.20f + hIdx * 0.30f)
            canvas.drawCircle(sheet.left + 26f * scale, hy, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = holeColor })
        }

        val inkColor = 0xFF231F20.toInt()
        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle)
        val letterText = if (handle.isNotEmpty()) "FROM THE DESK OF $handle" else "TYPEWRITER DRAFT // ARCHIVE 2026"
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = inkColor; textSize = 20f * scale; this.typeface = typeface }
        canvas.drawText(ClipRenderPrimitives.ellipsizeText(letterText, headPaint, sheet.width() - 154f * scale), marginX + 14f * scale, sheet.top + 44f * scale, headPaint)
        canvas.drawLine(marginX + 12f * scale, sheet.top + 56f * scale, sheet.right - 22f * scale, sheet.top + 56f * scale, Paint().apply { color = 0x44231F20; strokeWidth = 1.4f * scale })

        val stampCx = sheet.right - 56f * scale
        val stampCy = sheet.top + 56f * scale
        val save = canvas.save()
        canvas.rotate(-14f + sin(timeMs * 0.002).toFloat() * 3f, stampCx, stampCy)
        val stampR = 34f * scale * (1f + 0.05f * reactive.beatPulse)
        val stampRed = 0xFFB91C1C.toInt()
        canvas.drawCircle(stampCx, stampCy, stampR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = stampRed; style = Paint.Style.STROKE; strokeWidth = 3f * scale; alpha = 195 })
        canvas.drawCircle(stampCx, stampCy, stampR - 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = stampRed; style = Paint.Style.STROKE; strokeWidth = 1.2f * scale; alpha = 170 })
        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(canvas, logo, RectF(stampCx - 18f * scale, stampCy - 18f * scale, stampCx + 18f * scale, stampCy + 18f * scale), circular = true, filter = ClipCoverFilter.SEPIA_WARM, alpha = 205)
        } else {
            canvas.drawText("HI-FI", stampCx, stampCy + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = stampRed; alpha = 195; textSize = 15f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD); textAlign = Paint.Align.CENTER })
        }
        canvas.restoreToCount(save)

        for (i in 0 until 8) {
            val bx = marginX + 14f * scale + i * 10f * scale
            val bh = (4f + 11f * reactive.band(i * 2)) * scale
            canvas.drawRect(bx, sheet.bottom - 20f * scale - bh, bx + 6f * scale, sheet.bottom - 20f * scale, Paint().apply { color = if (i % 3 == 0) stampRed else inkColor; alpha = 135 })
        }
        if (input.branding.hasAnyBranding) {
            ClipRenderPrimitives.drawInlineBranding(canvas, sheet.right - 22f * scale, sheet.bottom - 26f * scale, sheet.width() * 0.65f, scale, input, inkColor, stampRed, typeface, textSizeSp = 21f, align = Paint.Align.RIGHT, logoFilter = ClipCoverFilter.SEPIA_WARM)
        } else {
            canvas.drawText(input.theme.footerBadgeText, sheet.right - 22f * scale, sheet.bottom - 20f * scale, Paint(headPaint).apply { alpha = 160; textAlign = Paint.Align.RIGHT; textSize = 16f * scale })
        }

        val inner = RectF(marginX + 14f * scale, sheet.top + 68f * scale, sheet.right - 24f * scale, sheet.bottom - 48f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = inkColor,
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES,
            coverShape = ClipCoverShape.STAMP,
            coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = 0xFFFFFFFF.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
            coverRotationDeg = -2.5f,
        )
    }

    fun drawNotebookDoodles(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val page = RectF(w * 0.055f, h * 0.045f, w * 0.945f, h * 0.955f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, page, 12f * scale, 6f * scale, 8f * scale, 0x30000000)
        canvas.drawRoundRect(page, 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.theme.surfaceColor })

        val rulePaint = Paint().apply { color = 0x4460A5FA; strokeWidth = 1.6f * scale }
        var ry = page.top + 74f * scale
        while (ry < page.bottom - 22f * scale) { canvas.drawLine(page.left + 12f * scale, ry, page.right - 12f * scale, ry, rulePaint); ry += 42f * scale }
        val pinkX = page.left + 64f * scale
        canvas.drawLine(pinkX, page.top, pinkX, page.bottom, Paint().apply { color = 0x77F43F5E; strokeWidth = 2f * scale })

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF64748B.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale }
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF334155.toInt() }
        val ringCount = (page.width() / (46f * scale)).toInt().coerceIn(7, 22)
        for (i in 0 until ringCount) {
            val rx = page.left + 32f * scale + (page.width() - 64f * scale) * (i / (ringCount - 1).coerceAtLeast(1).toFloat())
            canvas.drawCircle(rx, page.top + 18f * scale, 5.5f * scale, holePaint)
            canvas.drawArc(RectF(rx - 7f * scale, page.top - 14f * scale, rx + 7f * scale, page.top + 20f * scale), 170f, 200f, false, ringPaint)
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x991E3A8A.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.4f * scale; strokeCap = Paint.Cap.ROUND }
        canvas.save()
        canvas.rotate(sin(timeMs * 0.002).toFloat() * 14f, page.right - 36f * scale, page.top + 56f * scale)
        drawHandStar(canvas, page.right - 36f * scale, page.top + 56f * scale, (14f + 3.5f * reactive.beatPulse) * scale, inkPaint)
        canvas.restore()
        drawHandStar(canvas, page.left + 32f * scale, page.bottom - 52f * scale, (12f + 2.5f * reactive.treble) * scale, inkPaint)
        val waveP = Path()
        for (s in 0..16) {
            val t = s / 16f
            val dy = page.top + 130f * scale + t * (page.height() * 0.56f)
            val dx = page.left + 32f * scale + sin(t * 14.0 + timeMs * 0.006).toFloat() * (6f + 10f * reactive.band(s)) * scale
            if (s == 0) waveP.moveTo(dx, dy) else waveP.lineTo(dx, dy)
        }
        canvas.drawPath(waveP, inkPaint)

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, pinkX + 16f * scale, page.top + 50f * scale, page.right - pinkX - 72f * scale,
            scale, input, 0xFF1E293B.toInt(), input.effectiveAccentColor, typeface, textSizeSp = 22f,
            align = Paint.Align.LEFT, pillBgColor = 0xAAFEF08A.toInt(), circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("MY LYRIC JOURNAL ✎", pinkX + 18f * scale, page.top + 56f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1E3A8A.toInt(); textSize = 19f * scale; this.typeface = typeface })
        }

        val inner = RectF(pinkX + 14f * scale, page.top + 78f * scale, page.right - 20f * scale, page.bottom - 22f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF1E293B.toInt(),
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.NOTEBOOK_HIGHLIGHT,
            coverShape = ClipCoverShape.STAMP,
            coverBorderColor = 0xFFFFFFFF.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverRotationDeg = 6f,
            coverTiltYDeg = -10f,
        )
    }

    fun drawNewspaper(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val sheet = RectF(w * 0.045f, h * 0.045f, w * 0.955f, h * 0.955f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, sheet, 2f * scale, 6f * scale, 8f * scale, 0x30000000)
        canvas.drawRect(sheet, Paint().apply { color = input.theme.surfaceColor })
        val ink = 0xFF18181B.toInt()
        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink }

        val mastHeadY = sheet.top + 48f * scale
        canvas.drawText("THE DAILY CHORD", sheet.centerX(), mastHeadY, Paint(inkPaint).apply { textSize = 35f * scale; this.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER })
        val rule1Y = mastHeadY + 12f * scale
        val rule2Y = rule1Y + 30f * scale
        canvas.drawLine(sheet.left + 16f * scale, rule1Y, sheet.right - 16f * scale, rule1Y, Paint().apply { color = ink; strokeWidth = 3f * scale })
        canvas.drawLine(sheet.left + 16f * scale, rule2Y, sheet.right - 16f * scale, rule2Y, Paint().apply { color = ink; strokeWidth = 1.5f * scale })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val bannerCy = (rule1Y + rule2Y) / 2f
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, sheet.left + 20f * scale, bannerCy, sheet.width() * 0.64f, scale, input,
            ink, 0xFF7F1D1D.toInt(), typeface, textSizeSp = 19f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.NEWSPAPER_HALFTONE, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("SPECIAL EDITION • LATE FINAL", sheet.left + 20f * scale, bannerCy + 6f * scale, Paint(inkPaint).apply { textSize = 15f * scale; this.typeface = Typeface.SERIF })
        }
        for (b in 0..5) {
            val bh = (4f + 12f * reactive.band(b * 3)) * scale
            val bx = sheet.right - 122f * scale + b * 6f * scale
            canvas.drawRect(bx, bannerCy + 7f * scale - bh, bx + 4f * scale, bannerCy + 7f * scale, Paint().apply { color = ink; alpha = 180 })
        }
        canvas.drawText("VOL. IV", sheet.right - 20f * scale, bannerCy + 6f * scale, Paint(inkPaint).apply { textSize = 15f * scale; this.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); textAlign = Paint.Align.RIGHT })
        canvas.drawLine(sheet.left + 16f * scale, sheet.bottom - 26f * scale, sheet.right - 16f * scale, sheet.bottom - 26f * scale, Paint().apply { color = 0x6618181B; strokeWidth = 1.2f * scale })

        val inner = RectF(sheet.left + 20f * scale, rule2Y + 14f * scale, sheet.right - 20f * scale, sheet.bottom - 34f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = ink,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            coverFilter = ClipCoverFilter.NEWSPAPER_HALFTONE,
            coverBorderColor = ink,
            trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
            coverTiltYDeg = 0f,
        )
    }

    fun drawComicPop(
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
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x26FF1E56 }
            val step = 34f * scale
            val dotR = (6.5f + 2.5f * reactive.beatPulse) * scale
            var y = step / 2f
            var row = 0
            while (y < h) {
                var x = if (row % 2 == 0) step / 2f else step
                while (x < w) { canvas.drawCircle(x, y, dotR, dotPaint); x += step }
                y += step; row++
            }
        }

        val panel = RectF(w * 0.055f, h * 0.065f, w * 0.945f, h * 0.935f)
        canvas.drawRect(panel.left + 12f * scale, panel.top + 12f * scale, panel.right + 12f * scale, panel.bottom + 12f * scale, Paint().apply { color = 0xFF111111.toInt() })
        canvas.drawRect(panel, Paint().apply { color = input.theme.surfaceColor })
        canvas.drawRect(panel, Paint().apply { color = 0xFF111111.toInt(); style = Paint.Style.STROKE; strokeWidth = 7f * scale })

        val speedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x28111111; strokeWidth = (2.4f + 0.8f * reactive.beatPulse) * scale }
        for (a in 0..8) {
            val rad = Math.toRadians((125 + a * 7).toDouble())
            val len = (130f + 34f * reactive.energy) * scale
            canvas.drawLine(panel.right - 20f * scale, panel.top + 20f * scale, panel.right - 20f * scale + cos(rad).toFloat() * len, panel.top + 20f * scale + sin(rad).toFloat() * len, speedPaint)
        }

        val boxW = 74f * scale
        val boxH = 56f * scale
        val issueBox = RectF(panel.left + 12f * scale, panel.top + 12f * scale, panel.left + 12f * scale + boxW, panel.top + 12f * scale + boxH)
        canvas.drawRect(issueBox, Paint().apply { color = 0xFFFFE600.toInt() })
        canvas.drawRect(issueBox, Paint().apply { color = 0xFF111111.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale })
        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(canvas, logo, RectF(issueBox.left + 12f * scale, issueBox.top + 6f * scale, issueBox.right - 12f * scale, issueBox.bottom - 6f * scale), circular = false, cornerRadius = 4f * scale)
        } else {
            canvas.drawText("25¢", issueBox.centerX(), issueBox.centerY() + 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF111111.toInt(); textSize = 23f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD); textAlign = Paint.Align.CENTER })
        }

        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle)
        val capText = if (handle.isNotEmpty()) "ISSUE #1 • $handle" else "POP ART SOUNDTRACK!"
        val capLeft = issueBox.right + 10f * scale
        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF111111.toInt(); textSize = 22f * scale; this.typeface = typeface }
        val capW = min(capPaint.measureText(capText) + 32f * scale, panel.right - capLeft - 14f * scale)
        val capRect = RectF(capLeft, panel.top + 16f * scale, capLeft + capW, panel.top + 60f * scale)
        canvas.drawRect(capRect, Paint().apply { color = 0xFFFFE600.toInt() })
        canvas.drawRect(capRect, Paint().apply { color = 0xFF111111.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale })
        canvas.drawText(ClipRenderPrimitives.ellipsizeText(capText, capPaint, capRect.width() - 16f * scale), capRect.left + 12f * scale, capRect.centerY() + 7f * scale, capPaint)

        val inner = RectF(panel.left + 20f * scale, issueBox.bottom + 12f * scale, panel.right - 20f * scale, panel.bottom - 18f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF111111.toInt(),
            lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE,
            coverBorderColor = 0xFF111111.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            coverRotationDeg = -4.5f,
            coverTiltYDeg = 0f,
        )
    }

    fun drawMinimalClean(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (px, py) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.55f, scale, 10f)
        val margin = 44f * scale
        val topRuleY = margin + 40f * scale
        val botRuleY = h - margin - 42f * scale
        val darkBg = ClipRenderPrimitives.isBackgroundDark(input)
        val ink = if (darkBg) 0xFFF8FAFC.toInt() else 0xFF0F172A.toInt()
        val rulePaint = Paint().apply { color = if (darkBg) 0x44FFFFFF else 0x2A0F172A; strokeWidth = 1.6f * scale }

        val arcR = min(w, h) * (0.28f + 0.03f * reactive.bass)
        val arcP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveAccentColor
            alpha = (22 + 26 * reactive.energy).toInt().coerceIn(18, 68)
            style = Paint.Style.STROKE
            strokeWidth = 2f * scale
        }
        canvas.drawCircle(w * 0.82f + px, h * 0.24f + py, arcR, arcP)
        canvas.drawCircle(w * 0.82f + px, h * 0.24f + py, arcR * 0.62f, Paint(arcP).apply { alpha = (arcP.alpha * 0.65f).toInt() })
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.82f + px, h * 0.24f + py, arcR * 0.7f, input.effectiveAccentColor, peakAlpha = (24 + 28 * reactive.beatPulse).toInt())

        canvas.drawLine(margin, topRuleY, w - margin, topRuleY, rulePaint)
        canvas.drawLine(margin, botRuleY, w - margin, botRuleY, rulePaint)
        for (i in 0 until 12) {
            val tx = w * 0.5f - 66f * scale + i * 11f * scale
            val th = (3f + 12f * reactive.band(i * 2)) * scale
            canvas.drawLine(tx, topRuleY, tx, topRuleY - th, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor; strokeWidth = 2.4f * scale; strokeCap = Paint.Cap.ROUND })
        }
        canvas.drawText("NO. 01", margin, margin + 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor; textSize = 19f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD) })
        canvas.drawText("SWISS EDITION", w - margin, margin + 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (darkBg) 0xFFCBD5E1.toInt() else 0xFF64748B.toInt(); textSize = 15f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT; letterSpacing = 0.14f })

        val footY = (botRuleY + h - margin * 0.45f) * 0.5f
        ClipRenderPrimitives.drawInlineBranding(
            canvas, w * 0.5f, footY, w - margin * 2f, scale, input, ink, input.effectiveAccentColor, typeface,
            textSizeSp = 23f, shadowColor = if (darkBg) 0x88000000.toInt() else null,
        )

        val inner = RectF(margin, topRuleY + 20f * scale, w - margin, botRuleY - 20f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = ink,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            coverShape = ClipCoverShape.ARCH,
            coverBorderColor = input.effectiveAccentColor,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricTextShadowColor = if (darkBg) 0xAA000000.toInt() else null,
        )
    }

    fun drawPolaroidWall(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val speck = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x16000000 }
            val step = 44f * scale
            var y = step
            while (y < h) {
                var x = step
                while (x < w) { canvas.drawCircle(x + ((y.toInt() % 3) * 5f * scale), y, 2f * scale, speck); x += step }
                y += step
            }
        }

        val frameW: Float
        val frameH: Float
        val frameX: Float
        val frameY: Float
        if (isLand) {
            frameH = h * 0.78f; frameW = min(frameH * 0.82f, w * 0.36f); frameX = w * 0.06f; frameY = (h - frameH) / 2f
        } else {
            frameW = min(w * 0.54f, h * 0.39f); frameH = frameW * 1.24f; frameX = (w - frameW) / 2f; frameY = h * 0.06f
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val frameRect = RectF(frameX, frameY, frameX + frameW, frameY + frameH)
        val backSave = canvas.save()
        canvas.rotate(4.8f, frameRect.centerX(), frameRect.centerY())
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, frameRect, 4f * scale, 5f * scale, 8f * scale, 0x2A000000)
        canvas.drawRoundRect(frameRect, 4f * scale, 4f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF3EFE6.toInt() })
        canvas.restoreToCount(backSave)

        val save = canvas.save()
        canvas.rotate(-3.2f + sin(timeMs * 0.0014).toFloat() * 0.9f, frameRect.centerX(), frameRect.centerY())
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, frameRect, 4f * scale, 8f * scale, 12f * scale, 0x48000000)
        canvas.drawRoundRect(frameRect, 4f * scale, 4f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFCFAF5.toInt() })

        val photoPad = frameW * 0.08f
        val photoSize = frameW - photoPad * 2f
        val photoRect = RectF(frameRect.left + photoPad, frameRect.top + photoPad, frameRect.right - photoPad, frameRect.top + photoPad + photoSize)
        ClipRenderPrimitives.drawCoverBitmapStyled(canvas, input.coverArt, photoRect, cornerRadius = 2f * scale, borderColor = 0x22000000, borderWidth = 1.5f * scale, fallbackColor = input.effectiveAccentColor)
        ClipDepth3dEffects.drawGlassSpecularOverlay(canvas, photoRect, 2f * scale, sweepFrac = 0.28f + 0.1f * reactive.energy, alpha = 28)

        val chinCy = (photoRect.bottom + frameRect.bottom) / 2f
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(canvas, frameRect.centerX(), chinCy, frameW - photoPad * 1.5f, scale, input, 0xFF1C1917.toInt(), 0xFFE11D48.toInt(), typeface, textSizeSp = 21f)
        if (!drewBrand) {
            canvas.drawText(input.theme.headerBadgeText, frameRect.centerX(), chinCy + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF292524.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER })
        }

        val pinX = frameRect.centerX()
        val pinY = frameRect.top + 6f * scale
        canvas.drawCircle(pinX + 3f * scale, pinY + 5f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x44000000 })
        canvas.drawCircle(pinX, pinY, (10f + 1.2f * reactive.beatPulse) * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE11D48.toInt() })
        canvas.drawCircle(pinX - 3f * scale, pinY - 3f * scale, 3f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAAFFFFFF.toInt() })
        canvas.restoreToCount(save)

        val inner = if (isLand) {
            RectF(frameRect.right + 32f * scale, h * 0.08f, w * 0.94f, h * 0.92f)
        } else {
            RectF(w * 0.08f, frameRect.bottom + 14f * scale, w * 0.92f, h * 0.94f)
        }
        val darkBg = ClipRenderPrimitives.isBackgroundDark(input)
        val headerInk = if (darkBg) 0xFFF8FAFC.toInt() else 0xFF1C1917.toInt()
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = headerInk,
            suppressDefaultCoverCard = true,
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricTextShadowColor = if (darkBg) 0xAA000000.toInt() else null,
        ).copy(forceCenterHeaderText = true)
    }

    private fun drawHandStar(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val path = Path()
        for (i in 0..9) {
            val rad = Math.toRadians((i * 36 - 90).toDouble())
            val len = if (i % 2 == 0) r else r * 0.45f
            val x = cx + cos(rad).toFloat() * len
            val y = cy + sin(rad).toFloat() * len
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, paint)
    }
}
