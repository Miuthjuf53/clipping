package com.metrolist.music.clip.model

import android.graphics.Bitmap
import android.graphics.Paint
import android.net.Uri
import androidx.annotation.FontRes
import com.metrolist.music.R

enum class AspectRatioOption(
    val label: String,
    val ratioWidth: Int,
    val ratioHeight: Int,
) {
    SQUARE("1:1", 1, 1),
    PORTRAIT_4_5("4:5", 4, 5),
    REELS_9_16("9:16", 9, 16),
    LANDSCAPE_16_9("YouTube", 16, 9),
    ;

    val isYouTubeFormat: Boolean
        get() = this == LANDSCAPE_16_9

    val aspectFloat: Float
        get() = ratioWidth.toFloat() / ratioHeight.toFloat()

    fun dimensions(quality: VideoQuality): Pair<Int, Int> {
        val base = quality.shortEdge
        val rawW: Int
        val rawH: Int
        when (this) {
            SQUARE -> {
                rawW = base
                rawH = base
            }
            PORTRAIT_4_5 -> {
                rawW = base
                rawH = (base * 5) / 4
            }
            REELS_9_16 -> {
                rawW = base
                rawH = (base * 16) / 9
            }
            LANDSCAPE_16_9 -> {
                rawW = (base * 16) / 9
                rawH = base
            }
        }
        // H.264 encoders require even dimensions (multiple of 2, ideally 16-aligned or at least even)
        val evenW = if (rawW % 2 == 0) rawW else rawW + 1
        val evenH = if (rawH % 2 == 0) rawH else rawH + 1
        return evenW to evenH
    }
}

enum class ClipCreationMode(val label: String) {
    LYRICS_VIDEO("Lyrics Video"),
    VISUALIZER_ONLY("Visualizer Only"),
}

enum class VideoQuality(
    val label: String,
    val shortEdge: Int,
    val bitrateBps: Int,
) {
    HD_720("720p", 720, 7_500_000),
    FHD_1080("1080p", 1080, 14_000_000),
    ;

    fun bitrateFor(
        fps: Int,
        tier: VideoBitrateTier = VideoBitrateTier.HIGH,
    ): Int {
        val baseAt30 = bitrateBps.toDouble()
        val fpsScale = when {
            fps >= 60 -> 1.45
            fps <= 24 -> 0.88
            else -> 1.0
        }
        return (baseAt30 * fpsScale * tier.multiplier).toInt()
    }
}

enum class VideoBitrateTier(
    val label: String,
    val multiplier: Float,
) {
    BALANCED("Balanced", 0.78f),
    HIGH("High", 1.0f),
    STUDIO("Studio", 1.32f),
}

enum class VideoFps(val fps: Int) {
    FPS_24(24),
    FPS_30(30),
    FPS_60(60),
}

enum class SocialPlatform(
    val label: String,
    val shortCode: String,
) {
    NONE("None", ""),
    INSTAGRAM("Instagram", "IG"),
    TIKTOK("TikTok", "TT"),
    YOUTUBE("YouTube", "YT"),
    X("X", "X"),
    MUSIC("Music", "♪"),
}

enum class ClipFontOption(
    val id: String,
    val displayName: String,
    @FontRes val fontRes: Int,
) {
    VT323("vt323", "Nokia Pixel", R.font.vt323),
    PRESS_START("press_start", "8-Bit Arcade", R.font.press_start_2p),
    NOTO_SANS("noto_sans", "Classic Sans", R.font.noto_sans),
    ORBITRON("orbitron", "Orbitron Synth", R.font.orbitron),
    PLAYFAIR("playfair", "Playfair Serif", R.font.playfair_display),
    SPECIAL_ELITE("special_elite", "Typewriter", R.font.special_elite),
    PERMANENT_MARKER("permanent_marker", "Marker Script", R.font.permanent_marker),
    JETBRAINS_MONO("jetbrains_mono", "Terminal Mono", R.font.jetbrains_mono),
    PLUS_JAKARTA("plus_jakarta", "Jakarta Clean", R.font.plus_jakarta_sans),
    BANGERS("bangers", "Comic Bangers", R.font.bangers),
    CORMORANT("cormorant", "Cinema Serif", R.font.cormorant_garamond),
    RIGHTEOUS("righteous", "Vaporwave", R.font.righteous),
    BBH_BARTLE("bbh_bartle", "Bartle Display", R.font.bbh_bartle_regular),
}

enum class LyricAnimationStyle(val label: String) {
    WORD_HIGHLIGHT("Word Glow"),
    KARAOKE_FILL("Karaoke Fill"),
    TYPEWRITER("Typewriter"),
    BOUNCE_POP("Bounce Pop"),
    SLIDE_UP("Slide Up"),
    FADE_GLOW("Fade Glow"),
    GLITCH_PULSE("Glitch Pulse"),
    STATIC_CLEAN("Crisp Cut"),
}

enum class ClipLayoutStyle(val label: String) {
    CENTERED_HERO("Centered"),
    BOTTOM_THIRD("Bottom Third"),
    SPLIT_COVER_TOP("Split Card"),
    CARD_FLOATING("Framed Card"),
    MINIMAL_EDITORIAL("Editorial"),
}

enum class ClipBackgroundStyle(val label: String) {
    THEME_DEFAULT("Theme"),
    ALBUM_BLUR("Album Blur"),
    SOLID_CUSTOM("Solid"),
    GRADIENT_CUSTOM("Gradient"),
}

enum class ClipVisualizerPattern(val label: String) {
    AUTO("Auto (Theme)"),
    SPECTRUM_BARS("Spectrum Curtain"),
    RADIAL_ORBITAL("Orbital Mandala"),
    OSCILLOSCOPE_RIBBON("Oscilloscope"),
    HORIZON_TERRAIN("3D Horizon Grid"),
    ANALOG_VU_DECK("Stereo VU & Reels"),
    PARTICLE_CONSTELLATION("Constellation"),
    PIXEL_MATRIX("Pixel Equalizer"),
    PRISM_SHARDS("Prism Mirror"),
}

enum class ClipThemeMood(val label: String) {
    ALL("All"),
    ROMANTIC("Romantic"),
    SAD("Sad"),
    CHILL("Chill"),
    HYPE("Hype"),
    RETRO("Retro"),
    WILD("Wild"),
}

enum class ClipFrameStyle {
    NOKIA_LCD,
    RETRO_ARCADE,
    WINDOWS_XP,
    NEON_SYNTHWAVE,
    CINEMATIC_CITY,
    TYPEWRITER_PAPER,
    CASSETTE_TAPE,
    TERMINAL_HACKER,
    MINIMAL_CLEAN,
    COMIC_POP,
    VINTAGE_FILM,
    VAPORWAVE,
    VHS_CAMCORDER,
    VINYL_TURNTABLE,
    CRT_CABINET,
    GAME_BOY,
    MP3_CLICK_WHEEL,
    CHAT_APP,
    NOTEBOOK_DOODLES,
    NEON_BAR_SIGN,
    NEWSPAPER,
    FILM_NOIR,
    RETRO_RADIO,
    SPLIT_FLAP,
    KARAOKE_BAR,
    BLUEPRINT,
    MISSION_CONTROL,
    POLAROID_WALL,
    MOVIE_SUBTITLE,
    HOLOGRAPHIC_CD,
    KALEIDOSCOPE_PRISM,
    MATRIX_MAINFRAME,
    THERMAL_INFRARED,
    PUNK_ZINE_RANSOM,
    LIQUID_CHROME_Y3K,
    MANGA_SPEED_PANEL,
    BIOLUMINESCENT_ABYSS,
    SOLAR_ECLIPSE,
    SYNTH_OSCILLOSCOPE,
    TAROT_MYSTIC,
    ANIME_MECHA_HUD,
    RECEIPT_THERMAL,
    STAINED_GLASS,
    FIREWATCH_TOPO,
    GLITCH_DATAMOSH,
    ETCH_A_SKETCH,
    WATERCOLOR_WASH,
    CYBER_HEX_SWARM,
    CAR_DASHBOARD_NIGHT,
    ORIGAMI_FOLDED,
    // Mood & Expanded Creative Themes (16 -> 66)
    LOVE_LETTER_WAX,
    ROSE_PETAL_VELVET,
    CANDLELIGHT_DINNER,
    STARLIGHT_SERENADE,
    CHERRY_BLOSSOM_SPRING,
    RAINY_WINDOW_BLUES,
    BROKEN_NEON_HEART,
    MIDNIGHT_LOFI_ROOM,
    FADED_MEMORY_ASH,
    AURORA_BOREALIS,
    GOLDEN_HOUR_DREAM,
    DISCO_MIRROR_BALL,
    CHALKBOARD_CAFE,
    GALAXY_NEBULA,
    CYBER_BILLBOARD_TOKYO,
    EMBROIDERED_DENIM,
    // Distinctive Editorial, Print, Deco & Spatial Themes (8 -> 74 total)
    SWISS_BRUTALIST,
    BOTANICAL_HERBARIUM,
    RISOGRAPH_DUOTONE,
    ART_DECO_GOLD,
    KINETIC_MONO_BLOCK,
    UKIYO_WOODBLOCK,
    FM_BROADCAST_DECK,
    FROSTED_GLASS_PRISM,
    // Luminous Lighting, Refraction & Reflection Themes (8 -> 82 total)
    PRISM_CAUSTIC_GLASS,
    VELVET_STAGE_SPOTLIGHT,
    LANTERN_RIVER_NIGHT,
    MOONLIT_TIDEPOOL,
    NEON_RAIN_PUDDLE,
    OPAL_AURORA_PEARL,
    SOLAR_HALO_CORONA,
    AMBER_LASER_GRID,
    // Atmospheric, Architectural, Futuristic, Dreamy, Abstract & Retro Expansion (24 -> 106 total)
    ANALOG_DARKROOM_RED,
    RAINY_SUBWAY_REFLECTION,
    DESERT_MIRAGE_HEAT,
    ABYSSAL_SONAR_RADAR,
    MONOLITH_OBSIDIAN_GOLD,
    BAUHAUS_KINETIC_PRIMARY,
    ALABASTER_GALLERY_PLINTH,
    BRUTAL_CONCRETE_TAPE,
    NEURAL_SYNAPSE_WEB,
    QUANTUM_WIREFRAME_VOID,
    CHROMATIC_LIQUID_MERCURY,
    HOLO_PRISM_SHATTER,
    PASTEL_CLOUDS_DAYDREAM,
    VELVET_MIDNIGHT_RAIN,
    FIREFLY_MEADOW_DUSK,
    FROSTED_WINTER_GLASS,
    TOPOGRAPHIC_GOLD_CONTOUR,
    KINETIC_OP_ART_WAVE,
    STAINED_OIL_IMPRESSION,
    PAPER_COLLAGE_CUTOUT,
    ACID_RAVE_STROBE,
    CASSETTE_WALKMAN_CHROME,
    BROADCAST_TELETEXT_90S,
    JUKEBOX_NEON_CHROME,
    // Editorial, Gallery, Stage & Kinetic Typography Expansion (12 -> 118 total)
    OBSIDIAN_VINYL_GALLERY,
    SWISS_KINETIC_POSTER,
    PARISIAN_CAFE_JOURNAL,
    MIDNIGHT_JAZZ_CLUB,
    SCANDI_FROST_STUDIO,
    MONOCHROME_ZINE_PRESS,
    TERRACOTTA_SUN_VILLA,
    BROADWAY_MARQUEE_GOLD,
    INDIGO_INK_SCROLL,
    SILVER_GELATIN_CONTACT,
    CRIMSON_VELVET_THEATER,
    COPPER_STUDIO_MIXER,
    // Futuristic, Orbital, Optical & Stadium Expansion (12 -> 130 total)
    PRISM_ORBITAL_RING,
    CYBER_KATANA_SLASH,
    LASER_CHAMBER_VIOLET,
    COBALT_SIGNAL_TOWER,
    HOLO_GRID_SCANNER,
    AMBER_TAPE_REEL_70S,
    EMERALD_GLASS_ATRIUM,
    HYPER_POP_CAPSULE,
    CELESTIAL_ORRERY_BLUE,
    VAPOR_PALM_RESORT,
    CHROME_STADIUM_JUMBO,
    STORM_LIGHTNING_MONO,
    // Avant-Garde, Architectural, Tactile Print & Analog Hi-Fi Expansion (12 -> 142 total)
    OBSIDIAN_ECLIPSE_RING,
    KINETIC_SWISS_TYPE_RED,
    CYBER_MECHA_COCKPIT_V2,
    LIQUID_AMBER_LAVA,
    AURORA_CRYSTAL_CATHEDRAL,
    RISO_PUNK_COLLAGE,
    ANALOG_VU_CONSOLE,
    TOKYO_MIDNIGHT_RAIN_CAR,
    VELVET_OPERA_STAGE,
    HOLO_SPHERE_MATRIX,
    BOTANICAL_GOLD_PRESS,
    RETRO_CASSETTE_DECK_HI_FI,
}

enum class ClipThumbnailStyle(val label: String) {
    AUTO("Auto (Theme)"),
    VINYL_DISC_SHOWCASE("Vinyl Sleeve"),
    POSTER_TYPOGRAPHY_HERO("Poster Headline"),
    OBI_SLEEVE_EDITORIAL("OBI Magazine"),
    SPOTLIGHT_HALO_CENTER("Spotlight Halo"),
    SWISS_GRID_POSTER("Swiss Grid"),
    ART_DECO_MARQUEE("Art Deco Gold"),
    GLASS_AURORA_CARD("Spatial Glass"),
    CINEMA_WIDESCREEN_STAGE("Cinema Stage"),
    NEON_SPLIT_POSTER("Split Poster"),
    WAVEFORM_STAGE_BANNER("Spectrum Stage"),
    CASSETTE_TAPE_FEATURE("Cassette Feature"),
    CD_JEWEL_CASE_3D("CD Jewel Case"),
    MONUMENTAL_CENTER_DISC("Center Turntable"),
    CYBER_HUD_BROADCAST("Player Broadcast"),
    COLLAGE_DIAGONAL_STRIP("Diagonal Collage"),
    MINIMAL_LUXE_GALLERY("Studio Minimal"),
    FULL_BLEED_CINEMA("Full-Bleed Stage"),
    DUOTONE_COVER_SPLIT("Duotone Split"),
    VINYL_PEEK_CLOSEUP("Big Turntable"),
    LYRIC_QUOTE_POSTER("Lyric Hook"),
    NEON_BILLBOARD_MARQUEE("Billboard Glow"),
    ALBUM_CENTERSTAGE_GLOW("Hero Centerstage"),
    MAGAZINE_COVER_EDITION("Cover Issue"),
    STUDIO_MIXER_DECK("Studio Console"),
    ANALOG_TAPE_REEL_HERO("Tape Reels"),
}

enum class ClipThumbnailPaletteMode(val label: String) {
    THEME_MATCHED("Theme Match"),
    COVER_ADAPTIVE("Cover Glow"),
    CINEMA_CONTRAST("Stage Pop"),
}

enum class ClipThumbnailLightingStyle(val label: String) {
    STUDIO_GLOW("Studio Glow"),
    DRAMATIC_NOIR("Dramatic Noir"),
    PRISM_FLARE("Prism Flare"),
    CLEAN_EDITORIAL("Clean Crisp"),
}

enum class ClipThumbnailModeLabel(
    val optionLabel: String,
    val badgeText: String?,
    val isVisualizerMode: Boolean?,
) {
    AUTO("Auto (Track)", null, null),
    WITH_LYRICS("With Lyrics", "WITH LYRICS", false),
    LYRIC_EDITION("Lyrics Edition", "LYRICS EDITION", false),
    SING_ALONG("Sing-Along Mix", "SING-ALONG MIX", false),
    ON_SCREEN_LYRICS("Sung Lyrics", "ON-SCREEN LYRICS", false),
    AUDIO_VISUALIZER("Visualizer", "AUDIO VISUALIZER", true),
    SOUNDWAVE_MIX("Soundwave Mix", "SOUNDWAVE MIX", true),
    HI_FI_SPECTRUM("Hi-Fi Spectrum", "HI-FI SPECTRUM", true),
    ;

    fun resolveBadgeText(hasLyrics: Boolean): String =
        badgeText ?: if (hasLyrics) "WITH LYRICS" else "SOUNDWAVE MIX"

    fun resolveIsVisualizer(hasLyrics: Boolean): Boolean =
        isVisualizerMode ?: !hasLyrics
}

data class ClipWordTiming(
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val hasTrailingSpace: Boolean = true,
)

data class ClipLyricLine(
    val index: Int,
    val startMs: Long,
    val endMs: Long,
    val text: String,
    val words: List<ClipWordTiming>,
)

data class ClipCustomization(
    val creationMode: ClipCreationMode = ClipCreationMode.LYRICS_VIDEO,
    val backgroundStyle: ClipBackgroundStyle = ClipBackgroundStyle.THEME_DEFAULT,
    val customBgColorPrimary: Int? = null,
    val customBgColorSecondary: Int? = null,
    val customFont: ClipFontOption? = null,
    val customPrimaryTextColor: Int? = null,
    val customHighlightTextColor: Int? = null,
    val customAccentColor: Int? = null,
    val customAnimation: LyricAnimationStyle? = null,
    val customLayout: ClipLayoutStyle? = null,
    val wordByWordOverride: Boolean? = null,
    val thumbnailStyle: ClipThumbnailStyle = ClipThumbnailStyle.AUTO,
    val thumbnailModeLabel: ClipThumbnailModeLabel = ClipThumbnailModeLabel.AUTO,
    val thumbnailPaletteMode: ClipThumbnailPaletteMode = ClipThumbnailPaletteMode.THEME_MATCHED,
    val thumbnailLightingStyle: ClipThumbnailLightingStyle = ClipThumbnailLightingStyle.STUDIO_GLOW,
    val thumbnailShowPlayCta: Boolean = true,
    val thumbnailShowSpectrum: Boolean = true,
    val thumbnailKickerText: String = "",
    val audioReactivity: AudioReactivityLevel = AudioReactivityLevel.AUTO,
    val visualizerPattern: ClipVisualizerPattern = ClipVisualizerPattern.AUTO,
) {
    val isCustomized: Boolean
        get() = backgroundStyle != ClipBackgroundStyle.THEME_DEFAULT ||
            customBgColorPrimary != null ||
            customBgColorSecondary != null ||
            customFont != null ||
            customPrimaryTextColor != null ||
            customHighlightTextColor != null ||
            customAccentColor != null ||
            customAnimation != null ||
            customLayout != null ||
            wordByWordOverride != null ||
            audioReactivity != AudioReactivityLevel.AUTO ||
            visualizerPattern != ClipVisualizerPattern.AUTO
}

data class ClipBranding(
    val channelName: String = "",
    val handle: String = "",
    val platform: SocialPlatform = SocialPlatform.INSTAGRAM,
    val logoBitmap: Bitmap? = null,
    val logoUriString: String? = null,
) {
    val hasAnyBranding: Boolean
        get() = channelName.isNotBlank() || handle.isNotBlank() || logoBitmap != null

    val effectiveChannelLabel: String
        get() = channelName.trim().ifBlank {
            handle.trim().removePrefix("@")
        }
}

data class ClipRenderInput(
    val songId: String,
    val title: String,
    val artist: String,
    val albumTitle: String?,
    val coverArt: Bitmap?,
    val blurredCoverArt: Bitmap?,
    val lyrics: List<ClipLyricLine>,
    val clipStartMs: Long,
    val clipEndMs: Long,
    val songDurationMs: Long,
    val theme: com.metrolist.music.clip.theme.ClipThemeConfig,
    val customization: ClipCustomization,
    val branding: ClipBranding,
    val aspectRatio: AspectRatioOption,
    val audioTimeline: ClipAudioTimeline? = null,
) {
    val creationMode: ClipCreationMode
        get() = customization.creationMode

    val showLyrics: Boolean
        get() = creationMode != ClipCreationMode.VISUALIZER_ONLY && lyrics.isNotEmpty()

    val isVisualizerOnly: Boolean
        get() = !showLyrics

    val effectiveFont: ClipFontOption
        get() = customization.customFont ?: theme.font

    val effectiveBgPrimary: Int
        get() = customization.customBgColorPrimary ?: theme.backgroundColorPrimary

    val effectiveBgSecondary: Int
        get() = customization.customBgColorSecondary ?: theme.backgroundColorSecondary

    val effectivePrimaryTextColor: Int
        get() = customization.customPrimaryTextColor ?: theme.primaryTextColor

    val effectiveHighlightTextColor: Int
        get() = customization.customHighlightTextColor ?: theme.highlightTextColor

    val effectiveAccentColor: Int
        get() = customization.customAccentColor ?: theme.accentColor

    val effectiveAnimation: LyricAnimationStyle
        get() = customization.customAnimation ?: theme.defaultAnimation

    val effectiveLayout: ClipLayoutStyle
        get() = customization.customLayout ?: theme.defaultLayout

    val effectiveWordByWord: Boolean
        get() = customization.wordByWordOverride ?: theme.wordByWordDefault

    val effectiveTextAlign: Paint.Align
        get() = when (effectiveLayout) {
            ClipLayoutStyle.BOTTOM_THIRD, ClipLayoutStyle.MINIMAL_EDITORIAL -> Paint.Align.LEFT
            else -> theme.textAlign
        }
}

sealed interface ExportState {
    data object Idle : ExportState
    data class Rendering(val progress: Float, val stage: String) : ExportState
    data class Completed(
        val outputUri: Uri,
        val displayPath: String,
        val thumbnailUri: Uri? = null,
        val thumbnailDisplayPath: String? = null,
    ) : ExportState
    data class Error(val message: String) : ExportState
}

sealed interface ThumbnailState {
    data object Idle : ThumbnailState
    data object Saving : ThumbnailState
    data class Saved(val outputUri: Uri, val displayPath: String) : ThumbnailState
    data class Error(val message: String) : ThumbnailState
}
