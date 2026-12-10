package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipLyricsProcessor
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipWordTiming
import com.metrolist.music.clip.model.LyricAnimationStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipLyricTextRenderer {

    fun drawContent(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ) {
        drawCoverAndTrackInfo(canvas, region, scale, input, typeface)

        if (input.lyrics.isEmpty()) {
            drawNoLyricsVisualizer(canvas, region, scale, input, timeMs, typeface)
            return
        }

        drawAnimatedLyrics(canvas, region, scale, input, timeMs, typeface)
    }

    private fun drawCoverAndTrackInfo(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        typeface: Typeface,
    ) {
        val coverRect = region.coverRect
        val isNoLyrics = input.lyrics.isEmpty()
        val isCenteredHeader = region.forceCenterHeaderText
            ?: (isNoLyrics || input.effectiveLayout == ClipLayoutStyle.SPLIT_COVER_TOP)

        if (!region.suppressDefaultCoverCard) {
            val cornerRadius = when (input.theme.frameStyle) {
                ClipFrameStyle.NOKIA_LCD, ClipFrameStyle.GAME_BOY, ClipFrameStyle.RETRO_ARCADE, ClipFrameStyle.COMIC_POP, ClipFrameStyle.NEWSPAPER -> 5f * scale
                else -> 16f * scale
            }
            val borderColor = region.coverBorderColor ?: when (input.theme.frameStyle) {
                ClipFrameStyle.COMIC_POP, ClipFrameStyle.NEWSPAPER -> 0xFF111111.toInt()
                else -> input.effectiveAccentColor
            }
            val borderWidth = if (input.theme.frameStyle == ClipFrameStyle.COMIC_POP) {
                4.5f * scale
            } else {
                region.coverBorderWidthDp * scale
            }
            ClipRenderPrimitives.drawCoverBitmapStyled(
                canvas = canvas,
                bitmap = input.coverArt,
                dst = coverRect,
                cornerRadius = cornerRadius,
                filter = region.coverFilter,
                fallbackColor = (input.effectiveAccentColor and 0x00FFFFFF) or 0x55000000,
                borderColor = borderColor,
                borderWidth = borderWidth,
                shape = region.coverShape,
            )
        }

        if (region.suppressHeaderTrackText) return

        val textX = when {
            isCenteredHeader -> region.contentBounds.centerX()
            region.suppressDefaultCoverCard -> region.contentBounds.left
            else -> coverRect.right + 18f * scale
        }
        val maxTextW = when {
            isCenteredHeader -> (region.contentBounds.width() - 16f * scale).coerceAtLeast(60f * scale)
            else -> (region.contentBounds.right - textX - 8f * scale).coerceAtLeast(60f * scale)
        }
        val align = if (isCenteredHeader) Paint.Align.CENTER else Paint.Align.LEFT

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = region.headerTextColor
            textSize = (if (isNoLyrics) 36f else 30f) * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = align
            region.lyricTextShadowColor?.let { setShadowLayer(8f * scale, 0f, 2f * scale, it) }
        }
        val artistPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = region.headerTextColor
            alpha = 185
            textSize = (if (isNoLyrics) 26f else 22f) * scale
            this.typeface = typeface
            textAlign = align
            region.lyricTextShadowColor?.let { setShadowLayer(6f * scale, 0f, 2f * scale, it) }
        }

        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(input.title, titlePaint, maxTextW),
            textX,
            region.titleY,
            titlePaint,
        )
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(input.artist, artistPaint, maxTextW),
            textX,
            region.artistY,
            artistPaint,
        )
    }

    private fun drawNoLyricsVisualizer(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ) {
        val bounds = region.lyricBounds
        val barCount = 26
        val totalW = min(bounds.width() * 0.86f, 640f * scale)
        val startX = bounds.centerX() - totalW / 2f
        val barSlot = totalW / barCount
        val barW = (barSlot * 0.56f).coerceAtLeast(2f)
        val maxH = min(bounds.height() * 0.42f, 84f * scale).coerceAtLeast(22f * scale)
        val baseY = (bounds.centerY() - 12f * scale).coerceIn(bounds.top + maxH * 0.55f, bounds.bottom - 48f * scale)

        val clipDur = (input.clipEndMs - input.clipStartMs).coerceAtLeast(1L)
        val progress = ((timeMs - input.clipStartMs).toFloat() / clipDur).coerceIn(0f, 1f)

        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until barCount) {
            val norm = i.toFloat() / barCount
            val wave = (sin(timeMs * 0.006 + i * 0.45) * 0.5 + 0.5) *
                (cos(timeMs * 0.003 + i * 0.9) * 0.35 + 0.65)
            val bh = (8f * scale + (maxH - 8f * scale) * wave.toFloat())
            barPaint.color = if (norm <= progress) input.effectiveHighlightTextColor else input.effectiveAccentColor
            barPaint.alpha = if (norm <= progress) 245 else 115
            val bx = startX + i * barSlot
            canvas.drawRoundRect(
                RectF(bx, baseY - bh / 2f, bx + barW, baseY + bh / 2f),
                barW / 2f, barW / 2f, barPaint
            )
        }

        val barTop = baseY + maxH * 0.65f
        val trackRect = RectF(startX, barTop, startX + totalW, barTop + 6f * scale)
        canvas.drawRoundRect(trackRect, 3f * scale, 3f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = region.headerTextColor; alpha = 60
        })
        canvas.drawRoundRect(
            RectF(startX, barTop, startX + totalW * progress, barTop + 6f * scale),
            3f * scale, 3f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor }
        )

        val timeText = "${formatMmSs(timeMs)} / ${formatMmSs(input.clipEndMs)}"
        canvas.drawText(
            timeText,
            bounds.centerX(),
            barTop + 32f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = region.headerTextColor
                alpha = 185
                textSize = 20f * scale
                textAlign = Paint.Align.CENTER
                this.typeface = typeface
            }
        )
    }

    private fun drawAnimatedLyrics(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ) {
        val activeLine = ClipLyricsProcessor.findActiveLine(input.lyrics, timeMs) ?: return
        val prevLine = input.lyrics.getOrNull(activeLine.index - 1)
        val nextLine = input.lyrics.getOrNull(activeLine.index + 1)

        val bounds = region.lyricBounds
        val horizPad = if (region.lyricSurfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) 28f * scale else 12f * scale
        val maxLineW = (bounds.width() - horizPad * 2f).coerceAtLeast(80f * scale)
        val align = input.effectiveTextAlign
        val anim = input.effectiveAnimation
        val wordByWord = input.effectiveWordByWord
        val surfaceStyle = region.lyricSurfaceStyle

        // Automatically scale down lyric font slightly if wrapped rows would exceed tight device/16:9 height
        var fontSize = input.theme.baseTextSizePx * scale
        val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        var wrappedRows = wrapWordsIntoRows(activeLine.words, activePaint, maxLineW)
        var rowHeight = fontSize * 1.28f
        while (wrappedRows.size * rowHeight > bounds.height() * 0.78f && fontSize > 18f * scale) {
            fontSize *= 0.88f
            activePaint.textSize = fontSize
            wrappedRows = wrapWordsIntoRows(activeLine.words, activePaint, maxLineW)
            rowHeight = fontSize * 1.28f
        }

        val activeBlockH = wrappedRows.size * rowHeight
        val lineProgress = ((timeMs - activeLine.startMs).toFloat() /
            (activeLine.endMs - activeLine.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
        val entranceMs = (timeMs - activeLine.startMs).coerceAtLeast(0L)
        val entranceT = (entranceMs / 260f).coerceIn(0f, 1f)
        val slideOffsetY = if (anim == LyricAnimationStyle.SLIDE_UP) (1f - easeOutCubic(entranceT)) * 24f * scale else 0f
        val activeAlphaScale = if (anim == LyricAnimationStyle.FADE_GLOW) (0.25f + 0.75f * easeOutCubic(entranceT)) else 1f

        val activeStartY = when (input.effectiveLayout) {
            ClipLayoutStyle.BOTTOM_THIRD -> (bounds.bottom - activeBlockH - (if (nextLine != null) fontSize * 0.75f else 10f * scale))
                .coerceAtLeast(bounds.top + fontSize)
            else -> bounds.centerY() - activeBlockH / 2f + fontSize * 0.42f
        } + slideOffsetY

        // Chat Messenger active speech bubble backdrop behind lyric rows
        if (surfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) {
            val bubbleRect = RectF(
                bounds.left + 8f * scale,
                activeStartY - fontSize * 1.05f,
                bounds.right - 8f * scale,
                activeStartY + (wrappedRows.size - 1) * rowHeight + fontSize * 0.52f,
            )
            canvas.drawRoundRect(
                bubbleRect, 22f * scale, 22f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveAccentColor }
            )
        }

        // Previous context line if space allows
        if (prevLine != null && activeStartY - rowHeight * 1.25f > bounds.top + 8f * scale) {
            val ctxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = input.effectivePrimaryTextColor
                alpha = if (surfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) 150 else 95
                textSize = fontSize * 0.66f
                this.typeface = typeface
                textAlign = align
            }
            val px = when (align) {
                Paint.Align.LEFT -> bounds.left + horizPad * 0.4f
                Paint.Align.RIGHT -> bounds.right - horizPad * 0.4f
                else -> bounds.centerX()
            }
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText(prevLine.text, ctxPaint, maxLineW),
                px,
                activeStartY - rowHeight * 1.05f,
                ctxPaint,
            )
        }

        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = activePaint.typeface
            style = Paint.Style.STROKE
            strokeWidth = 5f * scale
            strokeJoin = Paint.Join.ROUND
            color = 0xDD000000.toInt()
        }

        wrappedRows.forEachIndexed { rowIdx, rowWords ->
            val baselineY = activeStartY + rowIdx * rowHeight
            val rowTotalW = computeRowWidth(rowWords, activePaint)
            var cursorX = when (align) {
                Paint.Align.LEFT -> bounds.left + horizPad * 0.4f
                Paint.Align.RIGHT -> bounds.right - horizPad * 0.4f - rowTotalW
                else -> bounds.centerX() - rowTotalW / 2f
            }

            // Notebook subtle yellow highlighter ribbon or chalk underline across active row
            if (surfaceStyle == ClipLyricSurfaceStyle.NOTEBOOK_HIGHLIGHT && rowTotalW > 0f) {
                canvas.drawRoundRect(
                    RectF(cursorX - 6f * scale, baselineY - fontSize * 0.78f, cursorX + rowTotalW + 6f * scale, baselineY + fontSize * 0.16f),
                    6f * scale, 6f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x66FDE047 }
                )
            } else if (surfaceStyle == ClipLyricSurfaceStyle.CHALK_HANDWRITTEN && rowTotalW > 0f) {
                canvas.drawLine(
                    cursorX - 4f * scale,
                    baselineY + fontSize * 0.18f,
                    cursorX + rowTotalW + 4f * scale,
                    baselineY + fontSize * 0.15f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = input.effectiveAccentColor
                        alpha = 140
                        strokeWidth = 2.6f * scale
                        strokeCap = Paint.Cap.ROUND
                    }
                )
            }

            rowWords.forEach { word ->
                val wordTextWithSpace = if (word.hasTrailingSpace) "${word.text} " else word.text
                val wordW = activePaint.measureText(word.text)
                val fullW = activePaint.measureText(wordTextWithSpace)

                val isWordReached = timeMs >= word.startMs
                val isWordActive = timeMs in word.startMs..word.endMs
                val wordProgress = ((timeMs - word.startMs).toFloat() /
                    (word.endMs - word.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)

                // Split-flap mechanical tile behind each word
                if (surfaceStyle == ClipLyricSurfaceStyle.SPLIT_FLAP_TILES) {
                    val tileRect = RectF(cursorX - 4f * scale, baselineY - fontSize * 0.88f, cursorX + wordW + 4f * scale, baselineY + fontSize * 0.22f)
                    canvas.drawRoundRect(tileRect, 5f * scale, 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (!wordByWord || isWordReached) 0xFF232730.toInt() else 0xFF191C23.toInt()
                    })
                    canvas.drawLine(tileRect.left, tileRect.centerY(), tileRect.right, tileRect.centerY(), Paint().apply {
                        color = 0xFF0A0B0E.toInt(); strokeWidth = 1.6f * scale
                    })
                } else if (surfaceStyle == ClipLyricSurfaceStyle.RANSOM_CUTOUT && (!wordByWord || isWordReached)) {
                    val tileRect = RectF(cursorX - 5f * scale, baselineY - fontSize * 0.86f, cursorX + wordW + 5f * scale, baselineY + fontSize * 0.18f)
                    val tilt = if (word.text.length % 2 == 0) -1.8f else 1.8f
                    canvas.save()
                    canvas.rotate(tilt, tileRect.centerX(), tileRect.centerY())
                    canvas.drawRect(tileRect, Paint().apply {
                        color = if (isWordActive) 0xFFFF1E56.toInt() else 0xFF111111.toInt()
                    })
                    canvas.restore()
                }

                if (anim == LyricAnimationStyle.TYPEWRITER && wordByWord) {
                    if (!isWordReached) {
                        cursorX += fullW
                        return@forEach
                    }
                    val charsToShow = ((word.text.length * wordProgress) + 0.99f).toInt().coerceIn(1, word.text.length)
                    val shown = word.text.substring(0, charsToShow)
                    activePaint.color = input.effectiveHighlightTextColor
                    activePaint.alpha = (255 * activeAlphaScale).toInt()
                    canvas.drawText(shown, cursorX, baselineY, activePaint)
                    if (isWordActive && (timeMs / 260L) % 2L == 0L) {
                        val caretX = cursorX + activePaint.measureText(shown) + 2f * scale
                        canvas.drawRect(
                            caretX, baselineY - fontSize * 0.78f,
                            caretX + 5f * scale, baselineY + 4f * scale,
                            Paint().apply { color = input.effectiveAccentColor }
                        )
                    }
                    cursorX += fullW
                    return@forEach
                }

                val bounceScale = if (wordByWord && isWordActive && anim == LyricAnimationStyle.BOUNCE_POP) {
                    1f + 0.14f * sin(wordProgress * PI).toFloat()
                } else {
                    1f
                }

                val isChromaticTick = surfaceStyle == ClipLyricSurfaceStyle.VHS_CHROMATIC ||
                    (anim == LyricAnimationStyle.GLITCH_PULSE && (isWordActive || !wordByWord) && ((timeMs / 90L) % 7L) == 0L)
                val glitchOffset = if (isChromaticTick) 3.2f * scale else 0f

                canvas.save()
                if (bounceScale != 1f) {
                    canvas.scale(bounceScale, bounceScale, cursorX + wordW / 2f, baselineY - fontSize * 0.3f)
                }

                if (glitchOffset != 0f) {
                    activePaint.color = 0xFFFF2A9D.toInt()
                    activePaint.alpha = 155
                    canvas.drawText(word.text, cursorX - glitchOffset, baselineY, activePaint)
                    activePaint.color = 0xFF00F5FF.toInt()
                    activePaint.alpha = 155
                    canvas.drawText(word.text, cursorX + glitchOffset, baselineY, activePaint)
                }

                if (surfaceStyle == ClipLyricSurfaceStyle.COMIC_OUTLINE || surfaceStyle == ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA) {
                    canvas.drawText(word.text, cursorX, baselineY, outlinePaint)
                }

                val activeColor = if (surfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) Color.WHITE else input.effectiveHighlightTextColor
                val inactiveColor = if (surfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) 0xCCFFFFFF.toInt() else input.effectivePrimaryTextColor

                if (!wordByWord) {
                    if (anim == LyricAnimationStyle.KARAOKE_FILL) {
                        drawClippedSweepWord(
                            canvas, word.text, cursorX, baselineY, activePaint,
                            baseColor = inactiveColor, fillColor = activeColor,
                            fillFraction = lineProgress, fontSize = fontSize,
                        )
                    } else {
                        activePaint.color = activeColor
                        activePaint.alpha = (255 * activeAlphaScale).toInt()
                        applyGlowIfAppropriate(activePaint, scale, input, anim, surfaceStyle, true, region.lyricTextShadowColor)
                        canvas.drawText(word.text, cursorX, baselineY, activePaint)
                    }
                } else {
                    when {
                        anim == LyricAnimationStyle.KARAOKE_FILL && isWordActive -> {
                            drawClippedSweepWord(
                                canvas, word.text, cursorX, baselineY, activePaint,
                                baseColor = inactiveColor, fillColor = activeColor,
                                fillFraction = wordProgress, fontSize = fontSize,
                            )
                        }
                        isWordReached -> {
                            activePaint.color = activeColor
                            activePaint.alpha = if (isWordActive) (255 * activeAlphaScale).toInt() else (235 * activeAlphaScale).toInt()
                            applyGlowIfAppropriate(activePaint, scale, input, anim, surfaceStyle, isWordActive, region.lyricTextShadowColor)
                            canvas.drawText(word.text, cursorX, baselineY, activePaint)
                        }
                        else -> {
                            region.lyricTextShadowColor?.let {
                                activePaint.setShadowLayer(6f * scale, 0f, 2f * scale, it)
                            } ?: activePaint.clearShadowLayer()
                            activePaint.color = inactiveColor
                            activePaint.alpha = 155
                            canvas.drawText(word.text, cursorX, baselineY, activePaint)
                        }
                    }
                }

                canvas.restore()
                cursorX += fullW
            }
        }

        val afterActiveY = activeStartY + activeBlockH + fontSize * 0.35f
        if (nextLine != null && afterActiveY < bounds.bottom - 8f * scale) {
            val ctxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = input.effectivePrimaryTextColor
                alpha = if (surfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) 145 else 95
                textSize = fontSize * 0.66f
                this.typeface = typeface
                textAlign = align
            }
            val nx = when (align) {
                Paint.Align.LEFT -> bounds.left + horizPad * 0.4f
                Paint.Align.RIGHT -> bounds.right - horizPad * 0.4f
                else -> bounds.centerX()
            }
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText(nextLine.text, ctxPaint, maxLineW),
                nx,
                afterActiveY,
                ctxPaint,
            )
        }
    }

    private fun applyGlowIfAppropriate(
        paint: Paint,
        scale: Float,
        input: ClipRenderInput,
        anim: LyricAnimationStyle,
        surfaceStyle: ClipLyricSurfaceStyle,
        isActiveWord: Boolean,
        customShadowColor: Int? = null,
    ) {
        if (surfaceStyle == ClipLyricSurfaceStyle.MONOCHROME_PIXEL) {
            paint.clearShadowLayer()
            return
        }
        if (isActiveWord && (anim == LyricAnimationStyle.FADE_GLOW ||
                surfaceStyle == ClipLyricSurfaceStyle.CRT_GLOW ||
                surfaceStyle == ClipLyricSurfaceStyle.MATRIX_PHOSPHOR ||
                surfaceStyle == ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW)
        ) {
            paint.setShadowLayer(14f * scale, 0f, 0f, input.effectiveAccentColor)
        } else if (customShadowColor != null || surfaceStyle == ClipLyricSurfaceStyle.SCENIC_SCRIM) {
            paint.setShadowLayer(10f * scale, 0f, 3f * scale, customShadowColor ?: 0xAA000000.toInt())
        } else {
            paint.clearShadowLayer()
        }
    }

    private fun drawClippedSweepWord(
        canvas: Canvas,
        text: String,
        x: Float,
        baselineY: Float,
        paint: Paint,
        baseColor: Int,
        fillColor: Int,
        fillFraction: Float,
        fontSize: Float,
    ) {
        paint.clearShadowLayer()
        paint.color = baseColor
        paint.alpha = 170
        canvas.drawText(text, x, baselineY, paint)

        val w = paint.measureText(text)
        val save = canvas.save()
        canvas.clipRect(x, baselineY - fontSize * 1.1f, x + w * fillFraction.coerceIn(0f, 1f), baselineY + fontSize * 0.35f)
        paint.color = fillColor
        paint.alpha = 255
        canvas.drawText(text, x, baselineY, paint)
        canvas.restoreToCount(save)
    }

    private fun wrapWordsIntoRows(
        words: List<ClipWordTiming>,
        paint: Paint,
        maxWidth: Float,
    ): List<List<ClipWordTiming>> {
        if (words.isEmpty()) return emptyList()
        val rows = mutableListOf<MutableList<ClipWordTiming>>()
        var currentRow = mutableListOf<ClipWordTiming>()
        var currentW = 0f
        for (word in words) {
            val piece = if (word.hasTrailingSpace) "${word.text} " else word.text
            val w = paint.measureText(piece)
            if (currentRow.isNotEmpty() && currentW + w > maxWidth) {
                rows.add(currentRow)
                currentRow = mutableListOf(word)
                currentW = w
            } else {
                currentRow.add(word)
                currentW += w
            }
        }
        if (currentRow.isNotEmpty()) rows.add(currentRow)
        return rows
    }

    private fun computeRowWidth(words: List<ClipWordTiming>, paint: Paint): Float {
        if (words.isEmpty()) return 0f
        var sum = 0f
        words.forEachIndexed { idx, w ->
            val piece = if (idx < words.lastIndex && w.hasTrailingSpace) "${w.text} " else w.text
            sum += paint.measureText(piece)
        }
        return sum
    }

    private fun easeOutCubic(t: Float): Float {
        val inv = 1f - t.coerceIn(0f, 1f)
        return 1f - inv * inv * inv
    }

    private fun formatMmSs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        return String.format("%d:%02d", totalSec / 60L, totalSec % 60L)
    }
}
