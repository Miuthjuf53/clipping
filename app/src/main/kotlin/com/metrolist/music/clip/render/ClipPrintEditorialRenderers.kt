package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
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

internal object ClipPrintEditorialRenderers {

    fun drawTypewriterPaper(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val sheet = RectF(w * 0.06f, h * 0.055f, w * 0.94f, h * 0.945f)
        canvas.drawRoundRect(
            RectF(sheet.left + 8f * scale, sheet.top + 10f * scale, sheet.right + 8f * scale, sheet.bottom + 10f * scale),
            6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x38000000 }
        )
        canvas.drawRoundRect(sheet, 4f * scale, 4f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.theme.surfaceColor })

        val marginX = sheet.left + 58f * scale
        canvas.drawLine(marginX, sheet.top + 16f * scale, marginX, sheet.bottom - 16f * scale, Paint().apply {
            color = 0x55B91C1C; strokeWidth = 1.8f * scale
        })

        val inkColor = 0xFF231F20.toInt()
        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle)
        val letterText = if (handle.isNotEmpty()) "FROM THE DESK OF $handle" else "TYPEWRITER DRAFT // ARCHIVE 2026"
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor; textSize = 21f * scale; this.typeface = typeface
        }
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(letterText, headPaint, sheet.width() - 154f * scale),
            marginX + 14f * scale, sheet.top + 44f * scale, headPaint
        )
        canvas.drawLine(marginX + 12f * scale, sheet.top + 56f * scale, sheet.right - 22f * scale, sheet.top + 56f * scale, Paint().apply {
            color = 0x44231F20; strokeWidth = 1.4f * scale
        })

        // Tilted red inked rubber stamp (with logo if provided, or "CERTIFIED HI-FI")
        val stampCx = sheet.right - 56f * scale
        val stampCy = sheet.top + 56f * scale
        val save = canvas.save()
        canvas.rotate(-14f, stampCx, stampCy)
        val stampR = 34f * scale
        val stampRed = 0xFFB91C1C.toInt()
        canvas.drawCircle(stampCx, stampCy, stampR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampRed; style = Paint.Style.STROKE; strokeWidth = 3f * scale; alpha = 195
        })
        canvas.drawCircle(stampCx, stampCy, stampR - 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampRed; style = Paint.Style.STROKE; strokeWidth = 1.2f * scale; alpha = 170
        })
        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(
                canvas, logo, RectF(stampCx - 18f * scale, stampCy - 18f * scale, stampCx + 18f * scale, stampCy + 18f * scale),
                circular = true, filter = ClipCoverFilter.SEPIA_WARM, alpha = 205
            )
        } else {
            canvas.drawText("HI-FI", stampCx, stampCy + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = stampRed; alpha = 195; textSize = 15f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD); textAlign = Paint.Align.CENTER
            })
        }
        canvas.restoreToCount(save)

        // Signature line at bottom-right
        if (input.branding.hasAnyBranding) {
            ClipRenderPrimitives.drawInlineBranding(
                canvas, sheet.right - 22f * scale, sheet.bottom - 28f * scale, sheet.width() * 0.72f,
                scale, input, inkColor, stampRed, typeface, textSizeSp = 22f, align = Paint.Align.RIGHT,
                logoFilter = ClipCoverFilter.SEPIA_WARM,
            )
        } else {
            canvas.drawText(input.theme.footerBadgeText, sheet.right - 22f * scale, sheet.bottom - 20f * scale, Paint(headPaint).apply {
                alpha = 160; textAlign = Paint.Align.RIGHT; textSize = 16f * scale
            })
        }

        val inner = RectF(marginX + 16f * scale, sheet.top + 70f * scale, sheet.right - 26f * scale, sheet.bottom - 50f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = inkColor,
            coverFilter = ClipCoverFilter.SEPIA_WARM, coverShape = ClipCoverShape.STAMP,
            coverBorderColor = 0xFFFFFFFF.toInt(), forceLandscapeSideBySide = w > h * 1.18f,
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
        canvas.drawRoundRect(page, 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.theme.surfaceColor })

        val rulePaint = Paint().apply { color = 0x4460A5FA; strokeWidth = 1.6f * scale }
        var ry = page.top + 74f * scale
        while (ry < page.bottom - 22f * scale) {
            canvas.drawLine(page.left + 12f * scale, ry, page.right - 12f * scale, ry, rulePaint)
            ry += 42f * scale
        }
        val pinkX = page.left + 64f * scale
        canvas.drawLine(pinkX, page.top, pinkX, page.bottom, Paint().apply { color = 0x77F43F5E; strokeWidth = 2f * scale })

        // Wire spiral rings along top edge
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF64748B.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale
        }
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF334155.toInt() }
        val ringCount = (page.width() / (46f * scale)).toInt().coerceIn(7, 22)
        for (i in 0 until ringCount) {
            val rx = page.left + 32f * scale + (page.width() - 64f * scale) * (i / (ringCount - 1).coerceAtLeast(1).toFloat())
            canvas.drawCircle(rx, page.top + 18f * scale, 5.5f * scale, holePaint)
            canvas.drawArc(RectF(rx - 7f * scale, page.top - 14f * scale, rx + 7f * scale, page.top + 20f * scale), 170f, 200f, false, ringPaint)
        }

        // Animated tiny spinning doodles in margins
        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x991E3A8A.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.4f * scale; strokeCap = Paint.Cap.ROUND
        }
        val doodleSpin = sin(timeMs * 0.002).toFloat() * 12f
        canvas.save()
        canvas.rotate(doodleSpin, page.right - 36f * scale, page.top + 56f * scale)
        drawHandStar(canvas, page.right - 36f * scale, page.top + 56f * scale, 14f * scale, inkPaint)
        canvas.restore()
        drawHandStar(canvas, page.left + 32f * scale, page.bottom - 52f * scale, 12f * scale, inkPaint)

        // Washi-tape sticky note header lockup
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, pinkX + 16f * scale, page.top + 50f * scale, page.right - pinkX - 72f * scale,
            scale, input, 0xFF1E293B.toInt(), input.effectiveAccentColor, typeface, textSizeSp = 22f,
            align = Paint.Align.LEFT, pillBgColor = 0xAAFEF08A.toInt(), circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("MY LYRIC JOURNAL ✎", pinkX + 18f * scale, page.top + 56f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF1E3A8A.toInt(); textSize = 19f * scale; this.typeface = typeface
            })
        }

        val inner = RectF(pinkX + 18f * scale, page.top + 80f * scale, page.right - 22f * scale, page.bottom - 24f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF1E293B.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.NOTEBOOK_HIGHLIGHT,
            coverShape = ClipCoverShape.STAMP, coverBorderColor = 0xFFFFFFFF.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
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
        canvas.drawRect(sheet, Paint().apply { color = input.theme.surfaceColor })
        val ink = 0xFF18181B.toInt()
        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink }

        val mastHeadY = sheet.top + 48f * scale
        canvas.drawText("THE DAILY CHORD", sheet.centerX(), mastHeadY, Paint(inkPaint).apply {
            textSize = 36f * scale; this.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER
        })
        val rule1Y = mastHeadY + 12f * scale
        val rule2Y = rule1Y + 30f * scale
        canvas.drawLine(sheet.left + 16f * scale, rule1Y, sheet.right - 16f * scale, rule1Y, Paint().apply { color = ink; strokeWidth = 3f * scale })
        canvas.drawLine(sheet.left + 16f * scale, rule2Y, sheet.right - 16f * scale, rule2Y, Paint().apply { color = ink; strokeWidth = 1.5f * scale })

        val bannerCy = (rule1Y + rule2Y) / 2f
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, sheet.left + 20f * scale, bannerCy, sheet.width() * 0.70f, scale, input,
            ink, 0xFF7F1D1D.toInt(), typeface, textSizeSp = 19f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.NEWSPAPER_HALFTONE, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("SPECIAL EDITION • LATE FINAL", sheet.left + 20f * scale, bannerCy + 6f * scale, Paint(inkPaint).apply {
                textSize = 15f * scale; this.typeface = Typeface.SERIF
            })
        }
        canvas.drawText("VOL. IV", sheet.right - 20f * scale, bannerCy + 6f * scale, Paint(inkPaint).apply {
            textSize = 15f * scale; this.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); textAlign = Paint.Align.RIGHT
        })

        // Editorial column rule & bottom dateline
        canvas.drawLine(sheet.left + 16f * scale, sheet.bottom - 26f * scale, sheet.right - 16f * scale, sheet.bottom - 26f * scale, Paint().apply {
            color = 0x6618181B; strokeWidth = 1.2f * scale
        })

        val inner = RectF(sheet.left + 24f * scale, rule2Y + 14f * scale, sheet.right - 24f * scale, sheet.bottom - 36f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = ink,
            coverFilter = ClipCoverFilter.NEWSPAPER_HALFTONE, coverBorderColor = ink, coverBorderWidthDp = 1.8f,
            forceLandscapeSideBySide = w > h * 1.18f,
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
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x26FF1E56 }
            val step = 34f * scale
            var y = step / 2f
            var row = 0
            while (y < h) {
                var x = if (row % 2 == 0) step / 2f else step
                while (x < w) {
                    canvas.drawCircle(x, y, 7f * scale, dotPaint)
                    x += step
                }
                y += step
                row++
            }
        }

        val panel = RectF(w * 0.055f, h * 0.065f, w * 0.945f, h * 0.935f)
        canvas.drawRect(panel.left + 12f * scale, panel.top + 12f * scale, panel.right + 12f * scale, panel.bottom + 12f * scale, Paint().apply { color = 0xFF111111.toInt() })
        canvas.drawRect(panel, Paint().apply { color = input.theme.surfaceColor })
        canvas.drawRect(panel, Paint().apply { color = 0xFF111111.toInt(); style = Paint.Style.STROKE; strokeWidth = 7f * scale })

        val speedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x26111111; strokeWidth = 2.5f * scale }
        for (a in 0..8) {
            val rad = Math.toRadians((125 + a * 7).toDouble())
            canvas.drawLine(
                panel.right - 20f * scale, panel.top + 20f * scale,
                panel.right - 20f * scale + cos(rad).toFloat() * 140f * scale,
                panel.top + 20f * scale + sin(rad).toFloat() * 140f * scale,
                speedPaint,
            )
        }

        val boxW = 74f * scale
        val boxH = 56f * scale
        val issueBox = RectF(panel.left + 12f * scale, panel.top + 12f * scale, panel.left + 12f * scale + boxW, panel.top + 12f * scale + boxH)
        canvas.drawRect(issueBox, Paint().apply { color = 0xFFFFE600.toInt() })
        canvas.drawRect(issueBox, Paint().apply { color = 0xFF111111.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale })
        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(
                canvas, logo, RectF(issueBox.left + 12f * scale, issueBox.top + 6f * scale, issueBox.right - 12f * scale, issueBox.bottom - 6f * scale),
                circular = false, cornerRadius = 4f * scale
            )
        } else {
            canvas.drawText("25¢", issueBox.centerX(), issueBox.centerY() + 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF111111.toInt(); textSize = 23f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD); textAlign = Paint.Align.CENTER
            })
        }

        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle)
        val capText = if (handle.isNotEmpty()) "ISSUE #1 • $handle" else "POP ART SOUNDTRACK!"
        val capLeft = issueBox.right + 10f * scale
        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF111111.toInt(); textSize = 22f * scale; this.typeface = typeface }
        val capW = min(capPaint.measureText(capText) + 32f * scale, panel.right - capLeft - 14f * scale)
        val capRect = RectF(capLeft, panel.top + 16f * scale, capLeft + capW, panel.top + 60f * scale)
        canvas.drawRect(capRect, Paint().apply { color = 0xFFFFE600.toInt() })
        canvas.drawRect(capRect, Paint().apply { color = 0xFF111111.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale })
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(capText, capPaint, capRect.width() - 16f * scale),
            capRect.left + 12f * scale, capRect.centerY() + 7f * scale, capPaint
        )

        val inner = RectF(panel.left + 24f * scale, issueBox.bottom + 14f * scale, panel.right - 24f * scale, panel.bottom - 20f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF111111.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE, forceLandscapeSideBySide = w > h * 1.18f,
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
        // Redesigned: Pure Cardless Swiss Gallery Poster — no rounded card wrapper!
        val margin = 44f * scale
        val topRuleY = margin + 40f * scale
        val botRuleY = h - margin - 42f * scale
        val ink = 0xFF0F172A.toInt()
        val rulePaint = Paint().apply { color = 0x2A0F172A; strokeWidth = 1.6f * scale }

        canvas.drawLine(margin, topRuleY, w - margin, topRuleY, rulePaint)
        canvas.drawLine(margin, botRuleY, w - margin, botRuleY, rulePaint)

        canvas.drawText("NO. 01", margin, margin + 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveAccentColor; textSize = 19f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
        })
        canvas.drawText("SWISS EDITION", w - margin, margin + 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF64748B.toInt(); textSize = 15f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
            letterSpacing = 0.14f
        })

        // Bottom crisp Swiss signature directly on clean canvas (no pill)
        val footY = (botRuleY + h - margin * 0.45f) * 0.5f
        ClipRenderPrimitives.drawInlineBranding(
            canvas, w * 0.5f, footY, w - margin * 2f, scale, input,
            ink, input.effectiveAccentColor, typeface, textSizeSp = 23f,
        )

        val inner = RectF(margin, topRuleY + 20f * scale, w - margin, botRuleY - 20f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = ink,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = input.effectiveAccentColor,
            forceLandscapeSideBySide = w > h * 1.18f,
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
                while (x < w) {
                    canvas.drawCircle(x + ((y.toInt() % 3) * 5f * scale), y, 2f * scale, speck)
                    x += step
                }
                y += step
            }
        }

        val frameW: Float
        val frameH: Float
        val frameX: Float
        val frameY: Float
        if (isLand) {
            frameH = h * 0.78f
            frameW = min(frameH * 0.82f, w * 0.36f)
            frameX = w * 0.06f
            frameY = (h - frameH) / 2f
        } else {
            frameW = min(w * 0.56f, h * 0.40f)
            frameH = frameW * 1.24f
            frameX = (w - frameW) / 2f
            frameY = h * 0.065f
        }

        val frameRect = RectF(frameX, frameY, frameX + frameW, frameY + frameH)
        val save = canvas.save()
        canvas.rotate(-2.4f, frameRect.centerX(), frameRect.centerY())

        canvas.drawRoundRect(
            RectF(frameRect.left + 8f * scale, frameRect.top + 10f * scale, frameRect.right + 8f * scale, frameRect.bottom + 10f * scale),
            6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x44000000 }
        )
        canvas.drawRoundRect(frameRect, 4f * scale, 4f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFCFAF5.toInt() })

        val photoPad = frameW * 0.08f
        val photoSize = frameW - photoPad * 2f
        val photoRect = RectF(frameRect.left + photoPad, frameRect.top + photoPad, frameRect.right - photoPad, frameRect.top + photoPad + photoSize)
        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas, input.coverArt, photoRect, cornerRadius = 2f * scale,
            borderColor = 0x22000000, borderWidth = 1.5f * scale, fallbackColor = input.effectiveAccentColor
        )

        val chinCy = (photoRect.bottom + frameRect.bottom) / 2f
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, frameRect.centerX(), chinCy, frameW - photoPad * 1.5f, scale, input,
            0xFF1C1917.toInt(), 0xFFE11D48.toInt(), typeface, textSizeSp = 21f,
        )
        if (!drewBrand) {
            canvas.drawText(input.theme.headerBadgeText, frameRect.centerX(), chinCy + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF292524.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val pinX = frameRect.centerX()
        val pinY = frameRect.top + 6f * scale
        canvas.drawCircle(pinX + 3f * scale, pinY + 5f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x44000000 })
        canvas.drawCircle(pinX, pinY, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE11D48.toInt() })
        canvas.drawCircle(pinX - 3f * scale, pinY - 3f * scale, 3f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAAFFFFFF.toInt() })
        canvas.restoreToCount(save)

        return if (isLand) {
            val rightLeft = frameRect.right + 36f * scale
            ClipContentRegion(
                contentBounds = RectF(rightLeft, h * 0.08f, w * 0.94f, h * 0.92f),
                coverRect = photoRect,
                lyricBounds = RectF(rightLeft, h * 0.22f, w * 0.94f, h * 0.92f),
                titleY = h * 0.13f, artistY = h * 0.19f, headerTextColor = 0xFF1C1917.toInt(),
                suppressDefaultCoverCard = true, forceCenterHeaderText = true,
            )
        } else {
            val inner = RectF(w * 0.08f, frameRect.bottom + 14f * scale, w * 0.92f, h * 0.94f)
            ClipRenderPrimitives.computeAdaptiveLayout(
                inner = inner, scale = scale, input = input, headerColor = 0xFF1C1917.toInt(),
                suppressDefaultCoverCard = true,
            )
        }
    }

    fun drawBlueprint(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val minorPaint = Paint().apply { color = 0x1AFFFFFF; strokeWidth = 1f }
        val majorPaint = Paint().apply { color = 0x3AFFFFFF; strokeWidth = 1.6f * scale }
        val step = 32f * scale
        var gx = 0f
        var col = 0
        while (gx < w) {
            canvas.drawLine(gx, 0f, gx, h, if (col % 4 == 0) majorPaint else minorPaint)
            gx += step
            col++
        }
        var gy = 0f
        var row = 0
        while (gy < h) {
            canvas.drawLine(0f, gy, w, gy, if (row % 4 == 0) majorPaint else minorPaint)
            gy += step
            row++
        }

        // Architectural drafting compass arc sweep in corner
        val compassP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x337DD3FC; style = Paint.Style.STROKE; strokeWidth = 2f * scale
            pathEffect = DashPathEffect(floatArrayOf(12f * scale, 6f * scale), (timeMs / 25f))
        }
        canvas.drawCircle(w * 0.18f, h * 0.22f, min(w, h) * 0.28f, compassP)

        val sheet = RectF(22f * scale, 22f * scale, w - 22f * scale, h - 22f * scale)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xEEFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale }
        canvas.drawRect(sheet, linePaint)
        canvas.drawRect(RectF(sheet.left + 8f * scale, sheet.top + 8f * scale, sheet.right - 8f * scale, sheet.bottom - 8f * scale), Paint(linePaint).apply {
            strokeWidth = 1.2f * scale; alpha = 150
        })

        // Engineering Title Block in bottom-right corner
        val tbW = min(sheet.width() * 0.68f, 480f * scale)
        val tbH = 58f * scale
        val tb = RectF(sheet.right - 8f * scale - tbW, sheet.bottom - 8f * scale - tbH, sheet.right - 8f * scale, sheet.bottom - 8f * scale)
        canvas.drawRect(tb, Paint().apply { color = 0xDD0A2E54.toInt() })
        canvas.drawRect(tb, linePaint)
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, tb.centerX(), tb.centerY(), tb.width() - 24f * scale, scale, input,
            Color.WHITE, 0xFF7DD3FC.toInt(), typeface, textSizeSp = 21f,
            logoFilter = ClipCoverFilter.CYAN_BLUEPRINT, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("DWG NO. A-101 // SCALE 1:1", tb.centerX(), tb.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFBAE6FD.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x88BAE6FD.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale
            pathEffect = DashPathEffect(floatArrayOf(10f * scale, 6f * scale), 0f)
        }
        canvas.drawLine(sheet.left + 24f * scale, sheet.top + 28f * scale, sheet.right - 24f * scale, sheet.top + 28f * scale, dashPaint)

        val inner = RectF(sheet.left + 24f * scale, sheet.top + 42f * scale, sheet.right - 24f * scale, tb.top - 12f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            coverFilter = ClipCoverFilter.CYAN_BLUEPRINT, coverShape = ClipCoverShape.HEXAGON,
            coverBorderColor = 0xFF7DD3FC.toInt(), forceLandscapeSideBySide = w > h * 1.18f,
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
        val phone = RectF(w * 0.055f, h * 0.05f, w * 0.945f, h * 0.95f)
        canvas.drawRoundRect(phone, 32f * scale, 32f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.theme.surfaceColor })
        canvas.drawRoundRect(phone, 32f * scale, 32f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.theme.borderColor; style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })

        val topBarH = 78f * scale
        val save = canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(phone, 32f * scale, 32f * scale, Path.Direction.CW) })
        canvas.drawRect(phone.left, phone.top, phone.right, phone.top + topBarH, Paint().apply { color = Color.WHITE })
        canvas.drawLine(phone.left, phone.top + topBarH, phone.right, phone.top + topBarH, Paint().apply { color = 0xFFE2E8F0.toInt(); strokeWidth = 1.8f * scale })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, phone.left + 22f * scale, phone.top + topBarH * 0.40f, phone.width() - 60f * scale,
            scale, input, 0xFF0F172A.toInt(), input.effectiveAccentColor, typeface, textSizeSp = 23f, align = Paint.Align.LEFT,
        )
        if (!drewBrand) {
            canvas.drawText("Lyric Thread", phone.left + 24f * scale, phone.top + 38f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF0F172A.toInt(); textSize = 23f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
            })
        }
        canvas.drawCircle(phone.left + 28f * scale, phone.top + topBarH - 16f * scale, 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF22C55E.toInt() })
        canvas.drawText("Active now • Voice clip", phone.left + 40f * scale, phone.top + topBarH - 11f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF64748B.toInt(); textSize = 15f * scale; this.typeface = typeface
        })

        // Animated 3-dot typing indicator pill above composer bar
        val compRect = RectF(phone.left + 18f * scale, phone.bottom - 54f * scale, phone.right - 18f * scale, phone.bottom - 14f * scale)
        val typingRect = RectF(phone.left + 22f * scale, compRect.top - 34f * scale, phone.left + 88f * scale, compRect.top - 8f * scale)
        canvas.drawRoundRect(typingRect, 13f * scale, 13f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE2E8F0.toInt() })
        for (d in 0..2) {
            val bounce = sin(timeMs * 0.008 - d * 0.9).toFloat().coerceAtLeast(0f) * 4f * scale
            canvas.drawCircle(typingRect.left + 19f * scale + d * 14f * scale, typingRect.centerY() - bounce, 3.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF64748B.toInt()
            })
        }

        canvas.drawRoundRect(compRect, 20f * scale, 20f * scale, Paint().apply { color = Color.WHITE })
        canvas.drawRoundRect(compRect, 20f * scale, 20f * scale, Paint().apply { color = 0xFFD8DEE9.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.5f * scale })
        canvas.drawText("Message...", compRect.left + 18f * scale, compRect.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF94A3B8.toInt(); textSize = 17f * scale; this.typeface = typeface
        })
        canvas.drawCircle(compRect.right - 20f * scale, compRect.centerY(), 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor })
        canvas.restoreToCount(save)

        val inner = RectF(phone.left + 22f * scale, phone.top + topBarH + 14f * scale, phone.right - 22f * scale, typingRect.top - 10f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF0F172A.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CHAT_BUBBLE, coverShape = ClipCoverShape.CIRCLE,
            forceLandscapeSideBySide = w > h * 1.18f,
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
        val board = RectF(w * 0.045f, h * 0.055f, w * 0.955f, h * 0.945f)
        canvas.drawRoundRect(board, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF15181E.toInt() })
        canvas.drawRoundRect(board, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF3F4654.toInt(); style = Paint.Style.STROKE; strokeWidth = 4f * scale
        })

        val hdrRect = RectF(board.left + 14f * scale, board.top + 14f * scale, board.right - 14f * scale, board.top + 64f * scale)
        canvas.drawRoundRect(hdrRect, 8f * scale, 8f * scale, Paint().apply { color = 0xFF0D0F13.toInt() })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, hdrRect.left + 14f * scale, hdrRect.centerY(), hdrRect.width() * 0.62f, scale, input,
            0xFFFFD166.toInt(), 0xFFFFD166.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT,
            circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("DEPARTURES", hdrRect.left + 16f * scale, hdrRect.centerY() + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFD166.toInt(); textSize = 20f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
            })
        }
        val blink = ((timeMs / 650L) % 2L) == 0L
        canvas.drawText(if (blink) "BOARDING" else "GATE A12", hdrRect.right - 14f * scale, hdrRect.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (blink) 0xFF22C55E.toInt() else 0xFFFFD166.toInt(); textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(board.left + 22f * scale, hdrRect.bottom + 14f * scale, board.right - 22f * scale, board.bottom - 20f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFF3F4F6.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SPLIT_FLAP_TILES, forceLandscapeSideBySide = w > h * 1.18f,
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
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x2600FF66; textSize = 18f * scale; this.typeface = typeface
            }
            val glyphs = listOf("0", "1", "λ", "§", ">", "$", "#")
            val cols = 12
            val stepX = w / cols
            for (c in 0 until cols) {
                val base = ((timeMs / 95L + c * 7) % 18).toInt()
                val gy = (base / 18f) * h
                canvas.drawText(glyphs[(c + base) % glyphs.size], stepX * c + 10f * scale, gy, glyphPaint)
            }
        }

        val term = RectF(w * 0.05f, h * 0.055f, w * 0.95f, h * 0.945f)
        canvas.drawRoundRect(term, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.theme.surfaceColor })
        canvas.drawRoundRect(term, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.theme.borderColor; style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })

        val barH = 44f * scale
        canvas.drawRect(term.left + 2f * scale, term.top + 2f * scale, term.right - 2f * scale, term.top + barH, Paint().apply { color = 0xFF0A140D.toInt() })
        canvas.drawCircle(term.left + 22f * scale, term.top + barH / 2f, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF5F56.toInt() })
        canvas.drawCircle(term.left + 42f * scale, term.top + barH / 2f, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFBD2E.toInt() })
        canvas.drawCircle(term.left + 62f * scale, term.top + barH / 2f, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF27C93F.toInt() })

        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(
                canvas, logo, RectF(term.right - 40f * scale, term.top + 9f * scale, term.right - 14f * scale, term.top + 35f * scale),
                circular = false, cornerRadius = 4f * scale, filter = ClipCoverFilter.MONOCHROME_GREEN
            )
        }
        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle).removePrefix("@")
        val prompt = if (handle.isNotEmpty()) "$handle@metrolist:~$ play" else "root@metrolist:~$ play --sync"
        val promptPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveHighlightTextColor; textSize = 20f * scale; this.typeface = typeface
        }
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(prompt, promptPaint, term.width() - 40f * scale),
            term.left + 18f * scale, term.top + barH + 28f * scale, promptPaint
        )

        val inner = RectF(term.left + 22f * scale, term.top + barH + 44f * scale, term.right - 22f * scale, term.bottom - 20f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = input.effectiveHighlightTextColor,
            coverFilter = ClipCoverFilter.MONOCHROME_GREEN, forceLandscapeSideBySide = w > h * 1.18f,
        )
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
