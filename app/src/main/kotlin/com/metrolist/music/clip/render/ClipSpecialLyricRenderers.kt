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
import kotlin.math.min
import kotlin.math.sin

internal object ClipSpecialLyricRenderers {

    private fun balancedBase(input: ClipRenderInput): Float =
        input.theme.baseTextSizePx.coerceIn(56f, 64f)

    private fun fitWrappedWords(
        words: List<ClipWordTiming>,
        paint: Paint,
        maxWidth: Float,
        maxHeight: Float,
        initialFontSize: Float,
        minFontSize: Float,
        lineHeightFactor: Float = 1.28f,
    ): Pair<Float, List<List<ClipWordTiming>>> {
        var fontSize = initialFontSize.coerceAtLeast(minFontSize)
        paint.textSize = fontSize
        var rows = wrapWords(words, paint, maxWidth)
        var lineH = fontSize * lineHeightFactor
        while (rows.size * lineH > maxHeight && fontSize > minFontSize) {
            fontSize = (fontSize * 0.89f).coerceAtLeast(minFontSize)
            paint.textSize = fontSize
            rows = wrapWords(words, paint, maxWidth)
            lineH = fontSize * lineHeightFactor
        }
        return fontSize to rows
    }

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
                rotXDeg = region.lyricTiltXDeg.coerceIn(-10f, 10f),
                rotYDeg = region.lyricTiltYDeg.coerceIn(-10f, 10f),
                rotZDeg = region.lyricRotationDeg.coerceIn(-6f, 6f),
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
                drawSplitFlapGrid(canvas, region, scale, input, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.EDITORIAL_PULL_QUOTE ->
                drawEditorialPullQuote(canvas, region, scale, input, timeMs, typeface, activeLine, nextLine)
            ClipLyricPresentation.HUD_TELEMETRY_LOCK ->
                drawHudTelemetryLock(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.VERTICAL_TOKYO_NEON ->
                drawVerticalTokyoNeon(canvas, region, scale, input, timeMs, typeface, activeLine, nextLine)
            ClipLyricPresentation.KARAOKE_BOUNCING_STAGE ->
                drawKaraokeBouncingStage(canvas, region, scale, input, timeMs, typeface, activeLine, nextLine)
            ClipLyricPresentation.VERTICAL_RECEIPT_ITEMS ->
                drawVerticalReceiptItems(canvas, region, scale, input, typeface, activeLine, prevLine, nextLine)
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
            ClipLyricPresentation.CHAR_CASCADE_REVEAL,
            ClipLyricPresentation.ORBITAL_ARC_STANZA,
            ClipLyricPresentation.KINETIC_STACKED_POSTER,
            ClipLyricPresentation.CHROMATIC_ECHO_TRAIL,
            ClipLyricPresentation.SPOTLIGHT_TICKER_MARQUEE,
            ClipLyricPresentation.NEON_MARQUEE_SIGN,
            ClipLyricPresentation.TYPEWRITER_INK_STAMP,
            ClipLyricPresentation.SPLIT_DUOTONE_SLICE ->
                ClipKineticLyricRenderers.dispatchKineticPresentation(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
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

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val wordProg = ((timeMs - activeWord.startMs).toFloat() /
            (activeWord.endMs - activeWord.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
        val pop = 1f + (0.12f + 0.08f * reactive.beatPulse) * sin(min(wordProg * 1.4f, 1f) * PI).toFloat() + 0.03f * reactive.beatPulse

        val maxW = bounds.width() * 0.88f
        var heroSize = (balancedBase(input) * 1.38f * region.lyricFontScale * scale)
            .coerceIn(36f * scale, min(bounds.height() * 0.34f, 82f * scale))
        val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = heroSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        while (heroPaint.measureText(activeWord.text) > maxW && heroSize > 28f * scale) {
            heroSize *= 0.89f
            heroPaint.textSize = heroSize
        }

        val tilt = if (activeWord.text.length % 2 == 0) -3.0f else 2.8f
        val cy = bounds.centerY() - 18f * scale

        canvas.save()
        canvas.translate(bounds.centerX(), cy)
        canvas.rotate(tilt)
        canvas.scale(pop, pop)

        if (region.lyricSurfaceStyle == ClipLyricSurfaceStyle.COMIC_OUTLINE ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.RANSOM_CUTOUT
        ) {
            val wHalf = heroPaint.measureText(activeWord.text) * 0.56f + 16f * scale
            val hHalf = heroSize * 0.60f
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val strokePaint = Paint(heroPaint).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6.5f * scale
            strokeJoin = Paint.Join.ROUND
            color = 0xEE09090D.toInt()
        }
        if (ClipRenderPrimitives.isColorLight(palette.highlight) ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.COMIC_OUTLINE ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.RANSOM_CUTOUT
        ) {
            canvas.drawText(activeWord.text, 0f, textBaseline, strokePaint)
        }
        heroPaint.color = palette.highlight
        ClipRenderPrimitives.drawTextWithFastShadow(
            canvas = canvas,
            text = activeWord.text,
            x = 0f,
            y = textBaseline,
            paint = heroPaint,
            shadowColor = palette.shadowColor ?: region.lyricTextShadowColor,
            dyPx = 3f * scale,
            glowColor = if (region.lyricSurfaceStyle != ClipLyricSurfaceStyle.COMIC_OUTLINE &&
                region.lyricSurfaceStyle != ClipLyricSurfaceStyle.RANSOM_CUTOUT
            ) input.effectiveAccentColor else null,
            glowRadiusPx = (10f + 8f * reactive.beatPulse) * scale,
        )
        canvas.restore()

        val phraseSize = (heroSize * 0.44f).coerceIn(23f * scale, 31f * scale)
        val phrasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.primary
            alpha = 232
            textSize = phraseSize
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
        }
        val phraseRows = wrapLine(activeLine.text, phrasePaint, maxW).take(2)
        val phraseY = (cy + heroSize * 0.78f).coerceAtMost(bounds.bottom - phraseRows.size * phraseSize * 1.25f)
        phraseRows.forEachIndexed { idx, row ->
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = row,
                x = bounds.centerX(),
                y = phraseY + idx * (phraseSize * 1.22f),
                paint = phrasePaint,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
        }
        val nextY = phraseY + phraseRows.size * (phraseSize * 1.22f) + 6f * scale
        if (nextLine != null && nextY < bounds.bottom - 6f * scale) {
            phrasePaint.alpha = 165
            phrasePaint.textSize = (phraseSize * 0.84f).coerceAtLeast(18f * scale)
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(nextLine.text, phrasePaint, maxW * 0.88f),
                x = bounds.centerX(),
                y = nextY,
                paint = phrasePaint,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        var fontSize = (balancedBase(input) * 0.88f * region.lyricFontScale * scale)
            .coerceIn(26f * scale, 38f * scale)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val padX = 18f * scale
        val padY = 11f * scale
        val maxBubbleW = bounds.width() * 0.88f
        val gapY = 12f * scale

        val rows = buildList {
            if (prevLine != null) add(Triple(prevLine, false, 205))
            add(Triple(activeLine, true, 255))
            if (nextLine != null) add(Triple(nextLine, false, 180))
        }

        fun measureBubbles(size: Float): List<BubbleItem> {
            paint.textSize = size
            val lineH = size * 1.24f
            return rows.map { (line, isActive, alpha) ->
                val wrapped = wrapLine(line.text, paint, maxBubbleW - padX * 2f).take(2)
                val bw = (wrapped.maxOfOrNull { paint.measureText(it) } ?: 44f * scale) + padX * 2f
                val bh = wrapped.size * lineH + padY * 2f
                BubbleItem(line, wrapped, bw.coerceAtMost(maxBubbleW), bh, isActive, alpha)
            }
        }

        var measured = measureBubbles(fontSize)
        var totalH = measured.sumOf { it.h.toDouble() }.toFloat() + gapY * (measured.size - 1).coerceAtLeast(0)
        while (totalH > bounds.height() * 0.86f && fontSize > 21f * scale) {
            fontSize *= 0.90f
            measured = measureBubbles(fontSize)
            totalH = measured.sumOf { it.h.toDouble() }.toFloat() + gapY * (measured.size - 1).coerceAtLeast(0)
        }

        var cursorY = (bounds.centerY() - totalH / 2f).coerceAtLeast(bounds.top + 4f * scale)

        measured.forEach { item ->
            val isOutgoing = (item.line.index % 2 == 0)
            val bxLeft = if (isOutgoing) bounds.right - item.w - 8f * scale else bounds.left + 8f * scale
            val rect = RectF(bxLeft, cursorY, bxLeft + item.w, cursorY + item.h)
            val bgCol = when {
                item.isActive && isOutgoing -> input.effectiveAccentColor
                item.isActive -> 0xFF1E293B.toInt()
                isOutgoing -> 0xFFDCE7FE.toInt()
                else -> 0xFFF1F5F9.toInt()
            }
            val txtCol = if (item.isActive) Color.WHITE else 0xFF1E293B.toInt()

            canvas.drawRoundRect(rect, 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = bgCol; this.alpha = item.alpha
            })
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

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.primary
            alpha = 185
            textSize = 15f * scale
            this.typeface = typeface
            textAlign = Paint.Align.RIGHT
        }
        val blinkDot = if ((timeMs / 400L) % 2L == 0L) "•••" else "✓✓ Read"
        ClipRenderPrimitives.drawTextWithFastShadow(
            canvas = canvas,
            text = blinkDot,
            x = bounds.right - 10f * scale,
            y = (cursorY + 6f * scale).coerceAtMost(bounds.bottom - 4f * scale),
            paint = metaPaint,
            shadowColor = palette.shadowColor,
            dyPx = 1.5f * scale,
        )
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val initialFontSize = (balancedBase(input) * 0.88f * region.lyricFontScale * scale)
            .coerceIn(26f * scale, 38f * scale)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = typeface
        }
        val xStart = bounds.left + 10f * scale
        val maxW = (bounds.width() - 20f * scale).coerceAtLeast(60f * scale)
        val (fontSize, activeRows) = fitWrappedWords(
            words = activeLine.words,
            paint = textPaint,
            maxWidth = maxW - 34f * scale,
            maxHeight = bounds.height() * 0.64f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.34f,
        )
        val lineH = fontSize * 1.34f
        val tagPaint = Paint(textPaint).apply {
            color = palette.accent
            textSize = fontSize * 0.78f
        }

        val hasPrev = prevLine != null
        val totalContentH = (if (hasPrev) lineH * 1.15f else 0f) + activeRows.size * lineH + 22f * scale
        var y = (bounds.centerY() - totalContentH * 0.42f + fontSize * 0.9f)
            .coerceIn(bounds.top + fontSize * 1.15f, bounds.bottom - lineH)

        if (prevLine != null && y - lineH * 1.1f > bounds.top) {
            val py = y - lineH * 1.1f
            val stamp = "[${formatShortMs(prevLine.startMs)}] "
            tagPaint.alpha = 180
            canvas.drawText(stamp, xStart, py, tagPaint)
            val stampW = tagPaint.measureText(stamp)
            textPaint.color = palette.primary
            textPaint.alpha = 168
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(prevLine.text, textPaint, maxW - stampW),
                x = xStart + stampW,
                y = py,
                paint = textPaint,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
        }

        val blockH = activeRows.size * lineH + 10f * scale
        canvas.drawRoundRect(
            RectF(bounds.left, y - fontSize * 0.92f, bounds.right, y - fontSize * 0.92f + blockH),
            6f * scale,
            6f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accent; alpha = 36
            },
        )
        canvas.drawRect(
            bounds.left,
            y - fontSize * 0.92f,
            bounds.left + 4f * scale,
            y - fontSize * 0.92f + blockH,
            Paint().apply { color = palette.highlight },
        )

        tagPaint.alpha = 255
        canvas.drawText(">", xStart, y, tagPaint)

        val cursorPaint = Paint().apply { color = palette.accent }
        activeRows.forEachIndexed { rIdx, words ->
            val rowY = y + rIdx * lineH
            var cx = xStart + 24f * scale
            words.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                val active = timeMs in w.startMs..w.endMs
                textPaint.color = if (reached) palette.highlight else palette.primary
                textPaint.alpha = if (reached) 255 else 198
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = w.text,
                    x = cx,
                    y = rowY,
                    paint = textPaint,
                    shadowColor = if (active) null else palette.shadowColor,
                    dyPx = 2f * scale,
                    glowColor = if (active) palette.accent else null,
                    glowRadiusPx = if (active) 8f * scale else 0f,
                )
                val wordW = textPaint.measureText(w.text)
                if (active && (timeMs / 250L) % 2L == 0L) {
                    canvas.drawRect(
                        cx + wordW + 2f * scale,
                        rowY - fontSize * 0.78f,
                        cx + wordW + 10f * scale,
                        rowY + 3f * scale,
                        cursorPaint,
                    )
                }
                cx += textPaint.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }
        val afterY = y + activeRows.size * lineH + 16f * scale

        if (nextLine != null && afterY < bounds.bottom - 6f * scale) {
            val stamp = "[NEXT] "
            tagPaint.alpha = 165
            canvas.drawText(stamp, xStart, afterY, tagPaint)
            val sw = tagPaint.measureText(stamp)
            textPaint.color = palette.primary
            textPaint.alpha = 165
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(nextLine.text, textPaint, maxW - sw),
                x = xStart + sw,
                y = afterY,
                paint = textPaint,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
        }
    }

    private fun drawSplitFlapGrid(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val fontSize = (balancedBase(input) * 0.86f * region.lyricFontScale * scale)
            .coerceIn(24f * scale, 35f * scale)
        val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val rowItems = buildList {
            if (prevLine != null) add(Triple(prevLine, false, 195))
            add(Triple(activeLine, true, 255))
            if (nextLine != null) add(Triple(nextLine, false, 185))
        }
        val rowH = (fontSize * 1.62f).coerceAtMost(bounds.height() / rowItems.size.coerceAtLeast(1) - 8f * scale)
        var ry = bounds.centerY() - (rowItems.size * (rowH + 8f * scale)) / 2f

        val flapHighlight = if (ClipRenderPrimitives.isColorLight(palette.highlight)) palette.highlight else 0xFFFFFFFF.toInt()
        val flapPrimary = if (ClipRenderPrimitives.isColorLight(palette.primary)) palette.primary else 0xFFCBD5E1.toInt()

        rowItems.forEach { (line, isActive, alpha) ->
            val maxFlaps = ((bounds.width() - 60f * scale) / (fontSize * 0.82f)).toInt().coerceIn(8, 18)
            val label = line.text.uppercase().take(maxFlaps).padEnd(maxFlaps, ' ')
            val slotW = (bounds.width() - 56f * scale) / maxFlaps
            val startX = bounds.left + 48f * scale

            canvas.drawRoundRect(
                RectF(bounds.left + 4f * scale, ry + 4f * scale, bounds.left + 40f * scale, ry + rowH - 4f * scale),
                5f * scale, 5f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isActive) palette.accent else 0xFF272C36.toInt()
                },
            )
            canvas.drawText(
                String.format("%02d", (line.index + 1) % 100),
                bounds.left + 22f * scale,
                ry + rowH * 0.64f,
                Paint(tilePaint).apply {
                    color = if (isActive) 0xFF111827.toInt() else 0xFFCBD5E1.toInt()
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
                    tilePaint.color = if (isActive) flapHighlight else flapPrimary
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val initialFontSize = (balancedBase(input) * 0.96f * region.lyricFontScale * scale)
            .coerceIn(28f * scale, 44f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val textLeft = bounds.left + 42f * scale
        val maxW = (bounds.width() - 56f * scale).coerceAtLeast(80f * scale)
        val (fontSize, rows) = fitWrappedWords(
            words = activeLine.words,
            paint = p,
            maxWidth = maxW,
            maxHeight = bounds.height() * 0.72f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.28f,
        )
        val lineH = fontSize * 1.28f
        val startY = (bounds.centerY() - (rows.size * lineH) * 0.45f)
            .coerceAtLeast(bounds.top + fontSize * 1.15f)

        canvas.drawText(
            "“",
            bounds.left + 4f * scale,
            startY + fontSize * 0.15f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accent
                alpha = 185
                textSize = fontSize * 2.1f
                this.typeface = Typeface.SERIF
            },
        )

        canvas.drawLine(
            textLeft - 14f * scale,
            startY - fontSize * 0.85f,
            textLeft - 14f * scale,
            startY + (rows.size - 1) * lineH + fontSize * 0.25f,
            Paint().apply { color = palette.accent; strokeWidth = 3f * scale },
        )

        rows.forEachIndexed { idx, rowWords ->
            var cx = textLeft
            val y = startY + idx * lineH
            rowWords.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = if (reached) 255 else 198
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = w.text,
                    x = cx,
                    y = y,
                    paint = p,
                    shadowColor = palette.shadowColor,
                    dyPx = 2f * scale,
                )
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }

        if (nextLine != null && startY + rows.size * lineH + 22f * scale < bounds.bottom) {
            val nextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.64f).coerceAtLeast(18f * scale)
                this.typeface = Typeface.create(typeface, Typeface.ITALIC)
                textAlign = Paint.Align.RIGHT
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = "— ${ClipRenderPrimitives.ellipsizeText(nextLine.text, nextPaint, maxW * 0.85f)}",
                x = bounds.right - 10f * scale,
                y = startY + rows.size * lineH + 18f * scale,
                paint = nextPaint,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val initialFontSize = (balancedBase(input) * 0.92f * region.lyricFontScale * scale)
            .coerceIn(28f * scale, 40f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val boxMaxW = (bounds.width() - 24f * scale).coerceAtLeast(80f * scale)
        val (fontSize, rows) = fitWrappedWords(
            words = activeLine.words,
            paint = p,
            maxWidth = boxMaxW - 28f * scale,
            maxHeight = bounds.height() * 0.64f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.24f,
        )
        val lineH = fontSize * 1.24f
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val boxHalfH = ((rows.size * lineH) * 0.5f + 24f * scale).coerceIn(50f * scale, bounds.height() * 0.42f)
        val box = RectF(bounds.left + 12f * scale, bounds.centerY() - boxHalfH, bounds.right - 12f * scale, bounds.centerY() + boxHalfH)
        val brkLen = (20f + 8f * reactive.beatPulse) * scale
        val brkP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            alpha = (180 + (75 * reactive.accentPulse).toInt()).coerceIn(150, 255)
            style = Paint.Style.STROKE
            strokeWidth = (2.6f + 1.0f * reactive.beatPulse) * scale
        }
        canvas.drawLine(box.left, box.top, box.left + brkLen, box.top, brkP)
        canvas.drawLine(box.left, box.top, box.left, box.top + brkLen, brkP)
        canvas.drawLine(box.right, box.top, box.right - brkLen, box.top, brkP)
        canvas.drawLine(box.right, box.top, box.right, box.top + brkLen, brkP)
        canvas.drawLine(box.left, box.bottom, box.left + brkLen, box.bottom, brkP)
        canvas.drawLine(box.left, box.bottom, box.left, box.bottom - brkLen, brkP)
        canvas.drawLine(box.right, box.bottom, box.right - brkLen, box.bottom, brkP)
        canvas.drawLine(box.right, box.bottom, box.right, box.bottom - brkLen, brkP)

        var y = box.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.34f
        rows.forEach { rowWords ->
            val totalW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = box.centerX() - totalW / 2f
            p.textAlign = Paint.Align.LEFT
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = if (active) 255 else if (reached) 240 else 198
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = w.text,
                    x = cx,
                    y = y,
                    paint = p,
                    shadowColor = if (active) null else palette.shadowColor,
                    dyPx = 2f * scale,
                    glowColor = if (active) palette.accent else null,
                    glowRadiusPx = if (active) (9f + 9f * reactive.accentPulse) * scale else 0f,
                )
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
            y += lineH
        }

        val microP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            textSize = (fontSize * 0.58f).coerceAtLeast(16f * scale)
            this.typeface = typeface
        }
        if (prevLine != null && box.top - 16f * scale > bounds.top) {
            microP.alpha = 185
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = "▲ ${ClipRenderPrimitives.ellipsizeText(prevLine.text, microP, box.width() * 0.85f)}",
                x = box.left + 8f * scale,
                y = box.top - 10f * scale,
                paint = microP,
                shadowColor = palette.shadowColor,
                dyPx = 1.5f * scale,
            )
        }
        if (nextLine != null && box.bottom + 20f * scale < bounds.bottom) {
            microP.alpha = 185
            microP.textAlign = Paint.Align.RIGHT
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = "${ClipRenderPrimitives.ellipsizeText(nextLine.text, microP, box.width() * 0.85f)} ▼",
                x = box.right - 8f * scale,
                y = box.bottom + 18f * scale,
                paint = microP,
                shadowColor = palette.shadowColor,
                dyPx = 1.5f * scale,
            )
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val colW = 42f * scale
        val mainRect = RectF(bounds.left, bounds.top, bounds.right - colW - 10f * scale, bounds.bottom)
        val vertRect = RectF(mainRect.right + 10f * scale, bounds.top, bounds.right, bounds.bottom)

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        canvas.drawRoundRect(vertRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAA070A14.toInt() })
        canvas.drawRoundRect(vertRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            alpha = (165 + (90 * reactive.beatPulse).toInt()).coerceIn(140, 255)
            style = Paint.Style.STROKE
            strokeWidth = (2f + 1.2f * reactive.beatPulse) * scale
        })
        val activeWord = (activeLine.words.firstOrNull { timeMs in it.startMs..it.endMs } ?: activeLine.words.firstOrNull())?.text ?: "LIVE"
        val chars = activeWord.uppercase().take(7)
        val chPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.highlight
            textSize = 20f * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val chGlowRadius = (8f + 9f * reactive.accentPulse) * scale
        val step = (vertRect.height() - 24f * scale) / chars.length.coerceAtLeast(1)
        chars.forEachIndexed { idx, ch ->
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ch.toString(),
                x = vertRect.centerX(),
                y = vertRect.top + 28f * scale + idx * min(step, 30f * scale),
                paint = chPaint,
                shadowColor = null,
                glowColor = palette.accent,
                glowRadiusPx = chGlowRadius,
            )
        }

        canvas.save()
        canvas.rotate(-2.0f, mainRect.centerX(), mainRect.centerY())
        val initialFontSize = (balancedBase(input) * 0.96f * region.lyricFontScale * scale)
            .coerceIn(28f * scale, 42f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitWrappedWords(
            words = activeLine.words,
            paint = p,
            maxWidth = mainRect.width() - 16f * scale,
            maxHeight = mainRect.height() * 0.72f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.26f,
        )
        val lineH = fontSize * 1.26f
        var y = mainRect.centerY() - ((rows.size - 1) * lineH) / 2f
        rows.forEach { rowWords ->
            var cx = mainRect.left + 8f * scale
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = if (reached) 255 else 198
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = w.text,
                    x = cx,
                    y = y,
                    paint = p,
                    shadowColor = if (active) null else (palette.shadowColor ?: palette.accent),
                    dyPx = if (active) 0f else 2f * scale,
                    glowColor = if (active) palette.accent else null,
                    glowRadiusPx = if (active) 14f * scale else 0f,
                )
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
            y += lineH
        }
        if (nextLine != null && y + 18f * scale < mainRect.bottom) {
            p.textSize = (fontSize * 0.64f).coerceAtLeast(18f * scale)
            p.color = palette.primary
            p.alpha = 165
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(nextLine.text, p, mainRect.width() - 16f * scale),
                x = mainRect.left + 8f * scale,
                y = y + 10f * scale,
                paint = p,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val initialFontSize = (balancedBase(input) * 0.96f * region.lyricFontScale * scale)
            .coerceIn(28f * scale, 42f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitWrappedWords(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() - 24f * scale,
            maxHeight = bounds.height() * 0.72f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.40f,
        )
        val lineH = fontSize * 1.40f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + 10f * scale

        rows.forEachIndexed { rIdx, rowWords ->
            val y = startY + rIdx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f
            rowWords.forEach { w ->
                val ww = p.measureText(w.text)
                val isActive = timeMs in w.startMs..w.endMs
                val prog = ((timeMs - w.startMs).toFloat() / (w.endMs - w.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
                val reached = timeMs >= w.startMs

                val stroke = Paint(p).apply { color = 0xDD000000.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f * scale }
                if (ClipRenderPrimitives.isColorLight(palette.highlight) || ClipRenderPrimitives.isColorLight(palette.primary)) {
                    canvas.drawText(w.text, cx, y, stroke)
                }

                if (isActive) {
                    p.color = palette.primary; p.alpha = 205
                    canvas.drawText(w.text, cx, y, p)
                    val save = canvas.save()
                    canvas.clipRect(cx, y - fontSize * 1.1f, cx + ww * prog, y + fontSize * 0.35f)
                    p.color = palette.highlight; p.alpha = 255
                    canvas.drawText(w.text, cx, y, p)
                    canvas.restoreToCount(save)

                    val ballX = cx + ww * prog
                    val ballBeat = ClipAudioReactiveEngine.sampleForTheme(input, timeMs).beatPulse
                    val bounceArc = abs(sin(prog * PI)).toFloat() * (17f + 8f * ballBeat) * scale
                    val ballY = y - fontSize * 1.02f - bounceArc
                    val ballRadius = (6.5f + 2.5f * ballBeat) * scale
                    canvas.drawCircle(ballX, ballY, ballRadius * 2.15f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = palette.accent
                        alpha = 52
                    })
                    canvas.drawCircle(ballX, ballY, ballRadius * 1.45f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = palette.accent
                        alpha = 105
                    })
                    canvas.drawCircle(ballX, ballY, ballRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = palette.accent
                    })
                } else {
                    p.color = if (reached) palette.highlight else palette.primary
                    p.alpha = if (reached) 255 else 198
                    canvas.drawText(w.text, cx, y, p)
                }
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }

        if (nextLine != null && startY + rows.size * lineH < bounds.bottom) {
            val nextP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.64f).coerceAtLeast(18f * scale)
                this.typeface = typeface
                textAlign = Paint.Align.CENTER
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(nextLine.text, nextP, bounds.width() - 24f * scale),
                x = bounds.centerX(),
                y = (startY + rows.size * lineH + 10f * scale).coerceAtMost(bounds.bottom - 6f * scale),
                paint = nextP,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
        }
    }

    private fun drawVerticalReceiptItems(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        typeface: Typeface,
        activeLine: ClipLyricLine,
        prevLine: ClipLyricLine?,
        nextLine: ClipLyricLine?,
    ) {
        val bounds = region.lyricBounds
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val fontSize = (balancedBase(input) * 0.86f * region.lyricFontScale * scale)
            .coerceIn(24f * scale, 34f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = typeface
        }
        val rowH = (fontSize * 1.70f).coerceAtMost(bounds.height() / 3.4f)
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
                    Paint().apply { color = palette.accent; alpha = 44 },
                )
            }
            p.color = if (isActive) palette.highlight else palette.primary
            p.alpha = if (isActive) 255 else 185
            p.textAlign = Paint.Align.LEFT
            val timeW = p.measureText(timeTag) + 12f * scale
            val textW = (bounds.width() - 20f * scale - timeW).coerceAtLeast(40f * scale)
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText("$qty  ${line.text.uppercase()}", p, textW),
                x = bounds.left + 8f * scale,
                y = y,
                paint = p,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
            p.textAlign = Paint.Align.RIGHT
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = timeTag,
                x = bounds.right - 8f * scale,
                y = y,
                paint = p,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val initialFontSize = (balancedBase(input) * 0.92f * region.lyricFontScale * scale)
            .coerceIn(28f * scale, 40f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = typeface
        }
        val (fontSize, rows) = fitWrappedWords(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() * 0.84f,
            maxHeight = bounds.height() * 0.70f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.36f,
        )
        val lineH = fontSize * 1.36f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f

        if (prevLine != null && startY - lineH * 1.20f > bounds.top) {
            val prevP = Paint(p).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.68f).coerceAtLeast(18f * scale)
                textAlign = Paint.Align.CENTER
            }
            canvas.save()
            canvas.rotate(-1.0f, bounds.centerX(), startY - lineH)
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(prevLine.text, prevP, bounds.width() * 0.84f),
                x = bounds.centerX(),
                y = startY - lineH,
                paint = prevP,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
            canvas.restore()
        }

        // Cohesive center-anchored organic stagger instead of scattered opposite-edge jumps
        rows.forEachIndexed { rIdx, rowWords ->
            val y = startY + rIdx * lineH
            val rowTilt = if (rIdx % 2 == 0) -1.1f else 0.9f
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            val organicShift = if (rIdx % 2 == 0) -16f * scale else 16f * scale
            val minX = bounds.left + 12f * scale
            val maxX = (bounds.right - rowW - 12f * scale).coerceAtLeast(minX)
            val startX = (bounds.centerX() - rowW / 2f + organicShift).coerceIn(minX, maxX)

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
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent; alpha = 155; strokeWidth = 2.4f * scale; strokeCap = Paint.Cap.ROUND },
                )
            }
            var cx = startX
            rowWords.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = if (reached) 255 else 198
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = w.text,
                    x = cx,
                    y = y,
                    paint = p,
                    shadowColor = palette.shadowColor,
                    dyPx = 2f * scale,
                )
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
            canvas.restore()
        }

        if (nextLine != null && startY + rows.size * lineH + 10f * scale < bounds.bottom) {
            val nextP = Paint(p).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.68f).coerceAtLeast(18f * scale)
                textAlign = Paint.Align.CENTER
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(nextLine.text, nextP, bounds.width() * 0.84f),
                x = bounds.centerX(),
                y = startY + rows.size * lineH + 10f * scale,
                paint = nextP,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val driftY = sin(timeMs * 0.0022).toFloat() * (4.5f + 4.5f * reactive.mid) * scale
        val initialFontSize = (balancedBase(input) * 0.96f * region.lyricFontScale * scale)
            .coerceIn(28f * scale, 42f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val align = region.lyricAlignOverride ?: input.effectiveTextAlign
        val (fontSize, rows) = fitWrappedWords(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() - 28f * scale,
            maxHeight = bounds.height() * 0.70f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.30f,
        )
        val lineDur = (activeLine.endMs - activeLine.startMs).coerceAtLeast(1L)
        val inT = ((timeMs - activeLine.startMs).coerceAtLeast(0L) / minOf(220f, lineDur * 0.32f).coerceAtLeast(60f)).coerceIn(0f, 1f)
        val outT = if (nextLine != null && lineDur > 550L) ((activeLine.endMs - timeMs).coerceAtLeast(0L) / minOf(160f, lineDur * 0.22f)).coerceIn(0f, 1f) else 1f
        val lineAlphaScale = ((0.48f + 0.52f * inT) * (0.50f + 0.50f * outT)).coerceIn(0.32f, 1f)
        val lineH = fontSize * 1.30f
        val blockH = rows.size * lineH
        val baseY = bounds.top + (bounds.height() - blockH).coerceAtLeast(0f) * region.lyricVerticalBias + fontSize * 0.5f + driftY + (1f - inT) * 9f * scale

        if (prevLine != null && baseY - lineH * 1.15f > bounds.top) {
            val subP = Paint(p).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.68f).coerceAtLeast(18f * scale)
                this.typeface = typeface
                textAlign = align
            }
            val px = alignedX(bounds, align, 14f * scale)
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(prevLine.text, subP, bounds.width() - 28f * scale),
                x = px,
                y = baseY - lineH * 0.95f,
                paint = subP,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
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
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = ((if (active) 255 else if (reached) 242 else 198) * lineAlphaScale).toInt().coerceIn(70, 255)
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = w.text,
                    x = cx,
                    y = y,
                    paint = p,
                    shadowColor = if (active) null else palette.shadowColor,
                    dyPx = 2f * scale,
                    glowColor = if (active) palette.accent else null,
                    glowRadiusPx = if (active) (12f + 6f * reactive.beatPulse) * scale else 0f,
                )
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }

        if (nextLine != null && baseY + blockH + 14f * scale < bounds.bottom) {
            val subP = Paint(p).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.68f).coerceAtLeast(18f * scale)
                this.typeface = typeface
                textAlign = align
            }
            val nx = alignedX(bounds, align, 14f * scale)
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(nextLine.text, subP, bounds.width() - 28f * scale),
                x = nx,
                y = baseY + blockH + 8f * scale,
                paint = subP,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val initialFontSize = (balancedBase(input) * 0.94f * region.lyricFontScale * scale)
            .coerceIn(28f * scale, 42f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitWrappedWords(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() - 32f * scale,
            maxHeight = bounds.height() * 0.78f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.28f,
        )
        val lineDur = (activeLine.endMs - activeLine.startMs).coerceAtLeast(1L)
        val inT = ((timeMs - activeLine.startMs).coerceAtLeast(0L) / minOf(180f, lineDur * 0.25f).coerceAtLeast(50f)).coerceIn(0f, 1f)
        val fadeEnv = (0.55f + 0.45f * inT).coerceIn(0.45f, 1f)
        val lineH = fontSize * 1.28f
        val startY = bounds.bottom - rows.size * lineH + fontSize * 0.2f
        val strokeP = Paint(p).apply {
            color = 0xE6000000.toInt(); style = Paint.Style.STROKE; strokeWidth = 5.5f * scale; strokeJoin = Paint.Join.ROUND
            alpha = (230 * fadeEnv).toInt()
        }

        rows.forEachIndexed { idx, rowWords ->
            val y = (startY + idx * lineH).coerceAtLeast(bounds.top + fontSize)
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f
            rowWords.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                val wordCol = if (reached) palette.highlight else palette.primary
                if (ClipRenderPrimitives.isColorLight(wordCol)) {
                    canvas.drawText(w.text, cx, y, strokeP)
                }
                p.color = wordCol
                p.alpha = ((if (reached) 255 else 205) * fadeEnv).toInt().coerceIn(85, 255)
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
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        canvas.save()
        canvas.rotate(-3.5f, bounds.centerX(), bounds.centerY())

        val initialFontSize = (balancedBase(input) * 0.94f * region.lyricFontScale * scale)
            .coerceIn(28f * scale, 40f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitWrappedWords(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() * 0.86f,
            maxHeight = bounds.height() * 0.68f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.26f,
        )
        val lineProg = ((timeMs - activeLine.startMs).toFloat() / (activeLine.endMs - activeLine.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
        val slideX = (0.5f - lineProg) * 20f * scale

        if (prevLine != null && bounds.height() > 110f * scale) {
            val ghostP = Paint(p).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.66f).coerceAtLeast(18f * scale)
                textAlign = Paint.Align.CENTER
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(prevLine.text, ghostP, bounds.width() * 0.85f),
                x = bounds.centerX() - slideX,
                y = bounds.centerY() - fontSize * 1.45f,
                paint = ghostP,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
        }

        val lineH = fontSize * 1.26f
        var y = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.25f

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        canvas.drawRoundRect(
            RectF(bounds.left + 8f * scale, y - fontSize * 0.95f, bounds.right - 8f * scale, y + (rows.size - 1) * lineH + fontSize * 0.35f),
            10f * scale, 10f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent; alpha = (34 + (38 * reactive.energy).toInt()).coerceIn(28, 86) },
        )

        rows.forEach { rowWords ->
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f + slideX
            rowWords.forEach { w ->
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = if (reached) 255 else 198
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = w.text,
                    x = cx,
                    y = y,
                    paint = p,
                    shadowColor = palette.shadowColor,
                    dyPx = 2f * scale,
                )
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
            y += lineH
        }

        if (nextLine != null && bounds.height() > 110f * scale) {
            val ghostP = Paint(p).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.66f).coerceAtLeast(18f * scale)
                textAlign = Paint.Align.CENTER
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(nextLine.text, ghostP, bounds.width() * 0.85f),
                x = bounds.centerX() + slideX,
                y = y + fontSize * 0.4f,
                paint = ghostP,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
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
        val bounds = region.lyricBounds
        val palette = ClipLyricTextRenderer.resolveLyricPalette(input, region)
        val initialFontSize = (balancedBase(input) * 0.90f * region.lyricFontScale * scale)
            .coerceIn(26f * scale, 38f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = initialFontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val align = region.lyricAlignOverride ?: input.effectiveTextAlign
        val (fontSize, rows) = fitWrappedWords(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() - 28f * scale,
            maxHeight = bounds.height() * 0.70f,
            initialFontSize = initialFontSize,
            minFontSize = 22f * scale,
            lineHeightFactor = 1.26f,
        )
        val lineH = fontSize * 1.26f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f

        if (prevLine != null && startY - lineH * 1.2f > bounds.top) {
            val subP = Paint(p).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.66f).coerceAtLeast(18f * scale)
                this.typeface = typeface
                textAlign = align
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(prevLine.text, subP, bounds.width() - 24f * scale),
                x = alignedX(bounds, align, 12f * scale),
                y = startY - lineH,
                paint = subP,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
        }

        val activeBgPaint = Paint().apply { color = palette.accent; alpha = 52 }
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
                        activeBgPaint,
                    )
                }
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = if (reached) 255 else 198
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = w.text,
                    x = cx,
                    y = y,
                    paint = p,
                    shadowColor = palette.shadowColor,
                    dyPx = 2f * scale,
                )
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }

        if (nextLine != null && startY + rows.size * lineH + 12f * scale < bounds.bottom) {
            val subP = Paint(p).apply {
                color = palette.primary
                alpha = 165
                textSize = (fontSize * 0.66f).coerceAtLeast(18f * scale)
                this.typeface = typeface
                textAlign = align
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(nextLine.text, subP, bounds.width() - 24f * scale),
                x = alignedX(bounds, align, 12f * scale),
                y = startY + rows.size * lineH + 8f * scale,
                paint = subP,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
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
            rotXDeg = 9f,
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
