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
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipThumbnailLightingStyle
import com.metrolist.music.clip.model.ClipThumbnailPaletteMode
import com.metrolist.music.clip.model.ClipThumbnailStyle
import com.metrolist.music.clip.render.ClipCoverShape
import com.metrolist.music.clip.render.ClipDepth3dEffects
import com.metrolist.music.clip.render.ClipRenderPrimitives
import com.metrolist.music.clip.render.ClipTypefaceCache
import kotlin.math.min

internal object ClipThumbnailLayouts {

    fun drawThumbnailComposition(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        typeface: Typeface,
        previewTimeMs: Long = input.clipStartMs,
    ) {
        val spec = resolvePosterSpec(input)
        drawPromotionalBackdrop(canvas, w, h, scale, input, spec)

        when (spec.style) {
            ClipThumbnailStyle.AUTO,
            ClipThumbnailStyle.VINYL_DISC_SHOWCASE -> drawVinylDiscShowcase(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.POSTER_TYPOGRAPHY_HERO -> drawPosterTypographyHero(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.OBI_SLEEVE_EDITORIAL -> drawObiSleeveEditorial(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.SPOTLIGHT_HALO_CENTER -> drawSpotlightHaloCenter(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.SWISS_GRID_POSTER -> drawSwissGridPoster(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.ART_DECO_MARQUEE -> drawArtDecoMarquee(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.GLASS_AURORA_CARD -> drawGlassAuroraCard(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.CINEMA_WIDESCREEN_STAGE -> drawCinemaWidescreenStage(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.NEON_SPLIT_POSTER -> drawNeonSplitPoster(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.WAVEFORM_STAGE_BANNER -> ClipThumbnailExtendedLayouts.drawWaveformStageBanner(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.CASSETTE_TAPE_FEATURE -> ClipThumbnailExtendedLayouts.drawCassetteTapeFeature(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.CD_JEWEL_CASE_3D -> ClipThumbnailExtendedLayouts.drawCdJewelCase3d(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.MONUMENTAL_CENTER_DISC -> ClipThumbnailExtendedLayouts.drawMonumentalCenterDisc(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.CYBER_HUD_BROADCAST -> ClipThumbnailExtendedLayouts.drawCyberHudBroadcast(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.COLLAGE_DIAGONAL_STRIP -> ClipThumbnailExtendedLayouts.drawCollageDiagonalStrip(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.MINIMAL_LUXE_GALLERY -> ClipThumbnailExtendedLayouts.drawMinimalLuxeGallery(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.FULL_BLEED_CINEMA -> ClipThumbnailCinemaLayouts.drawFullBleedCinemaStage(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.DUOTONE_COVER_SPLIT -> ClipThumbnailCinemaLayouts.drawDuotoneCoverSplit(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.VINYL_PEEK_CLOSEUP -> ClipThumbnailCinemaLayouts.drawVinylPeekCloseup(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.LYRIC_QUOTE_POSTER -> ClipThumbnailCinemaLayouts.drawLyricQuotePoster(canvas, w, h, scale, input, spec, typeface, previewTimeMs)
            ClipThumbnailStyle.NEON_BILLBOARD_MARQUEE -> ClipThumbnailShowcaseLayouts.drawNeonBillboardMarquee(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.ALBUM_CENTERSTAGE_GLOW -> ClipThumbnailShowcaseLayouts.drawAlbumCenterstageGlow(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.MAGAZINE_COVER_EDITION -> ClipThumbnailShowcaseLayouts.drawMagazineCoverEdition(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.STUDIO_MIXER_DECK -> ClipThumbnailShowcaseLayouts.drawStudioMixerDeck(canvas, w, h, scale, input, spec, typeface)
            ClipThumbnailStyle.ANALOG_TAPE_REEL_HERO -> ClipThumbnailShowcaseLayouts.drawAnalogTapeReelHero(canvas, w, h, scale, input, spec, typeface)
        }

        ClipThumbnailThemeDecorator.drawForegroundThemeFrame(canvas, w, h, scale, input, spec, typeface)
    }

    fun resolvePosterSpec(input: ClipRenderInput): ThumbnailPosterSpec {
        val frameStyle = input.theme.frameStyle
        val requestedStyle = input.customization.thumbnailStyle
        val resolvedStyle = if (requestedStyle != ClipThumbnailStyle.AUTO) {
            requestedStyle
        } else {
            ClipThumbnailThemeDecorator.defaultThumbnailStyleFor(frameStyle, input.theme.mood)
        }

        val themeBg1 = input.effectiveBgPrimary
        val themeBg2 = input.effectiveBgSecondary
        val themeAccent = input.effectiveAccentColor
        val palette = ClipCoverPaletteExtractor.extract(
            bitmap = input.coverArt,
            fallbackAccent = themeAccent,
            fallbackBgPrimary = themeBg1,
            fallbackBgSecondary = themeBg2,
        )

        val bgPrimary: Int
        val bgSecondary: Int
        val rawAccent: Int
        when (input.customization.thumbnailPaletteMode) {
            ClipThumbnailPaletteMode.THEME_MATCHED -> {
                bgPrimary = themeBg1
                bgSecondary = themeBg2
                rawAccent = themeAccent
            }
            ClipThumbnailPaletteMode.COVER_ADAPTIVE -> {
                bgPrimary = ClipThumbnailKit.blendColors(themeBg1, palette.deepShadow, 0.56f)
                bgSecondary = ClipThumbnailKit.blendColors(themeBg2, ClipCoverPaletteExtractor.darkenForStage(palette.dominant, 0.24f), 0.52f)
                rawAccent = ClipThumbnailKit.blendColors(themeAccent, palette.vibrant, 0.68f)
            }
            ClipThumbnailPaletteMode.CINEMA_CONTRAST -> {
                bgPrimary = ClipThumbnailKit.blendColors(0xFF060810.toInt(), palette.deepShadow, 0.40f)
                bgSecondary = ClipThumbnailKit.blendColors(0xFF0E1426.toInt(), palette.dominant, 0.24f)
                rawAccent = palette.vibrant
            }
        }

        val lightBg = input.customization.thumbnailPaletteMode != ClipThumbnailPaletteMode.CINEMA_CONTRAST &&
            ClipThumbnailKit.isColorLight(ClipThumbnailKit.blendColors(bgPrimary, bgSecondary, 0.5f)) &&
            input.customization.backgroundStyle != ClipBackgroundStyle.ALBUM_BLUR

        val inkPrimary = if (input.customization.customPrimaryTextColor != null) {
            ClipThumbnailKit.ensureOpaqueText(input.customization.customPrimaryTextColor, lightBg)
        } else if (lightBg) {
            ClipThumbnailKit.ensureDarkInk(input.theme.highlightTextColor, input.theme.primaryTextColor)
        } else {
            ClipThumbnailKit.ensureLightInk(input.theme.highlightTextColor, 0xFFF8FAFC.toInt())
        }

        val inkSecondary = if (lightBg) {
            ClipThumbnailKit.blendColors(inkPrimary, bgSecondary, 0.30f)
        } else {
            ClipThumbnailKit.blendColors(inkPrimary, bgPrimary, 0.25f)
        }

        val accent = ClipThumbnailKit.ensureContrastAccent(rawAccent, bgPrimary, lightBg)

        return ThumbnailPosterSpec(
            style = resolvedStyle,
            bgPrimary = bgPrimary,
            bgSecondary = bgSecondary,
            accent = accent,
            inkPrimary = inkPrimary,
            inkSecondary = inkSecondary,
            isLightCanvas = lightBg,
            coverShape = ClipThumbnailThemeDecorator.coverShapeFor(frameStyle),
            coverFilter = ClipThumbnailThemeDecorator.coverFilterFor(frameStyle),
            motif = ClipThumbnailThemeDecorator.motifFor(frameStyle),
            ornament = ClipThumbnailThemeDecorator.cornerOrnamentFor(frameStyle),
            coverPalette = palette,
        )
    }

    private fun drawPromotionalBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
    ) {
        val bgBitmap = input.blurredCoverArt ?: input.coverArt
        if (input.customization.backgroundStyle == ClipBackgroundStyle.ALBUM_BLUR && bgBitmap != null && !bgBitmap.isRecycled) {
            ClipRenderPrimitives.drawBitmapCenterCrop(
                canvas,
                bgBitmap,
                RectF(0f, 0f, w, h),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
            )
            canvas.drawColor(Color.argb(170, 10, 12, 20))
        } else {
            canvas.drawRect(
                0f,
                0f,
                w,
                h,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f,
                        0f,
                        w,
                        h,
                        intArrayOf(spec.bgPrimary, spec.bgSecondary),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                },
            )
            if (bgBitmap != null && !bgBitmap.isRecycled && !spec.isLightCanvas) {
                val save = canvas.save()
                val washPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 48 }
                ClipRenderPrimitives.drawBitmapCenterCrop(canvas, bgBitmap, RectF(0f, 0f, w, h), washPaint)
                canvas.restoreToCount(save)
                canvas.drawRect(
                    0f,
                    0f,
                    w,
                    h,
                    Paint().apply {
                        shader = LinearGradient(
                            0f,
                            0f,
                            w,
                            0f,
                            intArrayOf((spec.bgPrimary and 0x00FFFFFF) or 0xCC000000.toInt(), (spec.bgSecondary and 0x00FFFFFF) or 0xB8000000.toInt()),
                            null,
                            Shader.TileMode.CLAMP,
                        )
                    },
                )
            }
        }

        // Art-directed lighting mood pass
        val lighting = input.customization.thumbnailLightingStyle
        val spotAlpha = when (lighting) {
            ClipThumbnailLightingStyle.STUDIO_GLOW -> if (spec.isLightCanvas) 0x26 else 0x58
            ClipThumbnailLightingStyle.DRAMATIC_NOIR -> if (spec.isLightCanvas) 0x1A else 0x3C
            ClipThumbnailLightingStyle.PRISM_FLARE -> if (spec.isLightCanvas) 0x34 else 0x72
            ClipThumbnailLightingStyle.CLEAN_EDITORIAL -> if (spec.isLightCanvas) 0x14 else 0x28
        }
        val spotColor = (spec.accent and 0x00FFFFFF) or (spotAlpha shl 24)
        canvas.drawCircle(
            w * 0.25f,
            h * 0.45f,
            w * (if (lighting == ClipThumbnailLightingStyle.DRAMATIC_NOIR) 0.40f else 0.52f),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.25f,
                    h * 0.45f,
                    w * (if (lighting == ClipThumbnailLightingStyle.DRAMATIC_NOIR) 0.40f else 0.52f),
                    intArrayOf(spotColor, 0x00000000),
                    floatArrayOf(0.04f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        val secondaryBase = if (lighting == ClipThumbnailLightingStyle.PRISM_FLARE) {
            spec.coverPalette.vibrant
        } else {
            spec.inkPrimary
        }
        val secondaryAlpha = when (lighting) {
            ClipThumbnailLightingStyle.PRISM_FLARE -> if (spec.isLightCanvas) 0x24 else 0x4E
            ClipThumbnailLightingStyle.STUDIO_GLOW -> if (spec.isLightCanvas) 0x12 else 0x22
            ClipThumbnailLightingStyle.DRAMATIC_NOIR -> 0x0C
            ClipThumbnailLightingStyle.CLEAN_EDITORIAL -> 0x10
        }
        val secondaryGlow = (secondaryBase and 0x00FFFFFF) or (secondaryAlpha shl 24)
        canvas.drawCircle(
            w * 0.88f,
            h * 0.16f,
            w * 0.44f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.88f,
                    h * 0.16f,
                    w * 0.44f,
                    intArrayOf(secondaryGlow, 0x00000000),
                    floatArrayOf(0.05f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        if (!spec.isLightCanvas && lighting != ClipThumbnailLightingStyle.CLEAN_EDITORIAL) {
            ClipDepth3dEffects.drawLightBeamCone(
                canvas = canvas,
                originX = w * 0.18f,
                originY = -h * 0.12f,
                targetX = w * 0.48f,
                targetY = h * 1.05f,
                halfSpreadPx = w * 0.32f,
                colorRgb = spec.accent,
                peakAlpha = when (lighting) {
                    ClipThumbnailLightingStyle.PRISM_FLARE -> 54
                    ClipThumbnailLightingStyle.DRAMATIC_NOIR -> 26
                    else -> 38
                },
            )
            ClipDepth3dEffects.drawCornerVignette(
                canvas,
                w,
                h,
                strengthAlpha = if (lighting == ClipThumbnailLightingStyle.DRAMATIC_NOIR) 138 else 98,
            )
        } else if (!spec.isLightCanvas) {
            ClipDepth3dEffects.drawCornerVignette(canvas, w, h, strengthAlpha = 46)
        }

        ClipThumbnailThemeDecorator.drawThemeMotifLayer(canvas, w, h, scale, input, spec)
    }

    private fun drawVinylDiscShowcase(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val marginX = 56f * scale
        val sleeveSize = h * 0.64f
        val sleeveLeft = marginX
        val sleeveTop = (h - sleeveSize) * 0.5f
        val sleeveRect = RectF(sleeveLeft, sleeveTop, sleeveLeft + sleeveSize, sleeveTop + sleeveSize)

        val discCx = sleeveRect.right - sleeveSize * 0.04f
        val discCy = sleeveRect.centerY()
        val discR = sleeveSize * 0.46f
        ClipThumbnailKit.drawVinylDiscGraphic(canvas, discCx, discCy, discR, scale, spec.accent)

        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = sleeveRect,
            cornerRadius = 18f * scale,
            borderColor = spec.accent,
            borderWidth = 3.2f * scale,
            shape = ClipCoverShape.ROUNDED_RECT,
            scale = scale,
            input = input,
            spec = spec,
            withPlayBadge = true,
        )

        val textLeft = discCx + discR + 40f * scale
        val textW = (w - marginX - textLeft).coerceAtLeast(220f * scale)
        var cursorY = 66f * scale

        cursorY = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cursorY, textW, scale, input, spec, typeface) + 18f * scale
        cursorY = ClipThumbnailKit.drawHookKickerBadge(canvas, textLeft, cursorY, textW, scale, input, spec, typeface) + 14f * scale
        cursorY = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cursorY, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 74f) + 12f * scale
        cursorY = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cursorY, textW, scale, input, spec, typeface) + 16f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cursorY, textW, scale, input, spec, typeface)

        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(textLeft, h - 74f * scale, textLeft + textW * 0.85f, h - 34f * scale),
            scale = scale,
            spec = spec,
            barCount = 22,
            alphaBoost = 190,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }

    private fun drawPosterTypographyHero(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val marginX = 56f * scale
        val titleText = input.title.ifBlank { "Metrolist Track" }.uppercase()

        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkPrimary
            alpha = 20
            textSize = 165f * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            letterSpacing = 0.04f
        }
        canvas.drawText(titleText, marginX - 10f * scale, h * 0.34f, wmPaint)
        canvas.drawText(titleText, marginX - 10f * scale, h * 0.78f, wmPaint)

        val coverSize = h * 0.65f
        val coverRect = RectF(w - marginX - coverSize, (h - coverSize) * 0.5f, w - marginX, (h + coverSize) * 0.5f)
        val pillarRect = RectF(coverRect.centerX() - 20f * scale, 0f, coverRect.right + 18f * scale, h)
        canvas.drawRect(pillarRect, Paint().apply { color = (spec.accent and 0x00FFFFFF) or 0x3A000000 })

        ClipDepth3dEffects.with3dTransform(
            canvas,
            pivotX = coverRect.centerX(),
            pivotY = coverRect.centerY(),
            rotYDeg = -6f,
            rotZDeg = -2.2f,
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

        val textW = (coverRect.left - marginX - 38f * scale).coerceAtLeast(240f * scale)
        var cursorY = 66f * scale
        cursorY = ClipThumbnailKit.drawChannelSignatureHeader(canvas, marginX, cursorY, textW, scale, input, spec, typeface) + 24f * scale
        cursorY = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cursorY, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 78f) + 16f * scale

        canvas.drawRoundRect(
            RectF(marginX, cursorY, marginX + min(140f * scale, textW * 0.36f), cursorY + 7f * scale),
            3.5f * scale,
            3.5f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent },
        )
        cursorY += 22f * scale
        cursorY = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cursorY, textW, scale, input, spec, typeface) + 22f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, marginX, cursorY, textW, scale, input, spec, typeface)
    }

    private fun drawObiSleeveEditorial(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val marginX = 52f * scale
        val sleeveSize = h * 0.72f
        val sleeveRight = w - marginX
        val sleeveLeft = sleeveRight - sleeveSize
        val sleeveTop = (h - sleeveSize) * 0.5f
        val sleeveRect = RectF(sleeveLeft, sleeveTop, sleeveRight, sleeveTop + sleeveSize)

        ClipDepth3dEffects.drawLayeredDropShadow(canvas, sleeveRect, 14f * scale, 10f * scale, 14f * scale, 0x88000000.toInt())
        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas = canvas,
            bitmap = input.coverArt,
            dst = sleeveRect,
            cornerRadius = 14f * scale,
            filter = spec.coverFilter,
            fallbackColor = (spec.accent and 0x00FFFFFF) or 0x66000000,
            borderColor = spec.inkPrimary,
            borderWidth = 2.4f * scale,
            shape = ClipCoverShape.ROUNDED_RECT,
        )

        val obiW = 78f * scale
        val obiRect = RectF(sleeveLeft - 18f * scale, sleeveTop - 10f * scale, sleeveLeft - 18f * scale + obiW, sleeveTop + sleeveSize + 10f * scale)
        canvas.drawRoundRect(obiRect, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent })
        val obiInk = if (ClipThumbnailKit.isColorLight(spec.accent)) 0xFF111827.toInt() else Color.WHITE
        canvas.save()
        canvas.rotate(-90f, obiRect.centerX(), obiRect.centerY())
        val obiText = "${ClipThumbnailKit.resolvedChannelLabel(input).uppercase()}  •  ${ClipThumbnailKit.formatDurationLabel(input.songDurationMs)}"
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(
                obiText,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 20f * scale
                    this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
                },
                obiRect.height() - 42f * scale,
            ),
            obiRect.centerX(),
            obiRect.centerY() + 7f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = obiInk
                textSize = 20f * scale
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.08f
                this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            },
        )
        canvas.restore()

        val textW = (obiRect.left - marginX - 34f * scale).coerceAtLeast(220f * scale)
        var cursorY = 68f * scale
        cursorY = ClipThumbnailKit.drawChannelSignatureHeader(canvas, marginX, cursorY, textW, scale, input, spec, typeface) + 24f * scale
        cursorY = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cursorY, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 66f) + 18f * scale
        cursorY = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cursorY, textW, scale, input, spec, typeface) + 22f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, marginX, cursorY, textW, scale, input, spec, typeface)

        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(marginX, h - 72f * scale, marginX + min(260f * scale, textW * 0.72f), h - 34f * scale),
            scale = scale,
            spec = spec,
            barCount = 16,
            alphaBoost = 190,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }

    private fun drawSpotlightHaloCenter(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val marginX = 56f * scale
        val coverSize = h * 0.64f
        val coverRect = RectF(marginX + 18f * scale, (h - coverSize) * 0.5f, marginX + 18f * scale + coverSize, (h + coverSize) * 0.5f)
        val cx = coverRect.centerX()
        val cy = coverRect.centerY()

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.accent
            style = Paint.Style.STROKE
        }
        canvas.drawCircle(cx, cy, coverSize * 0.60f, ringPaint.apply { alpha = 155; strokeWidth = 2.8f * scale })
        canvas.drawCircle(cx, cy, coverSize * 0.69f, ringPaint.apply { alpha = 75; strokeWidth = 1.6f * scale })

        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 24f * scale,
            borderColor = spec.accent,
            borderWidth = 3.5f * scale,
            shape = spec.coverShape,
            scale = scale,
            input = input,
            spec = spec,
            withPlayBadge = true,
        )

        val textLeft = coverRect.right + 54f * scale
        val textW = (w - marginX - textLeft).coerceAtLeast(240f * scale)
        var cursorY = 70f * scale
        cursorY = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cursorY, textW, scale, input, spec, typeface) + 24f * scale
        cursorY = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cursorY, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 74f) + 16f * scale
        cursorY = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cursorY, textW, scale, input, spec, typeface) + 24f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cursorY, textW, scale, input, spec, typeface)
    }

    private fun drawSwissGridPoster(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val m = 40f * scale
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkPrimary
            alpha = 185
            style = Paint.Style.STROKE
            strokeWidth = 2.4f * scale
        }
        val outer = RectF(m, m, w - m, h - m)
        canvas.drawRect(outer, gridPaint)

        val topBarH = 88f * scale
        val botBarH = 78f * scale
        val accentBlockW = 190f * scale
        canvas.drawRect(outer.left, outer.top, outer.left + accentBlockW, outer.top + topBarH, Paint().apply { color = spec.accent })
        canvas.drawLine(outer.left, outer.top + topBarH, outer.right, outer.top + topBarH, gridPaint)
        canvas.drawLine(outer.left, outer.bottom - botBarH, outer.right, outer.bottom - botBarH, gridPaint)
        canvas.drawLine(outer.left + accentBlockW, outer.top, outer.left + accentBlockW, outer.top + topBarH, gridPaint)

        val accentInk = if (ClipThumbnailKit.isColorLight(spec.accent)) 0xFF111827.toInt() else Color.WHITE
        canvas.drawText(
            "01",
            outer.left + 26f * scale,
            outer.top + topBarH - 22f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentInk
                textSize = 48f * scale
                this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            },
        )

        val topRightLabel = "${ClipThumbnailKit.formatModeTag(input)}  •  ${ClipThumbnailKit.formatDurationLabel(input.songDurationMs)}"
        canvas.drawText(
            topRightLabel,
            outer.right - 26f * scale,
            outer.top + topBarH * 0.56f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.inkPrimary
                textSize = 23f * scale
                letterSpacing = 0.08f
                textAlign = Paint.Align.RIGHT
                this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
            },
        )

        val midTop = outer.top + topBarH + 22f * scale
        val midBot = outer.bottom - botBarH - 22f * scale
        val coverSize = min(midBot - midTop, 420f * scale)
        val coverRect = RectF(outer.right - 26f * scale - coverSize, (midTop + midBot - coverSize) * 0.5f, outer.right - 26f * scale, (midTop + midBot + coverSize) * 0.5f)
        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas = canvas,
            bitmap = input.coverArt,
            dst = coverRect,
            cornerRadius = 10f * scale,
            filter = spec.coverFilter,
            fallbackColor = (spec.accent and 0x00FFFFFF) or 0x66000000,
            borderColor = spec.inkPrimary,
            borderWidth = 2.6f * scale,
            shape = ClipCoverShape.ROUNDED_RECT,
        )

        val textLeft = outer.left + 28f * scale
        val textW = (coverRect.left - textLeft - 32f * scale).coerceAtLeast(240f * scale)
        var cy = midTop + 14f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 66f) + 18f * scale
        ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface)

        ClipThumbnailKit.drawChannelSignatureHeader(
            canvas = canvas,
            leftX = outer.left + 24f * scale,
            topY = outer.bottom - botBarH + 14f * scale,
            maxW = outer.width() * 0.55f,
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
        )
        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(outer.right - 240f * scale, outer.bottom - botBarH + 18f * scale, outer.right - 26f * scale, outer.bottom - 18f * scale),
            scale = scale,
            spec = spec,
            barCount = 14,
            alphaBoost = 200,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }

    private fun drawArtDecoMarquee(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val m = 34f * scale
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.accent
            style = Paint.Style.STROKE
            strokeWidth = 3f * scale
        }
        canvas.drawRect(m, m, w - m, h - m, framePaint)
        canvas.drawRect(m + 10f * scale, m + 10f * scale, w - m - 10f * scale, h - m - 10f * scale, framePaint.apply { alpha = 140; strokeWidth = 1.5f * scale })

        val coverSize = h * 0.62f
        val coverRect = RectF(m + 48f * scale, (h - coverSize) * 0.5f, m + 48f * scale + coverSize, (h + coverSize) * 0.5f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, coverRect, 20f * scale, 8f * scale, 12f * scale, 0x99000000.toInt())
        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas = canvas,
            bitmap = input.coverArt,
            dst = coverRect,
            cornerRadius = 18f * scale,
            filter = spec.coverFilter,
            fallbackColor = (spec.accent and 0x00FFFFFF) or 0x66000000,
            borderColor = spec.accent,
            borderWidth = 3.6f * scale,
            shape = if (spec.coverShape == ClipCoverShape.ROUNDED_RECT) ClipCoverShape.DIAMOND else spec.coverShape,
        )

        val textLeft = coverRect.right + 48f * scale
        val textW = (w - m - 44f * scale - textLeft).coerceAtLeast(240f * scale)
        var cy = m + 44f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 26f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 66f) + 18f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)
    }

    private fun drawGlassAuroraCard(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val m = 48f * scale
        val card = RectF(m, m, w - m, h - m)
        val cardR = 34f * scale

        canvas.drawRoundRect(
            card,
            cardR,
            cardR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (spec.isLightCanvas) 0xAAFFFFFF.toInt() else 0x30FFFFFF
            },
        )
        canvas.drawRoundRect(
            card,
            cardR,
            cardR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    card.left,
                    card.top,
                    card.right,
                    card.bottom,
                    intArrayOf(0xCCFFFFFF.toInt(), 0x33FFFFFF, (spec.accent and 0x00FFFFFF) or 0x88000000.toInt()),
                    null,
                    Shader.TileMode.CLAMP,
                )
                style = Paint.Style.STROKE
                strokeWidth = 2.4f * scale
            },
        )

        val pad = 42f * scale
        val coverSize = card.height() - pad * 2f
        val coverRect = RectF(card.left + pad, card.top + pad, card.left + pad + coverSize, card.top + pad + coverSize)
        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 26f * scale,
            borderColor = 0xAAFFFFFF.toInt(),
            borderWidth = 2.4f * scale,
            shape = ClipCoverShape.ROUNDED_RECT,
            scale = scale,
            input = input,
            spec = spec,
            withPlayBadge = true,
        )

        val textLeft = coverRect.right + 44f * scale
        val textW = (card.right - pad - textLeft).coerceAtLeast(220f * scale)
        var cy = card.top + pad + 4f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 70f) + 16f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 22f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)
    }

    private fun drawCinemaWidescreenStage(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val barH = 40f * scale
        val barColor = if (spec.isLightCanvas) 0xFF111827.toInt() else 0xE605070C.toInt()
        canvas.drawRect(0f, 0f, w, barH, Paint().apply { color = barColor })
        canvas.drawRect(0f, h - barH, w, h, Paint().apply { color = barColor })
        val hairline = Paint().apply { color = spec.accent; alpha = 155; strokeWidth = 1.6f * scale }
        canvas.drawLine(0f, barH, w, barH, hairline)
        canvas.drawLine(0f, h - barH, w, h - barH, hairline)

        val barTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE2E8F0.toInt()
            textSize = 16f * scale
            letterSpacing = 0.14f
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
        }
        canvas.drawText(
            "${ClipThumbnailKit.formatModeTag(input)}  •  ${ClipThumbnailKit.formatDurationLabel(input.songDurationMs)}",
            46f * scale,
            barH * 0.64f,
            barTextPaint,
        )
        barTextPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(
            ClipThumbnailKit.resolvedChannelLabel(input).uppercase(),
            w - 46f * scale,
            h - barH * 0.36f,
            barTextPaint,
        )

        val marginX = 58f * scale
        val coverSize = h * 0.60f
        val coverRect = RectF(
            marginX + 12f * scale,
            (h - coverSize) * 0.5f,
            marginX + 12f * scale + coverSize,
            (h + coverSize) * 0.5f,
        )

        ClipDepth3dEffects.drawLightBeamCone(
            canvas = canvas,
            originX = coverRect.centerX() - 40f * scale,
            originY = barH,
            targetX = coverRect.centerX() + 30f * scale,
            targetY = h - barH,
            halfSpreadPx = coverSize * 0.68f,
            colorRgb = spec.accent,
            peakAlpha = 52,
        )
        ClipDepth3dEffects.with3dTransform(
            canvas,
            pivotX = coverRect.centerX(),
            pivotY = coverRect.centerY(),
            rotYDeg = 6f,
            rotZDeg = 1.6f,
        ) { c ->
            ClipThumbnailKit.drawThumbnailCoverWithHalo(
                canvas = c,
                coverRect = coverRect,
                cornerRadius = 20f * scale,
                borderColor = spec.accent,
                borderWidth = 3.2f * scale,
                shape = spec.coverShape,
                scale = scale,
                input = input,
                spec = spec,
                withPlayBadge = true,
            )
        }

        val textLeft = coverRect.right + 52f * scale
        val textW = (w - marginX - textLeft).coerceAtLeast(240f * scale)
        var cy = barH + 54f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 74f) + 16f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)
    }

    private fun drawNeonSplitPoster(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val splitTopX = w * 0.59f
        val splitBotX = w * 0.51f
        val slashPath = Path().apply {
            moveTo(splitTopX, 0f)
            lineTo(w, 0f)
            lineTo(w, h)
            lineTo(splitBotX, h)
            close()
        }
        canvas.drawPath(
            slashPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    splitTopX,
                    0f,
                    w,
                    h,
                    intArrayOf(
                        (spec.accent and 0x00FFFFFF) or 0x55000000,
                        (spec.accent and 0x00FFFFFF) or 0x26000000,
                    ),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )
        // Dual-pass crisp neon glow seam (zero CPU BlurMaskFilter)
        canvas.drawLine(
            splitTopX,
            0f,
            splitBotX,
            h,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (spec.accent and 0x00FFFFFF) or 0x52000000
                strokeWidth = 14f * scale
            },
        )
        canvas.drawLine(
            splitTopX,
            0f,
            splitBotX,
            h,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accent
                strokeWidth = 4.2f * scale
            },
        )

        val marginX = 52f * scale
        val coverSize = h * 0.66f
        val coverRect = RectF(
            w - marginX - coverSize,
            (h - coverSize) * 0.5f,
            w - marginX,
            (h + coverSize) * 0.5f,
        )
        ClipThumbnailKit.drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 22f * scale,
            borderColor = spec.accent,
            borderWidth = 3.6f * scale,
            shape = spec.coverShape,
            scale = scale,
            input = input,
            spec = spec,
            withPlayBadge = true,
        )

        val textW = (splitBotX - marginX - 24f * scale).coerceAtLeast(240f * scale)
        var cy = 62f * scale
        cy = ClipThumbnailKit.drawChannelSignatureHeader(canvas, marginX, cy, textW, scale, input, spec, typeface) + 18f * scale
        cy = ClipThumbnailKit.drawHookKickerBadge(canvas, marginX, cy, textW, scale, input, spec, typeface) + 14f * scale
        cy = ClipThumbnailKit.drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 76f) + 14f * scale
        cy = ClipThumbnailKit.drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, spec, typeface) + 18f * scale
        ClipThumbnailKit.drawDetailBadgesRow(canvas, marginX, cy, textW, scale, input, spec, typeface)

        ClipThumbnailThemeDecorator.drawThumbnailSpectrumStrip(
            canvas = canvas,
            rect = RectF(marginX, h - 68f * scale, marginX + min(270f * scale, textW * 0.78f), h - 30f * scale),
            scale = scale,
            spec = spec,
            barCount = 18,
            alphaBoost = 210,
            enabled = input.customization.thumbnailShowSpectrum,
        )
    }
}
