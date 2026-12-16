package com.metrolist.music.clip.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.render.ClipCoverShape
import com.metrolist.music.clip.render.ClipDepth3dEffects
import com.metrolist.music.clip.render.ClipRenderPrimitives
import com.metrolist.music.clip.render.ClipTypefaceCache

internal object ClipThumbnailExtendedLayouts {

    /**
     * 10. WAVEFORM_STAGE_BANNER: Dramatic lower-stage full-width equalizer spectrum + glowing cover & giant title.
     */
    fun drawWaveformStageBanner(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val marginX = 52f * scale
        // Full-width bottom live soundwave horizon
        val waveRect = RectF(marginX, h * 0.67f, w - marginX, h - 30f * scale)
        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = waveRect,
            scale = scale,
            spec = spec,
            barCount = 42,
            alphaBoost = 215,
            enabled = input.customization.thumbnailShowSpectrum,
        )

        val coverSize = h * 0.56f
        val coverRect = RectF(
            w - marginX - coverSize,
            46f * scale,
            w - marginX,
            46f * scale + coverSize,
        )
        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 24f * scale,
            borderColor = spec.accent,
            borderWidth = 3.6f * scale,
            shape = spec.coverShape,
            scale = scale,
            input = input,
            spec = spec,
            withPlayBadge = true,
        )

        val textW = (coverRect.left - marginX - 42f * scale).coerceAtLeast(240f * scale)
        var cy = 54f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, marginX, cy, textW, scale, input, spec, typeface) + 22f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 76f) + 14f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, spec, typeface) + 20f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, marginX, cy, textW, scale, input, spec, typeface)
    }

    /**
     * 11. CASSETTE_TAPE_FEATURE: Tactile cassette shell with embedded cover art window & spinning reels + bold headline.
     */
    fun drawCassetteTapeFeature(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val marginX = 48f * scale
        val tapeW = w * 0.44f
        val tapeH = tapeW * 0.65f
        val tapeRect = RectF(marginX, (h - tapeH) * 0.5f, marginX + tapeW, (h + tapeH) * 0.5f)

        ClipDepth3dEffects.with3dTransform(
            canvas = canvas,
            pivotX = tapeRect.centerX(),
            pivotY = tapeRect.centerY(),
            rotYDeg = 5f,
            rotZDeg = -3.2f,
        ) { c ->
            ClipDepth3dEffects.drawLayeredDropShadow(c, tapeRect, 22f * scale, 10f * scale, 16f * scale, 0x99000000.toInt())
            c.drawRoundRect(
                tapeRect,
                22f * scale,
                22f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (spec.isLightCanvas) 0xFF1E293B.toInt() else 0xFF141821.toInt()
                },
            )
            c.drawRoundRect(
                tapeRect,
                22f * scale,
                22f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = spec.accent
                    style = Paint.Style.STROKE
                    strokeWidth = 3.2f * scale
                },
            )
            // Inner artwork label sticker
            val labelRect = RectF(
                tapeRect.left + 26f * scale,
                tapeRect.top + 26f * scale,
                tapeRect.right - 26f * scale,
                tapeRect.bottom - 72f * scale,
            )
            ClipRenderPrimitives.drawCoverBitmapStyled(
                canvas = c,
                bitmap = input.coverArt,
                dst = labelRect,
                cornerRadius = 12f * scale,
                filter = spec.coverFilter,
                fallbackColor = spec.accent,
                borderColor = 0xAAFFFFFF.toInt(),
                borderWidth = 1.8f * scale,
            )
            // Central spool cutout bar over sticker
            val spoolBar = RectF(
                labelRect.left + labelRect.width() * 0.16f,
                labelRect.centerY() - 28f * scale,
                labelRect.right - labelRect.width() * 0.16f,
                labelRect.centerY() + 28f * scale,
            )
            c.drawRoundRect(spoolBar, 28f * scale, 28f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xD9090D14.toInt() })
            val reelLeftX = spoolBar.left + 44f * scale
            val reelRightX = spoolBar.right - 44f * scale
            val reelP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE2E8F0.toInt() }
            c.drawCircle(reelLeftX, spoolBar.centerY(), 17f * scale, reelP)
            c.drawCircle(reelRightX, spoolBar.centerY(), 17f * scale, reelP)
            c.drawCircle(reelLeftX, spoolBar.centerY(), 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent })
            c.drawCircle(reelRightX, spoolBar.centerY(), 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent })

            // Tape header strip ("SIDE A")
            c.drawText(
                "SIDE A • HI-FI",
                tapeRect.left + 32f * scale,
                tapeRect.bottom - 30f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = spec.accent
                    textSize = 18f * scale
                    letterSpacing = 0.09f
                    this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
                },
            )
        }

        val textLeft = tapeRect.right + 44f * scale
        val textW = (w - marginX - textLeft).coerceAtLeast(220f * scale)
        var cy = 68f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 72f) + 16f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 22f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)
    }

    /**
     * 12. CD_JEWEL_CASE_3D: Translucent plastic CD jewel case + rainbow reflective CD disc + crisp editorial layout.
     */
    fun drawCdJewelCase3d(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val marginX = 52f * scale
        val caseSize = h * 0.66f
        val caseLeft = marginX
        val caseTop = (h - caseSize) * 0.5f
        val caseRect = RectF(caseLeft, caseTop, caseLeft + caseSize, caseTop + caseSize)

        // Peeking iridescent compact disc on right
        val discCx = caseRect.right - 10f * scale
        val discCy = caseRect.centerY()
        val discR = caseSize * 0.45f
        canvas.drawCircle(discCx + 6f * scale, discCy + 8f * scale, discR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x77000000 })
        canvas.drawCircle(
            discCx,
            discCy,
            discR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    discCx - discR, discCy - discR, discCx + discR, discCy + discR,
                    intArrayOf(0xFFE2E8F0.toInt(), 0xFF93C5FD.toInt(), 0xFFF472B6.toInt(), 0xFFA7F3D0.toInt(), 0xFFCBD5E1.toInt()),
                    null, Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawCircle(discCx, discCy, discR * 0.30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55FFFFFF })
        canvas.drawCircle(discCx, discCy, discR * 0.13f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0F172A.toInt() })

        // Acrylic jewel case with ribbed left spine
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, caseRect, 14f * scale, 10f * scale, 14f * scale, 0x99000000.toInt())
        val spineW = 34f * scale
        val artRect = RectF(caseRect.left + spineW, caseRect.top, caseRect.right, caseRect.bottom)
        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas = canvas,
            bitmap = input.coverArt,
            dst = artRect,
            cornerRadius = 10f * scale,
            filter = spec.coverFilter,
            fallbackColor = spec.accent,
            borderColor = 0xAAFFFFFF.toInt(),
            borderWidth = 2f * scale,
        )
        val spineRect = RectF(caseRect.left, caseRect.top, caseRect.left + spineW, caseRect.bottom)
        canvas.drawRoundRect(spineRect, 8f * scale, 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55FFFFFF })
        val ribP = Paint().apply { color = 0x44000000; strokeWidth = 1.4f * scale }
        var ry = spineRect.top + 10f * scale
        while (ry < spineRect.bottom - 8f * scale) {
            canvas.drawLine(spineRect.left + 4f * scale, ry, spineRect.right - 4f * scale, ry, ribP)
            ry += 7f * scale
        }
        ClipDepth3dEffects.drawGlassSpecularOverlay(canvas, caseRect, 12f * scale, sweepFrac = 0.24f, alpha = 52)

        val textLeft = discCx + discR + 38f * scale
        val textW = (w - marginX - textLeft).coerceAtLeast(220f * scale)
        var cy = 68f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 72f) + 16f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)
    }

    /**
     * 13. MONUMENTAL_CENTER_DISC: Iconic centered turntable disc w/ center album label + bold symmetric music banner.
     */
    fun drawMonumentalCenterDisc(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val discCx = w * 0.5f
        val discCy = h * 0.44f
        val discR = h * 0.34f
        ClipThumbnailKit.drawVinylDiscGraphic(
            canvas = canvas,
            cx = discCx,
            cy = discCy,
            radius = discR,
            scale = scale,
            accentColor = spec.accent,
            centerBitmap = input.coverArt,
        )
        if (input.customization.thumbnailShowPlayCta) {
            ClipThumbnailThemeDecorator.drawPlayAccentBadge(
                canvas = canvas,
                cx = discCx + discR * 0.72f,
                cy = discCy + discR * 0.68f,
                radius = 26f * scale,
                scale = scale,
                spec = spec,
            )
        }

        // Subtle dark readability scrim at bottom for centered headline
        canvas.drawRect(
            0f,
            h * 0.66f,
            w,
            h,
            Paint().apply {
                shader = LinearGradient(
                    0f, h * 0.66f, 0f, h,
                    intArrayOf(0x00000000, if (spec.isLightCanvas) 0xD8F8FAFC.toInt() else 0xDC080A10.toInt()),
                    null, Shader.TileMode.CLAMP,
                )
            },
        )

        // Top row: channel pill left + mode/duration pills right
        ClipThumbnailKit.drawChannelSignatureHeader(canvas, 44f * scale, 34f * scale, w * 0.42f, scale, input, spec, typeface)
        ClipThumbnailKit.drawDetailBadgesRow(canvas, w * 0.56f, 38f * scale, w * 0.40f, scale, input, spec, typeface)

        // Centered giant title & artist below disc
        val titleTop = h * 0.70f
        val maxW = w - 120f * scale
        val afterTitle = ClipThumbnailKit.drawHeadlineTitleBlock(
            canvas = canvas,
            leftX = 60f * scale,
            topY = titleTop,
            maxW = maxW,
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
            maxLines = 1,
            startSizeSp = 74f,
            align = Paint.Align.CENTER,
        )
        ClipThumbnailKit.drawArtistAndAlbumBlock(
            canvas = canvas,
            leftX = 60f * scale,
            topY = afterTitle + 8f * scale,
            maxW = maxW,
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
            align = Paint.Align.CENTER,
        )
    }

    /**
     * 14. CYBER_HUD_BROADCAST: Modern YouTube music player HUD bar with live progress & cover play overlay.
     */
    fun drawCyberHudBroadcast(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val m = 42f * scale
        val hud = RectF(m, m, w - m, h - m)
        val r = 24f * scale
        canvas.drawRoundRect(
            hud, r, r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (spec.isLightCanvas) 0xCCFFFFFF.toInt() else 0x62090D16 },
        )
        canvas.drawRoundRect(
            hud, r, r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accent
                style = Paint.Style.STROKE
                strokeWidth = 2.6f * scale
            },
        )

        val pad = 34f * scale
        val coverSize = hud.height() - pad * 2f - 62f * scale
        val coverRect = RectF(hud.left + pad, hud.top + pad, hud.left + pad + coverSize, hud.top + pad + coverSize)
        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 18f * scale,
            borderColor = spec.accent,
            borderWidth = 3f * scale,
            shape = spec.coverShape,
            scale = scale,
            input = input,
            spec = spec,
            withPlayBadge = true,
        )

        val textLeft = coverRect.right + 38f * scale
        val textW = (hud.right - pad - textLeft).coerceAtLeast(220f * scale)
        var cy = hud.top + pad
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 20f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 66f) + 12f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 18f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)

        // Bottom Player Scrub Bar + live spectrum wave inside HUD
        val barY = hud.bottom - 38f * scale
        val barLeft = hud.left + pad
        val barRight = hud.right - pad - 110f * scale
        canvas.drawLine(
            barLeft, barY, barRight, barY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.inkPrimary
                alpha = 60
                strokeWidth = 5f * scale
                strokeCap = Paint.Cap.ROUND
            },
        )
        val progX = barLeft + (barRight - barLeft) * 0.44f
        canvas.drawLine(
            barLeft, barY, progX, barY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accent
                strokeWidth = 6f * scale
                strokeCap = Paint.Cap.ROUND
            },
        )
        canvas.drawCircle(progX, barY, 9f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.inkPrimary })
        canvas.drawText(
            ClipThumbnailKit.formatDurationLabel(input.songDurationMs),
            hud.right - pad,
            barY + 6f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.inkSecondary
                textSize = 20f * scale
                textAlign = Paint.Align.RIGHT
                this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            },
        )
    }

    /**
     * 15. COLLAGE_DIAGONAL_STRIP: Multi-frame polaroid / cover collage stack + high-impact diagonal accent sash.
     */
    fun drawCollageDiagonalStrip(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        // Diagonal background ribbon slash
        val ribbon = Path().apply {
            moveTo(0f, h * 0.14f)
            lineTo(w * 0.56f, 0f)
            lineTo(w * 0.56f, h)
            lineTo(0f, h * 0.88f)
            close()
        }
        canvas.drawPath(ribbon, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = (spec.accent and 0x00FFFFFF) or 0x22000000 })

        val marginX = 52f * scale
        val coverSize = h * 0.56f
        val heroCenterX = w - marginX - coverSize * 0.56f
        val heroCenterY = h * 0.50f
        val backRect = RectF(heroCenterX - coverSize * 0.5f, heroCenterY - coverSize * 0.5f, heroCenterX + coverSize * 0.5f, heroCenterY + coverSize * 0.5f)

        // Back card rotated -8 deg
        ClipDepth3dEffects.with3dTransform(canvas, heroCenterX, heroCenterY, rotZDeg = -8.5f) { c ->
            c.drawRoundRect(
                RectF(backRect.left - 12f * scale, backRect.top - 12f * scale, backRect.right + 12f * scale, backRect.bottom + 12f * scale),
                18f * scale, 18f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55FFFFFF },
            )
            ClipRenderPrimitives.drawCoverBitmapStyled(c, input.coverArt, backRect, 14f * scale, spec.coverFilter, spec.accent)
        }

        // Front hero card rotated +3.5 deg with crisp border
        ClipDepth3dEffects.with3dTransform(canvas, heroCenterX, heroCenterY, rotZDeg = 3.5f) { c ->
            ClipThumbnailKit.drawThumbnailCoverWithHalo(
                canvas = c,
                coverRect = backRect,
                cornerRadius = 18f * scale,
                borderColor = spec.inkPrimary,
                borderWidth = 3.8f * scale,
                shape = ClipCoverShape.ROUNDED_RECT,
                scale = scale,
                input = input,
                spec = spec,
                withPlayBadge = true,
            )
        }

        val textW = (backRect.left - marginX - 50f * scale).coerceAtLeast(240f * scale)
        var cy = 66f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, marginX, cy, textW, scale, input, spec, typeface) + 26f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 72f) + 16f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, spec, typeface) + 22f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, marginX, cy, textW, scale, input, spec, typeface)
    }

    /**
     * 16. MINIMAL_LUXE_GALLERY: Clean studio exhibition layout with ultra-crisp negative space, focal square cover & mini wave.
     */
    fun drawMinimalLuxeGallery(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val marginX = 64f * scale
        val coverSize = h * 0.62f
        val coverRect = RectF(marginX, (h - coverSize) * 0.5f, marginX + coverSize, (h + coverSize) * 0.5f)

        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 14f * scale,
            borderColor = spec.inkPrimary,
            borderWidth = 2f * scale,
            shape = ClipCoverShape.ROUNDED_RECT,
            scale = scale,
            input = input,
            spec = spec,
        )

        val textLeft = coverRect.right + 56f * scale
        val textW = (w - marginX - textLeft).coerceAtLeast(240f * scale)
        var cy = 78f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 28f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 70f) + 16f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 20f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)

        // Subtle architectural hairline & mini soundwave bottom right
        val lineY = h - 54f * scale
        canvas.drawLine(textLeft, lineY, textLeft + textW * 0.58f, lineY, Paint().apply {
            color = spec.inkPrimary
            alpha = 90
            strokeWidth = 1.6f * scale
        })
        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(textLeft + textW * 0.62f, lineY - 26f * scale, textLeft + textW, lineY + 4f * scale),
            scale = scale,
            spec = spec,
            barCount = 14,
            alphaBoost = 195,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }
}
