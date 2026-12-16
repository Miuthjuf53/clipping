package com.metrolist.music.clip.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipThumbnailStyle
import com.metrolist.music.clip.render.ClipCoverFilter
import com.metrolist.music.clip.render.ClipCoverShape
import com.metrolist.music.clip.render.ClipDepth3dEffects
import com.metrolist.music.clip.render.ClipRenderPrimitives
import com.metrolist.music.clip.render.ClipTypefaceCache
import kotlin.math.abs
import kotlin.math.max

internal data class ThumbnailPosterSpec(
    val style: ClipThumbnailStyle,
    val bgPrimary: Int,
    val bgSecondary: Int,
    val accent: Int,
    val inkPrimary: Int,
    val inkSecondary: Int,
    val isLightCanvas: Boolean,
    val coverShape: ClipCoverShape,
    val coverFilter: ClipCoverFilter,
    val motif: ThumbnailBackdropMotif,
    val ornament: ThumbnailCornerOrnament,
    val coverPalette: CoverPalette,
)

internal object ClipThumbnailKit {

    fun drawThumbnailCoverWithHalo(
        canvas: Canvas,
        coverRect: RectF,
        cornerRadius: Float,
        borderColor: Int,
        borderWidth: Float,
        shape: ClipCoverShape,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        withPlayBadge: Boolean = false,
    ) {
        val haloRadius = coverRect.width() * 0.84f
        val haloRgb = spec.coverPalette.vibrant and 0x00FFFFFF
        val accentRgb = spec.accent and 0x00FFFFFF
        canvas.drawCircle(
            coverRect.centerX(),
            coverRect.centerY(),
            haloRadius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    coverRect.centerX(),
                    coverRect.centerY(),
                    haloRadius,
                    intArrayOf(accentRgb or 0x76000000, haloRgb or 0x26000000, 0x00000000),
                    floatArrayOf(0.20f, 0.65f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, coverRect, cornerRadius, 9f * scale, 16f * scale, 0xBA000000.toInt())
        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas = canvas,
            bitmap = input.coverArt,
            dst = coverRect,
            cornerRadius = cornerRadius,
            filter = spec.coverFilter,
            fallbackColor = (spec.accent and 0x00FFFFFF) or 0x66000000,
            borderColor = borderColor,
            borderWidth = borderWidth,
            shape = shape,
        )
        if (shape == ClipCoverShape.ROUNDED_RECT) {
            ClipDepth3dEffects.drawGlassSpecularOverlay(
                canvas = canvas,
                rect = coverRect,
                cornerRadius = cornerRadius,
                sweepFrac = 0.28f,
                alpha = 44,
            )
        }
        if (withPlayBadge && input.customization.thumbnailShowPlayCta) {
            ClipThumbnailThemeDecorator.drawPlayAccentBadge(
                canvas = canvas,
                cx = coverRect.right - 22f * scale,
                cy = coverRect.bottom - 22f * scale,
                radius = 27f * scale,
                scale = scale,
                spec = spec,
            )
        }
    }

    fun drawHookKickerBadge(
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        maxW: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
        centered: Boolean = false,
    ): Float {
        val kicker = resolveKickerLabel(input)
        val pillH = 36f * scale
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 18f * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            letterSpacing = 0.09f
        }
        val dotSlot = 16f * scale
        val padX = 16f * scale
        val availTextW = (maxW - padX * 2f - dotSlot).coerceAtLeast(48f * scale)
        val drawn = ClipRenderPrimitives.ellipsizeText(kicker, textPaint, availTextW)
        val pillW = minOf(maxW, padX * 2f + dotSlot + textPaint.measureText(drawn))
        val pillLeft = if (centered) leftX + (maxW - pillW) * 0.5f else leftX
        val rect = RectF(pillLeft, topY, pillLeft + pillW, topY + pillH)

        canvas.drawRoundRect(
            RectF(rect.left, rect.top + 3f * scale, rect.right, rect.bottom + 3f * scale),
            pillH * 0.5f,
            pillH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55000000 },
        )
        canvas.drawRoundRect(
            rect,
            pillH * 0.5f,
            pillH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent },
        )
        val ink = if (isColorLight(spec.accent)) 0xFF0F172A.toInt() else Color.WHITE
        canvas.drawCircle(
            rect.left + padX * 0.85f,
            rect.centerY(),
            4.5f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink },
        )
        textPaint.color = ink
        val fm = textPaint.fontMetrics
        canvas.drawText(
            drawn,
            rect.left + padX * 0.85f + dotSlot,
            rect.centerY() - (fm.ascent + fm.descent) * 0.5f,
            textPaint,
        )
        return rect.bottom
    }

    fun drawYouTubePlayCta(
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        scale: Float,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
        label: String = "LISTEN NOW",
        centeredInWidth: Float? = null,
    ): Float {
        val h = 44f * scale
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 19f * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val iconW = 22f * scale
        val padX = 18f * scale
        val w = padX * 2f + iconW + 8f * scale + textPaint.measureText(label)
        val x = if (centeredInWidth != null) leftX + (centeredInWidth - w) * 0.5f else leftX
        val rect = RectF(x, topY, x + w, topY + h)

        canvas.drawRoundRect(
            RectF(rect.left, rect.top + 4f * scale, rect.right, rect.bottom + 4f * scale),
            h * 0.5f,
            h * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x66000000 },
        )
        canvas.drawRoundRect(
            rect,
            h * 0.5f,
            h * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent },
        )
        canvas.drawRoundRect(
            rect,
            h * 0.5f,
            h * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x99FFFFFF.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 1.6f * scale
            },
        )
        val ink = if (isColorLight(spec.accent)) 0xFF0F172A.toInt() else Color.WHITE
        val triCx = rect.left + padX + 7f * scale
        val triCy = rect.centerY()
        val tri = Path().apply {
            moveTo(triCx - 5f * scale, triCy - 7.5f * scale)
            lineTo(triCx + 8f * scale, triCy)
            lineTo(triCx - 5f * scale, triCy + 7.5f * scale)
            close()
        }
        canvas.drawPath(tri, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink })
        textPaint.color = ink
        val fm = textPaint.fontMetrics
        canvas.drawText(
            label,
            rect.left + padX + iconW,
            rect.centerY() - (fm.ascent + fm.descent) * 0.5f,
            textPaint,
        )
        return rect.bottom
    }

    fun drawDurationCornerChip(
        canvas: Canvas,
        rightX: Float,
        topY: Float,
        scale: Float,
        durationMs: Long,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val label = formatDurationLabel(durationMs)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            letterSpacing = 0.04f
        }
        val chipH = 36f * scale
        val chipW = p.measureText(label) + 26f * scale
        val rect = RectF(rightX - chipW, topY, rightX, topY + chipH)
        canvas.drawRoundRect(rect, 9f * scale, 9f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC06080F.toInt() })
        canvas.drawRoundRect(
            rect,
            9f * scale,
            9f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accent
                alpha = 180
                style = Paint.Style.STROKE
                strokeWidth = 1.6f * scale
            },
        )
        val fm = p.fontMetrics
        canvas.drawText(label, rect.left + 13f * scale, rect.centerY() - (fm.ascent + fm.descent) * 0.5f, p)
    }

    fun drawChannelSignatureHeader(
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        maxW: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ): Float {
        val pillH = 50f * scale
        val cy = topY + pillH * 0.5f
        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        val channelLabel = resolvedChannelLabel(input)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkPrimary
            textSize = 24f * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            letterSpacing = 0.03f
        }
        val logoW = if (logo != null) 36f * scale else 28f * scale
        val gap = 12f * scale
        val padX = 16f * scale
        val availTextW = (maxW - padX * 2f - logoW - gap).coerceAtLeast(40f * scale)
        val drawn = ClipRenderPrimitives.ellipsizeText(channelLabel, textPaint, availTextW)
        val pillW = minOf(maxW, padX * 2f + logoW + gap + textPaint.measureText(drawn))
        val pillRect = RectF(leftX, topY, leftX + pillW, topY + pillH)

        canvas.drawRoundRect(
            RectF(pillRect.left, pillRect.top + 3f * scale, pillRect.right, pillRect.bottom + 3f * scale),
            pillH * 0.5f,
            pillH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x42000000 },
        )
        canvas.drawRoundRect(
            pillRect,
            pillH * 0.5f,
            pillH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (spec.isLightCanvas) 0x20000000 else 0x8206080F.toInt()
            },
        )
        canvas.drawRoundRect(
            pillRect,
            pillH * 0.5f,
            pillH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accent
                style = Paint.Style.STROKE
                strokeWidth = 2.4f * scale
            },
        )

        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(
                canvas = canvas,
                logo = logo,
                rect = RectF(leftX + padX * 0.7f, cy - logoW * 0.5f, leftX + padX * 0.7f + logoW, cy + logoW * 0.5f),
                circular = true,
                borderColor = spec.accent,
                borderStrokeWidth = 1.8f * scale,
            )
        } else {
            val iconRect = RectF(leftX + padX * 0.75f, cy - 10f * scale, leftX + padX * 0.75f + 26f * scale, cy + 10f * scale)
            canvas.drawRoundRect(iconRect, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent })
            val tri = Path().apply {
                moveTo(iconRect.centerX() - 4f * scale, iconRect.centerY() - 5f * scale)
                lineTo(iconRect.centerX() + 6f * scale, iconRect.centerY())
                lineTo(iconRect.centerX() - 4f * scale, iconRect.centerY() + 5f * scale)
                close()
            }
            val triInk = if (isColorLight(spec.accent)) 0xFF111827.toInt() else Color.WHITE
            canvas.drawPath(tri, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = triInk })
        }

        val fm = textPaint.fontMetrics
        canvas.drawText(
            drawn,
            leftX + padX * 0.75f + logoW + gap,
            cy - (fm.ascent + fm.descent) * 0.5f,
            textPaint,
        )
        return pillRect.bottom
    }

    fun drawHeadlineTitleBlock(
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        maxW: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
        maxLines: Int,
        startSizeSp: Float,
        align: Paint.Align = Paint.Align.LEFT,
    ): Float {
        val rawTitle = input.title.ifBlank { "Metrolist Track" }
        var sizePx = startSizeSp * scale
        val boldFace = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkPrimary
            textSize = sizePx
            textAlign = align
            this.typeface = boldFace
            letterSpacing = -0.02f
        }
        var lines = wrapText(rawTitle, paint, maxW, maxLines)
        while ((lines.size > maxLines || lines.any { paint.measureText(it) > maxW }) && sizePx > 38f * scale) {
            sizePx *= 0.90f
            paint.textSize = sizePx
            lines = wrapText(rawTitle, paint, maxW, maxLines)
        }
        val anchorX = when (align) {
            Paint.Align.CENTER -> leftX + maxW * 0.5f
            Paint.Align.RIGHT -> leftX + maxW
            Paint.Align.LEFT -> leftX
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (spec.isLightCanvas) 0x40FFFFFF else 0xE204060B.toInt()
            textSize = sizePx
            textAlign = align
            this.typeface = boldFace
            letterSpacing = -0.02f
            style = Paint.Style.STROKE
            strokeWidth = if (spec.isLightCanvas) 3.8f * scale else 7.8f * scale
            strokeJoin = Paint.Join.ROUND
        }
        val lineH = sizePx * 1.05f
        lines.forEachIndexed { idx, line ->
            val y = topY + sizePx * 0.88f + idx * lineH
            val drawn = ClipRenderPrimitives.ellipsizeText(line, paint, maxW)
            canvas.drawText(drawn, anchorX, y, strokePaint)
            ClipRenderPrimitives.drawTextWithFastShadow(
                canvas = canvas,
                text = drawn,
                x = anchorX,
                y = y,
                paint = paint,
                shadowColor = if (spec.isLightCanvas) 0x26000000 else 0xC8000000.toInt(),
                dyPx = 4.2f * scale,
                dxPx = 0f,
            )
        }
        return topY + lines.size * lineH
    }

    fun drawArtistAndAlbumBlock(
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        maxW: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
        align: Paint.Align = Paint.Align.LEFT,
    ): Float {
        val anchorX = when (align) {
            Paint.Align.CENTER -> leftX + maxW * 0.5f
            Paint.Align.RIGHT -> leftX + maxW
            Paint.Align.LEFT -> leftX
        }
        val artistPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.accent
            textSize = 35f * scale
            textAlign = align
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            letterSpacing = 0.01f
        }
        val artistStr = ClipRenderPrimitives.ellipsizeText(input.artist.ifBlank { "Metrolist Artist" }, artistPaint, maxW)
        ClipRenderPrimitives.drawTextWithFastShadow(
            canvas = canvas,
            text = artistStr,
            x = anchorX,
            y = topY + 30f * scale,
            paint = artistPaint,
            shadowColor = if (spec.isLightCanvas) 0x20000000 else 0xAA000000.toInt(),
            dyPx = 2.4f * scale,
            dxPx = 0f,
        )

        val album = input.albumTitle?.trim().orEmpty()
        if (album.isEmpty()) {
            return topY + 42f * scale
        }

        val albumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkSecondary
            textSize = 23f * scale
            textAlign = align
            this.typeface = typeface
        }
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(album, albumPaint, maxW),
            anchorX,
            topY + 66f * scale,
            albumPaint,
        )
        return topY + 76f * scale
    }

    fun drawDetailBadgesRow(
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        maxW: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
        centered: Boolean = false,
    ) {
        val isVisualizer = isVisualizerMode(input)
        val tags = buildList {
            add(formatModeTag(input))
            add(formatDurationLabel(input.songDurationMs))
            val handle = input.branding.handle.trim()
            if (handle.isNotEmpty() && !handle.equals(resolvedChannelLabel(input), ignoreCase = true)) {
                add(ClipRenderPrimitives.formatHandle(handle))
            }
        }

        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 20f * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            letterSpacing = 0.05f
        }
        val pillH = 40f * scale
        val iconSlotW = 24f * scale

        val badgeWidths = tags.mapIndexed { idx, label ->
            val extra = if (idx == 0) iconSlotW + 8f * scale else 0f
            pillPaint.measureText(label) + 26f * scale + extra
        }
        val totalWidth = badgeWidths.sum() + (tags.size - 1).coerceAtLeast(0) * 10f * scale
        var cursorX = if (centered) leftX + ((maxW - minOf(maxW, totalWidth)) * 0.5f) else leftX

        tags.forEachIndexed { idx, label ->
            val pw = badgeWidths[idx]
            if (cursorX + pw > leftX + maxW + 2f) return@forEachIndexed
            val rect = RectF(cursorX, topY, cursorX + pw, topY + pillH)
            val isPrimary = idx == 0
            canvas.drawRoundRect(
                rect,
                11f * scale,
                11f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isPrimary) spec.accent else (if (spec.isLightCanvas) 0x1A000000 else 0x33FFFFFF)
                },
            )
            if (!isPrimary) {
                canvas.drawRoundRect(
                    rect,
                    11f * scale,
                    11f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (spec.isLightCanvas) 0x38000000 else 0x4EFFFFFF
                        style = Paint.Style.STROKE
                        strokeWidth = 1.3f * scale
                    },
                )
            }
            val primaryInk = if (isColorLight(spec.accent)) 0xFF111827.toInt() else Color.WHITE
            pillPaint.color = if (isPrimary) primaryInk else spec.inkPrimary

            var textStart = rect.left + 13f * scale
            if (isPrimary) {
                drawBadgeMusicIcon(
                    canvas = canvas,
                    cx = rect.left + 13f * scale + iconSlotW * 0.45f,
                    cy = rect.centerY(),
                    size = 18f * scale,
                    color = primaryInk,
                    isVisualizer = isVisualizer,
                )
                textStart += iconSlotW + 6f * scale
            }
            val fm = pillPaint.fontMetrics
            canvas.drawText(
                label,
                textStart,
                rect.centerY() - (fm.ascent + fm.descent) * 0.5f,
                pillPaint,
            )
            cursorX = rect.right + 10f * scale
        }
    }

    private fun drawBadgeMusicIcon(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        color: Int,
        isVisualizer: Boolean,
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeCap = Paint.Cap.ROUND
        }
        if (isVisualizer) {
            val heights = floatArrayOf(0.45f, 0.95f, 0.65f, 0.85f)
            val bw = size * 0.16f
            val gap = size * 0.11f
            val startX = cx - (heights.size * bw + (heights.size - 1) * gap) * 0.5f
            for (i in heights.indices) {
                val h = size * heights[i]
                val x = startX + i * (bw + gap)
                canvas.drawRoundRect(RectF(x, cy - h * 0.5f, x + bw, cy + h * 0.5f), bw * 0.5f, bw * 0.5f, p)
            }
        } else {
            // Lyric bars + accent note dot
            p.strokeWidth = size * 0.14f
            canvas.drawLine(cx - size * 0.42f, cy - size * 0.28f, cx + size * 0.35f, cy - size * 0.28f, p)
            canvas.drawLine(cx - size * 0.42f, cy, cx + size * 0.42f, cy, p)
            canvas.drawLine(cx - size * 0.42f, cy + size * 0.28f, cx + size * 0.18f, cy + size * 0.28f, p)
        }
    }

    fun drawVinylDiscGraphic(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        scale: Float,
        accentColor: Int,
        centerBitmap: android.graphics.Bitmap? = null,
    ) {
        canvas.drawCircle(cx + 8f * scale, cy + 10f * scale, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x8A000000.toInt()
        })
        canvas.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E1015.toInt() })
        val sheenArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x2EFFFFFF
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.14f
        }
        val sheenRect = RectF(cx - radius * 0.70f, cy - radius * 0.70f, cx + radius * 0.70f, cy + radius * 0.70f)
        canvas.drawArc(sheenRect, -48f, 38f, false, sheenArcPaint)
        canvas.drawArc(sheenRect, 132f, 38f, false, sheenArcPaint)

        val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x38FFFFFF
            style = Paint.Style.STROKE
            strokeWidth = 1.3f * scale
        }
        listOf(0.92f, 0.80f, 0.68f, 0.56f, 0.44f).forEach { frac ->
            canvas.drawCircle(cx, cy, radius * frac, groovePaint)
        }
        if (centerBitmap != null && !centerBitmap.isRecycled) {
            val lr = radius * 0.34f
            ClipRenderPrimitives.drawCoverBitmapStyled(
                canvas = canvas,
                bitmap = centerBitmap,
                dst = RectF(cx - lr, cy - lr, cx + lr, cy + lr),
                cornerRadius = lr,
                borderColor = accentColor,
                borderWidth = 3f * scale,
                shape = ClipCoverShape.CIRCLE,
            )
        } else {
            canvas.drawCircle(cx, cy, radius * 0.32f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })
            canvas.drawCircle(
                cx,
                cy,
                radius * 0.27f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0x44000000
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f * scale
                },
            )
        }
        canvas.drawCircle(cx, cy, radius * 0.08f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E1015.toInt() })
    }

    fun resolvedChannelLabel(input: ClipRenderInput): String =
        input.branding.effectiveChannelLabel.ifBlank { "Metrolist Music" }

    fun resolveKickerLabel(input: ClipRenderInput): String {
        val custom = input.customization.thumbnailKickerText
            .replace(Regex("\\bofficial\\b", RegexOption.IGNORE_CASE), "")
            .trim()
            .replace(Regex("\\s+"), " ")
        return if (custom.isNotEmpty()) {
            custom.uppercase()
        } else {
            formatModeTag(input)
        }
    }

    fun formatModeTag(input: ClipRenderInput): String =
        input.customization.thumbnailModeLabel.resolveBadgeText(hasLyrics = input.showLyrics)

    fun isVisualizerMode(input: ClipRenderInput): Boolean =
        input.customization.thumbnailModeLabel.resolveIsVisualizer(hasLyrics = input.showLyrics)

    fun formatDurationLabel(durationMs: Long): String {
        val totalSec = (durationMs / 1000L).coerceAtLeast(1L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return "%d:%02d".format(mins, secs)
    }

    fun wrapText(
        text: String,
        paint: Paint,
        maxWidth: Float,
        maxLines: Int,
    ): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (idx in words.indices) {
            val word = words[idx]
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (current.isNotEmpty() && paint.measureText(candidate) > maxWidth) {
                lines.add(current.toString())
                if (lines.size >= maxLines) {
                    val rest = words.subList(idx, words.size).joinToString(" ")
                    val merged = "${lines.removeAt(lines.lastIndex)} $rest"
                    lines.add(ClipRenderPrimitives.ellipsizeText(merged, paint, maxWidth))
                    return lines
                }
                current = StringBuilder(word)
            } else {
                current = StringBuilder(candidate)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines.take(maxLines)
    }

    fun isColorLight(color: Int): Boolean {
        val r = Color.red(color) / 255f
        val g = Color.green(color) / 255f
        val b = Color.blue(color) / 255f
        return (0.299f * r + 0.587f * g + 0.114f * b) > 0.54f
    }

    fun blendColors(c1: Int, c2: Int, ratio: Float): Int {
        val t = ratio.coerceIn(0f, 1f)
        val a = (Color.alpha(c1) * (1f - t) + Color.alpha(c2) * t).toInt()
        val r = (Color.red(c1) * (1f - t) + Color.red(c2) * t).toInt()
        val g = (Color.green(c1) * (1f - t) + Color.green(c2) * t).toInt()
        val b = (Color.blue(c1) * (1f - t) + Color.blue(c2) * t).toInt()
        return Color.argb(a, r, g, b)
    }

    fun ensureOpaqueText(color: Int, lightBg: Boolean): Int {
        val rgb = color and 0x00FFFFFF
        val opaque = (0xFF shl 24) or rgb
        return if (isColorLight(opaque) == lightBg) {
            if (lightBg) 0xFF14181F.toInt() else 0xFFF8FAFC.toInt()
        } else {
            opaque
        }
    }

    fun ensureDarkInk(preferred: Int, fallback: Int): Int {
        val c1 = (0xFF shl 24) or (preferred and 0x00FFFFFF)
        if (!isColorLight(c1)) return c1
        val c2 = (0xFF shl 24) or (fallback and 0x00FFFFFF)
        return if (!isColorLight(c2)) c2 else 0xFF14181F.toInt()
    }

    fun ensureLightInk(preferred: Int, fallback: Int): Int {
        val c1 = (0xFF shl 24) or (preferred and 0x00FFFFFF)
        return if (isColorLight(c1)) c1 else fallback
    }

    fun ensureContrastAccent(accent: Int, bgPrimary: Int, lightBg: Boolean): Int {
        val opaque = (0xFF shl 24) or (accent and 0x00FFFFFF)
        val bgOpaque = (0xFF shl 24) or (bgPrimary and 0x00FFFFFF)
        val dist = max(
            abs(Color.red(opaque) - Color.red(bgOpaque)),
            max(abs(Color.green(opaque) - Color.green(bgOpaque)), abs(Color.blue(opaque) - Color.blue(bgOpaque))),
        )
        return if (dist < 48) {
            if (lightBg) 0xFFE11D48.toInt() else 0xFF38BDF8.toInt()
        } else {
            opaque
        }
    }
}
