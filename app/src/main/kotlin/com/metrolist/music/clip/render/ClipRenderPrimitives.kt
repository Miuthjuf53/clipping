package com.metrolist.music.clip.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.SocialPlatform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal enum class ClipLyricSurfaceStyle {
    STANDARD,
    CHAT_BUBBLE,
    SPLIT_FLAP_TILES,
    NOTEBOOK_HIGHLIGHT,
    COMIC_OUTLINE,
    DUAL_STROKE_CINEMA,
    VHS_CHROMATIC,
    CRT_GLOW,
    MONOCHROME_PIXEL,
    RANSOM_CUTOUT,
    MATRIX_PHOSPHOR,
    SCENIC_SCRIM,
    ROMANTIC_SERIF_GLOW,
    CHALK_HANDWRITTEN,
}

internal enum class ClipLyricPresentation {
    STANDARD_TRIO,
    SINGLE_WORD_SMASH,
    CHAT_CONVERSATION_STACK,
    PERSPECTIVE_HORIZON_SCROLL,
    TERMINAL_LOG_STREAM,
    SPLIT_FLAP_BOARD_GRID,
    EDITORIAL_PULL_QUOTE,
    DIAGONAL_KINETIC_RIBBON,
    HUD_TELEMETRY_LOCK,
    VERTICAL_TOKYO_NEON,
    KARAOKE_BOUNCING_STAGE,
    SUBTITLE_WIDESCREEN_CINEMA,
    HANDWRITTEN_STAGGER_NOTES,
    VERTICAL_RECEIPT_ITEMS,
    POETIC_DRIFT_STANZA,
    FLOATING_TAPE_INLAY,
    CHAR_CASCADE_REVEAL,
    ORBITAL_ARC_STANZA,
    KINETIC_STACKED_POSTER,
    CHROMATIC_ECHO_TRAIL,
    SPOTLIGHT_TICKER_MARQUEE,
    NEON_MARQUEE_SIGN,
    TYPEWRITER_INK_STAMP,
    SPLIT_DUOTONE_SLICE,
}

internal enum class ClipTrackInfoStyle {
    STANDARD_INLINE,
    BADGE_PILL,
    VINYL_SPINE_STRIP,
    HUD_READOUT_BOX,
    NEWS_BYLINE,
    STAMP_TAG,
    MINIMAL_CREDIT,
}

internal enum class ClipCoverShape {
    ROUNDED_RECT,
    CIRCLE,
    ARCH,
    DIAMOND,
    HEXAGON,
    HEART,
    STAMP,
}

internal enum class ClipCoverFilter {
    NONE,
    MONOCHROME_GREEN,
    MONOCHROME_OLIVE,
    SEPIA_WARM,
    NOIR_HIGH_CONTRAST,
    CYAN_BLUEPRINT,
    NEWSPAPER_HALFTONE,
    AMBER_PHOSPHOR,
    THERMAL_HEAT,
    ROMANTIC_SOFT,
    COLD_BLUE_SAD,
    FADED_MEMORY,
}

internal data class ClipContentRegion(
    val contentBounds: RectF,
    val coverRect: RectF,
    val lyricBounds: RectF,
    val titleY: Float,
    val artistY: Float,
    val headerTextColor: Int,
    val useDarkOverlay: Boolean = false,
    val suppressDefaultCoverCard: Boolean = false,
    val suppressHeaderTrackText: Boolean = false,
    val lyricSurfaceStyle: ClipLyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
    val coverFilter: ClipCoverFilter = ClipCoverFilter.NONE,
    val coverShape: ClipCoverShape = ClipCoverShape.ROUNDED_RECT,
    val coverBorderColor: Int? = null,
    val coverBorderWidthDp: Float = 2.4f,
    val lyricTextShadowColor: Int? = null,
    val forceCenterHeaderText: Boolean? = null,
    // New spatial, 3D depth, bespoke lyric, and foreground layer fields
    val lyricPresentation: ClipLyricPresentation = ClipLyricPresentation.STANDARD_TRIO,
    val lyricRotationDeg: Float = 0f,
    val lyricTiltXDeg: Float = 0f,
    val lyricTiltYDeg: Float = 0f,
    val lyricFontScale: Float = 1f,
    val lyricAlignOverride: Paint.Align? = null,
    val lyricVerticalBias: Float = 0.5f,
    val coverRotationDeg: Float = 0f,
    val coverTiltXDeg: Float = 0f,
    val coverTiltYDeg: Float = 0f,
    val coverShadowColor: Int? = 0x55000000,
    val trackInfoRect: RectF? = null,
    val trackInfoAlign: Paint.Align? = null,
    val trackInfoStyle: ClipTrackInfoStyle = ClipTrackInfoStyle.STANDARD_INLINE,
    val trackAccentColor: Int? = null,
    val foregroundOverlay: ((Canvas) -> Unit)? = null,
)

internal object ClipRenderPrimitives {

    internal class SharedExportAssets(
        val blurBgKey: Long,
        val blurBgBitmap: Bitmap?,
    ) {
        fun release() {
            blurBgBitmap?.takeIf { !it.isRecycled }?.recycle()
        }
    }

    fun prepareSharedExportAssets(
        input: ClipRenderInput,
        width: Int,
        height: Int,
    ): SharedExportAssets {
        if (input.customization.backgroundStyle != ClipBackgroundStyle.ALBUM_BLUR) {
            return SharedExportAssets(0L, null)
        }
        val bitmap = input.blurredCoverArt ?: input.coverArt
        if (bitmap == null || bitmap.isRecycled || width <= 0 || height <= 0) {
            return SharedExportAssets(0L, null)
        }
        val scrimAlpha = 148
        val key = (System.identityHashCode(bitmap).toLong() shl 32) xor
            ((width.toLong() and 0xFFFF) shl 16) xor (height.toLong() and 0xFFFF) xor scrimAlpha.toLong()
        val baked = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(baked)
        drawBitmapCenterCropRaw(
            c,
            bitmap,
            RectF(0f, 0f, width.toFloat(), height.toFloat()),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
        )
        c.drawColor(Color.argb(scrimAlpha, 10, 12, 18))
        return SharedExportAssets(key, baked)
    }

    /**
     * Thread-scoped pre-scaled bitmap & shader cache used during offline video export so
     * 1080p 60fps rendering avoids scaling large cover/blurred bitmaps 1,800+ times.
     */
    internal class ExportRenderCache(
        private val sharedAssets: SharedExportAssets? = null,
    ) {
        private var cachedBgKey: Long = 0L
        private var cachedBgBitmap: Bitmap? = null
        private val coverScaledCache = LinkedHashMap<String, Bitmap>(6, 0.75f, true)

        fun getOrCreateBlurBg(
            src: Bitmap,
            w: Int,
            h: Int,
            scrimAlpha: Int,
        ): Bitmap? {
            if (w <= 0 || h <= 0 || src.isRecycled) return null
            val key = (System.identityHashCode(src).toLong() shl 32) xor
                ((w.toLong() and 0xFFFF) shl 16) xor (h.toLong() and 0xFFFF) xor scrimAlpha.toLong()
            val shared = sharedAssets?.blurBgBitmap
            if (shared != null && !shared.isRecycled && sharedAssets.blurBgKey == key) {
                return shared
            }
            val existing = cachedBgBitmap
            if (existing != null && !existing.isRecycled && cachedBgKey == key) {
                return existing
            }
            existing?.takeIf { !it.isRecycled }?.recycle()
            val baked = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(baked)
            drawBitmapCenterCropRaw(c, src, RectF(0f, 0f, w.toFloat(), h.toFloat()), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            c.drawColor(Color.argb(scrimAlpha, 10, 12, 18))
            cachedBgKey = key
            cachedBgBitmap = baked
            return baked
        }

        fun getOrCreateScaledCover(src: Bitmap, dstW: Int, dstH: Int): Bitmap? {
            if (dstW <= 0 || dstH <= 0 || src.isRecycled) return null
            // If source is already close to target dimensions, avoid redundant copy
            if (src.width in dstW..(dstW * 2) && src.height in dstH..(dstH * 2)) return src
            val key = "${System.identityHashCode(src)}_${dstW}x$dstH"
            val existing = coverScaledCache[key]
            if (existing != null && !existing.isRecycled) return existing

            val scaled = Bitmap.createBitmap(dstW, dstH, Bitmap.Config.ARGB_8888)
            drawBitmapCenterCropRaw(
                Canvas(scaled),
                src,
                RectF(0f, 0f, dstW.toFloat(), dstH.toFloat()),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
            )
            if (coverScaledCache.size >= 4) {
                val eldestKey = coverScaledCache.entries.firstOrNull()?.key
                if (eldestKey != null) {
                    coverScaledCache.remove(eldestKey)?.takeIf { !it.isRecycled }?.recycle()
                }
            }
            coverScaledCache[key] = scaled
            return scaled
        }

        private val gradientPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        fun gradientPaint(): Paint = gradientPaint
        fun bgPaint(): Paint = bgPaint

        fun clear() {
            cachedBgBitmap?.takeIf { !it.isRecycled }?.recycle()
            cachedBgBitmap = null
            cachedBgKey = 0L
            coverScaledCache.values.forEach { if (!it.isRecycled) it.recycle() }
            coverScaledCache.clear()
        }
    }

    private val activeExportCache = ThreadLocal<ExportRenderCache?>()
    private val coverFilterCache = java.util.concurrent.ConcurrentHashMap<ClipCoverFilter, ColorMatrixColorFilter>()

    fun beginExportFrameCache(sharedAssets: SharedExportAssets? = null): ExportRenderCache {
        val cache = ExportRenderCache(sharedAssets)
        activeExportCache.set(cache)
        return cache
    }

    fun endExportFrameCache(cache: ExportRenderCache?) {
        activeExportCache.remove()
        cache?.clear()
    }

    /**
     * Fast hardware- and software-friendly text shadow / neon bloom helper that avoids expensive
     * CPU Skia Gaussian BlurMaskFilter passes during 60fps Canvas rendering.
     */
    fun drawTextWithFastShadow(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        paint: Paint,
        shadowColor: Int?,
        dyPx: Float = 0f,
        dxPx: Float = 0f,
        glowColor: Int? = null,
        glowRadiusPx: Float = 0f,
    ) {
        val savedColor = paint.color
        val savedAlpha = paint.alpha
        val savedStyle = paint.style
        val savedStroke = paint.strokeWidth
        val savedJoin = paint.strokeJoin

        if (glowColor != null && glowRadiusPx > 0.5f) {
            val alphaFrac = savedAlpha / 255f
            paint.style = Paint.Style.STROKE
            paint.strokeJoin = Paint.Join.ROUND
            paint.color = glowColor
            paint.alpha = (46 * alphaFrac).toInt().coerceIn(8, 110)
            paint.strokeWidth = glowRadiusPx * 0.55f
            canvas.drawText(text, x, y, paint)

            paint.alpha = (95 * alphaFrac).toInt().coerceIn(14, 155)
            paint.strokeWidth = glowRadiusPx * 0.24f
            canvas.drawText(text, x, y, paint)

            paint.style = savedStyle
            paint.strokeWidth = savedStroke
            paint.strokeJoin = savedJoin
            paint.color = savedColor
            paint.alpha = savedAlpha
        } else if (shadowColor != null) {
            val baseAlpha = Color.alpha(shadowColor)
            val scaledAlpha = ((baseAlpha * savedAlpha) / 255).coerceIn(18, 225)
            paint.style = Paint.Style.FILL
            paint.color = (shadowColor and 0x00FFFFFF) or (scaledAlpha shl 24)
            canvas.drawText(text, x + dxPx, y + dyPx, paint)
            paint.style = savedStyle
            paint.color = savedColor
            paint.alpha = savedAlpha
        }

        canvas.drawText(text, x, y, paint)
    }

    fun drawBackgroundBase(
        canvas: Canvas,
        w: Float,
        h: Float,
        input: ClipRenderInput,
    ) {
        when (input.customization.backgroundStyle) {
            ClipBackgroundStyle.ALBUM_BLUR -> {
                drawAlbumBlurBackground(
                    canvas = canvas,
                    w = w,
                    h = h,
                    bitmap = input.blurredCoverArt ?: input.coverArt,
                    fallbackColor = input.effectiveBgPrimary,
                )
            }
            ClipBackgroundStyle.SOLID_CUSTOM -> {
                canvas.drawColor(input.effectiveBgPrimary)
            }
            ClipBackgroundStyle.GRADIENT_CUSTOM -> {
                val paint = activeExportCache.get()?.gradientPaint() ?: Paint(Paint.ANTI_ALIAS_FLAG)
                paint.shader = LinearGradient(
                    0f, 0f, w, h,
                    intArrayOf(input.effectiveBgPrimary, input.effectiveBgSecondary),
                    null,
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, w, h, paint)
            }
            ClipBackgroundStyle.THEME_DEFAULT -> {
                val paint = activeExportCache.get()?.gradientPaint() ?: Paint(Paint.ANTI_ALIAS_FLAG)
                paint.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    input.effectiveBgPrimary,
                    input.effectiveBgSecondary,
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, w, h, paint)
            }
        }
    }

    fun drawAlbumBlurBackground(
        canvas: Canvas,
        w: Float,
        h: Float,
        bitmap: Bitmap?,
        fallbackColor: Int,
        scrimAlpha: Int = 148,
    ) {
        if (bitmap != null && !bitmap.isRecycled) {
            val exportCache = activeExportCache.get()
            if (exportCache != null) {
                val cached = exportCache.getOrCreateBlurBg(bitmap, w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1), scrimAlpha)
                if (cached != null) {
                    canvas.drawBitmap(cached, 0f, 0f, null)
                    return
                }
            }
            val paint = exportCache?.bgPaint() ?: Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            drawBitmapCenterCropRaw(canvas, bitmap, RectF(0f, 0f, w, h), paint)
            canvas.drawColor(Color.argb(scrimAlpha, 10, 12, 18))
        } else {
            canvas.drawColor(fallbackColor)
        }
    }

    fun isColorLight(color: Int): Boolean {
        val r = Color.red(color) / 255f
        val g = Color.green(color) / 255f
        val b = Color.blue(color) / 255f
        return (0.299f * r + 0.587f * g + 0.114f * b) > 0.54f
    }

    fun isBackgroundDark(input: ClipRenderInput): Boolean {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.ALBUM_BLUR) return true
        val c1 = input.effectiveBgPrimary
        val c2 = input.effectiveBgSecondary
        val avg = if (input.customization.backgroundStyle == ClipBackgroundStyle.SOLID_CUSTOM) {
            c1
        } else {
            Color.rgb(
                (Color.red(c1) + Color.red(c2)) / 2,
                (Color.green(c1) + Color.green(c2)) / 2,
                (Color.blue(c1) + Color.blue(c2)) / 2,
            )
        }
        return !isColorLight(avg)
    }

    fun isLyricStageDark(input: ClipRenderInput): Boolean = when (input.theme.frameStyle) {
        // Themes rendering lyrics inside an opaque light sheet / paper / handheld LCD
        com.metrolist.music.clip.model.ClipFrameStyle.NOKIA_LCD,
        com.metrolist.music.clip.model.ClipFrameStyle.GAME_BOY,
        com.metrolist.music.clip.model.ClipFrameStyle.MP3_CLICK_WHEEL,
        com.metrolist.music.clip.model.ClipFrameStyle.WINDOWS_XP,
        com.metrolist.music.clip.model.ClipFrameStyle.CASSETTE_TAPE,
        com.metrolist.music.clip.model.ClipFrameStyle.TYPEWRITER_PAPER,
        com.metrolist.music.clip.model.ClipFrameStyle.NOTEBOOK_DOODLES,
        com.metrolist.music.clip.model.ClipFrameStyle.NEWSPAPER,
        com.metrolist.music.clip.model.ClipFrameStyle.COMIC_POP,
        com.metrolist.music.clip.model.ClipFrameStyle.CHAT_APP,
        com.metrolist.music.clip.model.ClipFrameStyle.PUNK_ZINE_RANSOM,
        com.metrolist.music.clip.model.ClipFrameStyle.MANGA_SPEED_PANEL,
        com.metrolist.music.clip.model.ClipFrameStyle.RECEIPT_THERMAL,
        com.metrolist.music.clip.model.ClipFrameStyle.ETCH_A_SKETCH,
        com.metrolist.music.clip.model.ClipFrameStyle.ORIGAMI_FOLDED,
        com.metrolist.music.clip.model.ClipFrameStyle.LOVE_LETTER_WAX,
        com.metrolist.music.clip.model.ClipFrameStyle.SWISS_KINETIC_POSTER,
        com.metrolist.music.clip.model.ClipFrameStyle.PARISIAN_CAFE_JOURNAL,
        com.metrolist.music.clip.model.ClipFrameStyle.MONOCHROME_ZINE_PRESS,
        com.metrolist.music.clip.model.ClipFrameStyle.KINETIC_SWISS_TYPE_RED,
        com.metrolist.music.clip.model.ClipFrameStyle.RISO_PUNK_COLLAGE,
        com.metrolist.music.clip.model.ClipFrameStyle.BOTANICAL_GOLD_PRESS -> false

        // Themes rendering lyrics inside an opaque dark bezel / chassis / studio deck
        com.metrolist.music.clip.model.ClipFrameStyle.CRT_CABINET,
        com.metrolist.music.clip.model.ClipFrameStyle.TERMINAL_HACKER,
        com.metrolist.music.clip.model.ClipFrameStyle.SPLIT_FLAP,
        com.metrolist.music.clip.model.ClipFrameStyle.VINYL_TURNTABLE,
        com.metrolist.music.clip.model.ClipFrameStyle.RETRO_RADIO,
        com.metrolist.music.clip.model.ClipFrameStyle.HOLOGRAPHIC_CD,
        com.metrolist.music.clip.model.ClipFrameStyle.RETRO_ARCADE,
        com.metrolist.music.clip.model.ClipFrameStyle.BLUEPRINT,
        com.metrolist.music.clip.model.ClipFrameStyle.MISSION_CONTROL,
        com.metrolist.music.clip.model.ClipFrameStyle.CINEMATIC_CITY,
        com.metrolist.music.clip.model.ClipFrameStyle.VINTAGE_FILM,
        com.metrolist.music.clip.model.ClipFrameStyle.FILM_NOIR,
        com.metrolist.music.clip.model.ClipFrameStyle.KARAOKE_BAR,
        com.metrolist.music.clip.model.ClipFrameStyle.MOVIE_SUBTITLE,
        com.metrolist.music.clip.model.ClipFrameStyle.FM_BROADCAST_DECK,
        com.metrolist.music.clip.model.ClipFrameStyle.KINETIC_MONO_BLOCK,
        com.metrolist.music.clip.model.ClipFrameStyle.ART_DECO_GOLD,
        com.metrolist.music.clip.model.ClipFrameStyle.CAR_DASHBOARD_NIGHT,
        com.metrolist.music.clip.model.ClipFrameStyle.CYBER_HEX_SWARM,
        com.metrolist.music.clip.model.ClipFrameStyle.ANIME_MECHA_HUD,
        com.metrolist.music.clip.model.ClipFrameStyle.MATRIX_MAINFRAME,
        com.metrolist.music.clip.model.ClipFrameStyle.ANALOG_DARKROOM_RED,
        com.metrolist.music.clip.model.ClipFrameStyle.RAINY_SUBWAY_REFLECTION,
        com.metrolist.music.clip.model.ClipFrameStyle.ABYSSAL_SONAR_RADAR,
        com.metrolist.music.clip.model.ClipFrameStyle.MONOLITH_OBSIDIAN_GOLD,
        com.metrolist.music.clip.model.ClipFrameStyle.BRUTAL_CONCRETE_TAPE,
        com.metrolist.music.clip.model.ClipFrameStyle.NEURAL_SYNAPSE_WEB,
        com.metrolist.music.clip.model.ClipFrameStyle.QUANTUM_WIREFRAME_VOID,
        com.metrolist.music.clip.model.ClipFrameStyle.CHROMATIC_LIQUID_MERCURY,
        com.metrolist.music.clip.model.ClipFrameStyle.HOLO_PRISM_SHATTER,
        com.metrolist.music.clip.model.ClipFrameStyle.VELVET_MIDNIGHT_RAIN,
        com.metrolist.music.clip.model.ClipFrameStyle.TOPOGRAPHIC_GOLD_CONTOUR,
        com.metrolist.music.clip.model.ClipFrameStyle.ACID_RAVE_STROBE,
        com.metrolist.music.clip.model.ClipFrameStyle.CASSETTE_WALKMAN_CHROME,
        com.metrolist.music.clip.model.ClipFrameStyle.BROADCAST_TELETEXT_90S,
        com.metrolist.music.clip.model.ClipFrameStyle.JUKEBOX_NEON_CHROME,
        com.metrolist.music.clip.model.ClipFrameStyle.OBSIDIAN_VINYL_GALLERY,
        com.metrolist.music.clip.model.ClipFrameStyle.MIDNIGHT_JAZZ_CLUB,
        com.metrolist.music.clip.model.ClipFrameStyle.BROADWAY_MARQUEE_GOLD,
        com.metrolist.music.clip.model.ClipFrameStyle.SILVER_GELATIN_CONTACT,
        com.metrolist.music.clip.model.ClipFrameStyle.CRIMSON_VELVET_THEATER,
        com.metrolist.music.clip.model.ClipFrameStyle.COPPER_STUDIO_MIXER,
        com.metrolist.music.clip.model.ClipFrameStyle.PRISM_ORBITAL_RING,
        com.metrolist.music.clip.model.ClipFrameStyle.CYBER_KATANA_SLASH,
        com.metrolist.music.clip.model.ClipFrameStyle.LASER_CHAMBER_VIOLET,
        com.metrolist.music.clip.model.ClipFrameStyle.COBALT_SIGNAL_TOWER,
        com.metrolist.music.clip.model.ClipFrameStyle.HOLO_GRID_SCANNER,
        com.metrolist.music.clip.model.ClipFrameStyle.AMBER_TAPE_REEL_70S,
        com.metrolist.music.clip.model.ClipFrameStyle.CELESTIAL_ORRERY_BLUE,
        com.metrolist.music.clip.model.ClipFrameStyle.CHROME_STADIUM_JUMBO,
        com.metrolist.music.clip.model.ClipFrameStyle.STORM_LIGHTNING_MONO,
        com.metrolist.music.clip.model.ClipFrameStyle.OBSIDIAN_ECLIPSE_RING,
        com.metrolist.music.clip.model.ClipFrameStyle.CYBER_MECHA_COCKPIT_V2,
        com.metrolist.music.clip.model.ClipFrameStyle.LIQUID_AMBER_LAVA,
        com.metrolist.music.clip.model.ClipFrameStyle.AURORA_CRYSTAL_CATHEDRAL,
        com.metrolist.music.clip.model.ClipFrameStyle.ANALOG_VU_CONSOLE,
        com.metrolist.music.clip.model.ClipFrameStyle.TOKYO_MIDNIGHT_RAIN_CAR,
        com.metrolist.music.clip.model.ClipFrameStyle.VELVET_OPERA_STAGE,
        com.metrolist.music.clip.model.ClipFrameStyle.HOLO_SPHERE_MATRIX,
        com.metrolist.music.clip.model.ClipFrameStyle.RETRO_CASSETTE_DECK_HI_FI -> true

        // Borderless themes render directly over the chosen background
        else -> isBackgroundDark(input)
    }

    fun drawBitmapCenterCrop(
        canvas: Canvas,
        bitmap: Bitmap,
        dst: RectF,
        paint: Paint,
    ) {
        val exportCache = activeExportCache.get()
        val sourceToDraw = if (exportCache != null) {
            exportCache.getOrCreateScaledCover(
                bitmap,
                dst.width().toInt().coerceAtLeast(1),
                dst.height().toInt().coerceAtLeast(1),
            ) ?: bitmap
        } else {
            bitmap
        }
        drawBitmapCenterCropRaw(canvas, sourceToDraw, dst, paint)
    }

    private fun drawBitmapCenterCropRaw(
        canvas: Canvas,
        bitmap: Bitmap,
        dst: RectF,
        paint: Paint,
    ) {
        if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0 || dst.width() <= 0f || dst.height() <= 0f) {
            return
        }
        val srcRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
        val dstRatio = dst.width() / dst.height()
        val srcRect = if (srcRatio > dstRatio) {
            val cropW = (bitmap.height * dstRatio).toInt().coerceAtLeast(1).coerceAtMost(bitmap.width)
            val left = ((bitmap.width - cropW) / 2).coerceAtLeast(0)
            Rect(left, 0, left + cropW, bitmap.height)
        } else {
            val cropH = (bitmap.width / dstRatio).toInt().coerceAtLeast(1).coerceAtMost(bitmap.height)
            val top = ((bitmap.height - cropH) / 2).coerceAtLeast(0)
            Rect(0, top, bitmap.width, top + cropH)
        }
        canvas.drawBitmap(bitmap, srcRect, dst, paint)
    }

    fun createCoverFilter(filter: ClipCoverFilter): ColorMatrixColorFilter? {
        if (filter == ClipCoverFilter.NONE) return null
        coverFilterCache[filter]?.let { return it }
        val built = buildCoverFilter(filter) ?: return null
        coverFilterCache.putIfAbsent(filter, built)
        return coverFilterCache[filter] ?: built
    }

    private fun buildCoverFilter(filter: ClipCoverFilter): ColorMatrixColorFilter? {
        return when (filter) {
            ClipCoverFilter.NONE -> null
            ClipCoverFilter.MONOCHROME_GREEN -> {
                val bw = ColorMatrix().apply { setSaturation(0f) }
                val tint = ColorMatrix(
                    floatArrayOf(
                        0.42f, 0f, 0f, 0f, 20f,
                        0f, 0.72f, 0f, 0f, 45f,
                        0f, 0f, 0.18f, 0f, 12f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                bw.postConcat(tint)
                ColorMatrixColorFilter(bw)
            }
            ClipCoverFilter.MONOCHROME_OLIVE -> {
                val bw = ColorMatrix().apply { setSaturation(0f) }
                val tint = ColorMatrix(
                    floatArrayOf(
                        0.48f, 0f, 0f, 0f, 22f,
                        0f, 0.62f, 0f, 0f, 38f,
                        0f, 0f, 0.12f, 0f, 8f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                bw.postConcat(tint)
                ColorMatrixColorFilter(bw)
            }
            ClipCoverFilter.SEPIA_WARM -> {
                val bw = ColorMatrix().apply { setSaturation(0.25f) }
                val sepia = ColorMatrix().apply { setScale(1.04f, 0.90f, 0.72f, 1f) }
                bw.postConcat(sepia)
                ColorMatrixColorFilter(bw)
            }
            ClipCoverFilter.NOIR_HIGH_CONTRAST -> {
                val bw = ColorMatrix().apply { setSaturation(0f) }
                val contrast = ColorMatrix(
                    floatArrayOf(
                        1.45f, 0f, 0f, 0f, -35f,
                        0f, 1.45f, 0f, 0f, -35f,
                        0f, 0f, 1.45f, 0f, -35f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                bw.postConcat(contrast)
                ColorMatrixColorFilter(bw)
            }
            ClipCoverFilter.CYAN_BLUEPRINT -> {
                val bw = ColorMatrix().apply { setSaturation(0f) }
                val cyan = ColorMatrix(
                    floatArrayOf(
                        0.15f, 0f, 0f, 0f, 10f,
                        0f, 0.68f, 0f, 0f, 48f,
                        0f, 0f, 1.05f, 0f, 92f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                bw.postConcat(cyan)
                ColorMatrixColorFilter(bw)
            }
            ClipCoverFilter.NEWSPAPER_HALFTONE -> {
                val bw = ColorMatrix().apply { setSaturation(0f) }
                val paper = ColorMatrix(
                    floatArrayOf(
                        1.15f, 0f, 0f, 0f, 10f,
                        0f, 1.12f, 0f, 0f, 6f,
                        0f, 0f, 1.02f, 0f, -4f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                bw.postConcat(paper)
                ColorMatrixColorFilter(bw)
            }
            ClipCoverFilter.AMBER_PHOSPHOR -> {
                val bw = ColorMatrix().apply { setSaturation(0f) }
                val amber = ColorMatrix(
                    floatArrayOf(
                        1.05f, 0f, 0f, 0f, 20f,
                        0f, 0.66f, 0f, 0f, 10f,
                        0f, 0f, 0.14f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                bw.postConcat(amber)
                ColorMatrixColorFilter(bw)
            }
            ClipCoverFilter.THERMAL_HEAT -> {
                val heat = ColorMatrix(
                    floatArrayOf(
                        1.55f, 0.35f, -0.45f, 0f, 35f,
                        -0.25f, 0.95f, 0.45f, 0f, -20f,
                        -0.65f, -0.30f, 1.85f, 0f, 25f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                ColorMatrixColorFilter(heat)
            }
            ClipCoverFilter.ROMANTIC_SOFT -> {
                val soft = ColorMatrix().apply { setSaturation(0.85f) }
                val rose = ColorMatrix(
                    floatArrayOf(
                        1.08f, 0f, 0f, 0f, 14f,
                        0f, 0.96f, 0f, 0f, 4f,
                        0f, 0f, 0.98f, 0f, 8f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                soft.postConcat(rose)
                ColorMatrixColorFilter(soft)
            }
            ClipCoverFilter.COLD_BLUE_SAD -> {
                val cool = ColorMatrix().apply { setSaturation(0.45f) }
                val blueTint = ColorMatrix(
                    floatArrayOf(
                        0.84f, 0f, 0f, 0f, -6f,
                        0f, 0.94f, 0f, 0f, 4f,
                        0f, 0f, 1.16f, 0f, 18f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                cool.postConcat(blueTint)
                ColorMatrixColorFilter(cool)
            }
            ClipCoverFilter.FADED_MEMORY -> {
                val faded = ColorMatrix().apply { setSaturation(0.32f) }
                val haze = ColorMatrix(
                    floatArrayOf(
                        0.96f, 0f, 0f, 0f, 18f,
                        0f, 0.94f, 0f, 0f, 16f,
                        0f, 0f, 0.88f, 0f, 14f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                faded.postConcat(haze)
                ColorMatrixColorFilter(faded)
            }
        }
    }

    private fun createRoundedPolygonPath(
        points: List<Pair<Float, Float>>,
        cornerFrac: Float = 0.16f,
    ): Path {
        val path = Path()
        if (points.size < 3) return path
        val n = points.size
        for (i in 0 until n) {
            val prev = points[(i - 1 + n) % n]
            val curr = points[i]
            val next = points[(i + 1) % n]

            val sx = curr.first + (prev.first - curr.first) * cornerFrac
            val sy = curr.second + (prev.second - curr.second) * cornerFrac
            val ex = curr.first + (next.first - curr.first) * cornerFrac
            val ey = curr.second + (next.second - curr.second) * cornerFrac

            if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
            path.quadTo(curr.first, curr.second, ex, ey)
        }
        path.close()
        return path
    }

    fun createCoverShapePath(
        dst: RectF,
        shape: ClipCoverShape,
        cornerRadius: Float,
    ): Path {
        val path = Path()
        val cx = dst.centerX()
        val cy = dst.centerY()
        val w = dst.width()
        val h = dst.height()
        val rx = w * 0.5f
        val ry = h * 0.5f
        when (shape) {
            ClipCoverShape.ROUNDED_RECT -> {
                if (cornerRadius > 0f) {
                    path.addRoundRect(dst, cornerRadius, cornerRadius, Path.Direction.CW)
                } else {
                    path.addRect(dst, Path.Direction.CW)
                }
            }
            ClipCoverShape.CIRCLE -> {
                val r = min(rx, ry)
                path.addCircle(cx, cy, r, Path.Direction.CW)
            }
            ClipCoverShape.ARCH -> {
                val archH = min(w * 0.5f, h * 0.52f)
                val botR = min(w, h) * 0.06f
                path.moveTo(dst.left + botR, dst.bottom)
                path.quadTo(dst.left, dst.bottom, dst.left, dst.bottom - botR)
                path.lineTo(dst.left, dst.top + archH)
                path.arcTo(
                    RectF(dst.left, dst.top, dst.right, dst.top + archH * 2f),
                    180f, 180f, false,
                )
                path.lineTo(dst.right, dst.bottom - botR)
                path.quadTo(dst.right, dst.bottom, dst.right - botR, dst.bottom)
                path.close()
            }
            ClipCoverShape.DIAMOND -> {
                // Sleek chamfered bevel frame preserving cover art readability
                val bev = min(w, h) * 0.20f
                val pts = listOf(
                    (dst.left + bev) to dst.top,
                    (dst.right - bev) to dst.top,
                    dst.right to (dst.top + bev),
                    dst.right to (dst.bottom - bev),
                    (dst.right - bev) to dst.bottom,
                    (dst.left + bev) to dst.bottom,
                    dst.left to (dst.bottom - bev),
                    dst.left to (dst.top + bev),
                )
                return createRoundedPolygonPath(pts, cornerFrac = 0.22f)
            }
            ClipCoverShape.HEXAGON -> {
                val r = min(rx, ry)
                val pts = (0 until 6).map { i ->
                    val angle = (-PI / 2.0) + i * (PI / 3.0)
                    (cx + (cos(angle) * r).toFloat()) to (cy + (sin(angle) * r).toFloat())
                }
                return createRoundedPolygonPath(pts, cornerFrac = 0.16f)
            }
            ClipCoverShape.HEART -> {
                val padX = w * 0.04f
                val left = dst.left + padX
                val right = dst.right - padX
                val span = right - left
                path.moveTo(cx, dst.top + h * 0.92f)
                path.cubicTo(
                    left, dst.top + h * 0.58f,
                    left + span * 0.02f, dst.top + h * 0.06f,
                    cx, dst.top + h * 0.27f,
                )
                path.cubicTo(
                    right - span * 0.02f, dst.top + h * 0.06f,
                    right, dst.top + h * 0.58f,
                    cx, dst.top + h * 0.92f,
                )
                path.close()
            }
            ClipCoverShape.STAMP -> {
                val inset = min(w, h) * 0.065f
                val inner = RectF(dst.left + inset, dst.top + inset, dst.right - inset, dst.bottom - inset)
                val innerR = cornerRadius.coerceIn(4f, 10f)
                path.addRoundRect(inner, innerR, innerR, Path.Direction.CW)
            }
        }
        return path
    }

    fun drawCoverBitmapStyled(
        canvas: Canvas,
        bitmap: Bitmap?,
        dst: RectF,
        cornerRadius: Float,
        filter: ClipCoverFilter = ClipCoverFilter.NONE,
        fallbackColor: Int = 0x44FFFFFF,
        borderColor: Int? = null,
        borderWidth: Float = 0f,
        alpha: Int = 255,
        shape: ClipCoverShape = ClipCoverShape.ROUNDED_RECT,
    ) {
        if (shape == ClipCoverShape.STAMP) {
            val matR = (min(dst.width(), dst.height()) * 0.055f).coerceIn(6f, 14f)
            val matPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFAF8F3.toInt()
                this.alpha = alpha
            }
            canvas.drawRoundRect(dst, matR, matR, matPaint)
            val matStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderColor ?: 0x441E293B
                style = Paint.Style.STROKE
                strokeWidth = borderWidth.coerceAtLeast(1.8f) * 0.85f
                this.alpha = alpha
            }
            canvas.drawRoundRect(dst, matR, matR, matStroke)
        }

        val clipPath = createCoverShapePath(dst, shape, cornerRadius)
        val save = canvas.save()
        canvas.clipPath(clipPath)

        if (bitmap != null && !bitmap.isRecycled) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                this.alpha = alpha
                colorFilter = createCoverFilter(filter)
            }
            drawBitmapCenterCrop(canvas, bitmap, dst, paint)
        } else {
            canvas.drawRect(
                dst,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fallbackColor }
            )
        }
        canvas.restoreToCount(save)

        if (shape == ClipCoverShape.STAMP) {
            canvas.drawPath(
                clipPath,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = borderColor ?: 0x330F172A
                    style = Paint.Style.STROKE
                    strokeWidth = 1.4f
                    this.alpha = (alpha * 0.8f).toInt()
                },
            )
        } else if (borderColor != null && borderWidth > 0f) {
            canvas.drawPath(
                clipPath,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = borderColor
                    style = Paint.Style.STROKE
                    strokeWidth = borderWidth
                },
            )
            // Subtle inner glass rim highlight for crisp depth separation
            val rimSave = canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawLine(
                dst.left,
                dst.top + 1.5f,
                dst.right,
                dst.top + 1.5f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    this.alpha = (alpha * 0.28f).toInt().coerceIn(0, 80)
                    strokeWidth = 2f
                },
            )
            canvas.restoreToCount(rimSave)
        }
    }

    fun drawBrandLogoBitmap(
        canvas: Canvas,
        logo: Bitmap,
        rect: RectF,
        circular: Boolean = true,
        cornerRadius: Float = 8f,
        filter: ClipCoverFilter = ClipCoverFilter.NONE,
        borderColor: Int? = null,
        borderStrokeWidth: Float = 0f,
        alpha: Int = 255,
    ) {
        if (logo.isRecycled || rect.width() <= 0f || rect.height() <= 0f) return
        val save = canvas.save()
        val clipPath = Path().apply {
            if (circular) {
                addOval(rect, Path.Direction.CW)
            } else {
                addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)
            }
        }
        canvas.clipPath(clipPath)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            this.alpha = alpha
            colorFilter = createCoverFilter(filter)
        }
        drawBitmapCenterCrop(canvas, logo, rect, paint)
        canvas.restoreToCount(save)

        if (borderColor != null && borderStrokeWidth > 0f) {
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderColor
                style = Paint.Style.STROKE
                strokeWidth = borderStrokeWidth
            }
            if (circular) {
                canvas.drawOval(rect, strokePaint)
            } else {
                canvas.drawRoundRect(rect, cornerRadius, cornerRadius, strokePaint)
            }
        }
    }

    fun drawSocialVectorIcon(
        canvas: Canvas,
        platform: SocialPlatform,
        cx: Float,
        cy: Float,
        size: Float,
        color: Int,
        alpha: Int = 255,
    ) {
        if (platform == SocialPlatform.NONE || size <= 0f) return
        val r = size * 0.44f
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = alpha
            style = Paint.Style.STROKE
            strokeWidth = (size * 0.12f).coerceAtLeast(1.5f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = alpha
            style = Paint.Style.FILL
        }

        when (platform) {
            SocialPlatform.INSTAGRAM -> {
                val rect = RectF(cx - r, cy - r, cx + r, cy + r)
                canvas.drawRoundRect(rect, r * 0.45f, r * 0.45f, strokePaint)
                canvas.drawCircle(cx, cy, r * 0.36f, strokePaint)
                canvas.drawCircle(cx + r * 0.48f, cy - r * 0.48f, (size * 0.08f).coerceAtLeast(1.2f), fillPaint)
            }
            SocialPlatform.TIKTOK -> {
                val stemX = cx + r * 0.15f
                canvas.drawLine(stemX, cy - r * 0.72f, stemX, cy + r * 0.45f, strokePaint)
                canvas.drawArc(
                    RectF(stemX, cy - r * 0.75f, stemX + r * 0.65f, cy - r * 0.05f),
                    180f, -95f, false, strokePaint
                )
                canvas.drawCircle(cx - r * 0.18f, cy + r * 0.48f, r * 0.30f, strokePaint)
            }
            SocialPlatform.YOUTUBE -> {
                val rect = RectF(cx - r * 1.12f, cy - r * 0.76f, cx + r * 1.12f, cy + r * 0.76f)
                canvas.drawRoundRect(rect, r * 0.35f, r * 0.35f, strokePaint)
                val tri = Path().apply {
                    moveTo(cx - r * 0.25f, cy - r * 0.36f)
                    lineTo(cx + r * 0.45f, cy)
                    lineTo(cx - r * 0.25f, cy + r * 0.36f)
                    close()
                }
                canvas.drawPath(tri, fillPaint)
            }
            SocialPlatform.X -> {
                val d = r * 0.68f
                canvas.drawLine(cx - d, cy - d, cx + d, cy + d, strokePaint)
                canvas.drawLine(cx + d, cy - d, cx - d, cy + d, strokePaint)
            }
            SocialPlatform.MUSIC -> {
                canvas.drawLine(cx - r * 0.15f, cy - r * 0.65f, cx - r * 0.15f, cy + r * 0.45f, strokePaint)
                canvas.drawLine(cx + r * 0.48f, cy - r * 0.80f, cx + r * 0.48f, cy + r * 0.30f, strokePaint)
                canvas.drawLine(cx - r * 0.15f, cy - r * 0.65f, cx + r * 0.48f, cy - r * 0.80f, strokePaint)
                canvas.drawCircle(cx - r * 0.36f, cy + r * 0.48f, r * 0.24f, fillPaint)
                canvas.drawCircle(cx + r * 0.26f, cy + r * 0.34f, r * 0.24f, fillPaint)
            }
            SocialPlatform.NONE -> Unit
        }
    }

    fun drawInlineBranding(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        maxWidth: Float,
        scale: Float,
        input: ClipRenderInput,
        textColor: Int,
        accentColor: Int,
        typeface: Typeface,
        textSizeSp: Float = 24f,
        align: Paint.Align = Paint.Align.CENTER,
        pillBgColor: Int? = null,
        pillBorderColor: Int? = null,
        logoFilter: ClipCoverFilter = ClipCoverFilter.NONE,
        circularLogo: Boolean = true,
        shadowColor: Int? = null,
    ): Boolean {
        val branding = input.branding
        if (!branding.hasAnyBranding) return false

        val isYouTube = input.aspectRatio.isYouTubeFormat
        val effectiveTextSp = if (isYouTube) textSizeSp * 1.14f else textSizeSp
        val logoMultiplier = if (isYouTube) 2.05f else 1.50f

        val handleText = formatHandle(branding.handle).ifEmpty { branding.channelName.trim() }
        val logo = branding.logoBitmap?.takeIf { !it.isRecycled }
        val showSocial = branding.platform != SocialPlatform.NONE && handleText.isNotEmpty()

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = effectiveTextSp * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val logoSize = if (logo != null) effectiveTextSp * scale * logoMultiplier else 0f
        val iconSize = if (showSocial) effectiveTextSp * scale * 1.12f else 0f
        val gap = (if (isYouTube) 11f else 9f) * scale
        val padX = if (pillBgColor != null) (if (isYouTube) 16f else 14f) * scale else 0f
        val padY = if (pillBgColor != null) (if (isYouTube) 8f else 7f) * scale else 0f

        val fixedW = (if (logo != null) logoSize + (if (showSocial || handleText.isNotEmpty()) gap else 0f) else 0f) +
            (if (showSocial) iconSize + (if (handleText.isNotEmpty()) gap * 0.75f else 0f) else 0f)
        val availTextW = (maxWidth - padX * 2f - fixedW).coerceAtLeast(24f * scale)
        val drawnHandle = if (handleText.isNotEmpty()) ellipsizeText(handleText, textPaint, availTextW) else ""
        val handleW = if (drawnHandle.isNotEmpty()) textPaint.measureText(drawnHandle) else 0f
        val totalContentW = (fixedW + handleW).coerceAtMost(maxWidth - padX * 2f)
        val boxW = totalContentW + padX * 2f
        val boxH = maxOf(logoSize, effectiveTextSp * scale * 1.25f) + padY * 2f

        val leftX = when (align) {
            Paint.Align.LEFT -> centerX
            Paint.Align.RIGHT -> centerX - boxW
            Paint.Align.CENTER -> centerX - boxW / 2f
        }

        if (pillBgColor != null) {
            val pillRect = RectF(leftX, centerY - boxH / 2f, leftX + boxW, centerY + boxH / 2f)
            canvas.drawRoundRect(pillRect, boxH / 2f, boxH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pillBgColor
            })
            if (pillBorderColor != null) {
                canvas.drawRoundRect(pillRect, boxH / 2f, boxH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = pillBorderColor
                    style = Paint.Style.STROKE
                    strokeWidth = (if (isYouTube) 2.0f else 1.6f) * scale
                })
            }
        }

        var cursorX = leftX + padX
        if (logo != null) {
            val lRect = RectF(cursorX, centerY - logoSize / 2f, cursorX + logoSize, centerY + logoSize / 2f)
            drawBrandLogoBitmap(
                canvas = canvas,
                logo = logo,
                rect = lRect,
                circular = circularLogo,
                cornerRadius = 6f * scale,
                filter = logoFilter,
                borderColor = accentColor,
                borderStrokeWidth = (if (isYouTube) 2.1f else 1.6f) * scale,
            )
            cursorX += logoSize + gap
        }
        if (showSocial) {
            drawSocialVectorIcon(
                canvas = canvas,
                platform = branding.platform,
                cx = cursorX + iconSize / 2f,
                cy = centerY,
                size = iconSize,
                color = accentColor,
            )
            cursorX += iconSize + gap * 0.75f
        }
        if (drawnHandle.isNotEmpty()) {
            val fm = textPaint.fontMetrics
            val baseline = centerY - (fm.ascent + fm.descent) / 2f
            drawTextWithFastShadow(
                canvas = canvas,
                text = drawnHandle,
                x = cursorX,
                y = baseline,
                paint = textPaint,
                shadowColor = shadowColor,
                dyPx = 2f * scale,
            )
        }
        return true
    }

    fun drawSignatureBranding(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        maxWidth: Float,
        scale: Float,
        input: ClipRenderInput,
        textColor: Int,
        accentColor: Int,
        typeface: Typeface,
        textSizeSp: Float = 24f,
        drawSideRules: Boolean = true,
        ruleColor: Int = accentColor,
        shadowColor: Int? = 0x88000000.toInt(),
    ): Boolean {
        if (!input.branding.hasAnyBranding) return false
        if (drawSideRules) {
            val ruleW = (maxWidth * 0.16f).coerceIn(24f * scale, 72f * scale)
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ruleColor
                alpha = 145
                strokeWidth = 1.8f * scale
            }
            val spanHalf = (maxWidth * 0.34f).coerceAtMost(230f * scale)
            canvas.drawLine(centerX - spanHalf - ruleW, centerY, centerX - spanHalf, centerY, rulePaint)
            canvas.drawLine(centerX + spanHalf, centerY, centerX + spanHalf + ruleW, centerY, rulePaint)
        }
        return drawInlineBranding(
            canvas = canvas,
            centerX = centerX,
            centerY = centerY,
            maxWidth = maxWidth * 0.86f,
            scale = scale,
            input = input,
            textColor = textColor,
            accentColor = accentColor,
            typeface = typeface,
            textSizeSp = textSizeSp,
            align = Paint.Align.CENTER,
            pillBgColor = null,
            pillBorderColor = null,
            shadowColor = shadowColor,
        )
    }

    fun formatHandle(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("@")) trimmed else "@$trimmed"
    }

    fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (maxWidth <= 0f) return ""
        if (paint.measureText(text) <= maxWidth) return text
        var trimmed = text
        while (trimmed.length > 1 && paint.measureText("$trimmed…") > maxWidth) {
            trimmed = trimmed.dropLast(1)
        }
        return if (trimmed.isEmpty()) "…" else "$trimmed…"
    }

    /**
     * Builds an adaptive layout with full support for bespoke lyric presentations,
     * asymmetric cover placement, 3D tilts, custom track-info styles, and foreground overlays.
     */
    fun computeAdaptiveLayout(
        inner: RectF,
        scale: Float,
        input: ClipRenderInput,
        headerColor: Int,
        coverSizeMultiplier: Float = 1f,
        topPadding: Float = 14f * scale,
        bottomPadding: Float = 14f * scale,
        suppressDefaultCoverCard: Boolean = false,
        suppressHeaderTrackText: Boolean = false,
        lyricSurfaceStyle: ClipLyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
        coverFilter: ClipCoverFilter = ClipCoverFilter.NONE,
        forceLandscapeSideBySide: Boolean = false,
        coverShape: ClipCoverShape = ClipCoverShape.ROUNDED_RECT,
        coverBorderColor: Int? = null,
        coverBorderWidthDp: Float = 2.4f,
        lyricTextShadowColor: Int? = null,
        lyricPresentation: ClipLyricPresentation = ClipLyricPresentation.STANDARD_TRIO,
        lyricRotationDeg: Float = 0f,
        lyricTiltXDeg: Float = 0f,
        lyricTiltYDeg: Float = 0f,
        lyricFontScale: Float = 1f,
        lyricAlignOverride: Paint.Align? = null,
        lyricVerticalBias: Float = 0.5f,
        coverRotationDeg: Float = 0f,
        coverTiltXDeg: Float = 0f,
        coverTiltYDeg: Float = 0f,
        coverShadowColor: Int? = 0x55000000,
        trackInfoStyle: ClipTrackInfoStyle = ClipTrackInfoStyle.STANDARD_INLINE,
        trackAccentColor: Int? = null,
        foregroundOverlay: ((Canvas) -> Unit)? = null,
    ): ClipContentRegion {
        val isNoLyrics = input.lyrics.isEmpty()
        val isLandscape = inner.width() > inner.height() * 1.18f
        val isYouTube = input.aspectRatio.isYouTubeFormat
        val ytLyricBoost = if (isYouTube) 1.12f else 1f
        val top = inner.top + topPadding
        val bottom = inner.bottom - bottomPadding
        val availH = (bottom - top).coerceAtLeast(120f * scale)
        val availW = inner.width()

        if (isLandscape && (forceLandscapeSideBySide || !suppressDefaultCoverCard)) {
            if (isNoLyrics) {
                val coverSize = min(availH * 0.65f, availW * 0.34f) * coverSizeMultiplier
                val coverX = inner.left + maxOf(26f * scale, availW * 0.04f)
                val coverY = top + (availH - coverSize) * 0.44f
                val coverRect = RectF(coverX, coverY, coverX + coverSize, coverY + coverSize)
                val rightLeft = coverRect.right + 42f * scale
                val titleY = top + maxOf(42f * scale, availH * 0.17f)
                val artistY = titleY + 40f * scale
                val lyricRect = RectF(rightLeft, artistY + 26f * scale, inner.right - 20f * scale, bottom - 4f * scale)
                return ClipContentRegion(
                    contentBounds = inner,
                    coverRect = coverRect,
                    lyricBounds = lyricRect,
                    titleY = titleY,
                    artistY = artistY,
                    headerTextColor = headerColor,
                    suppressDefaultCoverCard = suppressDefaultCoverCard,
                    suppressHeaderTrackText = suppressHeaderTrackText,
                    lyricSurfaceStyle = lyricSurfaceStyle,
                    coverFilter = coverFilter,
                    coverShape = coverShape,
                    coverBorderColor = coverBorderColor,
                    coverBorderWidthDp = coverBorderWidthDp,
                    lyricTextShadowColor = lyricTextShadowColor,
                    forceCenterHeaderText = false,
                    lyricPresentation = lyricPresentation,
                    lyricRotationDeg = lyricRotationDeg,
                    lyricTiltXDeg = lyricTiltXDeg,
                    lyricTiltYDeg = lyricTiltYDeg,
                    lyricFontScale = lyricFontScale * ytLyricBoost,
                    lyricAlignOverride = lyricAlignOverride,
                    lyricVerticalBias = lyricVerticalBias,
                    coverRotationDeg = coverRotationDeg,
                    coverTiltXDeg = coverTiltXDeg,
                    coverTiltYDeg = coverTiltYDeg,
                    coverShadowColor = coverShadowColor,
                    trackInfoStyle = trackInfoStyle,
                    trackAccentColor = trackAccentColor,
                    foregroundOverlay = foregroundOverlay,
                )
            }

            if (forceLandscapeSideBySide || input.effectiveLayout != ClipLayoutStyle.BOTTOM_THIRD) {
                val leftPaneW = min(availW * (if (isYouTube) 0.38f else 0.34f), availH * 0.90f)
                val coverSize = min(leftPaneW * (if (isYouTube) 0.84f else 0.78f), availH * (if (isYouTube) 0.62f else 0.56f)) * coverSizeMultiplier
                val coverX = inner.left + (leftPaneW - coverSize) / 2f
                val coverY = top + (availH - coverSize) * 0.23f
                val coverRect = RectF(coverX, coverY, coverX + coverSize, coverY + coverSize)
                val titleY = coverRect.bottom + (if (isYouTube) 38f else 34f) * scale
                val artistY = titleY + (if (isYouTube) 34f else 30f) * scale
                val lyricRect = RectF(
                    inner.left + leftPaneW + 18f * scale,
                    top + 10f * scale,
                    inner.right - 12f * scale,
                    bottom - 6f * scale,
                )
                return ClipContentRegion(
                    contentBounds = RectF(inner.left, inner.top, inner.left + leftPaneW, inner.bottom),
                    coverRect = coverRect,
                    lyricBounds = lyricRect,
                    titleY = titleY,
                    artistY = artistY,
                    headerTextColor = headerColor,
                    suppressDefaultCoverCard = suppressDefaultCoverCard,
                    suppressHeaderTrackText = suppressHeaderTrackText,
                    lyricSurfaceStyle = lyricSurfaceStyle,
                    coverFilter = coverFilter,
                    coverShape = coverShape,
                    coverBorderColor = coverBorderColor,
                    coverBorderWidthDp = coverBorderWidthDp,
                    lyricTextShadowColor = lyricTextShadowColor,
                    forceCenterHeaderText = true,
                    lyricPresentation = lyricPresentation,
                    lyricRotationDeg = lyricRotationDeg,
                    lyricTiltXDeg = lyricTiltXDeg,
                    lyricTiltYDeg = lyricTiltYDeg,
                    lyricFontScale = lyricFontScale * ytLyricBoost,
                    lyricAlignOverride = lyricAlignOverride,
                    lyricVerticalBias = lyricVerticalBias,
                    coverRotationDeg = coverRotationDeg,
                    coverTiltXDeg = coverTiltXDeg,
                    coverTiltYDeg = coverTiltYDeg,
                    coverShadowColor = coverShadowColor,
                    trackInfoStyle = trackInfoStyle,
                    trackAccentColor = trackAccentColor,
                    foregroundOverlay = foregroundOverlay,
                )
            }
        }

        if (isNoLyrics) {
            val coverSize = min(availW * 0.48f, availH * 0.42f) * coverSizeMultiplier
            val coverX = inner.centerX() - coverSize / 2f
            val coverY = top + availH * 0.05f
            val coverRect = RectF(coverX, coverY, coverX + coverSize, coverY + coverSize)
            val titleY = coverRect.bottom + 46f * scale
            val artistY = titleY + 35f * scale
            val lyricRect = RectF(inner.left + 6f * scale, artistY + 26f * scale, inner.right - 6f * scale, bottom)
            return ClipContentRegion(
                contentBounds = inner,
                coverRect = coverRect,
                lyricBounds = lyricRect,
                titleY = titleY,
                artistY = artistY,
                headerTextColor = headerColor,
                suppressDefaultCoverCard = suppressDefaultCoverCard,
                suppressHeaderTrackText = suppressHeaderTrackText,
                lyricSurfaceStyle = lyricSurfaceStyle,
                coverFilter = coverFilter,
                coverShape = coverShape,
                coverBorderColor = coverBorderColor,
                coverBorderWidthDp = coverBorderWidthDp,
                lyricTextShadowColor = lyricTextShadowColor,
                forceCenterHeaderText = true,
                lyricPresentation = lyricPresentation,
                lyricRotationDeg = lyricRotationDeg,
                lyricTiltXDeg = lyricTiltXDeg,
                lyricTiltYDeg = lyricTiltYDeg,
                lyricFontScale = lyricFontScale * ytLyricBoost,
                lyricAlignOverride = lyricAlignOverride,
                lyricVerticalBias = lyricVerticalBias,
                coverRotationDeg = coverRotationDeg,
                coverTiltXDeg = coverTiltXDeg,
                coverTiltYDeg = coverTiltYDeg,
                coverShadowColor = coverShadowColor,
                trackInfoStyle = trackInfoStyle,
                trackAccentColor = trackAccentColor,
                foregroundOverlay = foregroundOverlay,
            )
        }

        val layout = input.effectiveLayout
        if (layout == ClipLayoutStyle.SPLIT_COVER_TOP) {
            val coverSize = min(availW * 0.30f, availH * 0.26f) * coverSizeMultiplier
            val coverX = inner.centerX() - coverSize / 2f
            val coverY = top + 4f * scale
            val coverRect = RectF(coverX, coverY, coverX + coverSize, coverY + coverSize)
            val titleY = coverRect.bottom + 34f * scale
            val artistY = titleY + 28f * scale
            val lyricRect = RectF(inner.left, artistY + 18f * scale, inner.right, bottom)
            return ClipContentRegion(
                contentBounds = inner,
                coverRect = coverRect,
                lyricBounds = lyricRect,
                titleY = titleY,
                artistY = artistY,
                headerTextColor = headerColor,
                suppressDefaultCoverCard = suppressDefaultCoverCard,
                suppressHeaderTrackText = suppressHeaderTrackText,
                lyricSurfaceStyle = lyricSurfaceStyle,
                coverFilter = coverFilter,
                coverShape = coverShape,
                coverBorderColor = coverBorderColor,
                coverBorderWidthDp = coverBorderWidthDp,
                lyricTextShadowColor = lyricTextShadowColor,
                forceCenterHeaderText = true,
                lyricPresentation = lyricPresentation,
                lyricRotationDeg = lyricRotationDeg,
                lyricTiltXDeg = lyricTiltXDeg,
                lyricTiltYDeg = lyricTiltYDeg,
                lyricFontScale = lyricFontScale,
                lyricAlignOverride = lyricAlignOverride,
                lyricVerticalBias = lyricVerticalBias,
                coverRotationDeg = coverRotationDeg,
                coverTiltXDeg = coverTiltXDeg,
                coverTiltYDeg = coverTiltYDeg,
                coverShadowColor = coverShadowColor,
                trackInfoStyle = trackInfoStyle,
                trackAccentColor = trackAccentColor,
                foregroundOverlay = foregroundOverlay,
            )
        }

        val compactCover = min(availW * 0.16f, availH * 0.16f).coerceIn(58f * scale, 114f * scale) * coverSizeMultiplier
        val coverRect = RectF(inner.left, top, inner.left + compactCover, top + compactCover)
        val titleY = coverRect.top + compactCover * 0.44f
        val artistY = coverRect.top + compactCover * 0.80f
        val lyricRect = RectF(inner.left, coverRect.bottom + 18f * scale, inner.right, bottom)
        return ClipContentRegion(
            contentBounds = inner,
            coverRect = coverRect,
            lyricBounds = lyricRect,
            titleY = titleY,
            artistY = artistY,
            headerTextColor = headerColor,
            suppressDefaultCoverCard = suppressDefaultCoverCard,
            suppressHeaderTrackText = suppressHeaderTrackText,
            lyricSurfaceStyle = lyricSurfaceStyle,
            coverFilter = coverFilter,
            coverShape = coverShape,
            coverBorderColor = coverBorderColor,
            coverBorderWidthDp = coverBorderWidthDp,
            lyricTextShadowColor = lyricTextShadowColor,
            forceCenterHeaderText = false,
            lyricPresentation = lyricPresentation,
            lyricRotationDeg = lyricRotationDeg,
            lyricTiltXDeg = lyricTiltXDeg,
            lyricTiltYDeg = lyricTiltYDeg,
            lyricFontScale = lyricFontScale,
            lyricAlignOverride = lyricAlignOverride,
            lyricVerticalBias = lyricVerticalBias,
            coverRotationDeg = coverRotationDeg,
            coverTiltXDeg = coverTiltXDeg,
            coverTiltYDeg = coverTiltYDeg,
            coverShadowColor = coverShadowColor,
            trackInfoStyle = trackInfoStyle,
            trackAccentColor = trackAccentColor,
            foregroundOverlay = foregroundOverlay,
        )
    }
}
