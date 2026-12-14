package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipLyricLine
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipWordTiming
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

internal object ClipKineticLyricRenderers {

    fun dispatchKineticPresentation(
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
            ClipLyricPresentation.CHAR_CASCADE_REVEAL ->
                drawCharCascadeReveal(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.ORBITAL_ARC_STANZA ->
                drawOrbitalArcStanza(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.KINETIC_STACKED_POSTER ->
                drawKineticStackedPoster(canvas, region, scale, input, timeMs, typeface, activeLine, nextLine)
            ClipLyricPresentation.CHROMATIC_ECHO_TRAIL ->
                drawChromaticEchoTrail(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.SPOTLIGHT_TICKER_MARQUEE ->
                drawSpotlightTickerMarquee(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.NEON_MARQUEE_SIGN ->
                drawNeonMarqueeSign(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.TYPEWRITER_INK_STAMP ->
                drawTypewriterInkStamp(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            ClipLyricPresentation.SPLIT_DUOTONE_SLICE ->
                drawSplitDuotoneSlice(canvas, region, scale, input, timeMs, typeface, activeLine, prevLine, nextLine)
            else -> Unit
        }
    }

    private fun fitRows(
        words: List<ClipWordTiming>,
        paint: Paint,
        maxWidth: Float,
        maxHeight: Float,
        initialSize: Float,
        minSize: Float,
        lineHeightFactor: Float = 1.28f,
    ): Pair<Float, List<List<ClipWordTiming>>> {
        var fontSize = initialSize.coerceAtLeast(minSize)
        paint.textSize = fontSize
        var rows = wrapWords(words, paint, maxWidth)
        var lineH = fontSize * lineHeightFactor
        while (rows.size * lineH > maxHeight && fontSize > minSize) {
            fontSize = (fontSize * 0.89f).coerceAtLeast(minSize)
            paint.textSize = fontSize
            rows = wrapWords(words, paint, maxWidth)
            lineH = fontSize * lineHeightFactor
        }
        return fontSize to rows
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

    private fun drawContextLine(
        canvas: Canvas,
        text: String,
        cx: Float,
        y: Float,
        maxWidth: Float,
        paint: Paint,
        shadowColor: Int? = null,
        scale: Float = 1f,
    ) {
        val clipped = ClipRenderPrimitives.ellipsizeText(text, paint, maxWidth)
        if (shadowColor != null) {
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = clipped,
                x = cx,
                y = y,
                paint = paint,
                shadowColor = shadowColor,
                dyPx = 2f * scale,
            )
        } else {
            canvas.drawText(clipped, cx, y, paint)
        }
    }

    private fun lineTransitionEnvelope(
        timeMs: Long,
        activeLine: ClipLyricLine,
        hasNext: Boolean,
    ): Pair<Float, Float> {
        val dur = (activeLine.endMs - activeLine.startMs).coerceAtLeast(1L)
        val inWin = minOf(200f, dur * 0.30f).coerceAtLeast(50f)
        val outWin = if (hasNext && dur > 550L) minOf(160f, dur * 0.20f) else 0f
        val inT = ((timeMs - activeLine.startMs).coerceAtLeast(0L) / inWin).coerceIn(0f, 1f)
        val outT = if (outWin > 0f) ((activeLine.endMs - timeMs).coerceAtLeast(0L) / outWin).coerceIn(0f, 1f) else 1f
        val easedIn = 1f - (1f - inT) * (1f - inT)
        val easedOut = 1f - (1f - outT) * (1f - outT)
        val alphaScale = ((0.45f + 0.55f * easedIn) * (0.48f + 0.52f * easedOut)).coerceIn(0.32f, 1f)
        val driftNorm = (1f - easedIn) - (1f - easedOut) * 0.5f
        return alphaScale to driftNorm
    }

    /** 1. Staggered per-character spring cascade reveal with crisp vocal highlight. */
    private fun drawCharCascadeReveal(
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
        val baseSize = (input.theme.baseTextSizePx.coerceIn(54f, 64f) * region.lyricFontScale * scale)
            .coerceIn(26f * scale, 44f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = baseSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitRows(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() * 0.90f,
            maxHeight = bounds.height() * 0.66f,
            initialSize = baseSize,
            minSize = 21f * scale,
            lineHeightFactor = 1.32f,
        )
        val (alphaEnv, driftNorm) = lineTransitionEnvelope(timeMs, activeLine, nextLine != null)
        val lineH = fontSize * 1.32f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.2f + driftNorm * 8f * scale

        if (prevLine != null && startY - lineH * 1.15f > bounds.top) {
            val ctxP = Paint(p).apply {
                color = palette.primary
                alpha = 148
                textSize = (fontSize * 0.64f).coerceAtLeast(16f * scale)
                this.typeface = typeface
                textAlign = Paint.Align.CENTER
            }
            drawContextLine(canvas, prevLine.text, bounds.centerX(), startY - lineH * 1.02f, bounds.width() * 0.88f, ctxP, palette.shadowColor, scale)
        }

        val lineDuration = (activeLine.endMs - activeLine.startMs).coerceAtLeast(400L)
        rows.forEachIndexed { rIdx, rowWords ->
            val y = startY + rIdx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f
            rowWords.forEach { word ->
                val wordDur = (word.endMs - word.startMs).coerceAtLeast(120L)
                val wordElapsed = ((timeMs - word.startMs).toFloat() / wordDur.toFloat()).coerceIn(0f, 1.4f)
                val chars = word.text.length.coerceAtLeast(1)
                for (ci in 0 until chars) {
                    val ch = word.text[ci].toString()
                    val charDelay = (ci.toFloat() / chars) * 0.55f
                    val charProg = if (!input.effectiveWordByWord) {
                        ((timeMs - activeLine.startMs).toFloat() / (lineDuration * 0.5f)).coerceIn(0f, 1f)
                    } else {
                        ((wordElapsed - charDelay) / 0.45f).coerceIn(0f, 1f)
                    }
                    val liftY = (1f - charProg) * 14f * scale - sin(charProg * PI).toFloat() * (4f + 4f * reactive.beatPulse) * scale
                    val chAlpha = ((120 + (135 * charProg).toInt()) * alphaEnv).toInt().coerceIn(80, 255)
                    p.color = if (charProg > 0.35f) palette.highlight else palette.primary
                    p.alpha = chAlpha
                    ClipRenderPrimitives.drawTextWithFastShadow(
                        canvas = canvas,
                        text = ch,
                        x = cx,
                        y = y + liftY,
                        paint = p,
                        shadowColor = palette.shadowColor,
                        dyPx = 2f * scale,
                    )
                    cx += p.measureText(ch)
                }
                if (word.hasTrailingSpace) {
                    cx += p.measureText(" ")
                }
            }
        }

        if (nextLine != null && startY + rows.size * lineH < bounds.bottom - 8f * scale) {
            val ctxP = Paint(p).apply {
                color = palette.primary
                alpha = 148
                textSize = (fontSize * 0.64f).coerceAtLeast(16f * scale)
                this.typeface = typeface
                textAlign = Paint.Align.CENTER
            }
            drawContextLine(canvas, nextLine.text, bounds.centerX(), startY + (rows.size - 0.1f) * lineH + 10f * scale, bounds.width() * 0.88f, ctxP, palette.shadowColor, scale)
        }
    }

    /** 2. Curved semicircular arc chord baseline with orbiting active word glow. */
    private fun drawOrbitalArcStanza(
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
        val baseSize = (input.theme.baseTextSizePx.coerceIn(54f, 64f) * region.lyricFontScale * scale)
            .coerceIn(25f * scale, 40f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = baseSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val (fontSize, rows) = fitRows(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() * 0.86f,
            maxHeight = bounds.height() * 0.58f,
            initialSize = baseSize,
            minSize = 20f * scale,
            lineHeightFactor = 1.32f,
        )
        val lineH = fontSize * 1.34f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.22f
        val arcStrength = (18f + 10f * reactive.mid) * scale

        // Subtle orbital guide arc behind active stanza
        canvas.drawArc(
            RectF(bounds.left + 20f * scale, bounds.centerY() - 56f * scale, bounds.right - 20f * scale, bounds.centerY() + 140f * scale),
            200f, 140f, false,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accent
                alpha = (44 + 45 * reactive.energy).toInt().coerceIn(30, 105)
                style = Paint.Style.STROKE
                strokeWidth = 1.6f * scale
            },
        )

        if (prevLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply {
                color = palette.primary
                alpha = 145
                textSize = (fontSize * 0.62f).coerceAtLeast(16f * scale)
                this.typeface = typeface
            }
            drawContextLine(canvas, prevLine.text, bounds.centerX(), (startY - lineH * 1.05f).coerceAtLeast(bounds.top + 22f * scale), bounds.width() * 0.86f, ctxP)
        }

        rows.forEachIndexed { rIdx, rowWords ->
            val baseY = startY + rIdx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cursorX = bounds.centerX() - rowW / 2f
            rowWords.forEach { word ->
                val ww = p.measureText(word.text)
                val fullW = p.measureText(if (word.hasTrailingSpace) "${word.text} " else word.text)
                val wordCx = cursorX + ww * 0.5f
                val normX = ((wordCx - bounds.centerX()) / (bounds.width() * 0.45f).coerceAtLeast(40f)).coerceIn(-1f, 1f)
                val arcDip = (normX * normX) * arcStrength
                val rotAngle = normX * 9.5f
                val isCurrent = timeMs in word.startMs..word.endMs
                val reached = !input.effectiveWordByWord || timeMs >= word.startMs
                val elev = if (isCurrent) -6f * scale * (0.6f + 0.4f * reactive.beatPulse) else 0f

                canvas.save()
                canvas.rotate(rotAngle, wordCx, baseY + arcDip + elev)
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = if (isCurrent) 255 else if (reached) 240 else 188
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = word.text,
                    x = wordCx,
                    y = baseY + arcDip + elev,
                    paint = p,
                    shadowColor = palette.shadowColor,
                    dyPx = 2f * scale,
                )
                canvas.restore()
                cursorX += fullW
            }
        }

        if (nextLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply {
                color = palette.primary
                alpha = 145
                textSize = (fontSize * 0.62f).coerceAtLeast(16f * scale)
                this.typeface = typeface
            }
            drawContextLine(canvas, nextLine.text, bounds.centerX(), (startY + (rows.size - 0.05f) * lineH + 14f * scale).coerceAtMost(bounds.bottom - 10f * scale), bounds.width() * 0.86f, ctxP)
        }
    }

    /** 3. Giant rhythmic typographic poster blocks filling the lyric canvas width. */
    private fun drawKineticStackedPoster(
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
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Chunk active words into 2–3 bold typographic lines
        val words = activeLine.words
        val maxChunks = if (bounds.height() > bounds.width()) 4 else 3
        val chunks = mutableListOf<List<ClipWordTiming>>()
        val targetPerChunk = ((words.size + maxChunks - 1) / maxChunks).coerceAtLeast(1)
        var i = 0
        while (i < words.size) {
            chunks.add(words.subList(i, min(words.size, i + targetPerChunk)))
            i += targetPerChunk
        }
        if (chunks.isEmpty()) return

        val availH = bounds.height() * (if (nextLine != null && bounds.height() > 160f * scale) 0.78f else 0.90f)
        val maxBlockH = (availH / chunks.size.coerceAtLeast(1)).coerceAtMost(66f * scale)
        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val totalStackH = chunks.size * maxBlockH
        var yTop = bounds.centerY() - totalStackH / 2f

        chunks.forEachIndexed { idx, chunkWords ->
            val chunkText = chunkWords.joinToString(" ") { it.text }.uppercase()
            var ts = (maxBlockH * 0.82f).coerceIn(22f * scale, 54f * scale)
            basePaint.textSize = ts
            val maxW = bounds.width() * 0.90f
            while (basePaint.measureText(chunkText) > maxW && ts > 18f * scale) {
                ts *= 0.90f
                basePaint.textSize = ts
            }

            val firstWordStart = chunkWords.first().startMs
            val lastWordEnd = chunkWords.last().endMs
            val isChunkActive = timeMs in firstWordStart..lastWordEnd
            val isChunkReached = !input.effectiveWordByWord || timeMs >= firstWordStart
            val pulseScale = if (isChunkActive) 1f + 0.045f * reactive.beatPulse else 1f
            val baseline = yTop + maxBlockH * 0.72f

            canvas.save()
            canvas.scale(pulseScale, pulseScale, bounds.centerX(), baseline - ts * 0.35f)
            if (isChunkActive) {
                val pillW = (basePaint.measureText(chunkText) + 26f * scale).coerceAtMost(bounds.width() * 0.96f)
                val pillRect = RectF(
                    bounds.centerX() - pillW / 2f,
                    yTop + maxBlockH * 0.08f,
                    bounds.centerX() + pillW / 2f,
                    yTop + maxBlockH * 0.90f,
                )
                canvas.drawRoundRect(
                    pillRect,
                    8f * scale, 8f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = palette.accent
                        alpha = if (palette.stageIsDark) 62 else 46
                    },
                )
            }
            basePaint.color = when {
                isChunkActive -> palette.highlight
                isChunkReached -> palette.primary
                else -> palette.primary
            }
            basePaint.alpha = when {
                isChunkActive -> 255
                isChunkReached -> 225
                else -> 155
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(chunkText, basePaint, maxW),
                x = bounds.centerX(),
                y = baseline,
                paint = basePaint,
                shadowColor = palette.shadowColor,
                dyPx = 3f * scale,
            )
            canvas.restore()
            yTop += maxBlockH
        }

        if (nextLine != null && bounds.height() > 160f * scale) {
            val nextP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.primary
                alpha = 148
                textSize = 18f * scale
                this.typeface = typeface
                textAlign = Paint.Align.CENTER
            }
            drawContextLine(canvas, "NEXT // ${nextLine.text}", bounds.centerX(), (yTop + 20f * scale).coerceAtMost(bounds.bottom - 8f * scale), bounds.width() * 0.88f, nextP)
        }
    }

    /** 4. High-energy RGB/prism chromatic echo layers triggered on active words and audio beats. */
    private fun drawChromaticEchoTrail(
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
        val baseSize = (input.theme.baseTextSizePx.coerceIn(54f, 64f) * region.lyricFontScale * scale)
            .coerceIn(26f * scale, 42f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = baseSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitRows(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() * 0.88f,
            maxHeight = bounds.height() * 0.65f,
            initialSize = baseSize,
            minSize = 21f * scale,
            lineHeightFactor = 1.28f,
        )
        val (alphaEnv, driftNorm) = lineTransitionEnvelope(timeMs, activeLine, nextLine != null)
        val lineH = fontSize * 1.28f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.22f + driftNorm * 7f * scale
        val spread = (3.5f + 8.5f * reactive.beatPulse + 4f * reactive.treble) * scale

        if (prevLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply {
                color = palette.primary; alpha = 140; textSize = (fontSize * 0.62f).coerceAtLeast(16f * scale); textAlign = Paint.Align.CENTER
            }
            drawContextLine(canvas, prevLine.text, bounds.centerX(), (startY - lineH * 1.05f).coerceAtLeast(bounds.top + 20f * scale), bounds.width() * 0.86f, ctxP)
        }

        val echoCyan = Paint(p).apply { color = 0xFF22D3EE.toInt(); alpha = (155 * alphaEnv).toInt().coerceIn(60, 175) }
        val echoMagenta = Paint(p).apply { color = 0xFFF43F5E.toInt(); alpha = (155 * alphaEnv).toInt().coerceIn(60, 175) }

        rows.forEachIndexed { rIdx, rowWords ->
            val y = startY + rIdx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                if (active) {
                    canvas.drawText(w.text, cx - spread, y - spread * 0.25f, echoCyan)
                    canvas.drawText(w.text, cx + spread, y + spread * 0.25f, echoMagenta)
                }
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = ((if (active) 255 else if (reached) 240 else 188) * alphaEnv).toInt().coerceIn(70, 255)
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = w.text,
                    x = cx,
                    y = y,
                    paint = p,
                    shadowColor = palette.shadowColor,
                    dyPx = 2f * scale,
                    glowColor = if (active) palette.accent else null,
                    glowRadiusPx = if (active) (9f + 6f * reactive.beatPulse) * scale else 0f,
                )
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }

        if (nextLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply {
                color = palette.primary; alpha = 140; textSize = (fontSize * 0.62f).coerceAtLeast(16f * scale); textAlign = Paint.Align.CENTER
            }
            drawContextLine(canvas, nextLine.text, bounds.centerX(), (startY + (rows.size - 0.05f) * lineH + 14f * scale).coerceAtMost(bounds.bottom - 8f * scale), bounds.width() * 0.86f, ctxP)
        }
    }

    /** 5. Dual horizontal scrolling ticker ribbons bracketing a bold spotlight phrase. */
    private fun drawSpotlightTickerMarquee(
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
        val baseSize = (input.theme.baseTextSizePx.coerceIn(54f, 64f) * region.lyricFontScale * scale)
            .coerceIn(26f * scale, 40f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = baseSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitRows(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() * 0.88f,
            maxHeight = bounds.height() * 0.56f,
            initialSize = baseSize,
            minSize = 20f * scale,
            lineHeightFactor = 1.28f,
        )
        val lineH = fontSize * 1.28f
        val centerTop = bounds.centerY() - ((rows.size - 1) * lineH) / 2f

        // Top & bottom marquee ticker strips clipped inside lyricBounds
        if (bounds.height() > 145f * scale) {
            val stripH = 28f * scale
            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accent
                textSize = 15f * scale
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                letterSpacing = 0.08f
            }
            val topTicker = (prevLine?.text?.uppercase() ?: input.title.uppercase()) + "  •  "
            val botTicker = (nextLine?.text?.uppercase() ?: input.artist.uppercase()) + "  •  "
            val topY = (centerTop - lineH * 1.15f).coerceAtLeast(bounds.top + stripH)
            val botY = (centerTop + rows.size * lineH + stripH * 0.4f).coerceAtMost(bounds.bottom - 10f * scale)

            drawScrollingMarqueeStrip(canvas, bounds, topY, topTicker, timeMs, 1f, palette.accent, tickPaint, scale)
            drawScrollingMarqueeStrip(canvas, bounds, botY, botTicker, timeMs, -1f, palette.accent, tickPaint, scale)
        }

        val barPaint = Paint().apply { color = palette.accent; alpha = 225 }
        rows.forEachIndexed { rIdx, rowWords ->
            val y = centerTop + rIdx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                if (active) {
                    val ww = p.measureText(w.text)
                    canvas.drawRect(
                        cx, y + 6f * scale, cx + ww, y + (9f + 3f * reactive.beatPulse) * scale,
                        barPaint,
                    )
                }
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = if (active) 255 else if (reached) 235 else 182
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
    }

    private fun drawScrollingMarqueeStrip(
        canvas: Canvas,
        bounds: RectF,
        baselineY: Float,
        phrase: String,
        timeMs: Long,
        dir: Float,
        accent: Int,
        paint: Paint,
        scale: Float,
    ) {
        val unitW = paint.measureText(phrase).coerceAtLeast(60f * scale)
        val save = canvas.save()
        canvas.clipRect(bounds.left + 8f * scale, baselineY - 22f * scale, bounds.right - 8f * scale, baselineY + 8f * scale)
        canvas.drawLine(bounds.left + 8f * scale, baselineY - 19f * scale, bounds.right - 8f * scale, baselineY - 19f * scale, Paint().apply {
            color = accent; alpha = 85; strokeWidth = 1.2f * scale
        })
        val shift = ((timeMs * 0.055f * scale) % unitW) * dir
        var x = bounds.left - unitW + shift
        paint.alpha = 185
        while (x < bounds.right + unitW) {
            canvas.drawText(phrase, x, baselineY, paint)
            x += unitW
        }
        canvas.restoreToCount(save)
    }

    /** 6. Outlined hollow neon tubes that ignite word-by-word with incandescent core + halo. */
    private fun drawNeonMarqueeSign(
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
        val baseSize = (input.theme.baseTextSizePx.coerceIn(54f, 64f) * region.lyricFontScale * scale)
            .coerceIn(26f * scale, 41f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = baseSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitRows(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() * 0.88f,
            maxHeight = bounds.height() * 0.65f,
            initialSize = baseSize,
            minSize = 21f * scale,
            lineHeightFactor = 1.30f,
        )
        val lineH = fontSize * 1.30f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.22f
        val outlineP = Paint(p).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.0f * scale
            color = palette.primary
            alpha = 160
        }

        if (prevLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply { color = palette.primary; alpha = 135; textSize = (fontSize * 0.60f).coerceAtLeast(16f * scale); textAlign = Paint.Align.CENTER }
            drawContextLine(canvas, prevLine.text, bounds.centerX(), (startY - lineH * 1.05f).coerceAtLeast(bounds.top + 20f * scale), bounds.width() * 0.86f, ctxP)
        }

        rows.forEachIndexed { rIdx, rowWords ->
            val y = startY + rIdx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                if (reached) {
                    p.color = palette.highlight
                    p.alpha = 255
                    val glowRad = if (active) (12f + 10f * reactive.beatPulse) * scale else 6f * scale
                    ClipRenderPrimitives.drawTextWithFastShadow(
                        canvas = canvas,
                        text = w.text,
                        x = cx,
                        y = y,
                        paint = p,
                        shadowColor = null,
                        glowColor = palette.accent,
                        glowRadiusPx = glowRad,
                    )
                } else {
                    canvas.drawText(w.text, cx, y, outlineP)
                }
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
            }
        }

        if (nextLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply { color = palette.primary; alpha = 135; textSize = (fontSize * 0.60f).coerceAtLeast(16f * scale); textAlign = Paint.Align.CENTER }
            drawContextLine(canvas, nextLine.text, bounds.centerX(), (startY + (rows.size - 0.05f) * lineH + 14f * scale).coerceAtMost(bounds.bottom - 8f * scale), bounds.width() * 0.86f, ctxP)
        }
    }

    /** 7. Crisp ink-stamped typewriter reveal with active word highlight box and blinking cursor. */
    private fun drawTypewriterInkStamp(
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
        val baseSize = (input.theme.baseTextSizePx.coerceIn(50f, 60f) * region.lyricFontScale * scale)
            .coerceIn(24f * scale, 37f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = baseSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitRows(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() - 28f * scale,
            maxHeight = bounds.height() * 0.64f,
            initialSize = baseSize,
            minSize = 19f * scale,
            lineHeightFactor = 1.32f,
        )
        val lineH = fontSize * 1.32f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.2f

        if (prevLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply { color = palette.primary; alpha = 140; textSize = (fontSize * 0.64f).coerceAtLeast(16f * scale); textAlign = Paint.Align.LEFT }
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(prevLine.text, ctxP, bounds.width() - 28f * scale), bounds.left + 14f * scale, (startY - lineH * 1.05f).coerceAtLeast(bounds.top + 22f * scale), ctxP)
        }

        val showCursor = ((timeMs / 350L) % 2L) == 0L
        rows.forEachIndexed { rIdx, rowWords ->
            val y = startY + rIdx * lineH
            var cx = bounds.left + 14f * scale
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                val wordDur = (w.endMs - w.startMs).coerceAtLeast(120L)
                val revealFrac = if (!input.effectiveWordByWord) {
                    1f
                } else if (timeMs < w.startMs) {
                    0.35f
                } else {
                    ((timeMs - w.startMs).toFloat() / wordDur).coerceIn(0f, 1f)
                }
                val ww = p.measureText(w.text)
                if (active) {
                    canvas.drawRoundRect(
                        RectF(cx - 5f * scale, y - fontSize * 0.84f, cx + ww + 5f * scale, y + fontSize * 0.20f),
                        4f * scale, 4f * scale,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent; alpha = if (palette.stageIsDark) 78 else 52 },
                    )
                }
                p.color = if (reached) palette.highlight else palette.primary
                p.alpha = if (reached) 255 else (145 + 65 * revealFrac).toInt().coerceIn(130, 225)
                canvas.drawText(w.text, cx, y, p)
                cx += p.measureText(if (w.hasTrailingSpace) "${w.text} " else w.text)
                if (active && showCursor) {
                    canvas.drawRect(
                        cx - 2f * scale, y - fontSize * 0.82f, cx + 2f * scale, y + fontSize * 0.14f,
                        Paint().apply { color = palette.accent; alpha = 230 },
                    )
                }
            }
        }

        if (nextLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply { color = palette.primary; alpha = 140; textSize = (fontSize * 0.64f).coerceAtLeast(16f * scale); textAlign = Paint.Align.LEFT }
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(nextLine.text, ctxP, bounds.width() - 28f * scale), bounds.left + 14f * scale, (startY + (rows.size - 0.05f) * lineH + 14f * scale).coerceAtMost(bounds.bottom - 8f * scale), ctxP)
        }
    }

    /** 8. Bold duotone horizontal slice band highlight behind active vocal words. */
    private fun drawSplitDuotoneSlice(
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
        val baseSize = (input.theme.baseTextSizePx.coerceIn(54f, 64f) * region.lyricFontScale * scale)
            .coerceIn(26f * scale, 41f * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = baseSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val (fontSize, rows) = fitRows(
            words = activeLine.words,
            paint = p,
            maxWidth = bounds.width() * 0.88f,
            maxHeight = bounds.height() * 0.64f,
            initialSize = baseSize,
            minSize = 20f * scale,
            lineHeightFactor = 1.32f,
        )
        val lineH = fontSize * 1.32f
        val startY = bounds.centerY() - ((rows.size - 1) * lineH) / 2f + fontSize * 0.22f

        if (prevLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply { color = palette.primary; alpha = 148; textSize = (fontSize * 0.62f).coerceAtLeast(16f * scale); textAlign = Paint.Align.CENTER }
            drawContextLine(canvas, prevLine.text, bounds.centerX(), (startY - lineH * 1.05f).coerceAtLeast(bounds.top + 20f * scale), bounds.width() * 0.86f, ctxP)
        }

        rows.forEachIndexed { rIdx, rowWords ->
            val y = startY + rIdx * lineH
            val rowW = rowWords.sumOf { p.measureText(if (it.hasTrailingSpace) "${it.text} " else it.text).toDouble() }.toFloat()
            var cx = bounds.centerX() - rowW / 2f
            rowWords.forEach { w ->
                val active = timeMs in w.startMs..w.endMs
                val reached = !input.effectiveWordByWord || timeMs >= w.startMs
                val ww = p.measureText(w.text)
                if (active) {
                    val sliceH = fontSize * (0.42f + 0.14f * reactive.beatPulse)
                    canvas.drawRect(
                        cx - 4f * scale,
                        y - sliceH + 4f * scale,
                        cx + ww + 4f * scale,
                        y + 7f * scale,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent; alpha = 215 },
                    )
                }
                p.color = when {
                    active -> if (ClipRenderPrimitives.isColorLight(palette.accent)) 0xFF0F172A.toInt() else 0xFFFFFFFF.toInt()
                    reached -> palette.highlight
                    else -> palette.primary
                }
                p.alpha = if (active) 255 else if (reached) 235 else 185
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

        if (nextLine != null && bounds.height() > 140f * scale) {
            val ctxP = Paint(p).apply { color = palette.primary; alpha = 148; textSize = (fontSize * 0.62f).coerceAtLeast(16f * scale); textAlign = Paint.Align.CENTER }
            drawContextLine(canvas, nextLine.text, bounds.centerX(), (startY + (rows.size - 0.05f) * lineH + 14f * scale).coerceAtMost(bounds.bottom - 8f * scale), bounds.width() * 0.86f, ctxP)
        }
    }
}
