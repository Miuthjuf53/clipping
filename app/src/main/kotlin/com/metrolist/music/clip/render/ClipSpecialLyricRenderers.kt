package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipLyricLine
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipWordTiming
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipSpecialLyricRenderers {

    fun drawSpecialPresentation(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ): Boolean {
        val bounds = region.lyricBounds
        if (bounds.width() < 24f || bounds.height() < 24f) return false

        val save = canvas.save()
        if (region.lyricTiltXDeg != 0f || region.lyricTiltYDeg != 0f || region.lyricRotationDeg != 0f) {
            ClipDepth3dEffects.with3dTransform(
                canvas = canvas,
                pivotX = bounds.centerX(),
                pivotY = bounds.centerY(),
                rotXDeg = region.lyricTiltXDeg,
                rotYDeg = region.lyricTiltYDeg,
                rotZDeg = region.lyricRotationDeg,
            ) {
                dispatchPresentation(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            }
        } else {
            dispatchPresentation(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
        }
        canvas.restoreToCount(save)
        return true
    }

    private fun dispatchPresentation(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        when (region.lyricPresentation) {
            ClipLyricPresentation.SINGLE_WORD_SMASH ->
                drawSingleWordSmash(canvas, region, scale, input, timeMs, typeface, activeLine, nextLine)
            ClipLyricPresentation.CHAT_CONVERSATION_STACK ->
                drawChatStack(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.TERMINAL_LOG_STREAM ->
                drawTerminalStream(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.SPLIT_FLAP_BOARD_GRID ->
                drawSplitFlapGrid(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.EDITORIAL_PULL_QUOTE ->
                drawEditorialPullQuote(canvas, region, scale, input, timeMs, typeface, activeLine, nextLine)
            ClipLyricPresentation.HUD_TELEMETRY_LOCK ->
                drawHudTelemetryLock(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.VERTICAL_TOKYO_NEON ->
                drawVerticalTokyoNeon(canvas, region, scale, input, timeMs, typeface, activeLine, nextLine)
            ClipLyricPresentation.KARAOKE_BOUNCING_STAGE ->
                drawKaraokeBouncingStage(canvas, region, scale, input, timeMs, typeface, activeLine, nextLine)
            ClipLyricPresentation.VERTICAL_RECEIPT_ITEMS ->
                drawVerticalReceiptItems(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES ->
                drawHandwrittenStagger(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.POETIC_DRIFT_STANZA ->
                drawPoeticDrift(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.SUBTITLE_WIDESCREEN_CINEMA ->
                drawCinemaSubtitles(canvas, region, scale, input, timeMs, typeface, activeLine)
            ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON ->
                drawDiagonalKineticRibbon(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.FLOATING_TAPE_INLAY ->
                drawFloatingTapeInlay(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.PERSPECTIVE_HORIZON_SCROLL ->
                drawPerspectiveHorizonScroll(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.STANDARD_TRIO -> Unit
        }
    }

    private fun drawSingleWordSmash(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val activeWord = activeLine.words.firstOrNull { timeMs in it.startMs..it.endMs }
            ?: activeLine.words.lastOrNull { timeMs >= it.startMs }
            ?: activeLine.words.firstOrNull()
            ?: return

        val wordProg = ((timeMs - activeWord.startMs).toFloat() /
            (activeWord.endMs - activeWord.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
        val pop = 1f + 0.16f * sin(min(wordProg * 1.4f, 1f) * PI).toFloat()

        val maxW = bounds.width() * 0.88f
        var heroSize = (input.theme.baseTextSizePx * 1.85f * region.lyricFontScale * scale)
            .coerceIn(34f * scale, bounds.height() * 0.42f)
        val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = heroSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        while (heroPaint.measureText(activeWord.text) > maxW && heroSize > 26f * scale) {
            heroSize *= 0.88f
            heroPaint.textSize = heroSize
        }

        val tilt = if (activeWord.text.length % 2 == 0) -3.5f else 3.2f
        val cy = bounds.centerY() - 8f * scale

        canvas.save()
        canvas.translate(bounds.centerX(), cy)
        canvas.rotate(tilt)
        canvas.scale(pop, pop)

        // Action burst / punch backdrop behind the giant word
        if (region.lyricSurfaceStyle == ClipLyricSurfaceStyle.COMIC_OUTLINE ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.RANSOM_CUTOUT
        ) {
            val wHalf = heroPaint.measureText(activeWord.text) * 0.56f + 16f * scale
            val hHalf = heroSize * 0.62f
            val box = RectF(-wHalf, -hHalf, wHalf, hHalf)
            canvas.drawRect(
                RectF(box.left + 6f * scale, box.top + 6f * scale, box.right + 6f * scale, box.bottom + 6f * scale),
                Paint().apply { color = 0xFF0A0A0C.toInt() },
            )
            canvas.drawRect(box, Paint().apply { color = input.effectiveAccentColor })
            canvas.drawRect(box, Paint().apply {
                color = 0xFF111111.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale
            })
        }

        val fm = heroPaint.fontMetrics
        val textBaseline = -(fm.ascent + fm.descent) / 2f
        val strokePaint = Paint(heroPaint).apply {
            style = Paint.Style.STROKE
            strokeWidth = 7f * scale
            strokeJoin = Paint.Join.ROUND
            color = 0xEE09090D.toInt()
        }
        canvas.drawText(activeWord.text, 0f, textBaseline, strokePaint)
        heroPaint.color = input.effectiveHighlightTextColor
        region.lyricTextShadowColor?.let { heroPaint.setShadowLayer(12f * scale, 0f, 3f * scale, it) }
        canvas.drawText(activeWord.text, 0f, textBaseline, heroPaint)
        canvas.restore()

        // Full line phrase pill tucked cleanly above/below for lyrical continuity
        val phraseY = (cy + heroSize * 0.78f).coerceAtMost(bounds.bottom - 24f * scale)
        val phrasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectivePrimaryTextColor
            alpha = 200
            textSize = (heroSize * 0.34f).coerceIn(15f * scale, 22f * scale)
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(activeLine.text, phrasePaint, maxW),
            bounds.centerX(),
            phraseY,
            phrasePaint,
        )
        if (nextLine != null && phraseY + 24f * scale < bounds.bottom) {
            phrasePaint.alpha = 115
            phrasePaint.textSize *= 0.85f
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText(nextLine.text, phrasePaint, maxW * 0.86f),
                bounds.centerX(),
                phraseY + 22f * scale,
                phrasePaint,
            )
        }
    }

    private fun drawChatStack(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 0.76f * region.lyricFontScale * scale)
            .coerceIn(16f * scale, 28f * scale)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val padX = 16f * scale
        val padY = 10f * scale
        val maxBubbleW = bounds.width() * 0.78f
        val gapY = 12f * scale

        val rows = buildList {
            if (prevLine != null) add(Triple(prevLine, false, 185))
            add(Triple(activeLine, true, 255))
            if (nextLine != null) add(Triple(nextLine, false, 150))
        }

        // Measure vertical stack height so bubbles anchor neatly inside lyricBounds
        val measured = rows.map { (line, isActive, alpha) ->
            val wrapped = wrapLine(line.text, paint, maxBubbleW - padX * 2f).take(2)
            val lineH = fontSize * 1.24f
            val bw = (wrapped.maxOfOrNull { paint.measureText(it) } ?: 40f * scale) + padX * 2f
            val bh = wrapped.size * lineH + padY * 2f
            BubbleItem(line, wrapped, bw.coerceAtMost(maxBubbleW), bh, isActive, alpha)
        }
        val totalH = measured.sumOf { it.h.toDouble() }.toFloat() + gapY * (measured.size - 1).coerceAtLeast(0)
        var cursorY = (bounds.centerY() - totalH / 2f).coerceAtLeast(bounds.top + 4f * scale)

        measured.forEachIndexed { idx, item ->
            val isOutgoing = (item.line.index % 2 == 0)
            val bxLeft = if (isOutgoing) bounds.right - item.w - 8f * scale else bounds.left + 8f * scale
            val rect = RectF(bxLeft, cursorY, bxLeft + item.w, cursorY + item.h)
            val bgCol = when {
                item.isActive && isOutgoing -> input.effectiveAccentColor
                item.isActive -> 0xFF1E293B.toInt()
                isOutgoing -> 0xFFDCE7FE.toInt()
                else -> 0xFFF1F5F9.toInt()
            }
            val txtCol = when {
                item.isActive -> Color.WHITE
                else -> 0xFF1E293B.toInt()
            }

            canvas.drawRoundRect(rect, 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = bgCol; this.alpha = item.alpha
            })
            // Little messenger bubble tail on bottom corner
            val tail = Path().apply {
                if (isOutgoing) {
                    moveTo(rect.right - 14f * scale, rect.bottom - 4f * scale)
                    lineTo(rect.right + 4f * scale, rect.bottom + 2f * scale)
                    lineTo(rect.right - 2f * scale, rect.bottom - 14f * scale)
                } else {
                    moveTo(rect.left + 14f * scale, rect.bottom - 4f * scale)
                    lineTo(rect.left - 4f * scale, rect.bottom + 2f * scale)
                    lineTo(rect.left + 2f * scale, rect.bottom - 14f * scale)
                }
                close()
            }
            canvas.drawPath(tail, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgCol; this.alpha = item.alpha })

            val lineH = fontSize * 1.24f
            item.lines.forEachIndexed { lIdx, txt ->
                val ty = rect.top + padY + fontSize * 0.90f + lIdx * lineH
                paint.color = txtCol
                paint.alpha = item.alpha
                canvas.drawText(txt, rect.left + padX, ty, paint)
            }
            cursorY += item.h + gapY
        }

        // Delivered / Read status under active thread
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectivePrimaryTextColor
            alpha = 140
            textSize = 13f * scale
            this.typeface = typeface
            textAlign = Paint.Align.RIGHT
        }
        val blinkDot = if ((timeMs / 400L) % 2L == 0L) "•••" else "✓✓ Read"
        canvas.drawText(blinkDot, bounds.right - 10f * scale, (cursorY + 6f * scale).coerceAtMost(bounds.bottom - 4f * scale), metaPaint)
    }

    private fun drawTerminalStream(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 0.78f * region.lyricFontScale * scale)
            .coerceIn(16f * scale, 28f * scale)
        val lineH = fontSize * 1.38f
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = typeface
        }
        val tagPaint = Paint(textPaint).apply {
            color = input.effectiveAccentColor
            textSize = fontSize * 0.76f
        }
        val xStart = bounds.left + 10f * scale
        val maxW = (bounds.width() - 20f * scale).coerceAtLeast(60f * scale)
        var y = bounds.top + fontSize * 1.2f

        if (prevLine != null && y + lineH * 2.5f < bounds.bottom) {
            val stamp = "[${formatShortMs(prevLine.startMs)}] "
            tagPaint.alpha = 135
            canvas.drawText(stamp, xStart, y, tagPaint)
            val stampW = tagPaint.measureText(stamp)
            textPaint.color = input.effectivePrimaryTextColor
            textPaint.alpha = 115
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText(prevLine.text, textPaint, maxW - stampW),
                xStart + stampW,
                y,
                textPaint,
            )
            y += lineH * 1.15f
        }

        // Active command prompt row with highlight bar + blinking block cursor
        val activeRows = wrapWords(activeLine.words, textPaint, maxW - 34f * scale)
        val blockH = activeRows.size * lineH + 10f * scale
        canvas.drawRoundRect(
            RectF(bounds.left, y - fontSize * 0.92f, bounds.right, y - fontSize * 0.92f + blockH),
            6f * scale,
            6f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = input.effectiveAccentColor; alpha = 34
            },
        )
        canvas.drawRect(
            bounds.left,
            y - fontSize * 0.92f,
            bounds.left + 4f * scale,
            y - fontSize * 0.92f + blockH,
            Paint().apply { color = input.effectiveHighlightTextColor },
        )

        tagPaint.alpha = 255
        canvas.drawText(">", xStart, y, tagPaint)

        activeRows.forEachIndexed { rIdx, words ->
            val rowY = y + rIdx * lineH
            var cx = xStart + 24f * scale
            words.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                val active = timeMs in w.startMs..w.endMs
                textPaint.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                textPaint.alpha = if (reached) 255 else 135
                if (active) textPaint.setShadowLayer(8f * scale, 0f, 0f, input.effectiveAccentColor) else textPaint.clearShadowLayer()
                canvas.drawText(w.text, cx, rowY, textPaint)
                val wordW = textPaint.measureText(w.text)
                if (active && (timeMs / 250L) % 2L == 0L) {
                    canvas.drawRect(
                        cx + wordW + 2f * scale,
                        rowY - fontSize * 0.78f,
                        cx + wordW + 10f * scale,
                        rowY + 3f * scale,
                        Paint().apply { color = input.effectiveAccentColor },
                    )
                }
                cx += textPaint.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }
        textPaint.clearShadowLayer()
        y += activeRows.size * lineH + 14f * scale

        if (nextLine != null && y < bounds.bottom - 6f * scale) {
            val stamp = "[NEXT] "
            tagPaint.alpha = 110
            canvas.drawText(stamp, xStart, y, tagPaint)
            val sw = tagPaint.measureText(stamp)
            textPaint.color = input.effectivePrimaryTextColor
            textPaint.alpha = 95
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText(nextLine.text, textPaint, maxW - sw),
                xStart + sw,
                y,
                textPaint,
            )
        }
    }

    private fun drawSplitFlapGrid(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 0.74f * region.lyricFontScale * scale)
            .coerceIn(15f * scale, 26f * scale)
        val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val rowItems = buildList {
            if (prevLine != null) add(Triple(prevLine, false, 160))
            add(Triple(activeLine, true, 255))
            if (nextLine != null) add(Triple(nextLine, false, 150))
        }
        val rowH = (fontSize * 1.65f).coerceAtMost(bounds.height() / rowItems.size.coerceAtLeast(1) - 8f * scale)
        var ry = bounds.centerY() - (rowItems.size * (rowH + 8f * scale)) / 2f

        rowItems.forEach { (line, isActive, alpha) ->
            val maxFlaps = ((bounds.width() - 64f * scale) / (fontSize * 0.85f)).toInt().coerceIn(8, 18)
            val label = line.text.uppercase().take(maxFlaps).padEnd(maxFlaps, ' ')
            val slotW = (bounds.width() - 56f * scale) / maxFlaps
            val startX = bounds.left + 48f * scale

            // Gate index tag on left
            canvas.drawRoundRect(
                RectF(bounds.left + 4f * scale, ry + 4f * scale, bounds.left + 40f * scale, ry + rowH - 4f * scale),
                5f * scale, 5f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isActive) input.effectiveAccentColor else 0xFF272C36.toInt()
                },
            )
            canvas.drawText(
                String.format("%02d", (line.index + 1) % 100),
                bounds.left + 22f * scale,
                ry + rowH * 0.64f,
                Paint(tilePaint).apply {
                    color = if (isActive) 0xFF111827.toInt() else 0xFF94A3B8.toInt()
                    textSize = fontSize * 0.72f
                },
            )

            for (c in 0 until maxFlaps) {
                val tx = startX + c * slotW
                val flapRect = RectF(tx + 1.5f * scale, ry + 3f * scale, tx + slotW - 1.5f * scale, ry + rowH - 3f * scale)
                canvas.drawRoundRect(flapRect, 3.5f * scale, 3.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isActive) 0xFF20252F.toInt() else 0xFF14171E.toInt()
                })
                canvas.drawLine(flapRect.left, flapRect.centerY(), flapRect.right, flapRect.centerY(), Paint().apply {
                    color = 0xFF07080A.toInt(); strokeWidth = 1.4f * scale
                })
                val ch = label[c]
                if (ch != ' ') {
                    tilePaint.color = if (isActive) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                    tilePaint.alpha = alpha
                    canvas.drawText(ch.toString(), flapRect.centerX(), flapRect.centerY() + fontSize * 0.34f, tilePaint)
                }
            }
            ry += rowH + 8f * scale
        }
    }

    private fun drawEditorialPullQuote(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 1.05f * region.lyricFontScale * scale)
            .coerceIn(22f * scale, bounds.height() * 0.30f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        // Giant stylized quote mark in accent
        canvas.drawText(
            "“",
            bounds.left + 4f * scale,
            bounds.top + fontSize * 1.3f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = input.effectiveAccentColor
                alpha = 180
                textSize = fontSize * 2.4f
                this.typeface = Typeface.SERIF
            },
        )
        val textLeft = bounds.left + 42f * scale
        val maxW = (bounds.width() - 56f * scale).coerceAtLeast(80f * scale)
        val rows = wrapWords(activeLine.words, p, maxW)
        val lineH = fontSize * 1.28f
        val startY = (bounds.centerY() - (rows.size * lineH) * 0.45f).coerceAtLeast(bounds.top + fontSize * 1.2f)

        // Vertical editorial hairline bar next to quote
        canvas.drawLine(
            textLeft - 14f * scale,
            startY - fontSize * 0.85f,
            textLeft - 14f * scale,
            startY + (rows.size - 1) * lineH + fontSize * 0.25f,
            Paint().apply { color = input.effectiveAccentColor; strokeWidth = 3f * scale },
        )

        rows.forEachIndexed { idx, rowWords ->
            var cx = textLeft
            val y = startY + idx * lineH
            rowWords.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                p.alpha = if (reached) 255 else 150
                canvas.drawText(w.text, cx, y, p)
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }

        if (nextLine != null && startY + rows.size * lineH + 22f * scale < bounds.bottom) {
            val nextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = input.effectivePrimaryTextColor
                alpha = 135
                textSize = fontSize * 0.56f
                this.typeface = Typeface.create(typeface, Typeface.ITALIC)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(
                "— ${ClipRenderPrimitives.ellipsizeText(nextLine.text, nextPaint, maxW * 0.85f)}",
                bounds.right - 10f * scale,
                startY + rows.size * lineH + 18f * scale,
                nextPaint,
            )
        }
    }

    private fun drawHudTelemetryLock(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 0.88f * region.lyricFontScale * scale)
            .coerceIn(18f * scale, 32f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val box = RectF(bounds.left + 12f * scale, bounds.centerY() - 56f * scale, bounds.right - 12f * scale, bounds.centerY() + 56f * scale)
        val brkLen = 22f * scale
        val brkP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveAccentColor; style = Paint.Style.STROKE; strokeWidth = 2.8f * scale
        }
        // Corner target brackets
        canvas.drawLine(box.left, box.top, box.left + brkLen, box.top, brkP)
        canvas.drawLine(box.left, box.top, box.left, box.top + brkLen, brkP)
        canvas.drawLine(box.right, box.top, box.right - brkLen, box.top, brkP)
        canvas.drawLine(box.right, box.top, box.right, box.top + brkLen, brkP)
        canvas.drawLine(box.left, box.bottom, box.left + brkLen, box.bottom, brkP)
        canvas.drawLine(box.left, box.bottom, box.left, box.bottom - brkLen, brkP)
        canvas.drawLine(box.right, box.bottom, box.right - brkLen, box.bottom, brkP)
        canvas.drawLine(box.right, box.bottom, box.right, box.bottom - brkLen, brkP)

        val rows = wrapWords(activeLine.words, p, box.width() - 28f * scale)
        val lineH = fontSize * 1.24f
        var y = box.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.34f
        rows.forEach { rowWords ->
            val totalW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = box.centerX() - totalW / 2f
            p.textAlign = Paint.Align.LEFT
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                p.alpha = if (active) 255 else if (reached) 220 else 135
                if (active) p.setShadowLayer(10f * scale, 0f, 0f, input.effectiveAccentColor) else p.clearShadowLayer()
                canvas.drawText(w.text, cx, y, p)
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
            y += lineH
        }
        p.clearShadowLayer()

        val microP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveAccentColor; textSize = 13f * scale; this.typeface = typeface
        }
        if (prevLine != null && box.top - 16f * scale > bounds.top) {
            microP.alpha = 155
            canvas.drawText("▲ ${ClipRenderPrimitives.ellipsizeText(prevLine.text, microP, box.width() * 0.85f)}", box.left + 8f * scale, box.top - 10f * scale, microP)
        }
        if (nextLine != null && box.bottom + 20f * scale < bounds.bottom) {
            microP.alpha = 155
            microP.textAlign = Paint.Align.RIGHT
            canvas.drawText("${ClipRenderPrimitives.ellipsizeText(nextLine.text, microP, box.width() * 0.85f)} ▼", box.right - 8f * scale, box.bottom + 18f * scale, microP)
        }
    }

    private fun drawVerticalTokyoNeon(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val colW = 42f * scale
        val mainRect = RectF(bounds.left, bounds.top, bounds.right - colW - 10f * scale, bounds.bottom)
        val vertRect = RectF(mainRect.right + 10f * scale, bounds.top, bounds.right, bounds.bottom)

        // Vertical neon word ticker strip on right
        canvas.drawRoundRect(vertRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAA070A14.toInt() })
        canvas.drawRoundRect(vertRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveAccentColor; style = Paint.Style.STROKE; strokeWidth = 2f * scale
        })
        val activeWord = (activeLine.words.firstOrNull { timeMs in it.startMs..it.endMs } ?: activeLine.words.firstOrNull())?.text ?: "LIVE"
        val chars = activeWord.uppercase().take(7)
        val chPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveHighlightTextColor
            textSize = 20f * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            setShadowLayer(8f * scale, 0f, 0f, input.effectiveAccentColor)
        }
        val step = (vertRect.height() - 24f * scale) / chars.length.coerceAtLeast(1)
        chars.forEachIndexed { idx, ch ->
            canvas.drawText(ch.toString(), vertRect.centerX(), vertRect.top + 28f * scale + idx * min(step, 30f * scale), chPaint)
        }

        // Main angled glowing neon lyric sign on left/center
        canvas.save()
        canvas.rotate(-2.2f, mainRect.centerX(), mainRect.centerY())
        val fontSize = (input.theme.baseTextSizePx * 0.94f * region.lyricFontScale * scale)
            .coerceIn(20f * scale, 34f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val rows = wrapWords(activeLine.words, p, mainRect.width() - 16f * scale)
        val lineH = fontSize * 1.26f
        var y = mainRect.centerY() - ((rows.size - 1) * lineH) / 2f
        rows.forEach { rowWords ->
            var cx = mainRect.left + 8f * scale
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                p.alpha = if (reached) 255 else 155
                p.setShadowLayer(if (active) 14f * scale else 4f * scale, 0f, 0f, input.effectiveAccentColor)
                canvas.drawText(w.text, cx, y, p)
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
            y += lineH
        }
        if (nextLine != null && y + 18f * scale < mainRect.bottom) {
            p.clearShadowLayer()
            p.textSize = fontSize * 0.58f
            p.color = input.effectivePrimaryTextColor
            p.alpha = 120
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(nextLine.text, p, mainRect.width() - 16f * scale), mainRect.left + 8f * scale, y + 10f * scale, p)
        }
        canvas.restore()
    }

    private fun drawKaraokeBouncingStage(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 0.94f * region.lyricFontScale * scale)
            .coerceIn(20f * scale, 36f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val rows = wrapWords(activeLine.words, p, bounds.width() - 24f * scale)
        val lineH = fontSize * 1.42f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + 12f * scale

        rows.forEachIndexed { rIdx, rowWords ->
            val y = startY + rIdx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f
            rowWords.forEach { w ->
                val ww = p.measureText(w.text)
                val isActive = timeMs in w.startMs..w.endMs
                val prog = ((timeMs - w.startMs).toFloat() / (w.endMs - w.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
                val reached = timeMs >= w.startMs

                // Outline
                val stroke = Paint(p).apply { color = 0xDD000000.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f * scale }
                canvas.drawText(w.text, cx, y, stroke)

                if (isActive) {
                    p.color = input.effectivePrimaryTextColor; p.alpha = 185
                    canvas.drawText(w.text, cx, y, p)
                    val save = canvas.save()
                    canvas.clipRect(cx, y - fontSize * 1.1f, cx + ww * prog, y + fontSize * 0.35f)
                    p.color = input.effectiveHighlightTextColor; p.alpha = 255
                    canvas.drawText(w.text, cx, y, p)
                    canvas.restoreToCount(save)

                    // Bouncing karaoke pitch ball hopping across the word!
                    val ballX = cx + ww * prog
                    val bounceArc = abs(sin(prog * PI)).toFloat() * 20f * scale
                    val ballY = y - fontSize * 1.05f - bounceArc
                    canvas.drawCircle(ballX, ballY, 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = input.effectiveAccentColor
                        setShadowLayer(10f * scale, 0f, 0f, input.effectiveAccentColor)
                    })
                } else {
                    p.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                    p.alpha = if (reached) 245 else 160
                    canvas.drawText(w.text, cx, y, p)
                }
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }

        if (nextLine != null && startY + rows.size * lineH < bounds.bottom) {
            val nextP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = input.effectivePrimaryTextColor; alpha = 125; textSize = fontSize * 0.60f
                this.typeface = typeface; textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText(nextLine.text, nextP, bounds.width() - 24f * scale),
                bounds.centerX(),
                (startY + rows.size * lineH + 10f * scale).coerceAtMost(bounds.bottom - 6f * scale),
                nextP,
            )
        }
    }

    private fun drawVerticalReceiptItems(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 0.72f * region.lyricFontScale * scale)
            .coerceIn(14f * scale, 24f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = typeface
        }
        val rowH = fontSize * 1.72f
        val items = listOfNotNull(prevLine, activeLine, nextLine)
        var y = bounds.centerY() - ((items.size - 1) * rowH) / 2f

        items.forEach { line ->
            val isActive = line.index == activeLine.index
            val qty = String.format("%02d", (line.index + 1) % 100)
            val timeTag = formatShortMs(line.startMs)
            if (isActive) {
                canvas.drawRect(
                    bounds.left + 2f * scale,
                    y - fontSize * 1.02f,
                    bounds.right - 2f * scale,
                    y + fontSize * 0.40f,
                    Paint().apply { color = input.effectiveAccentColor; alpha = 42 },
                )
            }
            p.color = if (isActive) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
            p.alpha = if (isActive) 255 else 135
            p.textAlign = Paint.Align.LEFT
            val timeW = p.measureText(timeTag) + 12f * scale
            val textW = (bounds.width() - 20f * scale - timeW).coerceAtLeast(40f * scale)
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText("$qty  ${line.text.uppercase()}", p, textW),
                bounds.left + 8f * scale,
                y,
                p,
            )
            p.textAlign = Paint.Align.RIGHT
            canvas.drawText(timeTag, bounds.right - 8f * scale, y, p)
            y += rowH
        }
    }

    private fun drawHandwrittenStagger(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 0.88f * region.lyricFontScale * scale)
            .coerceIn(18f * scale, 32f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = typeface
        }
        val rows = wrapWords(activeLine.words, p, bounds.width() * 0.84f)
        val lineH = fontSize * 1.38f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f

        if (prevLine != null && startY - lineH * 1.25f > bounds.top) {
            p.color = input.effectivePrimaryTextColor; p.alpha = 115; p.textSize = fontSize * 0.65f
            canvas.save()
            canvas.rotate(-1.5f, bounds.left + 12f * scale, startY - lineH)
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(prevLine.text, p, bounds.width() * 0.82f), bounds.left + 12f * scale, startY - lineH, p)
            canvas.restore()
            p.textSize = fontSize
        }

        rows.forEachIndexed { rIdx, rowWords ->
            val y = startY + rIdx * lineH
            val rowTilt = if (rIdx % 2 == 0) -1.4f else 1.2f
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            val startX = if (rIdx % 2 == 0) bounds.left + 14f * scale else (bounds.right - rowW - 14f * scale).coerceAtLeast(bounds.left + 10f * scale)

            canvas.save()
            canvas.rotate(rowTilt, startX + rowW / 2f, y)
            if (region.lyricSurfaceStyle == ClipLyricSurfaceStyle.NOTEBOOK_HIGHLIGHT) {
                canvas.drawRoundRect(
                    RectF(startX - 6f * scale, y - fontSize * 0.78f, startX + rowW + 6f * scale, y + fontSize * 0.16f),
                    6f * scale, 6f * scale, Paint().apply { color = 0x55FDE047 },
                )
            } else {
                canvas.drawLine(
                    startX, y + fontSize * 0.18f, startX + rowW, y + fontSize * 0.14f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor; alpha = 150; strokeWidth = 2.4f * scale; strokeCap = Paint.Cap.ROUND },
                )
            }
            var cx = startX
            rowWords.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                p.alpha = if (reached) 255 else 155
                canvas.drawText(w.text, cx, y, p)
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
            canvas.restore()
        }

        if (nextLine != null && startY + rows.size * lineH + 10f * scale < bounds.bottom) {
            p.color = input.effectivePrimaryTextColor; p.alpha = 115; p.textSize = fontSize * 0.65f
            p.textAlign = Paint.Align.RIGHT
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText(nextLine.text, p, bounds.width() * 0.82f),
                bounds.right - 12f * scale,
                startY + rows.size * lineH + 8f * scale,
                p,
            )
        }
    }

    private fun drawPoeticDrift(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val driftY = sin(timeMs * 0.0022).toFloat() * 6f * scale
        val fontSize = (input.theme.baseTextSizePx * 0.94f * region.lyricFontScale * scale)
            .coerceIn(19f * scale, 36f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val align = region.lyricAlignOverride ?: input.effectiveTextAlign
        val rows = wrapWords(activeLine.words, p, bounds.width() - 28f * scale)
        val lineH = fontSize * 1.32f
        val blockH = rows.size * lineH
        val baseY = bounds.top + (bounds.height() - blockH).coerceAtLeast(0f) * region.lyricVerticalBias + fontSize * 0.5f + driftY

        if (prevLine != null && baseY - lineH * 1.15f > bounds.top) {
            val subP = Paint(p).apply {
                color = input.effectivePrimaryTextColor; alpha = 100; textSize = fontSize * 0.64f
                this.typeface = typeface; textAlign = align
            }
            val px = alignedX(bounds, align, 14f * scale)
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(prevLine.text, subP, bounds.width() - 28f * scale), px, baseY - lineH * 0.95f, subP)
        }

        rows.forEachIndexed { rIdx, rowWords ->
            val y = baseY + rIdx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = when (align) {
                Paint.Align.LEFT -> bounds.left + 14f * scale
                Paint.Align.RIGHT -> bounds.right - 14f * scale - rowW
                else -> bounds.centerX() - rowW / 2f
            }
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                p.alpha = if (active) 255 else if (reached) 235 else 155
                val sh = if (active) input.effectiveAccentColor else region.lyricTextShadowColor
                if (sh != null) p.setShadowLayer(if (active) 12f * scale else 8f * scale, 0f, 2f * scale, sh) else p.clearShadowLayer()
                canvas.drawText(w.text, cx, y, p)
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }
        p.clearShadowLayer()

        if (nextLine != null && baseY + blockH + 14f * scale < bounds.bottom) {
            val subP = Paint(p).apply {
                color = input.effectivePrimaryTextColor; alpha = 100; textSize = fontSize * 0.64f
                this.typeface = typeface; textAlign = align
            }
            val nx = alignedX(bounds, align, 14f * scale)
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(nextLine.text, subP, bounds.width() - 28f * scale), nx, baseY + blockH + 8f * scale, subP)
        }
    }

    private fun drawCinemaSubtitles(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
    ) {
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 0.92f * region.lyricFontScale * scale)
            .coerceIn(19f * scale, 34f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val rows = wrapWords(activeLine.words, p, bounds.width() - 32f * scale).take(3)
        val lineH = fontSize * 1.28f
        val startY = bounds.bottom - rows.size * lineH + fontSize * 0.2f
        val strokeP = Paint(p).apply {
            color = 0xE6000000.toInt(); style = Paint.Style.STROKE; strokeWidth = 5.5f * scale; strokeJoin = Paint.Join.ROUND
        }

        rows.forEachIndexed { idx, rowWords ->
            val y = (startY + idx * lineH).coerceAtLeast(bounds.top + fontSize)
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f
            rowWords.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                canvas.drawText(w.text, cx, y, strokeP)
                p.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                p.alpha = if (reached) 255 else 185
                canvas.drawText(w.text, cx, y, p)
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }
    }

    private fun drawDiagonalKineticRibbon(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        canvas.save()
        canvas.rotate(-5.5f, bounds.centerX(), bounds.centerY())

        val fontSize = (input.theme.baseTextSizePx * 0.92f * region.lyricFontScale * scale)
            .coerceIn(18f * scale, 34f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val lineProg = ((timeMs - activeLine.startMs).toFloat() / (activeLine.endMs - activeLine.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
        val slideX = (0.5f - lineProg) * 26f * scale

        if (prevLine != null && bounds.height() > 110f * scale) {
            val ghostP = Paint(p).apply { color = input.effectivePrimaryTextColor; alpha = 100; textSize = fontSize * 0.62f; textAlign = Paint.Align.CENTER }
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(prevLine.text, ghostP, bounds.width() * 0.85f), bounds.centerX() - slideX, bounds.centerY() - fontSize * 1.45f, ghostP)
        }

        val rows = wrapWords(activeLine.words, p, bounds.width() * 0.86f)
        val lineH = fontSize * 1.26f
        var y = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.25f

        // Ribbon sash behind active line
        canvas.drawRoundRect(
            RectF(bounds.left + 8f * scale, y - fontSize * 0.95f, bounds.right - 8f * scale, y + (rows.size - 1) * lineH + fontSize * 0.35f),
            10f * scale, 10f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor; alpha = 42 },
        )

        rows.forEach { rowWords ->
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f + slideX
            rowWords.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                p.alpha = if (reached) 255 else 155
                canvas.drawText(w.text, cx, y, p)
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
            y += lineH
        }

        if (nextLine != null && bounds.height() > 110f * scale) {
            val ghostP = Paint(p).apply { color = input.effectivePrimaryTextColor; alpha = 100; textSize = fontSize * 0.62f; textAlign = Paint.Align.CENTER }
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(nextLine.text, ghostP, bounds.width() * 0.85f), bounds.centerX() + slideX, y + fontSize * 0.4f, ghostP)
        }
        canvas.restore()
    }

    private fun drawFloatingTapeInlay(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        // Framed crisp audio/device screen inlay with active bar indicator & miniature progress needle
        val bounds = region.lyricBounds
        val fontSize = (input.theme.baseTextSizePx * 0.84f * region.lyricFontScale * scale)
            .coerceIn(17f * scale, 30f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val align = region.lyricAlignOverride ?: input.effectiveTextAlign
        val rows = wrapWords(activeLine.words, p, bounds.width() - 28f * scale)
        val lineH = fontSize * 1.26f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f

        if (prevLine != null && startY - lineH * 1.2f > bounds.top) {
            val subP = Paint(p).apply { color = input.effectivePrimaryTextColor; alpha = 110; textSize = fontSize * 0.62f; this.typeface = typeface; textAlign = align }
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(prevLine.text, subP, bounds.width() - 24f * scale), alignedX(bounds, align, 12f * scale), startY - lineH, subP)
        }

        rows.forEachIndexed { idx, rowWords ->
            val y = startY + idx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = when (align) {
                Paint.Align.LEFT -> bounds.left + 12f * scale
                Paint.Align.RIGHT -> bounds.right - 12f * scale - rowW
                else -> bounds.centerX() - rowW / 2f
            }
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                if (active) {
                    val ww = p.measureText(w.text)
                    canvas.drawRoundRect(
                        RectF(cx - 4f * scale, y - fontSize * 0.82f, cx + ww + 4f * scale, y + fontSize * 0.18f),
                        4f * scale, 4f * scale,
                        Paint().apply { color = input.effectiveAccentColor; alpha = 52 },
                    )
                }
                p.color = if (reached) input.effectiveHighlightTextColor else input.effectivePrimaryTextColor
                p.alpha = if (reached) 255 else 155
                canvas.drawText(w.text, cx, y, p)
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }

        if (nextLine != null && startY + rows.size * lineH + 12f * scale < bounds.bottom) {
            val subP = Paint(p).apply { color = input.effectivePrimaryTextColor; alpha = 110; textSize = fontSize * 0.62f; this.typeface = typeface; textAlign = align }
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(nextLine.text, subP, bounds.width() - 24f * scale), alignedX(bounds, align, 12f * scale), startY + rows.size * lineH + 8f * scale, subP)
        }
    }

    private fun drawPerspectiveHorizonScroll(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        ClipDepth3dEffects.with3dTransform(
            canvas = canvas,
            pivotX = bounds.centerX(),
            pivotY = bounds.bottom,
            rotXDeg = 22f,
        ) {
            drawPoeticDrift(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
        }
    }

    private fun alignedX(bounds: RectF, align: Paint.Align, pad: Float): Float = when (align) {
        Paint.Align.LEFT -> bounds.left + pad
        Paint.Align.RIGHT -> bounds.right - pad
        else -> bounds.centerX()
    }

    private fun wrapWords(words: List<ClipWordTiming>, paint: Paint, maxWidth: Float): List<List<ClipWordTiming>> {
        if (words.isEmpty()) return emptyList()
        val rows = mutableListOf<MutableList<ClipWordTiming>>()
        var row = mutableListOf<ClipWordTiming>()
        var w = 0f
        for (word in words) {
            val piece = if (word.hasTrailingSpace) "${word.text} " else word.text
            val mw = paint.measureText(piece)
            if (row.isNotEmpty() && w + mw > maxWidth) {
                rows.add(row)
                row = mutableListOf(word)
                w = mw
            } else {
                row.add(word)
                w += mw
            }
        }
        if (row.isNotEmpty()) rows.add(row)
        return rows
    }

    private fun wrapLine(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ").filter { it.isNotBlank() }
        if (words.isEmpty()) return listOf("")
        val rows = mutableListOf<String>()
        var cur = StringBuilder()
        for (w in words) {
            val candidate = if (cur.isEmpty()) w else "$cur $w"
            if (cur.isNotEmpty() && paint.measureText(candidate) > maxWidth) {
                rows.add(cur.toString())
                cur = StringBuilder(w)
            } else {
                cur = StringBuilder(candidate)
            }
        }
        if (cur.isNotEmpty()) rows.add(cur.toString())
        return rows
    }

    private fun formatShortMs(ms: Long): String {
        val sec = (ms / 1000L).coerceAtLeast(0L)
        return String.format("%02d:%02d", sec / 60L, sec % 60L)
    }

    private data class BubbleItem(
        val line: ClipLyricLine,
        val lines: List<String>,
        val w: Float,
        val h: Float,
        val isActive: Boolean,
        val alpha: Int,
    )
}
