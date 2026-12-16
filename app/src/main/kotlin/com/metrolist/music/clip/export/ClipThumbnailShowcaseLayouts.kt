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
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.render.ClipCoverShape
import com.metrolist.music.clip.render.ClipDepth3dEffects
import com.metrolist.music.clip.render.ClipRenderPrimitives
import com.metrolist.music.clip.render.ClipTypefaceCache
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Art-directed high-CTR YouTube thumbnail showcase layouts:
 * 21. NEON_BILLBOARD_MARQUEE
 * 22. ALBUM_CENTERSTAGE_GLOW
 * 23. MAGAZINE_COVER_EDITION
 * 24. STUDIO_MIXER_DECK
 * 25. ANALOG_TAPE_REEL_HERO
 */
internal object ClipThumbnailShowcaseLayouts {

    fun drawNeonBillboardMarquee(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val outerM = 28f * scale
        val frameRect = RectF(outerM, outerM, w - outerM, h - outerM)
        val radius = 26f * scale

        // Dual-layer neon billboard outer border (zero BlurMaskFilter)
        canvas.drawRoundRect(
            frameRect,
            radius,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (spec.accent and 0x00FFFFFF) or 0x48000000
                style = Paint.Style.STROKE
                strokeWidth = 14f * scale
            },
        )
        canvas.drawRoundRect(
            frameRect,
            radius,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accent
                style = Paint.Style.STROKE
                strokeWidth = 3.2f * scale
            },
        )

        // Marquee bulb dots along top rail
        val bulbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent }
        var bx = frameRect.left + 44f * scale
        var bulbIdx = 0
        while (bx < frameRect.right - 44f * scale) {
            bulbPaint.alpha = if (bulbIdx % 2 == 0) 225 else 95
            canvas.drawCircle(bx, frameRect.top + 14f * scale, 3.6f * scale, bulbPaint)
            bx += 36f * scale
            bulbIdx++
        }

        val marginX = 56f * scale
        val coverSize = h * 0.62f
        val coverRect = RectF(
            w - marginX - coverSize,
            (h - coverSize) * 0.46f,
            w - marginX,
            (h - coverSize) * 0.46f + coverSize,
        )

        ClipDepth3dEffects.with3dTransform(
            canvas = canvas,
            pivotX = coverRect.centerX(),
            pivotY = coverRect.centerY(),
            rotYDeg = -7f,
            rotZDeg = -2f,
        ) { c ->
            ClipThumbnailKit.drawThumbnailCoverWithHalo(
                canvas = c,
                coverRect = coverRect,
                cornerRadius = 22f * scale,
                borderColor = spec.accent,
                borderWidth = 3.8f * scale,
                shape = spec.coverShape,
                scale = scale,
                input = input,
                spec = spec,
                withPlayBadge = true,
            )
        }
        ClipThumbnailKit.drawDurationCornerChip(
            canvas = canvas,
            rightX = coverRect.right - 12f * scale,
            topY = coverRect.top + 12f * scale,
            scale = scale,
            durationMs = input.songDurationMs,
            spec = spec,
            typeface = typeface,
        )

        val textW = (coverRect.left - marginX - 38f * scale).coerceAtLeast(240f * scale)
        var cy = 62f * scale
        cy = ClipThumbnailKit.drawHookKickerBadge(canvas, marginX, cy, textW, scale, input, spec, typeface) + 18f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 78f) + 14f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, spec, typeface) + 18f * scale
        if (input.customization.thumbnailShowPlayCta) {
            ClipThumbnailKit.drawYouTubePlayCta(canvas, marginX, cy, scale, spec, typeface)
        } else {
            ClipThumbnailKit.drawDetailBadgesRow(canvas, marginX, cy, textW, scale, input, spec, typeface)
        }

        ClipThumbnailKit.drawChannelSignatureHeader(
            canvas = canvas,
            leftX = marginX,
            topY = h - 86f * scale,
            maxW = textW * 0.85f,
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
        )
        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(coverRect.left, h - 82f * scale, coverRect.right, h - 42f * scale),
            scale = scale,
            spec = spec,
            barCount = 22,
            alphaBoost = 220,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }

    fun drawAlbumCenterstageGlow(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val cx = w * 0.5f
        val cy = h * 0.40f
        val coverSize = h * 0.48f
        val coverRect = RectF(
            cx - coverSize * 0.5f,
            cy - coverSize * 0.5f,
            cx + coverSize * 0.5f,
            cy + coverSize * 0.5f,
        )

        // Concentric radiant orbital arcs around center album
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.accent
            style = Paint.Style.STROKE
        }
        canvas.drawCircle(cx, cy, coverSize * 0.66f, ringPaint.apply { alpha = 155; strokeWidth = 2.8f * scale })
        canvas.drawCircle(cx, cy, coverSize * 0.78f, ringPaint.apply { alpha = 85; strokeWidth = 1.6f * scale })
        canvas.drawCircle(cx, cy, coverSize * 0.92f, ringPaint.apply { alpha = 42; strokeWidth = 1.2f * scale })

        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 26f * scale,
            borderColor = spec.accent,
            borderWidth = 3.6f * scale,
            shape = spec.coverShape,
            scale = scale,
            input = input,
            spec = spec,
            withPlayBadge = true,
        )

        // Bottom gradient scrim for crisp centered headline legibility
        canvas.drawRect(
            0f,
            h * 0.60f,
            w,
            h,
            Paint().apply {
                shader = LinearGradient(
                    0f,
                    h * 0.60f,
                    0f,
                    h,
                    intArrayOf(
                        0x00000000,
                        if (spec.isLightCanvas) 0xDDF8FAFC.toInt() else 0xDF060911.toInt(),
                    ),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )

        ClipThumbnailKit.drawChannelSignatureHeader(canvas, 44f * scale, 34f * scale, w * 0.38f, scale, input, spec, typeface)
        ClipThumbnailKit.drawDurationCornerChip(canvas, w - 44f * scale, 38f * scale, scale, input.songDurationMs, spec, typeface)

        val maxW = w - 120f * scale
        var textY = h * 0.68f
        textY = ClipThumbnailKit.drawHeadlineTitleBlock(
            canvas = canvas,
            leftX = 60f * scale,
            topY = textY,
            maxW = maxW,
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
            maxLines = 1,
            startSizeSp = 74f,
            align = Paint.Align.CENTER,
        ) + 6f * scale
        ClipThumbnailKit.drawArtistAndAlbumBlock(
            canvas = canvas,
            leftX = 60f * scale,
            topY = textY,
            maxW = maxW,
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
            align = Paint.Align.CENTER,
        )
    }

    fun drawMagazineCoverEdition(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val mastH = 68f * scale
        canvas.drawRect(0f, 0f, w, mastH, Paint().apply { color = spec.accent })
        val mastInk = if (ClipThumbnailKit.isColorLight(spec.accent)) 0xFF0F172A.toInt() else Color.WHITE
        val mastPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mastInk
            textSize = 24f * scale
            letterSpacing = 0.14f
            setTypeface(ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD))
        }
        val fm = mastPaint.fontMetrics
        val mastBaseline = mastH * 0.5f - (fm.ascent + fm.descent) * 0.5f
        canvas.drawText(
            ClipThumbnailKit.resolvedChannelLabel(input).uppercase(),
            48f * scale,
            mastBaseline,
            mastPaint,
        )
        mastPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(
            "${ClipThumbnailKit.formatModeTag(input)}  •  ${ClipThumbnailKit.formatDurationLabel(input.songDurationMs)}",
            w - 48f * scale,
            mastBaseline,
            mastPaint,
        )

        // Right full-bleed framed artwork column
        val artLeft = w * 0.54f
        val artRect = RectF(artLeft, mastH, w, h)
        val cover = input.coverArt
        if (cover != null && !cover.isRecycled) {
            ClipRenderPrimitives.drawBitmapCenterCrop(
                canvas,
                cover,
                artRect,
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
            )
            canvas.drawRect(
                artRect,
                Paint().apply {
                    shader = LinearGradient(
                        artLeft,
                        mastH,
                        artLeft + artRect.width() * 0.45f,
                        h,
                        intArrayOf((spec.bgPrimary and 0x00FFFFFF) or 0x66000000, 0x10000000),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                },
            )
        } else {
            canvas.drawRect(artRect, Paint().apply { color = (spec.accent and 0x00FFFFFF) or 0x55000000 })
        }
        canvas.drawLine(artLeft, mastH, artLeft, h, Paint().apply { color = spec.inkPrimary; alpha = 155; strokeWidth = 2.6f * scale })

        if (input.customization.thumbnailShowPlayCta) {
            ClipThumbnailThemeDecorator.drawPlayAccentBadge(
                canvas = canvas,
                cx = artRect.right - 68f * scale,
                cy = artRect.bottom - 68f * scale,
                radius = 40f * scale,
                scale = scale,
                spec = spec,
            )
        }

        val marginX = 48f * scale
        val textW = (artLeft - marginX - 36f * scale).coerceAtLeast(240f * scale)
        var cy = mastH + 40f * scale
        cy = ClipThumbnailKit.drawHookKickerBadge(canvas, marginX, cy, textW, scale, input, spec, typeface) + 22f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 78f) + 18f * scale
        canvas.drawLine(marginX, cy, marginX + min(180f * scale, textW * 0.52f), cy, Paint().apply {
            color = spec.accent
            strokeWidth = 4f * scale
        })
        cy += 18f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, spec, typeface) + 20f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, marginX, cy, textW, scale, input, spec, typeface)

        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(marginX, h - 72f * scale, marginX + textW * 0.85f, h - 28f * scale),
            scale = scale,
            spec = spec,
            barCount = 20,
            alphaBoost = 205,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }

    fun drawStudioMixerDeck(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val pad = 34f * scale
        val consoleRect = RectF(pad, pad, w - pad, h - pad)
        canvas.drawRoundRect(
            consoleRect,
            22f * scale,
            22f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (spec.isLightCanvas) 0xCCFFFFFF.toInt() else 0x7A090C14
            },
        )
        canvas.drawRoundRect(
            consoleRect,
            22f * scale,
            22f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accent
                alpha = 180
                style = Paint.Style.STROKE
                strokeWidth = 2.4f * scale
            },
        )

        // Right vertical hardware mixer fader channels
        val faderLaneLeft = consoleRect.right - 118f * scale
        val faderLevels = floatArrayOf(0.76f, 0.42f, 0.88f, 0.58f)
        val laneW = 24f * scale
        val trackTop = consoleRect.top + 48f * scale
        val trackBottom = consoleRect.bottom - 52f * scale
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.inkPrimary; alpha = 52; strokeWidth = 3.2f * scale; strokeCap = Paint.Cap.ROUND }
        val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent }
        for (i in faderLevels.indices) {
            val fx = faderLaneLeft + i * laneW
            canvas.drawLine(fx, trackTop, fx, trackBottom, trackPaint)
            val ky = trackBottom - (trackBottom - trackTop) * faderLevels[i]
            canvas.drawRoundRect(
                RectF(fx - 7f * scale, ky - 11f * scale, fx + 7f * scale, ky + 11f * scale),
                4f * scale,
                4f * scale,
                knobPaint,
            )
        }

        val coverSize = consoleRect.height() * 0.68f
        val coverLeft = faderLaneLeft - 34f * scale - coverSize
        val coverRect = RectF(
            coverLeft,
            consoleRect.centerY() - coverSize * 0.5f,
            coverLeft + coverSize,
            consoleRect.centerY() + coverSize * 0.5f,
        )
        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 18f * scale,
            borderColor = spec.accent,
            borderWidth = 3.2f * scale,
            shape = spec.coverShape,
            scale = scale,
            input = input,
            spec = spec,
            withPlayBadge = true,
        )

        val textLeft = consoleRect.left + 36f * scale
        val textW = (coverRect.left - textLeft - 32f * scale).coerceAtLeast(220f * scale)
        var cy = consoleRect.top + 32f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 18f * scale
        cy = ClipThumbnailKit.drawHookKickerBadge(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 16f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 70f) + 12f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 18f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)

        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(textLeft, consoleRect.bottom - 64f * scale, textLeft + textW * 0.90f, consoleRect.bottom - 24f * scale),
            scale = scale,
            spec = spec,
            barCount = 20,
            alphaBoost = 215,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }

    fun drawAnalogTapeReelHero(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        // Dual metallic open-reel spools in background upper-left / mid
        val reelR = h * 0.25f
        val leftReelCx = 148f * scale
        val rightReelCx = leftReelCx + reelR * 2.15f
        val reelCy = h * 0.30f

        drawOpenTapeSpool(canvas, leftReelCx, reelCy, reelR, scale, spec)
        drawOpenTapeSpool(canvas, rightReelCx, reelCy, reelR, scale, spec)

        // Oxide tape ribbon connecting both reels down across a guide roller
        val tapePath = Path().apply {
            moveTo(leftReelCx - reelR * 0.72f, reelCy + reelR * 0.48f)
            lineTo(leftReelCx + reelR * 0.30f, reelCy + reelR * 1.15f)
            lineTo(rightReelCx - reelR * 0.30f, reelCy + reelR * 1.15f)
            lineTo(rightReelCx + reelR * 0.72f, reelCy + reelR * 0.48f)
        }
        canvas.drawPath(
            tapePath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accent
                alpha = 185
                style = Paint.Style.STROKE
                strokeWidth = 3.2f * scale
            },
        )

        val marginX = 52f * scale
        val coverSize = h * 0.64f
        val coverRect = RectF(
            w - marginX - coverSize,
            (h - coverSize) * 0.50f,
            w - marginX,
            (h + coverSize) * 0.50f,
        )
        ClipDepth3dEffects.with3dTransform(
            canvas = canvas,
            pivotX = coverRect.centerX(),
            pivotY = coverRect.centerY(),
            rotYDeg = -5f,
            rotZDeg = 2f,
        ) { c ->
            ClipThumbnailKit.drawThumbnailCoverWithHalo(
                canvas = c,
                coverRect = coverRect,
                cornerRadius = 20f * scale,
                borderColor = spec.accent,
                borderWidth = 3.4f * scale,
                shape = spec.coverShape,
                scale = scale,
                input = input,
                spec = spec,
                withPlayBadge = true,
            )
        }

        // Readable bottom card zone beneath tape reels
        val textW = (coverRect.left - marginX - 36f * scale).coerceAtLeast(240f * scale)
        var cy = h * 0.54f
        cy = ClipThumbnailKit.drawHookKickerBadge(canvas, marginX, cy, textW, scale, input, spec, typeface) + 12f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 66f) + 10f * scale
        ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, spec, typeface)

        ClipThumbnailKit.drawChannelSignatureHeader(
            canvas = canvas,
            leftX = marginX,
            topY = 34f * scale,
            maxW = textW * 0.80f,
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
        )
        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(coverRect.left, h - 70f * scale, coverRect.right, h - 28f * scale),
            scale = scale,
            spec = spec,
            barCount = 20,
            alphaBoost = 200,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }

    private fun drawOpenTapeSpool(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        scale: Float,
        spec: ThumbnailPosterSpec,
    ) {
        canvas.drawCircle(
            cx,
            cy,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx,
                    cy,
                    radius,
                    intArrayOf(0x88334155.toInt(), 0xAA0F172A.toInt(), 0xCC1E293B.toInt()),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawCircle(
            cx,
            cy,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xAA94A3B8.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 2.4f * scale
            },
        )
        // Three slotted aluminum reel cutouts
        val slotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.bgPrimary
            alpha = 185
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.22f
            strokeCap = Paint.Cap.ROUND
        }
        val slotR = radius * 0.58f
        val slotRect = RectF(cx - slotR, cy - slotR, cx + slotR, cy + slotR)
        for (i in 0 until 3) {
            canvas.drawArc(slotRect, -20f + i * 120f, 52f, false, slotPaint)
        }
        // Center metallic hub
        canvas.drawCircle(cx, cy, radius * 0.22f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent })
        canvas.drawCircle(cx, cy, radius * 0.08f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF090D16.toInt() })
    }
}
