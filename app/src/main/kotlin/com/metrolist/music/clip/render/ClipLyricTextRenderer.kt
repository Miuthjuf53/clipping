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

internal data class ResolvedLyricPalette(
    val primary: Int,
    val highlight: Int,
    val accent: Int,
    val shadowColor: Int?,
    val stageIsDark: Boolean,
)

internal object ClipLyricTextRenderer {

    private fun colorLuma(color: Int): Float =
        (0.299f * Color.red(color) + 0.587f * Color.green(color) + 0.114f * Color.blue(color)) / 255f

    private fun opaqueRgb(color: Int): Int = (0xFF shl 24) or (color and 0x00FFFFFF)

    fun resolveLyricPalette(
        input: ClipRenderInput,
        region: ClipContentRegion,
    ): ResolvedLyricPalette {
        val stageIsDark = ClipRenderPrimitives.isLyricStageDark(input)
        val surface = region.lyricSurfaceStyle
        val rawHigh = opaqueRgb(input.effectiveHighlightTextColor)
        val rawPrim = opaqueRgb(input.effectivePrimaryTextColor)

        val highlight = when {
            input.customization.customHighlightTextColor != null -> rawHigh
            stageIsDark && colorLuma(rawHigh) < 0.36f &&
                surface != ClipLyricSurfaceStyle.RANSOM_CUTOUT -> 0xFFF8FAFC.toInt()
            !stageIsDark && colorLuma(rawHigh) > 0.72f &&
                surface != ClipLyricSurfaceStyle.COMIC_OUTLINE &&
                surface != ClipLyricSurfaceStyle.RANSOM_CUTOUT &&
                surface != ClipLyricSurfaceStyle.CHAT_BUBBLE &&
                surface != ClipLyricSurfaceStyle.SPLIT_FLAP_TILES -> 0xFF111827.toInt()
            else -> rawHigh
        }

        val primary = when {
            input.customization.customPrimaryTextColor != null -> rawPrim
            stageIsDark && colorLuma(rawPrim) < 0.38f -> 0xFFCBD5E1.toInt()
            !stageIsDark && colorLuma(rawPrim) > 0.62f -> 0xFF334155.toInt()
            else -> rawPrim
        }

        val shadowColor = when {
            surface == ClipLyricSurfaceStyle.MONOCHROME_PIXEL -> null
            stageIsDark -> {
                val custom = region.lyricTextShadowColor
                if (custom != null && colorLuma(custom) < 0.40f) custom else 0xC2000000.toInt()
            }
            else -> null
        }

        return ResolvedLyricPalette(
            primary = primary,
            highlight = highlight,
            accent = opaqueRgb(input.effectiveAccentColor),
            shadowColor = shadowColor,
            stageIsDark = stageIsDark,
        )
    }

    fun drawContent(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ) {
        drawCoverAndTrackInfo(canvas, region, scale, input, timeMs, typeface)

        if (!input.showLyrics) {
            ClipMusicOnlyVisualizer.drawMusicOnlyStage(canvas, region, scale, input, timeMs, typeface)
        } else {
            val activeLine = ClipLyricsProcessor.findActiveLine(input.lyrics, timeMs)
            if (activeLine != null) {
                val prevLine = input.lyrics.getOrNull(activeLine.index - 1)
                val nextLine = input.lyrics.getOrNull(activeLine.index + 1)

                val handledSpecial = if (region.lyricPresentation != ClipLyricPresentation.STANDARD_TRIO &&
                    input.customization.customLayout == null
                ) {
                    ClipSpecialLyricRenderers.drawSpecialPresentation(
                        canvas = canvas,
                        region = region,
                        scale = scale,
                        input = input,
                        timeMs = timeMs,
                        typeface = typeface,
                        activeLine = activeLine,
                        prevLine = prevLine,
                        nextLine = nextLine,
                    )
                } else {
                    false
                }

                if (!handledSpecial) {
                    drawAnimatedLyrics(canvas, region, scale, input, timeMs, typeface)
                }
            }
        }

        // Foreground atmospheric/depth pass rendered ON TOP of cover & lyrics
        region.foregroundOverlay?.invoke(canvas)
    }

    private fun drawCoverAndTrackInfo(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ) {
        val coverRect = region.coverRect
        val isNoLyrics = !input.showLyrics
        val isYouTube = input.aspectRatio.isYouTubeFormat
        val isCenteredHeader = region.forceCenterHeaderText
            ?: (isNoLyrics || input.effectiveLayout == ClipLayoutStyle.SPLIT_COVER_TOP)

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        if (!region.suppressDefaultCoverCard) {
            ClipMusicOnlyVisualizer.drawCoverAura(
                canvas = canvas,
                coverRect = coverRect,
                scale = scale,
                input = input,
                region = region,
                timeMs = timeMs,
                isLyricsActive = !isNoLyrics,
            )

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

            val beatScale = if (reactive.hasMotion() &&
                region.lyricSurfaceStyle != ClipLyricSurfaceStyle.MONOCHROME_PIXEL
            ) {
                val amp = if (isNoLyrics) 0.024f else 0.014f
                1f + amp * reactive.beatPulse * (0.7f + 0.3f * reactive.bass)
            } else {
                1f
            }

            val allow3dCoverTilt = region.coverShape == ClipCoverShape.ROUNDED_RECT || region.coverShape == ClipCoverShape.STAMP
            val safeTiltX = if (allow3dCoverTilt) region.coverTiltXDeg.coerceIn(-7f, 7f) else 0f
            val safeTiltY = if (allow3dCoverTilt) region.coverTiltYDeg.coerceIn(-7f, 7f) else 0f
            val safeRotZ = region.coverRotationDeg.coerceIn(-5f, 5f)

            val coverSave = canvas.save()
            if (beatScale != 1f) {
                canvas.scale(beatScale, beatScale, coverRect.centerX(), coverRect.centerY())
            }
            ClipDepth3dEffects.with3dTransform(
                canvas = canvas,
                pivotX = coverRect.centerX(),
                pivotY = coverRect.centerY(),
                rotXDeg = safeTiltX,
                rotYDeg = safeTiltY,
                rotZDeg = safeRotZ,
            ) {
                region.coverShadowColor?.let { shadowCol ->
                    when (region.coverShape) {
                        ClipCoverShape.ROUNDED_RECT -> {
                            ClipDepth3dEffects.drawLayeredDropShadow(canvas, coverRect, cornerRadius, 5f * scale, 8f * scale, shadowCol)
                        }
                        ClipCoverShape.STAMP -> {
                            ClipDepth3dEffects.drawLayeredDropShadow(canvas, coverRect, 10f * scale, 5f * scale, 8f * scale, shadowCol)
                        }
                        ClipCoverShape.CIRCLE -> {
                            ClipDepth3dEffects.drawLayeredDropShadow(canvas, coverRect, coverRect.width() * 0.5f, 4f * scale, 7f * scale, shadowCol)
                        }
                        else -> Unit
                    }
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
            canvas.restoreToCount(coverSave)
        }

        if (region.suppressHeaderTrackText) return

        val accent = region.trackAccentColor ?: input.effectiveAccentColor
        val box = region.trackInfoRect
        if (box != null) {
            drawStyledTrackInfoBox(canvas, box, region, scale, input, typeface, accent, reactive)
            return
        }

        val textX = when {
            isCenteredHeader -> region.contentBounds.centerX()
            region.suppressDefaultCoverCard -> region.contentBounds.left
            else -> coverRect.right + (if (isNoLyrics && isYouTube) 42f else 18f) * scale
        }
        val maxTextW = when {
            isCenteredHeader -> (region.contentBounds.width() - 16f * scale).coerceAtLeast(60f * scale)
            else -> (region.contentBounds.right - textX - 8f * scale).coerceAtLeast(60f * scale)
        }
        val align = region.trackInfoAlign ?: if (isCenteredHeader) Paint.Align.CENTER else Paint.Align.LEFT
        val ytTextBoost = if (isYouTube) 1.16f else 1f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = region.headerTextColor
            textSize = (if (isNoLyrics) 38f else 28f) * ytTextBoost * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            textAlign = align
        }
        val artistPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = region.headerTextColor
            alpha = 198
            textSize = (if (isNoLyrics) 26f else 21f) * ytTextBoost * scale
            this.typeface = typeface
            textAlign = align
        }
        val titleShadow = region.lyricTextShadowColor
        val artistShadow = region.lyricTextShadowColor

        when (region.trackInfoStyle) {
            ClipTrackInfoStyle.MINIMAL_CREDIT -> {
                val combined = "${input.title} — ${input.artist}"
                val minP = Paint(artistPaint).apply { textSize = 21f * ytTextBoost * scale; alpha = 218 }
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = ClipRenderPrimitives.ellipsizeText(combined, minP, maxTextW),
                    x = textX,
                    y = (region.titleY + region.artistY) * 0.5f,
                    paint = minP,
                    shadowColor = artistShadow,
                    dyPx = 2f * scale,
                )
            }
            ClipTrackInfoStyle.NEWS_BYLINE -> {
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = ClipRenderPrimitives.ellipsizeText(input.title.uppercase(), titlePaint, maxTextW),
                    x = textX,
                    y = region.titleY,
                    paint = titlePaint,
                    shadowColor = titleShadow,
                    dyPx = 2f * scale,
                )
                val byP = Paint(artistPaint).apply { this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.ITALIC) }
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = ClipRenderPrimitives.ellipsizeText("By ${input.artist}", byP, maxTextW),
                    x = textX,
                    y = region.artistY,
                    paint = byP,
                    shadowColor = artistShadow,
                    dyPx = 2f * scale,
                )
            }
            else -> {
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = ClipRenderPrimitives.ellipsizeText(input.title, titlePaint, maxTextW),
                    x = textX,
                    y = region.titleY,
                    paint = titlePaint,
                    shadowColor = titleShadow,
                    dyPx = 2f * scale,
                )
                ClipRenderPrimitives.drawTextWithFastShadow(
                    canvas = canvas,
                    text = ClipRenderPrimitives.ellipsizeText(input.artist, artistPaint, maxTextW),
                    x = textX,
                    y = region.artistY,
                    paint = artistPaint,
                    shadowColor = artistShadow,
                    dyPx = 2f * scale,
                )
            }
        }
    }

    private fun drawStyledTrackInfoBox(
        canvas: Canvas,
        box: RectF,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        typeface: Typeface,
        accent: Int,
        reactive: com.metrolist.music.clip.model.ClipReactiveFrame,
    ) {
        val align = region.trackInfoAlign ?: Paint.Align.LEFT
        val pad = 12f * scale
        val maxW = (box.width() - pad * 2f).coerceAtLeast(48f * scale)
        val anchorX = when (align) {
            Paint.Align.CENTER -> box.centerX()
            Paint.Align.RIGHT -> box.right - pad
            else -> box.left + pad
        }

        when (region.trackInfoStyle) {
            ClipTrackInfoStyle.BADGE_PILL -> {
                val fillAlpha = 0x36 + (0x24 * reactive.accentPulse).toInt()
                canvas.drawRoundRect(
                    box,
                    14f * scale,
                    14f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = (accent and 0x00FFFFFF) or (fillAlpha.coerceIn(0x28, 0x6A) shl 24)
                    },
                )
                ClipDepth3dEffects.drawBeveledMetallicFrame(
                    canvas = canvas,
                    rect = box,
                    cornerRadius = 14f * scale,
                    scale = scale,
                    primaryRgb = region.headerTextColor,
                    accentRgb = accent,
                    alphaScale = 0.78f + 0.22f * reactive.beatPulse,
                )
            }
            ClipTrackInfoStyle.HUD_READOUT_BOX -> {
                canvas.drawRect(box, Paint().apply { color = 0x99060B14.toInt() })
                canvas.drawRect(box, Paint().apply { color = accent; style = Paint.Style.STROKE; strokeWidth = 1.8f * scale })
                val corner = 8f * scale
                val cornerP = Paint().apply { color = accent; strokeWidth = 2.6f * scale }
                canvas.drawLine(box.left, box.top, box.left + corner, box.top, cornerP)
                canvas.drawLine(box.left, box.top, box.left, box.top + corner, cornerP)
                canvas.drawLine(box.right - corner, box.bottom, box.right, box.bottom, cornerP)
                canvas.drawLine(box.right, box.bottom - corner, box.right, box.bottom, cornerP)
                if (reactive.hasMotion()) {
                    val meterW = (box.width() - 8f * scale) * reactive.energy
                    canvas.drawRect(
                        box.left + 4f * scale,
                        box.bottom - 3.5f * scale,
                        box.left + 4f * scale + meterW,
                        box.bottom - 1.5f * scale,
                        Paint().apply { color = accent; alpha = 205 },
                    )
                }
            }
            ClipTrackInfoStyle.STAMP_TAG -> {
                canvas.drawRect(
                    RectF(box.left + 3f * scale, box.top + 3f * scale, box.right + 3f * scale, box.bottom + 3f * scale),
                    Paint().apply { color = 0x55000000 },
                )
                canvas.drawRect(box, Paint().apply { color = accent; alpha = 232 })
            }
            ClipTrackInfoStyle.VINYL_SPINE_STRIP -> {
                canvas.drawRoundRect(
                    box,
                    10f * scale,
                    10f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = (region.headerTextColor and 0x00FFFFFF) or 0x14000000
                    },
                )
                canvas.drawLine(
                    box.left,
                    box.top + 3f * scale,
                    box.left,
                    box.bottom - 3f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = accent
                        strokeCap = Paint.Cap.ROUND
                        strokeWidth = (3.4f + 1.5f * reactive.beatPulse) * scale
                    },
                )
            }
            else -> Unit
        }

        val titleColor = if (region.trackInfoStyle == ClipTrackInfoStyle.STAMP_TAG) 0xFF111111.toInt() else region.headerTextColor
        val boxShadow = if (region.trackInfoStyle == ClipTrackInfoStyle.STAMP_TAG) null else region.lyricTextShadowColor
        val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = titleColor
            textSize = (box.height() * 0.34f).coerceIn(17f * scale, 28f * scale)
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            textAlign = align
        }
        val artistP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = titleColor
            alpha = 195
            textSize = (box.height() * 0.25f).coerceIn(14f * scale, 21f * scale)
            this.typeface = typeface
            textAlign = align
        }
        ClipRenderPrimitives.drawTextWithFastShadow(
            canvas = canvas,
            text = ClipRenderPrimitives.ellipsizeText(input.title, titleP, maxW),
            x = anchorX,
            y = box.top + box.height() * 0.44f,
            paint = titleP,
            shadowColor = boxShadow,
            dyPx = 2f * scale,
        )
        ClipRenderPrimitives.drawTextWithFastShadow(
            canvas = canvas,
            text = ClipRenderPrimitives.ellipsizeText(input.artist, artistP, maxW),
            x = anchorX,
            y = box.top + box.height() * 0.80f,
            paint = artistP,
            shadowColor = boxShadow,
            dyPx = 1.5f * scale,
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
        val align = region.lyricAlignOverride ?: input.effectiveTextAlign
        val anim = input.effectiveAnimation
        val wordByWord = input.effectiveWordByWord
        val surfaceStyle = region.lyricSurfaceStyle
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        val palette = resolveLyricPalette(input, region)

        val balancedBaseSp = input.theme.baseTextSizePx.coerceIn(56f, 64f)
        var fontSize = (balancedBaseSp * region.lyricFontScale * scale)
            .coerceIn(30f * scale, 56f * scale)
        val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
        }
        var wrappedRows = wrapWordsIntoRows(activeLine.words, activePaint, maxLineW)
        var rowHeight = fontSize * 1.28f
        while (wrappedRows.size * rowHeight > bounds.height() * 0.74f && fontSize > 25f * scale) {
            fontSize *= 0.89f
            activePaint.textSize = fontSize
            wrappedRows = wrapWordsIntoRows(activeLine.words, activePaint, maxLineW)
            rowHeight = fontSize * 1.28f
        }

        val activeBlockH = wrappedRows.size * rowHeight
        val lineDurMs = (activeLine.endMs - activeLine.startMs).coerceAtLeast(1L)
        val lineProgress = ((timeMs - activeLine.startMs).toFloat() / lineDurMs).coerceIn(0f, 1f)
        val entranceMs = (timeMs - activeLine.startMs).coerceAtLeast(0L)
        val exitRemainMs = (activeLine.endMs - timeMs).coerceAtLeast(0L)
        val entranceWindow = minOf(240f, lineDurMs * 0.35f).coerceAtLeast(60f)
        val exitWindow = if (nextLine != null && lineDurMs > 550L) minOf(170f, lineDurMs * 0.22f) else 0f
        val entranceT = (entranceMs / entranceWindow).coerceIn(0f, 1f)
        val exitT = if (exitWindow > 0f) (exitRemainMs / exitWindow).coerceIn(0f, 1f) else 1f
        val isStaticOrPixel = surfaceStyle == ClipLyricSurfaceStyle.MONOCHROME_PIXEL || anim == LyricAnimationStyle.STATIC_CLEAN
        val slideOffsetY = when {
            isStaticOrPixel -> 0f
            anim == LyricAnimationStyle.SLIDE_UP -> (1f - easeOutCubic(entranceT)) * 22f * scale - (1f - exitT) * 8f * scale
            else -> (1f - easeOutCubic(entranceT)) * 8f * scale - (1f - exitT) * 5f * scale
        }
        val fadeInScale = if (anim == LyricAnimationStyle.FADE_GLOW) (0.28f + 0.72f * easeOutCubic(entranceT)) else (0.58f + 0.42f * easeOutCubic(entranceT))
        val fadeOutScale = if (!isStaticOrPixel && exitWindow > 0f) (0.48f + 0.52f * easeOutCubic(exitT)) else 1f
        val activeAlphaScale = if (isStaticOrPixel) 1f else (fadeInScale * fadeOutScale).coerceIn(0.22f, 1f)

        val activeStartY = when (input.effectiveLayout) {
            ClipLayoutStyle.BOTTOM_THIRD -> (bounds.bottom - activeBlockH - (if (nextLine != null) fontSize * 0.75f else 10f * scale))
                .coerceAtLeast(bounds.top + fontSize)
            else -> bounds.top + (bounds.height() - activeBlockH).coerceAtLeast(0f) * region.lyricVerticalBias + fontSize * 0.42f
        } + slideOffsetY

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

        if (prevLine != null && activeStartY - rowHeight * 1.25f > bounds.top + 8f * scale) {
            val ctxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.primary
                alpha = if (surfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) 185 else 168
                textSize = (fontSize * 0.70f).coerceAtLeast(18f * scale)
                this.typeface = typeface
                textAlign = align
            }
            val px = when (align) {
                Paint.Align.LEFT -> bounds.left + horizPad * 0.4f
                Paint.Align.RIGHT -> bounds.right - horizPad * 0.4f
                else -> bounds.centerX()
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(prevLine.text, ctxPaint, maxLineW),
                x = px,
                y = activeStartY - rowHeight * 1.05f,
                paint = ctxPaint,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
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
                    val reactiveLift = 0.13f + 0.08f * reactive.beatPulse
                    1f + reactiveLift * sin(wordProgress * PI).toFloat()
                } else if (wordByWord && isWordActive && reactive.beatPulse > 0.55f &&
                    surfaceStyle != ClipLyricSurfaceStyle.MONOCHROME_PIXEL &&
                    anim != LyricAnimationStyle.STATIC_CLEAN
                ) {
                    1f + 0.035f * reactive.beatPulse
                } else {
                    1f
                }

                val isAudioTransient = anim == LyricAnimationStyle.GLITCH_PULSE && (reactive.beatPulse > 0.62f || reactive.onset > 0.58f)
                val isChromaticTick = surfaceStyle == ClipLyricSurfaceStyle.VHS_CHROMATIC ||
                    (anim == LyricAnimationStyle.GLITCH_PULSE && (isWordActive || !wordByWord) && (isAudioTransient || ((timeMs / 90L) % 7L) == 0L))
                val glitchOffset = if (isChromaticTick) (2.6f + 2.2f * reactive.treble) * scale else 0f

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

                val activeColor = if (surfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) Color.WHITE else palette.highlight
                val inactiveColor = if (surfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) 0xE6FFFFFF.toInt() else palette.primary

                if (!wordByWord) {
                    if (anim == LyricAnimationStyle.KARAOKE_FILL) {
                        drawClippedSweepWord(
                            canvas, word.text, cursorX, baselineY, activePaint,
                            baseColor = inactiveColor, fillColor = activeColor,
                            fillFraction = lineProgress, fontSize = fontSize,
                            shadowColor = palette.shadowColor, scale = scale,
                        )
                    } else {
                        activePaint.color = activeColor
                        activePaint.alpha = (255 * activeAlphaScale).toInt()
                        drawTextWithLyricStyle(
                            canvas, word.text, cursorX, baselineY, activePaint,
                            scale, input, anim, surfaceStyle, true, palette.shadowColor, reactive.accentPulse,
                        )
                    }
                } else {
                    when {
                        anim == LyricAnimationStyle.KARAOKE_FILL && isWordActive -> {
                            drawClippedSweepWord(
                                canvas, word.text, cursorX, baselineY, activePaint,
                                baseColor = inactiveColor, fillColor = activeColor,
                                fillFraction = wordProgress, fontSize = fontSize,
                                shadowColor = palette.shadowColor, scale = scale,
                            )
                        }
                        isWordReached -> {
                            activePaint.color = activeColor
                            activePaint.alpha = if (isWordActive) (255 * activeAlphaScale).toInt() else (242 * activeAlphaScale).toInt()
                            drawTextWithLyricStyle(
                                canvas, word.text, cursorX, baselineY, activePaint,
                                scale, input, anim, surfaceStyle, isWordActive, palette.shadowColor, reactive.accentPulse,
                            )
                        }
                        else -> {
                            activePaint.color = inactiveColor
                            activePaint.alpha = 198
                            ClipRenderPrimitives.drawTextWithFastShadow(
                                canvas = canvas,
                                text = word.text,
                                x = cursorX,
                                y = baselineY,
                                paint = activePaint,
                                shadowColor = palette.shadowColor,
                                dyPx = 2f * scale,
                            )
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
                color = palette.primary
                alpha = if (surfaceStyle == ClipLyricSurfaceStyle.CHAT_BUBBLE) 185 else 168
                textSize = (fontSize * 0.70f).coerceAtLeast(18f * scale)
                this.typeface = typeface
                textAlign = align
            }
            val nx = when (align) {
                Paint.Align.LEFT -> bounds.left + horizPad * 0.4f
                Paint.Align.RIGHT -> bounds.right - horizPad * 0.4f
                else -> bounds.centerX()
            }
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = ClipRenderPrimitives.ellipsizeText(nextLine.text, ctxPaint, maxLineW),
                x = nx,
                y = afterActiveY,
                paint = ctxPaint,
                shadowColor = palette.shadowColor,
                dyPx = 2f * scale,
            )
        }
    }

    private fun drawTextWithLyricStyle(
        canvas: Canvas,
        text: String,
        x: Float,
        baselineY: Float,
        paint: Paint,
        scale: Float,
        input: ClipRenderInput,
        anim: LyricAnimationStyle,
        surfaceStyle: ClipLyricSurfaceStyle,
        isActiveWord: Boolean,
        customShadowColor: Int? = null,
        audioAccentPulse: Float = 0f,
    ) {
        if (surfaceStyle == ClipLyricSurfaceStyle.MONOCHROME_PIXEL) {
            canvas.drawText(text, x, baselineY, paint)
            return
        }
        val useGlow = isActiveWord && (anim == LyricAnimationStyle.FADE_GLOW ||
            surfaceStyle == ClipLyricSurfaceStyle.CRT_GLOW ||
            surfaceStyle == ClipLyricSurfaceStyle.MATRIX_PHOSPHOR ||
            surfaceStyle == ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW ||
            audioAccentPulse > 0.45f)
        if (useGlow) {
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = text,
                x = x,
                y = baselineY,
                paint = paint,
                shadowColor = customShadowColor,
                dyPx = 2f * scale,
                glowColor = input.effectiveAccentColor,
                glowRadiusPx = (10f + 9f * audioAccentPulse) * scale,
            )
        } else if (customShadowColor != null || surfaceStyle == ClipLyricSurfaceStyle.SCENIC_SCRIM) {
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = text,
                x = x,
                y = baselineY,
                paint = paint,
                shadowColor = customShadowColor ?: 0xAA000000.toInt(),
                dyPx = 3f * scale,
            )
        } else {
            canvas.drawText(text, x, baselineY, paint)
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
        shadowColor: Int? = null,
        scale: Float = 1f,
    ) {
        paint.color = baseColor
        paint.alpha = 198
        ClipRenderPrimitives.drawTextWithFastShadow(
            canvas = canvas,
            text = text,
            x = x,
            y = baselineY,
            paint = paint,
            shadowColor = shadowColor,
            dyPx = 2f * scale,
        )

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
}
