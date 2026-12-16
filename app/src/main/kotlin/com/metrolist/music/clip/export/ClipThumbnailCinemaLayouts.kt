package com.metrolist.music.clip.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipLyricsProcessor
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.render.ClipCoverShape
import com.metrolist.music.clip.render.ClipDepth3dEffects
import com.metrolist.music.clip.render.ClipRenderPrimitives
import com.metrolist.music.clip.render.ClipTypefaceCache
import kotlin.math.min

/**
 * High-CTR YouTube thumbnail compositions:
 * 17. FULL_BLEED_CINEMA
 * 18. DUOTONE_COVER_SPLIT
 * 19. VINYL_PEEK_CLOSEUP
 * 20. LYRIC_QUOTE_POSTER
 */
internal object ClipThumbnailCinemaLayouts {

    /**
     * 17. FULL_BLEED_CINEMA: Edge-to-edge full-bleed cover atmosphere, sweeping left dark contrast scrim,
     * dramatic floating hero cover on the right, punchy hook kicker, 84sp outlined headline, and Play CTA.
     */
    fun drawFullBleedCinemaStage(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val cover = input.coverArt
        if (cover != null && !cover.isRecycled) {
            val save = canvas.save()
            ClipRenderPrimitives.drawBitmapCenterCrop(
                canvas,
                cover,
                RectF(0f, 0f, w, h),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 155 },
            )
            canvas.restoreToCount(save)
        }

        // High-contrast sweeping directional scrim so left typography reads crisply on mobile feeds
        val deepStage = if (spec.isLightCanvas) 0xEB0E1320.toInt() else (spec.coverPalette.deepShadow and 0x00FFFFFF) or 0xEB000000.toInt()
        val midStage = (spec.bgPrimary and 0x00FFFFFF) or 0xBD000000.toInt()
        val rimTint = (spec.coverPalette.vibrant and 0x00FFFFFF) or 0x52000000
        canvas.drawRect(
            0f,
            0f,
            w,
            h,
            Paint().apply {
                shader = LinearGradient(
                    0f, 0f, w, 0f,
                    intArrayOf(deepStage, deepStage, midStage, rimTint),
                    floatArrayOf(0f, 0.36f, 0.64f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawRect(
            0f,
            h * 0.56f,
            w,
            h,
            Paint().apply {
                shader = LinearGradient(
                    0f, h * 0.56f, 0f, h,
                    intArrayOf(0x00000000, 0xCF05070D.toInt()),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )

        val darkSpec = spec.copy(
            isLightCanvas = false,
            inkPrimary = 0xFFF8FAFC.toInt(),
            inkSecondary = 0xFFCBD5E1.toInt(),
        )

        val marginX = 56f * scale
        val coverSize = h * 0.68f
        val coverRect = RectF(
            w - marginX - coverSize,
            (h - coverSize) * 0.48f,
            w - marginX,
            (h - coverSize) * 0.48f + coverSize,
        )
        ClipDepth3dEffects.with3dTransform(
            canvas,
            pivotX = coverRect.centerX(),
            pivotY = coverRect.centerY(),
            rotYDeg = -7f,
            rotZDeg = -2.4f,
        ) { c ->
            ClipThumbnailKit.drawThumbnailCoverWithHalo(
                canvas = c,
                coverRect = coverRect,
                cornerRadius = 24f * scale,
                borderColor = darkSpec.accent,
                borderWidth = 4f * scale,
                shape = ClipCoverShape.ROUNDED_RECT,
                scale = scale,
                input = input,
                spec = darkSpec,
                withPlayBadge = true,
            )
        }
        ClipThumbnailKit.drawDurationCornerChip(
            canvas = canvas,
            rightX = coverRect.right - 14f * scale,
            topY = coverRect.top + 14f * scale,
            scale = scale,
            durationMs = input.songDurationMs,
            spec = darkSpec,
            typeface = typeface,
        )

        val textW = (coverRect.left - marginX - 36f * scale).coerceAtLeast(240f * scale)
        var cy = 54f * scale
        cy = ClipThumbnailKit.drawHookKickerBadge(canvas, marginX, cy, textW, scale, input, darkSpec, typeface) + 18f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, darkSpec, typeface, maxLines = 2, startSizeSp = 84f) + 14f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, darkSpec, typeface) + 20f * scale

        if (input.customization.thumbnailShowPlayCta) {
            ClipThumbnailKit.drawYouTubePlayCta(canvas, marginX, cy, scale, darkSpec, typeface)
        } else {
            ClipThumbnailKit.drawDetailBadgesRow(canvas, marginX, cy, textW, scale, input, darkSpec, typeface)
        }

        ClipThumbnailKit.drawChannelSignatureHeader(
            canvas = canvas,
            leftX = marginX,
            topY = h - 78f * scale,
            maxW = textW * 0.78f,
            scale = scale,
            input = input,
            spec = darkSpec,
            typeface = typeface,
        )

        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(coverRect.left, h - 76f * scale, coverRect.right, h - 28f * scale),
            scale = scale,
            spec = darkSpec,
            barCount = 26,
            alphaBoost = 225,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }

    /**
     * 18. DUOTONE_COVER_SPLIT: Crisp 52/48 graphic poster split. Left side carries punchy obsidian/theme
     * typography + hook pill + Play CTA; right side displays a vibrant duotone cover crop with radiant Play orb.
     */
    fun drawDuotoneCoverSplit(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val splitX = w * 0.52f
        val leftRect = RectF(0f, 0f, splitX, h)
        val rightRect = RectF(splitX, 0f, w, h)

        val panelBg = if (spec.isLightCanvas) spec.bgPrimary else 0xFF0A0D16.toInt()
        val panelSpec = spec.copy(bgPrimary = panelBg)
        canvas.drawRect(leftRect, Paint().apply { color = panelBg })

        // Right full-bleed cover crop with duotone color wash
        val cover = input.coverArt
        if (cover != null && !cover.isRecycled) {
            ClipRenderPrimitives.drawBitmapCenterCrop(
                canvas,
                cover,
                rightRect,
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
            )
            val tintTop = (spec.coverPalette.vibrant and 0x00FFFFFF) or 0x7A000000
            val tintBot = (spec.accent and 0x00FFFFFF) or 0x99000000.toInt()
            canvas.drawRect(
                rightRect,
                Paint().apply {
                    shader = LinearGradient(
                        rightRect.left, 0f, rightRect.right, h,
                        intArrayOf(tintTop, tintBot),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                },
            )
        } else {
            canvas.drawRect(rightRect, Paint().apply { color = spec.accent })
        }

        // Sharp vertical glowing divider seam
        canvas.drawRect(splitX - 3f * scale, 0f, splitX + 3f * scale, h, Paint().apply { color = spec.accent })

        // Centered radiant YouTube Play trigger over right cover art
        if (input.customization.thumbnailShowPlayCta) {
            ClipThumbnailThemeDecorator.drawPlayAccentBadge(
                canvas = canvas,
                cx = rightRect.centerX(),
                cy = rightRect.centerY(),
                radius = 52f * scale,
                scale = scale,
                spec = panelSpec,
            )
        }
        ClipThumbnailKit.drawDurationCornerChip(
            canvas = canvas,
            rightX = w - 28f * scale,
            topY = 28f * scale,
            scale = scale,
            durationMs = input.songDurationMs,
            spec = panelSpec,
            typeface = typeface,
        )

        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(splitX + 36f * scale, h - 96f * scale, w - 36f * scale, h - 30f * scale),
            scale = scale,
            spec = panelSpec.copy(inkPrimary = Color.WHITE),
            barCount = 24,
            alphaBoost = 235,
            enabled = input.customization.thumbnailShowSpectrum,
        )

        val marginX = 52f * scale
        val textW = (splitX - marginX - 36f * scale).coerceAtLeast(240f * scale)
        var cy = 52f * scale
        cy = ClipThumbnailKit.drawHookKickerBadge(canvas, marginX, cy, textW, scale, input, panelSpec, typeface) + 22f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, panelSpec, typeface, maxLines = 2, startSizeSp = 80f) + 14f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, panelSpec, typeface) + 22f * scale
        if (input.customization.thumbnailShowPlayCta) {
            ClipThumbnailKit.drawYouTubePlayCta(canvas, marginX, cy, scale, panelSpec, typeface, label = "PLAY TRACK")
        } else {
            ClipThumbnailKit.drawDetailBadgesRow(canvas, marginX, cy, textW, scale, input, panelSpec, typeface)
        }

        ClipThumbnailKit.drawChannelSignatureHeader(
            canvas = canvas,
            leftX = marginX,
            topY = h - 78f * scale,
            maxW = textW,
            scale = scale,
            input = input,
            spec = panelSpec,
            typeface = typeface,
        )
    }

    /**
     * 19. VINYL_PEEK_CLOSEUP: Massive studio turntable record peeking boldly behind an angled glossy sleeve,
     * paired with right-side stacked display typography, duration chip, and bottom soundwave horizon.
     */
    fun drawVinylPeekCloseup(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val sleeveSize = h * 0.72f
        val sleeveLeft = 42f * scale
        val sleeveTop = (h - sleeveSize) * 0.50f
        val sleeveRect = RectF(sleeveLeft, sleeveTop, sleeveLeft + sleeveSize, sleeveTop + sleeveSize)

        // Huge oversized spinning vinyl extending right behind the sleeve
        val discCx = sleeveRect.right - sleeveSize * 0.04f
        val discCy = sleeveRect.centerY()
        val discR = sleeveSize * 0.56f
        canvas.drawCircle(
            discCx,
            discCy,
            discR * 1.18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    discCx, discCy, discR * 1.18f,
                    intArrayOf((spec.accent and 0x00FFFFFF) or 0x62000000, 0x00000000),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )
        ClipThumbnailKit.drawVinylDiscGraphic(
            canvas = canvas,
            cx = discCx,
            cy = discCy,
            radius = discR,
            scale = scale,
            accentColor = spec.accent,
            centerBitmap = input.coverArt,
        )

        ClipDepth3dEffects.with3dTransform(
            canvas,
            pivotX = sleeveRect.centerX(),
            pivotY = sleeveRect.centerY(),
            rotYDeg = 5f,
            rotZDeg = -2.2f,
        ) { c ->
            ClipThumbnailKit.drawThumbnailCoverWithHalo(
                canvas = c,
                coverRect = sleeveRect,
                cornerRadius = 18f * scale,
                borderColor = spec.accent,
                borderWidth = 3.6f * scale,
                shape = ClipCoverShape.ROUNDED_RECT,
                scale = scale,
                input = input,
                spec = spec,
                withPlayBadge = true,
            )
        }

        val textLeft = discCx + discR * 0.58f
        val textW = (w - 48f * scale - textLeft).coerceAtLeast(240f * scale)
        // Subtle dark readability cushion behind right typography where disc edge peeks
        if (!spec.isLightCanvas) {
            canvas.drawRect(
                textLeft - 24f * scale,
                0f,
                w,
                h,
                Paint().apply {
                    shader = LinearGradient(
                        textLeft - 24f * scale, 0f, textLeft + 70f * scale, 0f,
                        intArrayOf(0x00000000, (spec.bgPrimary and 0x00FFFFFF) or 0xB8000000.toInt()),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                },
            )
        }

        var cy = 54f * scale
        cy = ClipThumbnailKit.drawHookKickerBadge(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 20f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 78f) + 14f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 18f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)

        ClipThumbnailKit.drawChannelSignatureHeader(
            canvas = canvas,
            leftX = textLeft,
            topY = h - 78f * scale,
            maxW = min(textW * 0.62f, 290f * scale),
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
        )

        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(w - 230f * scale, h - 76f * scale, w - 48f * scale, h - 30f * scale),
            scale = scale,
            spec = spec,
            barCount = 16,
            alphaBoost = 215,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }

    /**
     * 20. LYRIC_QUOTE_POSTER: High-emotion thumbnail featuring a signature lyric hook callout card
     * alongside glowing album art, creator branding, and a clear Play CTA.
     */
    fun drawLyricQuotePoster(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
        previewTimeMs: Long,
    ) {
        val marginX = 52f * scale
        val coverSize = h * 0.58f
        val coverRect = RectF(
            w - marginX - coverSize,
            (h - coverSize) * 0.46f,
            w - marginX,
            (h - coverSize) * 0.46f + coverSize,
        )
        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 24f * scale,
            borderColor = spec.accent,
            borderWidth = 3.4f * scale,
            shape = spec.coverShape,
            scale = scale,
            input = input,
            spec = spec,
            withPlayBadge = true,
        )

        val textW = (coverRect.left - marginX - 38f * scale).coerceAtLeast(250f * scale)
        var cy = 54f * scale
        cy = ClipThumbnailKit.drawHookKickerBadge(canvas, marginX, cy, textW, scale, input, spec, typeface) + 18f * scale

        // Signature Lyric Quote / Visualizer Highlight Card
        val lyricLine = if (input.showLyrics) {
            ClipLyricsProcessor.findActiveLine(input.lyrics, previewTimeMs)?.text?.trim()
                ?: input.lyrics.firstOrNull { it.startMs >= input.clipStartMs }?.text?.trim()
                ?: input.lyrics.firstOrNull()?.text?.trim()
        } else {
            null
        }
        val quoteText = if (!lyricLine.isNullOrBlank()) {
            "“$lyricLine”"
        } else {
            "♪ ${input.albumTitle?.takeIf { it.isNotBlank() } ?: input.title.ifBlank { "Now Playing" }}"
        }

        val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkPrimary
            textSize = 36f * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD_ITALIC)
        }
        val quoteLines = ClipThumbnailKit.wrapText(quoteText, quotePaint, textW - 44f * scale, 2)
        val quoteBoxH = (quoteLines.size * 44f + 34f) * scale
        val quoteRect = RectF(marginX, cy, marginX + textW, cy + quoteBoxH)
        canvas.drawRoundRect(
            quoteRect,
            18f * scale,
            18f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (spec.isLightCanvas) 0xD6FFFFFF.toInt() else 0x82060913.toInt()
            },
        )
        canvas.drawRoundRect(
            RectF(quoteRect.left, quoteRect.top + 12f * scale, quoteRect.left + 6f * scale, quoteRect.bottom - 12f * scale),
            3f * scale,
            3f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent },
        )
        quoteLines.forEachIndexed { idx, line ->
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText(line, quotePaint, textW - 44f * scale),
                quoteRect.left + 24f * scale,
                quoteRect.top + 42f * scale + idx * 42f * scale,
                quotePaint,
            )
        }
        cy = quoteRect.bottom + 20f * scale

        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, spec, typeface, maxLines = 1, startSizeSp = 64f) + 10f * scale
        ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, spec, typeface)

        ClipThumbnailKit.drawChannelSignatureHeader(
            canvas = canvas,
            leftX = marginX,
            topY = h - 76f * scale,
            maxW = textW * 0.72f,
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
        )

        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(coverRect.left, h - 74f * scale, coverRect.right, h - 30f * scale),
            scale = scale,
            spec = spec,
            barCount = 22,
            alphaBoost = 210,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }
}
