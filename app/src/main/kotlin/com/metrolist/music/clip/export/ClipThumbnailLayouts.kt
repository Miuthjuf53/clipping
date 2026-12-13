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
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.ClipThumbnailStyle
import com.metrolist.music.clip.render.ClipCoverFilter
import com.metrolist.music.clip.render.ClipCoverShape
import com.metrolist.music.clip.render.ClipDepth3dEffects
import com.metrolist.music.clip.render.ClipRenderPrimitives
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

internal enum class ThumbnailBackdropMotif {
    NONE,
    SWISS_GRID,
    SUNBURST_RAYS,
    HALFTONE_DOTS,
    NEON_HORIZON,
    STARLIGHT_AURORA,
    BOTANICAL_PAPER,
    FILM_GRAIN_STRIP,
}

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
)

internal object ClipThumbnailLayouts {

    fun drawThumbnailComposition(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        typeface: Typeface,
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
        }
    }

    fun resolvePosterSpec(input: ClipRenderInput): ThumbnailPosterSpec {
        val frameStyle = input.theme.frameStyle
        val requestedStyle = input.customization.thumbnailStyle
        val resolvedStyle = if (requestedStyle != ClipThumbnailStyle.AUTO) {
            requestedStyle
        } else {
            defaultThumbnailStyleFor(frameStyle, input.theme.mood)
        }

        val bgPrimary = input.effectiveBgPrimary
        val bgSecondary = input.effectiveBgSecondary
        val rawAccent = input.effectiveAccentColor
        val lightBg = isColorLight(blendColors(bgPrimary, bgSecondary, 0.5f)) &&
            input.customization.backgroundStyle != ClipBackgroundStyle.ALBUM_BLUR

        val inkPrimary = if (input.customization.customPrimaryTextColor != null) {
            ensureOpaqueText(input.customization.customPrimaryTextColor, lightBg)
        } else if (lightBg) {
            ensureDarkInk(input.theme.highlightTextColor, input.theme.primaryTextColor)
        } else {
            ensureLightInk(input.theme.highlightTextColor, 0xFFF8FAFC.toInt())
        }

        val inkSecondary = if (lightBg) {
            blendColors(inkPrimary, bgSecondary, 0.30f)
        } else {
            blendColors(inkPrimary, bgPrimary, 0.25f)
        }

        val accent = ensureContrastAccent(rawAccent, bgPrimary, lightBg)

        val coverShape = when (frameStyle) {
            ClipFrameStyle.VINYL_TURNTABLE, ClipFrameStyle.HOLOGRAPHIC_CD,
            ClipFrameStyle.AURORA_BOREALIS, ClipFrameStyle.SOLAR_ECLIPSE,
            ClipFrameStyle.DISCO_MIRROR_BALL, ClipFrameStyle.MOONLIT_TIDEPOOL,
            ClipFrameStyle.SOLAR_HALO_CORONA -> ClipCoverShape.CIRCLE
            ClipFrameStyle.LOVE_LETTER_WAX, ClipFrameStyle.ROSE_PETAL_VELVET,
            ClipFrameStyle.BROKEN_NEON_HEART -> ClipCoverShape.HEART
            ClipFrameStyle.BOTANICAL_HERBARIUM, ClipFrameStyle.STAINED_GLASS,
            ClipFrameStyle.GOLDEN_HOUR_DREAM, ClipFrameStyle.LANTERN_RIVER_NIGHT -> ClipCoverShape.ARCH
            ClipFrameStyle.ART_DECO_GOLD, ClipFrameStyle.RISOGRAPH_DUOTONE,
            ClipFrameStyle.KALEIDOSCOPE_PRISM, ClipFrameStyle.PRISM_CAUSTIC_GLASS -> ClipCoverShape.DIAMOND
            ClipFrameStyle.AMBER_LASER_GRID, ClipFrameStyle.CYBER_HEX_SWARM -> ClipCoverShape.HEXAGON
            ClipFrameStyle.POLAROID_WALL, ClipFrameStyle.UKIYO_WOODBLOCK,
            ClipFrameStyle.PUNK_ZINE_RANSOM -> ClipCoverShape.STAMP
            else -> ClipCoverShape.ROUNDED_RECT
        }

        val coverFilter = when (frameStyle) {
            ClipFrameStyle.FILM_NOIR -> ClipCoverFilter.NOIR_HIGH_CONTRAST
            ClipFrameStyle.VINTAGE_FILM, ClipFrameStyle.BOTANICAL_HERBARIUM,
            ClipFrameStyle.UKIYO_WOODBLOCK -> ClipCoverFilter.SEPIA_WARM
            ClipFrameStyle.BLUEPRINT -> ClipCoverFilter.CYAN_BLUEPRINT
            ClipFrameStyle.FM_BROADCAST_DECK -> ClipCoverFilter.AMBER_PHOSPHOR
            ClipFrameStyle.THERMAL_INFRARED -> ClipCoverFilter.THERMAL_HEAT
            ClipFrameStyle.NEWSPAPER -> ClipCoverFilter.NEWSPAPER_HALFTONE
            else -> ClipCoverFilter.NONE
        }

        val motif = when (frameStyle) {
            ClipFrameStyle.SWISS_BRUTALIST, ClipFrameStyle.KINETIC_MONO_BLOCK,
            ClipFrameStyle.BLUEPRINT, ClipFrameStyle.ANIME_MECHA_HUD -> ThumbnailBackdropMotif.SWISS_GRID
            ClipFrameStyle.ART_DECO_GOLD, ClipFrameStyle.GOLDEN_HOUR_DREAM,
            ClipFrameStyle.SOLAR_ECLIPSE, ClipFrameStyle.CANDLELIGHT_DINNER,
            ClipFrameStyle.SOLAR_HALO_CORONA, ClipFrameStyle.VELVET_STAGE_SPOTLIGHT -> ThumbnailBackdropMotif.SUNBURST_RAYS
            ClipFrameStyle.RISOGRAPH_DUOTONE, ClipFrameStyle.COMIC_POP,
            ClipFrameStyle.MANGA_SPEED_PANEL, ClipFrameStyle.PUNK_ZINE_RANSOM -> ThumbnailBackdropMotif.HALFTONE_DOTS
            ClipFrameStyle.NEON_SYNTHWAVE, ClipFrameStyle.CYBER_BILLBOARD_TOKYO,
            ClipFrameStyle.VAPORWAVE, ClipFrameStyle.DISCO_MIRROR_BALL,
            ClipFrameStyle.CAR_DASHBOARD_NIGHT, ClipFrameStyle.NEON_RAIN_PUDDLE,
            ClipFrameStyle.AMBER_LASER_GRID -> ThumbnailBackdropMotif.NEON_HORIZON
            ClipFrameStyle.GALAXY_NEBULA, ClipFrameStyle.AURORA_BOREALIS,
            ClipFrameStyle.STARLIGHT_SERENADE, ClipFrameStyle.BIOLUMINESCENT_ABYSS,
            ClipFrameStyle.LANTERN_RIVER_NIGHT, ClipFrameStyle.MOONLIT_TIDEPOOL,
            ClipFrameStyle.OPAL_AURORA_PEARL, ClipFrameStyle.PRISM_CAUSTIC_GLASS -> ThumbnailBackdropMotif.STARLIGHT_AURORA
            ClipFrameStyle.BOTANICAL_HERBARIUM, ClipFrameStyle.UKIYO_WOODBLOCK,
            ClipFrameStyle.TYPEWRITER_PAPER, ClipFrameStyle.NEWSPAPER,
            ClipFrameStyle.WATERCOLOR_WASH -> ThumbnailBackdropMotif.BOTANICAL_PAPER
            ClipFrameStyle.VINTAGE_FILM, ClipFrameStyle.FILM_NOIR,
            ClipFrameStyle.VHS_CAMCORDER -> ThumbnailBackdropMotif.FILM_GRAIN_STRIP
            else -> ThumbnailBackdropMotif.NONE
        }

        return ThumbnailPosterSpec(
            style = resolvedStyle,
            bgPrimary = bgPrimary,
            bgSecondary = bgSecondary,
            accent = accent,
            inkPrimary = inkPrimary,
            inkSecondary = inkSecondary,
            isLightCanvas = lightBg,
            coverShape = coverShape,
            coverFilter = coverFilter,
            motif = motif,
        )
    }

    private fun defaultThumbnailStyleFor(
        frameStyle: ClipFrameStyle,
        mood: ClipThemeMood,
    ): ClipThumbnailStyle = when (frameStyle) {
        ClipFrameStyle.VINYL_TURNTABLE, ClipFrameStyle.CASSETTE_TAPE,
        ClipFrameStyle.FM_BROADCAST_DECK, ClipFrameStyle.RETRO_RADIO,
        ClipFrameStyle.MP3_CLICK_WHEEL, ClipFrameStyle.HOLOGRAPHIC_CD,
        ClipFrameStyle.CHALKBOARD_CAFE -> ClipThumbnailStyle.VINYL_DISC_SHOWCASE

        ClipFrameStyle.SWISS_BRUTALIST, ClipFrameStyle.KINETIC_MONO_BLOCK,
        ClipFrameStyle.BLUEPRINT, ClipFrameStyle.TERMINAL_HACKER,
        ClipFrameStyle.MATRIX_MAINFRAME, ClipFrameStyle.SPLIT_FLAP,
        ClipFrameStyle.NEWSPAPER, ClipFrameStyle.RECEIPT_THERMAL -> ClipThumbnailStyle.SWISS_GRID_POSTER

        ClipFrameStyle.ART_DECO_GOLD, ClipFrameStyle.CANDLELIGHT_DINNER,
        ClipFrameStyle.LOVE_LETTER_WAX, ClipFrameStyle.TAROT_MYSTIC,
        ClipFrameStyle.STAINED_GLASS, ClipFrameStyle.VINTAGE_FILM -> ClipThumbnailStyle.ART_DECO_MARQUEE

        ClipFrameStyle.UKIYO_WOODBLOCK, ClipFrameStyle.BOTANICAL_HERBARIUM,
        ClipFrameStyle.POLAROID_WALL, ClipFrameStyle.MANGA_SPEED_PANEL,
        ClipFrameStyle.CYBER_BILLBOARD_TOKYO, ClipFrameStyle.TYPEWRITER_PAPER,
        ClipFrameStyle.ORIGAMI_FOLDED -> ClipThumbnailStyle.OBI_SLEEVE_EDITORIAL

        ClipFrameStyle.FROSTED_GLASS_PRISM, ClipFrameStyle.CHAT_APP,
        ClipFrameStyle.MINIMAL_CLEAN, ClipFrameStyle.AURORA_BOREALIS,
        ClipFrameStyle.CHERRY_BLOSSOM_SPRING, ClipFrameStyle.WATERCOLOR_WASH,
        ClipFrameStyle.OPAL_AURORA_PEARL, ClipFrameStyle.PRISM_CAUSTIC_GLASS -> ClipThumbnailStyle.GLASS_AURORA_CARD

        ClipFrameStyle.RISOGRAPH_DUOTONE, ClipFrameStyle.COMIC_POP,
        ClipFrameStyle.PUNK_ZINE_RANSOM, ClipFrameStyle.GLITCH_DATAMOSH,
        ClipFrameStyle.NEON_BAR_SIGN, ClipFrameStyle.KARAOKE_BAR,
        ClipFrameStyle.RETRO_ARCADE -> ClipThumbnailStyle.POSTER_TYPOGRAPHY_HERO

        ClipFrameStyle.CINEMATIC_CITY, ClipFrameStyle.MOVIE_SUBTITLE,
        ClipFrameStyle.CAR_DASHBOARD_NIGHT, ClipFrameStyle.SOLAR_ECLIPSE,
        ClipFrameStyle.GALAXY_NEBULA, ClipFrameStyle.FIREWATCH_TOPO,
        ClipFrameStyle.VELVET_STAGE_SPOTLIGHT, ClipFrameStyle.LANTERN_RIVER_NIGHT,
        ClipFrameStyle.MOONLIT_TIDEPOOL -> ClipThumbnailStyle.CINEMA_WIDESCREEN_STAGE

        ClipFrameStyle.NEON_SYNTHWAVE, ClipFrameStyle.VAPORWAVE,
        ClipFrameStyle.THERMAL_INFRARED, ClipFrameStyle.BROKEN_NEON_HEART,
        ClipFrameStyle.CYBER_HEX_SWARM, ClipFrameStyle.DISCO_MIRROR_BALL,
        ClipFrameStyle.NEON_RAIN_PUDDLE, ClipFrameStyle.AMBER_LASER_GRID -> ClipThumbnailStyle.NEON_SPLIT_POSTER

        ClipFrameStyle.SOLAR_HALO_CORONA -> ClipThumbnailStyle.SPOTLIGHT_HALO_CENTER

        else -> when (mood) {
            ClipThemeMood.ROMANTIC -> ClipThumbnailStyle.ART_DECO_MARQUEE
            ClipThemeMood.SAD -> ClipThumbnailStyle.CINEMA_WIDESCREEN_STAGE
            ClipThemeMood.CHILL -> ClipThumbnailStyle.GLASS_AURORA_CARD
            ClipThemeMood.HYPE -> ClipThumbnailStyle.NEON_SPLIT_POSTER
            ClipThemeMood.RETRO -> ClipThumbnailStyle.VINYL_DISC_SHOWCASE
            ClipThemeMood.WILD, ClipThemeMood.ALL -> ClipThumbnailStyle.SPOTLIGHT_HALO_CENTER
        }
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
            // Blend a subtle album-cover atmospheric wash into the poster corner if cover exists
            if (bgBitmap != null && !bgBitmap.isRecycled && !spec.isLightCanvas) {
                val save = canvas.save()
                val washPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 42 }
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

        // Dual-tone studio atmospheric lighting: primary hero glow + secondary counter-rim glow
        val spotColor = (spec.accent and 0x00FFFFFF) or (if (spec.isLightCanvas) 0x26000000 else 0x52000000)
        canvas.drawCircle(
            w * 0.25f,
            h * 0.45f,
            w * 0.50f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.25f,
                    h * 0.45f,
                    w * 0.50f,
                    intArrayOf(spotColor, 0x00000000),
                    floatArrayOf(0.04f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        val secondaryGlow = (spec.inkPrimary and 0x00FFFFFF) or (if (spec.isLightCanvas) 0x10000000 else 0x1E000000)
        canvas.drawCircle(
            w * 0.88f,
            h * 0.16f,
            w * 0.42f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.88f,
                    h * 0.16f,
                    w * 0.42f,
                    intArrayOf(secondaryGlow, 0x00000000),
                    floatArrayOf(0.05f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        if (!spec.isLightCanvas) {
            ClipDepth3dEffects.drawLightBeamCone(
                canvas = canvas,
                originX = w * 0.18f,
                originY = -h * 0.12f,
                targetX = w * 0.48f,
                targetY = h * 1.05f,
                halfSpreadPx = w * 0.32f,
                colorRgb = spec.accent,
                peakAlpha = 34,
            )
            ClipDepth3dEffects.drawCornerVignette(canvas, w, h, strengthAlpha = 95)
        }

        when (spec.motif) {
            ThumbnailBackdropMotif.SWISS_GRID -> {
                val gp = Paint().apply { color = spec.inkPrimary; alpha = 28; strokeWidth = 1.4f * scale }
                for (i in 1..5) {
                    val x = w * (i / 6f)
                    canvas.drawLine(x, 0f, x, h, gp)
                }
                for (j in 1..3) {
                    val y = h * (j / 4f)
                    canvas.drawLine(0f, y, w, y, gp)
                }
            }
            ThumbnailBackdropMotif.SUNBURST_RAYS -> {
                val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent; alpha = 28; strokeWidth = 2.2f * scale }
                val cx = w * 0.28f
                val cy = h * 0.50f
                val r = w * 0.9f
                for (i in 0 until 18) {
                    val a = i * (PI / 9.0)
                    canvas.drawLine(cx, cy, cx + (cos(a) * r).toFloat(), cy + (sin(a) * r).toFloat(), rp)
                }
            }
            ThumbnailBackdropMotif.HALFTONE_DOTS -> {
                val dp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent; alpha = 32 }
                val step = 36f * scale
                var y = step
                while (y < h) {
                    var x = step
                    while (x < w) {
                        canvas.drawCircle(x, y, 3.2f * scale, dp)
                        x += step
                    }
                    y += step
                }
            }
            ThumbnailBackdropMotif.NEON_HORIZON -> {
                val gp = Paint().apply { color = spec.accent; alpha = 44; strokeWidth = 1.8f * scale }
                val hy = h * 0.66f
                canvas.drawLine(0f, hy, w, hy, gp)
                for (i in 1..4) {
                    val y = hy + i * i * 16f * scale
                    if (y < h) canvas.drawLine(0f, y, w, y, gp)
                }
            }
            ThumbnailBackdropMotif.STARLIGHT_AURORA -> {
                val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                for (i in 0 until 36) {
                    val sx = ((i * 199 + 47) % w.toInt()).toFloat()
                    val sy = ((i * 113 + 29) % h.toInt()).toFloat()
                    sp.alpha = 70 + (i % 5) * 32
                    canvas.drawCircle(sx, sy, (1.4f + (i % 3) * 0.9f) * scale, sp)
                }
            }
            ThumbnailBackdropMotif.BOTANICAL_PAPER -> {
                val pp = Paint().apply { color = spec.inkPrimary; alpha = 18; strokeWidth = 1.1f * scale }
                var y = 26f * scale
                while (y < h) {
                    canvas.drawLine(0f, y, w, y, pp)
                    y += 38f * scale
                }
            }
            ThumbnailBackdropMotif.FILM_GRAIN_STRIP -> {
                val sp = Paint().apply { color = Color.BLACK; alpha = 95 }
                canvas.drawRect(0f, 0f, w, 28f * scale, sp)
                canvas.drawRect(0f, h - 28f * scale, w, h, sp)
                val perf = Paint().apply { color = 0x55FFFFFF }
                var x = 22f * scale
                while (x < w - 22f * scale) {
                    canvas.drawRoundRect(RectF(x, 7f * scale, x + 16f * scale, 21f * scale), 3f * scale, 3f * scale, perf)
                    canvas.drawRoundRect(RectF(x, h - 21f * scale, x + 16f * scale, h - 7f * scale), 3f * scale, 3f * scale, perf)
                    x += 44f * scale
                }
            }
            ThumbnailBackdropMotif.NONE -> {
                // Tasteful diagonal architectural lines & subtle bottom audio spectrum motif
                val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = spec.accent
                    alpha = if (spec.isLightCanvas) 24 else 34
                    strokeWidth = 1.8f * scale
                }
                canvas.drawLine(w * 0.62f, 0f, w * 0.94f, h, lineP)
                canvas.drawLine(w * 0.66f, 0f, w * 0.98f, h, lineP)
                val barP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = spec.accent
                    alpha = if (spec.isLightCanvas) 28 else 42
                }
                val barCount = 14
                val barW = 6f * scale
                val gap = 7f * scale
                val startX = w - 42f * scale - barCount * (barW + gap)
                for (b in 0 until barCount) {
                    val bh = (12f + ((b * 17 + 9) % 28)) * scale
                    val bx = startX + b * (barW + gap)
                    canvas.drawRoundRect(RectF(bx, h - 26f * scale - bh, bx + barW, h - 26f * scale), 3f * scale, 3f * scale, barP)
                }
            }
        }
    }

    /**
     * 1. VINYL_DISC_SHOWCASE: Iconic music-channel LP sleeve + peeking grooved disc + crisp editorial info block.
     */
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

        // Peeking vinyl disc on right edge of sleeve
        val discCx = sleeveRect.right - sleeveSize * 0.04f
        val discCy = sleeveRect.centerY()
        val discR = sleeveSize * 0.46f
        drawVinylDiscGraphic(canvas, discCx, discCy, discR, scale, spec.accent)

        // Foreground square sleeve cover with ambient rim halo & glass sheen
        drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = sleeveRect,
            cornerRadius = 18f * scale,
            borderColor = spec.accent,
            borderWidth = 3.2f * scale,
            shape = ClipCoverShape.ROUNDED_RECT,
            scale = scale,
            input = input,
            spec = spec,
        )

        // Right column: Channel pill -> Massive Title -> Artist + Album -> Format & Duration pills
        val textLeft = discCx + discR + 40f * scale
        val textRight = w - marginX
        val textW = (textRight - textLeft).coerceAtLeast(220f * scale)
        var cursorY = 72f * scale

        cursorY = drawChannelSignatureHeader(canvas, textLeft, cursorY, textW, scale, input, spec, typeface) + 24f * scale
        cursorY = drawHeadlineTitleBlock(canvas, textLeft, cursorY, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 74f) + 16f * scale
        cursorY = drawArtistAndAlbumBlock(canvas, textLeft, cursorY, textW, scale, input, spec, typeface) + 26f * scale
        drawDetailBadgesRow(canvas, textLeft, cursorY, textW, scale, input, spec, typeface)
    }

    /**
     * 2. POSTER_TYPOGRAPHY_HERO: Giant translucent watermark title behind, crisp stacked headline left, hero cover right.
     */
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

        // Oversized subtle background watermark title
        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkPrimary
            alpha = 20
            textSize = 165f * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            letterSpacing = 0.04f
        }
        canvas.drawText(titleText, marginX - 10f * scale, h * 0.34f, wmPaint)
        canvas.drawText(titleText, marginX - 10f * scale, h * 0.78f, wmPaint)

        // Right hero cover with accent pillar behind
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
            drawThumbnailCoverWithHalo(
                canvas = c,
                coverRect = coverRect,
                cornerRadius = 22f * scale,
                borderColor = spec.accent,
                borderWidth = 3.8f * scale,
                shape = spec.coverShape,
                scale = scale,
                input = input,
                spec = spec,
            )
        }

        // Left typography stack
        val textW = (coverRect.left - marginX - 38f * scale).coerceAtLeast(240f * scale)
        var cursorY = 70f * scale
        cursorY = drawChannelSignatureHeader(canvas, marginX, cursorY, textW, scale, input, spec, typeface) + 26f * scale
        cursorY = drawHeadlineTitleBlock(canvas, marginX, cursorY, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 78f) + 16f * scale

        // Thick graphic accent bar
        canvas.drawRoundRect(
            RectF(marginX, cursorY, marginX + min(140f * scale, textW * 0.36f), cursorY + 7f * scale),
            3.5f * scale,
            3.5f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent },
        )
        cursorY += 24f * scale
        cursorY = drawArtistAndAlbumBlock(canvas, marginX, cursorY, textW, scale, input, spec, typeface) + 26f * scale
        drawDetailBadgesRow(canvas, marginX, cursorY, textW, scale, input, spec, typeface)
    }

    /**
     * 3. OBI_SLEEVE_EDITORIAL: Japanese LP OBI strip wrapped around large right album sleeve + bold left typography.
     */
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

        // Authentic OBI Sash wrapping left edge of cover sleeve
        val obiW = 78f * scale
        val obiRect = RectF(sleeveLeft - 18f * scale, sleeveTop - 10f * scale, sleeveLeft - 18f * scale + obiW, sleeveTop + sleeveSize + 10f * scale)
        canvas.drawRoundRect(obiRect, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.accent
        })
        // Channel stamp + duration vertically along OBI sash
        val obiInk = if (isColorLight(spec.accent)) 0xFF111827.toInt() else Color.WHITE
        canvas.save()
        canvas.rotate(-90f, obiRect.centerX(), obiRect.centerY())
        val obiText = "${resolvedChannelLabel(input).uppercase()}  •  ${formatDurationLabel(input.songDurationMs)}"
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(
                obiText,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 20f * scale
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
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
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
            },
        )
        canvas.restore()

        // Editorial left column
        val textW = (obiRect.left - marginX - 34f * scale).coerceAtLeast(220f * scale)
        var cursorY = 76f * scale
        cursorY = drawChannelSignatureHeader(canvas, marginX, cursorY, textW, scale, input, spec, typeface) + 26f * scale
        cursorY = drawHeadlineTitleBlock(canvas, marginX, cursorY, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 66f) + 20f * scale
        cursorY = drawArtistAndAlbumBlock(canvas, marginX, cursorY, textW, scale, input, spec, typeface) + 26f * scale
        drawDetailBadgesRow(canvas, marginX, cursorY, textW, scale, input, spec, typeface)
    }

    /**
     * 4. SPOTLIGHT_HALO_CENTER: Dramatic glowing orbital halo behind cover art + bold studio title banner.
     */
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

        // Orbital halo rings behind cover
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.accent
            style = Paint.Style.STROKE
        }
        canvas.drawCircle(cx, cy, coverSize * 0.60f, ringPaint.apply { alpha = 150; strokeWidth = 2.6f * scale })
        canvas.drawCircle(cx, cy, coverSize * 0.69f, ringPaint.apply { alpha = 70; strokeWidth = 1.5f * scale })

        drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 24f * scale,
            borderColor = spec.accent,
            borderWidth = 3.5f * scale,
            shape = spec.coverShape,
            scale = scale,
            input = input,
            spec = spec,
        )

        val textLeft = coverRect.right + 54f * scale
        val textW = (w - marginX - textLeft).coerceAtLeast(240f * scale)
        var cursorY = 72f * scale
        cursorY = drawChannelSignatureHeader(canvas, textLeft, cursorY, textW, scale, input, spec, typeface) + 24f * scale
        cursorY = drawHeadlineTitleBlock(canvas, textLeft, cursorY, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 74f) + 16f * scale
        cursorY = drawArtistAndAlbumBlock(canvas, textLeft, cursorY, textW, scale, input, spec, typeface) + 26f * scale
        drawDetailBadgesRow(canvas, textLeft, cursorY, textW, scale, input, spec, typeface)
    }

    /**
     * 5. SWISS_GRID_POSTER: Architectural grid layout with bold catalog index numeral, headline, & bottom rule bar.
     */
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
        val botBarH = 74f * scale
        val accentBlockW = 190f * scale
        canvas.drawRect(outer.left, outer.top, outer.left + accentBlockW, outer.top + topBarH, Paint().apply { color = spec.accent })
        canvas.drawLine(outer.left, outer.top + topBarH, outer.right, outer.top + topBarH, gridPaint)
        canvas.drawLine(outer.left, outer.bottom - botBarH, outer.right, outer.bottom - botBarH, gridPaint)
        canvas.drawLine(outer.left + accentBlockW, outer.top, outer.left + accentBlockW, outer.top + topBarH, gridPaint)

        val accentInk = if (isColorLight(spec.accent)) 0xFF111827.toInt() else Color.WHITE
        canvas.drawText(
            "01",
            outer.left + 26f * scale,
            outer.top + topBarH - 22f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentInk
                textSize = 48f * scale
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
            },
        )

        // Format badge & duration in top-right cell
        val topRightLabel = "${formatModeTag(input)}  •  ${formatDurationLabel(input.songDurationMs)}"
        canvas.drawText(
            topRightLabel,
            outer.right - 26f * scale,
            outer.top + topBarH * 0.56f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.inkPrimary
                textSize = 23f * scale
                letterSpacing = 0.08f
                textAlign = Paint.Align.RIGHT
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
            },
        )

        // Middle split: Left big editorial title + artist/album; Right crisp cover art tile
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
        var cy = midTop + 18f * scale
        cy = drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 66f) + 18f * scale
        drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface)

        // Bottom strip showcases Channel Name cleanly
        drawChannelSignatureHeader(
            canvas = canvas,
            leftX = outer.left + 24f * scale,
            topY = outer.bottom - botBarH + 13f * scale,
            maxW = outer.width() - 48f * scale,
            scale = scale,
            input = input,
            spec = spec,
            typeface = typeface,
        )
    }

    /**
     * 6. ART_DECO_MARQUEE: Stepped gilded border, diamond-framed cover art, serif marquee title & channel signature.
     */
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
        var cy = m + 46f * scale
        cy = drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 26f * scale
        cy = drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 66f) + 18f * scale
        cy = drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 26f * scale
        drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)
    }

    /**
     * 7. GLASS_AURORA_CARD: Luminous spatial glass card with 1px specular border, clean rounded art & crisp typography.
     */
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
        drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 26f * scale,
            borderColor = 0xAAFFFFFF.toInt(),
            borderWidth = 2.4f * scale,
            shape = ClipCoverShape.ROUNDED_RECT,
            scale = scale,
            input = input,
            spec = spec,
        )

        val textLeft = coverRect.right + 44f * scale
        val textW = (card.right - pad - textLeft).coerceAtLeast(220f * scale)
        var cy = card.top + pad + 4f * scale
        cy = drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        cy = drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 70f) + 16f * scale
        cy = drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)
    }

    /**
     * 8. CINEMA_WIDESCREEN_STAGE: Theatrical letterbox bars, volumetric stage cone, 3D tilted hero cover, & bold marquee stack.
     */
    private fun drawCinemaWidescreenStage(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        val barH = 38f * scale
        val barColor = if (spec.isLightCanvas) 0xFF111827.toInt() else 0xE605070C.toInt()
        canvas.drawRect(0f, 0f, w, barH, Paint().apply { color = barColor })
        canvas.drawRect(0f, h - barH, w, h, Paint().apply { color = barColor })
        val hairline = Paint().apply { color = spec.accent; alpha = 150; strokeWidth = 1.6f * scale }
        canvas.drawLine(0f, barH, w, barH, hairline)
        canvas.drawLine(0f, h - barH, w, h - barH, hairline)

        val barTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE2E8F0.toInt()
            textSize = 16f * scale
            letterSpacing = 0.14f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        canvas.drawText(
            "${formatModeTag(input)}  •  ${formatDurationLabel(input.songDurationMs)}",
            46f * scale,
            barH * 0.64f,
            barTextPaint,
        )
        barTextPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(
            resolvedChannelLabel(input).uppercase(),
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
            drawThumbnailCoverWithHalo(
                canvas = c,
                coverRect = coverRect,
                cornerRadius = 20f * scale,
                borderColor = spec.accent,
                borderWidth = 3.2f * scale,
                shape = spec.coverShape,
                scale = scale,
                input = input,
                spec = spec,
            )
        }

        val textLeft = coverRect.right + 52f * scale
        val textW = (w - marginX - textLeft).coerceAtLeast(240f * scale)
        var cy = barH + 54f * scale
        cy = drawChannelSignatureHeader(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        cy = drawHeadlineTitleBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 74f) + 16f * scale
        cy = drawArtistAndAlbumBlock(canvas, textLeft, cy, textW, scale, input, spec, typeface) + 24f * scale
        drawDetailBadgesRow(canvas, textLeft, cy, textW, scale, input, spec, typeface)
    }

    /**
     * 9. NEON_SPLIT_POSTER: High-impact diagonal split two-tone poster with glowing slash & oversized right artwork.
     */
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
        canvas.drawLine(
            splitTopX,
            0f,
            splitBotX,
            h,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accent
                strokeWidth = 4.2f * scale
                setShadowLayer(14f * scale, 0f, 0f, spec.accent)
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
        drawThumbnailCoverWithHalo(
            canvas = canvas,
            coverRect = coverRect,
            cornerRadius = 22f * scale,
            borderColor = spec.accent,
            borderWidth = 3.6f * scale,
            shape = spec.coverShape,
            scale = scale,
            input = input,
            spec = spec,
        )

        val textW = (splitBotX - marginX - 24f * scale).coerceAtLeast(240f * scale)
        var cy = 72f * scale
        cy = drawChannelSignatureHeader(canvas, marginX, cy, textW, scale, input, spec, typeface) + 26f * scale
        cy = drawHeadlineTitleBlock(canvas, marginX, cy, textW, scale, input, spec, typeface, maxLines = 2, startSizeSp = 76f) + 18f * scale
        cy = drawArtistAndAlbumBlock(canvas, marginX, cy, textW, scale, input, spec, typeface) + 26f * scale
        drawDetailBadgesRow(canvas, marginX, cy, textW, scale, input, spec, typeface)
    }

    private fun drawThumbnailCoverWithHalo(
        canvas: Canvas,
        coverRect: RectF,
        cornerRadius: Float,
        borderColor: Int,
        borderWidth: Float,
        shape: ClipCoverShape,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
    ) {
        val haloRadius = coverRect.width() * 0.72f
        val haloRgb = spec.accent and 0x00FFFFFF
        canvas.drawCircle(
            coverRect.centerX(),
            coverRect.centerY(),
            haloRadius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    coverRect.centerX(),
                    coverRect.centerY(),
                    haloRadius,
                    intArrayOf((haloRgb) or 0x58000000, (haloRgb) or 0x16000000, 0x00000000),
                    floatArrayOf(0.25f, 0.68f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, coverRect, cornerRadius, 8f * scale, 14f * scale, 0x99000000.toInt())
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
                alpha = 34,
            )
        }
    }

    private fun drawChannelSignatureHeader(
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        maxW: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ): Float {
        val pillH = 48f * scale
        val cy = topY + pillH * 0.5f
        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        val channelLabel = resolvedChannelLabel(input)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkPrimary
            textSize = 24f * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            letterSpacing = 0.03f
        }
        val logoW = if (logo != null) 34f * scale else 26f * scale
        val gap = 12f * scale
        val padX = 16f * scale
        val availTextW = (maxW - padX * 2f - logoW - gap).coerceAtLeast(40f * scale)
        val drawn = ClipRenderPrimitives.ellipsizeText(channelLabel, textPaint, availTextW)
        val pillW = min(maxW, padX * 2f + logoW + gap + textPaint.measureText(drawn))
        val pillRect = RectF(leftX, topY, leftX + pillW, topY + pillH)

        val pillShadowRect = RectF(pillRect.left, pillRect.top + 3f * scale, pillRect.right, pillRect.bottom + 3f * scale)
        canvas.drawRoundRect(
            pillShadowRect,
            pillH * 0.5f,
            pillH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33000000 },
        )
        canvas.drawRoundRect(
            pillRect,
            pillH * 0.5f,
            pillH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (spec.isLightCanvas) 0x1E000000 else 0x64000000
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
            // Crisp YouTube play badge icon beside channel name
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

    private fun drawHeadlineTitleBlock(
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
    ): Float {
        val rawTitle = input.title.ifBlank { "Metrolist Track" }
        var sizePx = startSizeSp * scale
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkPrimary
            textSize = sizePx
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            letterSpacing = -0.015f
            if (!spec.isLightCanvas) {
                setShadowLayer(16f * scale, 0f, 5f * scale, 0xD8000000.toInt())
            } else {
                setShadowLayer(4f * scale, 0f, 2f * scale, 0x1F000000)
            }
        }
        var lines = wrapText(rawTitle, paint, maxW, maxLines)
        while ((lines.size > maxLines || lines.any { paint.measureText(it) > maxW }) && sizePx > 38f * scale) {
            sizePx *= 0.90f
            paint.textSize = sizePx
            lines = wrapText(rawTitle, paint, maxW, maxLines)
        }
        val lineH = sizePx * 1.07f
        lines.forEachIndexed { idx, line ->
            val y = topY + sizePx * 0.88f + idx * lineH
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(line, paint, maxW), leftX, y, paint)
        }
        return topY + lines.size * lineH
    }

    private fun drawArtistAndAlbumBlock(
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        maxW: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ): Float {
        val artistPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.accent
            textSize = 34f * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            if (!spec.isLightCanvas) {
                setShadowLayer(8f * scale, 0f, 2f * scale, 0x99000000.toInt())
            }
        }
        val artistStr = input.artist.ifBlank { "Metrolist Artist" }
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(artistStr, artistPaint, maxW),
            leftX,
            topY + 30f * scale,
            artistPaint,
        )

        val album = input.albumTitle?.trim().orEmpty()
        if (album.isEmpty()) {
            return topY + 42f * scale
        }

        val albumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.inkSecondary
            textSize = 23f * scale
            this.typeface = typeface
        }
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(album, albumPaint, maxW),
            leftX,
            topY + 66f * scale,
            albumPaint,
        )
        return topY + 76f * scale
    }

    private fun drawDetailBadgesRow(
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        maxW: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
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
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            letterSpacing = 0.05f
        }
        val pillH = 38f * scale
        var cursorX = leftX

        tags.forEachIndexed { idx, label ->
            val tw = pillPaint.measureText(label)
            val pw = tw + 26f * scale
            if (cursorX + pw > leftX + maxW) return@forEachIndexed
            val rect = RectF(cursorX, topY, cursorX + pw, topY + pillH)
            val isPrimary = idx == 0
            canvas.drawRoundRect(
                rect,
                10f * scale,
                10f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isPrimary) spec.accent else (if (spec.isLightCanvas) 0x1A000000 else 0x2EFFFFFF)
                },
            )
            if (!isPrimary) {
                canvas.drawRoundRect(
                    rect,
                    10f * scale,
                    10f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (spec.isLightCanvas) 0x33000000 else 0x44FFFFFF
                        style = Paint.Style.STROKE
                        strokeWidth = 1.2f * scale
                    },
                )
            }
            pillPaint.color = if (isPrimary) {
                if (isColorLight(spec.accent)) 0xFF111827.toInt() else Color.WHITE
            } else {
                spec.inkPrimary
            }
            val fm = pillPaint.fontMetrics
            canvas.drawText(
                label,
                rect.left + 13f * scale,
                rect.centerY() - (fm.ascent + fm.descent) * 0.5f,
                pillPaint,
            )
            cursorX = rect.right + 10f * scale
        }
    }

    private fun drawVinylDiscGraphic(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        scale: Float,
        accentColor: Int,
    ) {
        canvas.drawCircle(cx + 8f * scale, cy + 10f * scale, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x88000000.toInt()
        })
        canvas.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E1015.toInt() })
        // Specular diagonal vinyl sheen
        val sheenArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x2AFFFFFF
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.14f
        }
        val sheenRect = RectF(cx - radius * 0.70f, cy - radius * 0.70f, cx + radius * 0.70f, cy + radius * 0.70f)
        canvas.drawArc(sheenRect, -48f, 38f, false, sheenArcPaint)
        canvas.drawArc(sheenRect, 132f, 38f, false, sheenArcPaint)

        val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x36FFFFFF
            style = Paint.Style.STROKE
            strokeWidth = 1.3f * scale
        }
        listOf(0.92f, 0.80f, 0.68f, 0.56f, 0.44f).forEach { frac ->
            canvas.drawCircle(cx, cy, radius * frac, groovePaint)
        }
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
        canvas.drawCircle(cx, cy, radius * 0.08f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E1015.toInt() })
    }

    private fun resolvedChannelLabel(input: ClipRenderInput): String =
        input.branding.effectiveChannelLabel.ifBlank { "Metrolist Music" }

    private fun formatModeTag(input: ClipRenderInput): String =
        if (input.lyrics.isNotEmpty()) "LYRIC VIDEO" else "AUDIO VISUALIZER"

    private fun formatDurationLabel(durationMs: Long): String {
        val totalSec = (durationMs / 1000L).coerceAtLeast(1L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return "%d:%02d".format(mins, secs)
    }

    private fun wrapText(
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

    private fun isColorLight(color: Int): Boolean {
        val r = Color.red(color) / 255f
        val g = Color.green(color) / 255f
        val b = Color.blue(color) / 255f
        return (0.299f * r + 0.587f * g + 0.114f * b) > 0.54f
    }

    private fun blendColors(c1: Int, c2: Int, ratio: Float): Int {
        val t = ratio.coerceIn(0f, 1f)
        val a = (Color.alpha(c1) * (1f - t) + Color.alpha(c2) * t).toInt()
        val r = (Color.red(c1) * (1f - t) + Color.red(c2) * t).toInt()
        val g = (Color.green(c1) * (1f - t) + Color.green(c2) * t).toInt()
        val b = (Color.blue(c1) * (1f - t) + Color.blue(c2) * t).toInt()
        return Color.argb(a, r, g, b)
    }

    private fun ensureOpaqueText(color: Int, lightBg: Boolean): Int {
        val rgb = color and 0x00FFFFFF
        val opaque = (0xFF shl 24) or rgb
        return if (isColorLight(opaque) == lightBg) {
            if (lightBg) 0xFF14181F.toInt() else 0xFFF8FAFC.toInt()
        } else {
            opaque
        }
    }

    private fun ensureDarkInk(preferred: Int, fallback: Int): Int {
        val c1 = (0xFF shl 24) or (preferred and 0x00FFFFFF)
        if (!isColorLight(c1)) return c1
        val c2 = (0xFF shl 24) or (fallback and 0x00FFFFFF)
        return if (!isColorLight(c2)) c2 else 0xFF14181F.toInt()
    }

    private fun ensureLightInk(preferred: Int, fallback: Int): Int {
        val c1 = (0xFF shl 24) or (preferred and 0x00FFFFFF)
        return if (isColorLight(c1)) c1 else fallback
    }

    private fun ensureContrastAccent(accent: Int, bgPrimary: Int, lightBg: Boolean): Int {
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

    private fun abs(v: Int): Int = if (v < 0) -v else v
}
