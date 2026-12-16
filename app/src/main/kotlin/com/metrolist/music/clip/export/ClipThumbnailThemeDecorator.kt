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
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.ClipThumbnailStyle
import com.metrolist.music.clip.render.ClipCoverFilter
import com.metrolist.music.clip.render.ClipCoverShape
import com.metrolist.music.clip.render.ClipDepth3dEffects
import com.metrolist.music.clip.render.ClipRenderPrimitives
import com.metrolist.music.clip.render.ClipTypefaceCache
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal enum class ThumbnailBackdropMotif {
    SWISS_ARCHITECT,
    SUNBURST_DECO,
    RISO_HALFTONE,
    NEON_HORIZON,
    AURORA_STARS,
    BOTANICAL_PRESSED,
    FILM_SPROCKET,
    HARDWARE_BEZEL,
    CYBER_HUD_GRID,
    LIQUID_CHROME_RIBBON,
    WATERCOLOR_BLOOM,
    TELETEXT_MOSAIC,
    RAIN_PUDDLE_NEON,
    SONAR_RADAR,
    TORN_COLLAGE,
    PRISM_FACETS,
}

internal enum class ThumbnailCornerOrnament {
    NONE,
    DECO_CORNERS,
    HUD_BRACKETS,
    PIXEL_CORNERS,
    TAPE_STRIPS,
    FILM_TICKS,
    HANKO_STAMP,
    CHROME_RIVETS,
}

internal object ClipThumbnailThemeDecorator {

    fun defaultThumbnailStyleFor(
        frameStyle: ClipFrameStyle,
        mood: ClipThemeMood,
    ): ClipThumbnailStyle = when (frameStyle) {
        ClipFrameStyle.VINYL_TURNTABLE, ClipFrameStyle.OBSIDIAN_VINYL_GALLERY,
        ClipFrameStyle.MIDNIGHT_JAZZ_CLUB ->
            ClipThumbnailStyle.VINYL_PEEK_CLOSEUP

        ClipFrameStyle.AMBER_TAPE_REEL_70S, ClipFrameStyle.FM_BROADCAST_DECK,
        ClipFrameStyle.RETRO_CASSETTE_DECK_HI_FI ->
            ClipThumbnailStyle.ANALOG_TAPE_REEL_HERO

        ClipFrameStyle.JUKEBOX_NEON_CHROME ->
            ClipThumbnailStyle.MONUMENTAL_CENTER_DISC

        ClipFrameStyle.RETRO_RADIO,
        ClipFrameStyle.MP3_CLICK_WHEEL ->
            ClipThumbnailStyle.VINYL_DISC_SHOWCASE

        ClipFrameStyle.CASSETTE_TAPE, ClipFrameStyle.CASSETTE_WALKMAN_CHROME ->
            ClipThumbnailStyle.CASSETTE_TAPE_FEATURE

        ClipFrameStyle.HOLOGRAPHIC_CD, ClipFrameStyle.LIQUID_CHROME_Y3K,
        ClipFrameStyle.CHROMATIC_LIQUID_MERCURY ->
            ClipThumbnailStyle.CD_JEWEL_CASE_3D

        ClipFrameStyle.SWISS_BRUTALIST, ClipFrameStyle.KINETIC_MONO_BLOCK,
        ClipFrameStyle.BLUEPRINT,
        ClipFrameStyle.RECEIPT_THERMAL, ClipFrameStyle.BAUHAUS_KINETIC_PRIMARY ->
            ClipThumbnailStyle.SWISS_GRID_POSTER

        ClipFrameStyle.NEWSPAPER, ClipFrameStyle.ALABASTER_GALLERY_PLINTH,
        ClipFrameStyle.PARISIAN_CAFE_JOURNAL, ClipFrameStyle.MONOCHROME_ZINE_PRESS,
        ClipFrameStyle.BOTANICAL_GOLD_PRESS ->
            ClipThumbnailStyle.MAGAZINE_COVER_EDITION

        ClipFrameStyle.ART_DECO_GOLD, ClipFrameStyle.CANDLELIGHT_DINNER,
        ClipFrameStyle.TAROT_MYSTIC, ClipFrameStyle.STAINED_GLASS,
        ClipFrameStyle.VINTAGE_FILM, ClipFrameStyle.MONOLITH_OBSIDIAN_GOLD ->
            ClipThumbnailStyle.ART_DECO_MARQUEE

        ClipFrameStyle.UKIYO_WOODBLOCK, ClipFrameStyle.BOTANICAL_HERBARIUM,
        ClipFrameStyle.MANGA_SPEED_PANEL,
        ClipFrameStyle.ORIGAMI_FOLDED ->
            ClipThumbnailStyle.OBI_SLEEVE_EDITORIAL

        ClipFrameStyle.CYBER_BILLBOARD_TOKYO, ClipFrameStyle.NEON_BAR_SIGN,
        ClipFrameStyle.BROADWAY_MARQUEE_GOLD, ClipFrameStyle.CHROME_STADIUM_JUMBO ->
            ClipThumbnailStyle.NEON_BILLBOARD_MARQUEE

        ClipFrameStyle.MOVIE_SUBTITLE, ClipFrameStyle.LOVE_LETTER_WAX,
        ClipFrameStyle.RAINY_WINDOW_BLUES, ClipFrameStyle.PARISIAN_CAFE_JOURNAL,
        ClipFrameStyle.FADED_MEMORY_ASH, ClipFrameStyle.TYPEWRITER_PAPER,
        ClipFrameStyle.CHALKBOARD_CAFE, ClipFrameStyle.NOTEBOOK_DOODLES ->
            ClipThumbnailStyle.LYRIC_QUOTE_POSTER

        ClipFrameStyle.POLAROID_WALL, ClipFrameStyle.PAPER_COLLAGE_CUTOUT,
        ClipFrameStyle.BRUTAL_CONCRETE_TAPE, ClipFrameStyle.EMBROIDERED_DENIM ->
            ClipThumbnailStyle.COLLAGE_DIAGONAL_STRIP

        ClipFrameStyle.FROSTED_GLASS_PRISM, ClipFrameStyle.CHERRY_BLOSSOM_SPRING,
        ClipFrameStyle.WATERCOLOR_WASH, ClipFrameStyle.OPAL_AURORA_PEARL,
        ClipFrameStyle.PRISM_CAUSTIC_GLASS, ClipFrameStyle.PASTEL_CLOUDS_DAYDREAM,
        ClipFrameStyle.FROSTED_WINTER_GLASS ->
            ClipThumbnailStyle.GLASS_AURORA_CARD

        ClipFrameStyle.MINIMAL_CLEAN, ClipFrameStyle.ALABASTER_GALLERY_PLINTH,
        ClipFrameStyle.TOPOGRAPHIC_GOLD_CONTOUR ->
            ClipThumbnailStyle.MINIMAL_LUXE_GALLERY

        ClipFrameStyle.COMIC_POP, ClipFrameStyle.PUNK_ZINE_RANSOM,
        ClipFrameStyle.GLITCH_DATAMOSH, ClipFrameStyle.KINETIC_OP_ART_WAVE ->
            ClipThumbnailStyle.POSTER_TYPOGRAPHY_HERO

        ClipFrameStyle.NEON_SYNTHWAVE, ClipFrameStyle.RISOGRAPH_DUOTONE,
        ClipFrameStyle.THERMAL_INFRARED, ClipFrameStyle.CYBER_KATANA_SLASH,
        ClipFrameStyle.LASER_CHAMBER_VIOLET, ClipFrameStyle.HYPER_POP_CAPSULE,
        ClipFrameStyle.ACID_RAVE_STROBE ->
            ClipThumbnailStyle.DUOTONE_COVER_SPLIT

        ClipFrameStyle.SYNTH_OSCILLOSCOPE, ClipFrameStyle.COPPER_STUDIO_MIXER,
        ClipFrameStyle.ANALOG_VU_CONSOLE ->
            ClipThumbnailStyle.STUDIO_MIXER_DECK

        ClipFrameStyle.KARAOKE_BAR, ClipFrameStyle.DISCO_MIRROR_BALL ->
            ClipThumbnailStyle.WAVEFORM_STAGE_BANNER

        ClipFrameStyle.TERMINAL_HACKER, ClipFrameStyle.MATRIX_MAINFRAME,
        ClipFrameStyle.MISSION_CONTROL, ClipFrameStyle.ANIME_MECHA_HUD,
        ClipFrameStyle.ABYSSAL_SONAR_RADAR, ClipFrameStyle.NEURAL_SYNAPSE_WEB,
        ClipFrameStyle.BROADCAST_TELETEXT_90S, ClipFrameStyle.CHAT_APP,
        ClipFrameStyle.RETRO_ARCADE, ClipFrameStyle.NOKIA_LCD,
        ClipFrameStyle.GAME_BOY, ClipFrameStyle.CRT_CABINET,
        ClipFrameStyle.SPLIT_FLAP ->
            ClipThumbnailStyle.CYBER_HUD_BROADCAST

        ClipFrameStyle.CINEMATIC_CITY, ClipFrameStyle.GALAXY_NEBULA,
        ClipFrameStyle.FIREWATCH_TOPO,
        ClipFrameStyle.GOLDEN_HOUR_DREAM,
        ClipFrameStyle.VELVET_STAGE_SPOTLIGHT, ClipFrameStyle.LANTERN_RIVER_NIGHT ->
            ClipThumbnailStyle.FULL_BLEED_CINEMA

        ClipFrameStyle.STARLIGHT_SERENADE, ClipFrameStyle.AURORA_BOREALIS,
        ClipFrameStyle.SOLAR_ECLIPSE, ClipFrameStyle.SOLAR_HALO_CORONA,
        ClipFrameStyle.OBSIDIAN_ECLIPSE_RING ->
            ClipThumbnailStyle.ALBUM_CENTERSTAGE_GLOW

        ClipFrameStyle.CAR_DASHBOARD_NIGHT, ClipFrameStyle.MOONLIT_TIDEPOOL,
        ClipFrameStyle.ANALOG_DARKROOM_RED, ClipFrameStyle.RAINY_SUBWAY_REFLECTION,
        ClipFrameStyle.VELVET_MIDNIGHT_RAIN, ClipFrameStyle.FILM_NOIR,
        ClipFrameStyle.VHS_CAMCORDER ->
            ClipThumbnailStyle.CINEMA_WIDESCREEN_STAGE

        ClipFrameStyle.VAPORWAVE, ClipFrameStyle.BROKEN_NEON_HEART,
        ClipFrameStyle.CYBER_HEX_SWARM, ClipFrameStyle.NEON_RAIN_PUDDLE,
        ClipFrameStyle.AMBER_LASER_GRID, ClipFrameStyle.QUANTUM_WIREFRAME_VOID,
        ClipFrameStyle.HOLO_PRISM_SHATTER ->
            ClipThumbnailStyle.NEON_SPLIT_POSTER

        ClipFrameStyle.DESERT_MIRAGE_HEAT, ClipFrameStyle.FIREFLY_MEADOW_DUSK,
        ClipFrameStyle.TERRACOTTA_SUN_VILLA, ClipFrameStyle.PRISM_ORBITAL_RING,
        ClipFrameStyle.CELESTIAL_ORRERY_BLUE ->
            ClipThumbnailStyle.SPOTLIGHT_HALO_CENTER

        ClipFrameStyle.SWISS_KINETIC_POSTER ->
            ClipThumbnailStyle.SWISS_GRID_POSTER

        ClipFrameStyle.INDIGO_INK_SCROLL ->
            ClipThumbnailStyle.OBI_SLEEVE_EDITORIAL

        ClipFrameStyle.CRIMSON_VELVET_THEATER ->
            ClipThumbnailStyle.ART_DECO_MARQUEE

        ClipFrameStyle.SCANDI_FROST_STUDIO ->
            ClipThumbnailStyle.MINIMAL_LUXE_GALLERY

        ClipFrameStyle.SILVER_GELATIN_CONTACT, ClipFrameStyle.STORM_LIGHTNING_MONO,
        ClipFrameStyle.VAPOR_PALM_RESORT ->
            ClipThumbnailStyle.CINEMA_WIDESCREEN_STAGE

        ClipFrameStyle.COBALT_SIGNAL_TOWER, ClipFrameStyle.HOLO_GRID_SCANNER ->
            ClipThumbnailStyle.CYBER_HUD_BROADCAST

        ClipFrameStyle.EMERALD_GLASS_ATRIUM ->
            ClipThumbnailStyle.GLASS_AURORA_CARD

        ClipFrameStyle.KINETIC_SWISS_TYPE_RED ->
            ClipThumbnailStyle.SWISS_GRID_POSTER

        ClipFrameStyle.CYBER_MECHA_COCKPIT_V2 ->
            ClipThumbnailStyle.CYBER_HUD_BROADCAST

        ClipFrameStyle.LIQUID_AMBER_LAVA ->
            ClipThumbnailStyle.FULL_BLEED_CINEMA

        ClipFrameStyle.AURORA_CRYSTAL_CATHEDRAL ->
            ClipThumbnailStyle.GLASS_AURORA_CARD

        ClipFrameStyle.RISO_PUNK_COLLAGE ->
            ClipThumbnailStyle.DUOTONE_COVER_SPLIT

        ClipFrameStyle.TOKYO_MIDNIGHT_RAIN_CAR ->
            ClipThumbnailStyle.CINEMA_WIDESCREEN_STAGE

        ClipFrameStyle.VELVET_OPERA_STAGE ->
            ClipThumbnailStyle.ART_DECO_MARQUEE

        ClipFrameStyle.HOLO_SPHERE_MATRIX ->
            ClipThumbnailStyle.NEON_SPLIT_POSTER

        else -> when (mood) {
            ClipThemeMood.ROMANTIC -> ClipThumbnailStyle.LYRIC_QUOTE_POSTER
            ClipThemeMood.SAD -> ClipThumbnailStyle.FULL_BLEED_CINEMA
            ClipThemeMood.CHILL -> ClipThumbnailStyle.GLASS_AURORA_CARD
            ClipThemeMood.HYPE -> ClipThumbnailStyle.DUOTONE_COVER_SPLIT
            ClipThemeMood.RETRO -> ClipThumbnailStyle.VINYL_PEEK_CLOSEUP
            ClipThemeMood.WILD, ClipThemeMood.ALL -> ClipThumbnailStyle.NEON_SPLIT_POSTER
        }
    }

    fun coverShapeFor(frameStyle: ClipFrameStyle): ClipCoverShape = when (frameStyle) {
        ClipFrameStyle.VINYL_TURNTABLE, ClipFrameStyle.HOLOGRAPHIC_CD,
        ClipFrameStyle.AURORA_BOREALIS, ClipFrameStyle.SOLAR_ECLIPSE,
        ClipFrameStyle.DISCO_MIRROR_BALL, ClipFrameStyle.MOONLIT_TIDEPOOL,
        ClipFrameStyle.SOLAR_HALO_CORONA, ClipFrameStyle.ABYSSAL_SONAR_RADAR,
        ClipFrameStyle.CHROMATIC_LIQUID_MERCURY, ClipFrameStyle.PASTEL_CLOUDS_DAYDREAM,
        ClipFrameStyle.COBALT_SIGNAL_TOWER, ClipFrameStyle.AMBER_TAPE_REEL_70S,
        ClipFrameStyle.CELESTIAL_ORRERY_BLUE, ClipFrameStyle.OBSIDIAN_ECLIPSE_RING,
        ClipFrameStyle.HOLO_SPHERE_MATRIX -> ClipCoverShape.CIRCLE

        ClipFrameStyle.LOVE_LETTER_WAX, ClipFrameStyle.ROSE_PETAL_VELVET,
        ClipFrameStyle.BROKEN_NEON_HEART, ClipFrameStyle.HYPER_POP_CAPSULE -> ClipCoverShape.HEART

        ClipFrameStyle.BOTANICAL_HERBARIUM, ClipFrameStyle.STAINED_GLASS,
        ClipFrameStyle.GOLDEN_HOUR_DREAM, ClipFrameStyle.LANTERN_RIVER_NIGHT,
        ClipFrameStyle.DESERT_MIRAGE_HEAT, ClipFrameStyle.ALABASTER_GALLERY_PLINTH,
        ClipFrameStyle.VELVET_MIDNIGHT_RAIN, ClipFrameStyle.FIREFLY_MEADOW_DUSK,
        ClipFrameStyle.JUKEBOX_NEON_CHROME, ClipFrameStyle.MIDNIGHT_JAZZ_CLUB,
        ClipFrameStyle.TERRACOTTA_SUN_VILLA, ClipFrameStyle.CRIMSON_VELVET_THEATER,
        ClipFrameStyle.EMERALD_GLASS_ATRIUM, ClipFrameStyle.AURORA_CRYSTAL_CATHEDRAL,
        ClipFrameStyle.VELVET_OPERA_STAGE, ClipFrameStyle.BOTANICAL_GOLD_PRESS -> ClipCoverShape.ARCH

        ClipFrameStyle.ART_DECO_GOLD, ClipFrameStyle.RISOGRAPH_DUOTONE,
        ClipFrameStyle.KALEIDOSCOPE_PRISM, ClipFrameStyle.PRISM_CAUSTIC_GLASS,
        ClipFrameStyle.QUANTUM_WIREFRAME_VOID, ClipFrameStyle.HOLO_PRISM_SHATTER,
        ClipFrameStyle.KINETIC_OP_ART_WAVE, ClipFrameStyle.CYBER_KATANA_SLASH,
        ClipFrameStyle.HOLO_GRID_SCANNER -> ClipCoverShape.DIAMOND

        ClipFrameStyle.AMBER_LASER_GRID, ClipFrameStyle.CYBER_HEX_SWARM,
        ClipFrameStyle.NEURAL_SYNAPSE_WEB, ClipFrameStyle.TOPOGRAPHIC_GOLD_CONTOUR,
        ClipFrameStyle.PRISM_ORBITAL_RING, ClipFrameStyle.CYBER_MECHA_COCKPIT_V2 -> ClipCoverShape.HEXAGON

        ClipFrameStyle.POLAROID_WALL, ClipFrameStyle.UKIYO_WOODBLOCK,
        ClipFrameStyle.PUNK_ZINE_RANSOM, ClipFrameStyle.ANALOG_DARKROOM_RED,
        ClipFrameStyle.STAINED_OIL_IMPRESSION, ClipFrameStyle.PAPER_COLLAGE_CUTOUT,
        ClipFrameStyle.PARISIAN_CAFE_JOURNAL, ClipFrameStyle.INDIGO_INK_SCROLL,
        ClipFrameStyle.RISO_PUNK_COLLAGE -> ClipCoverShape.STAMP

        else -> ClipCoverShape.ROUNDED_RECT
    }

    fun coverFilterFor(frameStyle: ClipFrameStyle): ClipCoverFilter = when (frameStyle) {
        ClipFrameStyle.FILM_NOIR, ClipFrameStyle.ANALOG_DARKROOM_RED,
        ClipFrameStyle.MONOCHROME_ZINE_PRESS, ClipFrameStyle.SILVER_GELATIN_CONTACT -> ClipCoverFilter.NOIR_HIGH_CONTRAST
        ClipFrameStyle.VINTAGE_FILM, ClipFrameStyle.BOTANICAL_HERBARIUM,
        ClipFrameStyle.UKIYO_WOODBLOCK, ClipFrameStyle.DESERT_MIRAGE_HEAT,
        ClipFrameStyle.PARISIAN_CAFE_JOURNAL -> ClipCoverFilter.SEPIA_WARM
        ClipFrameStyle.BLUEPRINT -> ClipCoverFilter.CYAN_BLUEPRINT
        ClipFrameStyle.FM_BROADCAST_DECK -> ClipCoverFilter.AMBER_PHOSPHOR
        ClipFrameStyle.THERMAL_INFRARED -> ClipCoverFilter.THERMAL_HEAT
        ClipFrameStyle.NEWSPAPER -> ClipCoverFilter.NEWSPAPER_HALFTONE
        ClipFrameStyle.NOKIA_LCD -> ClipCoverFilter.MONOCHROME_GREEN
        ClipFrameStyle.GAME_BOY -> ClipCoverFilter.MONOCHROME_OLIVE
        ClipFrameStyle.RAINY_WINDOW_BLUES, ClipFrameStyle.VELVET_MIDNIGHT_RAIN -> ClipCoverFilter.COLD_BLUE_SAD
        ClipFrameStyle.FADED_MEMORY_ASH -> ClipCoverFilter.FADED_MEMORY
        else -> ClipCoverFilter.NONE
    }

    fun motifFor(frameStyle: ClipFrameStyle): ThumbnailBackdropMotif = when (frameStyle) {
        ClipFrameStyle.SWISS_BRUTALIST, ClipFrameStyle.KINETIC_MONO_BLOCK,
        ClipFrameStyle.BLUEPRINT, ClipFrameStyle.BAUHAUS_KINETIC_PRIMARY,
        ClipFrameStyle.MONOLITH_OBSIDIAN_GOLD, ClipFrameStyle.ALABASTER_GALLERY_PLINTH,
        ClipFrameStyle.OBSIDIAN_VINYL_GALLERY, ClipFrameStyle.SWISS_KINETIC_POSTER,
        ClipFrameStyle.SCANDI_FROST_STUDIO, ClipFrameStyle.KINETIC_SWISS_TYPE_RED -> ThumbnailBackdropMotif.SWISS_ARCHITECT

        ClipFrameStyle.ART_DECO_GOLD, ClipFrameStyle.GOLDEN_HOUR_DREAM,
        ClipFrameStyle.SOLAR_ECLIPSE, ClipFrameStyle.CANDLELIGHT_DINNER,
        ClipFrameStyle.SOLAR_HALO_CORONA, ClipFrameStyle.VELVET_STAGE_SPOTLIGHT,
        ClipFrameStyle.JUKEBOX_NEON_CHROME, ClipFrameStyle.DESERT_MIRAGE_HEAT,
        ClipFrameStyle.MIDNIGHT_JAZZ_CLUB, ClipFrameStyle.TERRACOTTA_SUN_VILLA,
        ClipFrameStyle.BROADWAY_MARQUEE_GOLD, ClipFrameStyle.CRIMSON_VELVET_THEATER,
        ClipFrameStyle.OBSIDIAN_ECLIPSE_RING, ClipFrameStyle.VELVET_OPERA_STAGE -> ThumbnailBackdropMotif.SUNBURST_DECO

        ClipFrameStyle.RISOGRAPH_DUOTONE, ClipFrameStyle.COMIC_POP,
        ClipFrameStyle.MANGA_SPEED_PANEL, ClipFrameStyle.PUNK_ZINE_RANSOM,
        ClipFrameStyle.KINETIC_OP_ART_WAVE, ClipFrameStyle.MONOCHROME_ZINE_PRESS,
        ClipFrameStyle.RISO_PUNK_COLLAGE -> ThumbnailBackdropMotif.RISO_HALFTONE

        ClipFrameStyle.NEON_SYNTHWAVE, ClipFrameStyle.CYBER_BILLBOARD_TOKYO,
        ClipFrameStyle.VAPORWAVE, ClipFrameStyle.DISCO_MIRROR_BALL,
        ClipFrameStyle.CAR_DASHBOARD_NIGHT, ClipFrameStyle.AMBER_LASER_GRID,
        ClipFrameStyle.QUANTUM_WIREFRAME_VOID, ClipFrameStyle.ACID_RAVE_STROBE,
        ClipFrameStyle.LASER_CHAMBER_VIOLET, ClipFrameStyle.VAPOR_PALM_RESORT,
        ClipFrameStyle.CHROME_STADIUM_JUMBO, ClipFrameStyle.HOLO_SPHERE_MATRIX -> ThumbnailBackdropMotif.NEON_HORIZON

        ClipFrameStyle.GALAXY_NEBULA, ClipFrameStyle.AURORA_BOREALIS,
        ClipFrameStyle.STARLIGHT_SERENADE, ClipFrameStyle.BIOLUMINESCENT_ABYSS,
        ClipFrameStyle.LANTERN_RIVER_NIGHT, ClipFrameStyle.MOONLIT_TIDEPOOL,
        ClipFrameStyle.OPAL_AURORA_PEARL, ClipFrameStyle.FIREFLY_MEADOW_DUSK,
        ClipFrameStyle.CELESTIAL_ORRERY_BLUE, ClipFrameStyle.AURORA_CRYSTAL_CATHEDRAL -> ThumbnailBackdropMotif.AURORA_STARS

        ClipFrameStyle.BOTANICAL_HERBARIUM, ClipFrameStyle.UKIYO_WOODBLOCK,
        ClipFrameStyle.TYPEWRITER_PAPER, ClipFrameStyle.NEWSPAPER,
        ClipFrameStyle.CHERRY_BLOSSOM_SPRING, ClipFrameStyle.TOPOGRAPHIC_GOLD_CONTOUR,
        ClipFrameStyle.PARISIAN_CAFE_JOURNAL, ClipFrameStyle.INDIGO_INK_SCROLL,
        ClipFrameStyle.EMERALD_GLASS_ATRIUM, ClipFrameStyle.BOTANICAL_GOLD_PRESS -> ThumbnailBackdropMotif.BOTANICAL_PRESSED

        ClipFrameStyle.VINTAGE_FILM, ClipFrameStyle.FILM_NOIR,
        ClipFrameStyle.VHS_CAMCORDER, ClipFrameStyle.ANALOG_DARKROOM_RED,
        ClipFrameStyle.SILVER_GELATIN_CONTACT -> ThumbnailBackdropMotif.FILM_SPROCKET

        ClipFrameStyle.NOKIA_LCD, ClipFrameStyle.GAME_BOY,
        ClipFrameStyle.CRT_CABINET, ClipFrameStyle.MP3_CLICK_WHEEL,
        ClipFrameStyle.CASSETTE_TAPE, ClipFrameStyle.CASSETTE_WALKMAN_CHROME,
        ClipFrameStyle.RETRO_RADIO, ClipFrameStyle.FM_BROADCAST_DECK,
        ClipFrameStyle.RETRO_ARCADE, ClipFrameStyle.SPLIT_FLAP,
        ClipFrameStyle.COPPER_STUDIO_MIXER, ClipFrameStyle.AMBER_TAPE_REEL_70S,
        ClipFrameStyle.ANALOG_VU_CONSOLE, ClipFrameStyle.RETRO_CASSETTE_DECK_HI_FI -> ThumbnailBackdropMotif.HARDWARE_BEZEL

        ClipFrameStyle.TERMINAL_HACKER, ClipFrameStyle.MATRIX_MAINFRAME,
        ClipFrameStyle.MISSION_CONTROL, ClipFrameStyle.ANIME_MECHA_HUD,
        ClipFrameStyle.CYBER_HEX_SWARM, ClipFrameStyle.NEURAL_SYNAPSE_WEB,
        ClipFrameStyle.CYBER_KATANA_SLASH, ClipFrameStyle.COBALT_SIGNAL_TOWER,
        ClipFrameStyle.HOLO_GRID_SCANNER, ClipFrameStyle.CYBER_MECHA_COCKPIT_V2 -> ThumbnailBackdropMotif.CYBER_HUD_GRID

        ClipFrameStyle.LIQUID_CHROME_Y3K, ClipFrameStyle.CHROMATIC_LIQUID_MERCURY,
        ClipFrameStyle.HOLOGRAPHIC_CD, ClipFrameStyle.HYPER_POP_CAPSULE -> ThumbnailBackdropMotif.LIQUID_CHROME_RIBBON

        ClipFrameStyle.WATERCOLOR_WASH, ClipFrameStyle.PASTEL_CLOUDS_DAYDREAM,
        ClipFrameStyle.STAINED_OIL_IMPRESSION, ClipFrameStyle.FROSTED_WINTER_GLASS,
        ClipFrameStyle.LIQUID_AMBER_LAVA -> ThumbnailBackdropMotif.WATERCOLOR_BLOOM

        ClipFrameStyle.BROADCAST_TELETEXT_90S, ClipFrameStyle.GLITCH_DATAMOSH -> ThumbnailBackdropMotif.TELETEXT_MOSAIC

        ClipFrameStyle.NEON_RAIN_PUDDLE, ClipFrameStyle.RAINY_WINDOW_BLUES,
        ClipFrameStyle.RAINY_SUBWAY_REFLECTION, ClipFrameStyle.VELVET_MIDNIGHT_RAIN,
        ClipFrameStyle.STORM_LIGHTNING_MONO, ClipFrameStyle.TOKYO_MIDNIGHT_RAIN_CAR -> ThumbnailBackdropMotif.RAIN_PUDDLE_NEON

        ClipFrameStyle.ABYSSAL_SONAR_RADAR -> ThumbnailBackdropMotif.SONAR_RADAR

        ClipFrameStyle.PAPER_COLLAGE_CUTOUT, ClipFrameStyle.BRUTAL_CONCRETE_TAPE,
        ClipFrameStyle.POLAROID_WALL -> ThumbnailBackdropMotif.TORN_COLLAGE

        ClipFrameStyle.PRISM_CAUSTIC_GLASS, ClipFrameStyle.HOLO_PRISM_SHATTER,
        ClipFrameStyle.STAINED_GLASS, ClipFrameStyle.KALEIDOSCOPE_PRISM,
        ClipFrameStyle.PRISM_ORBITAL_RING -> ThumbnailBackdropMotif.PRISM_FACETS

        else -> ThumbnailBackdropMotif.SWISS_ARCHITECT
    }

    fun cornerOrnamentFor(frameStyle: ClipFrameStyle): ThumbnailCornerOrnament = when (frameStyle) {
        ClipFrameStyle.ART_DECO_GOLD, ClipFrameStyle.MONOLITH_OBSIDIAN_GOLD,
        ClipFrameStyle.TAROT_MYSTIC, ClipFrameStyle.CANDLELIGHT_DINNER,
        ClipFrameStyle.OBSIDIAN_VINYL_GALLERY, ClipFrameStyle.BROADWAY_MARQUEE_GOLD,
        ClipFrameStyle.CELESTIAL_ORRERY_BLUE, ClipFrameStyle.OBSIDIAN_ECLIPSE_RING,
        ClipFrameStyle.VELVET_OPERA_STAGE -> ThumbnailCornerOrnament.DECO_CORNERS
        ClipFrameStyle.ANIME_MECHA_HUD, ClipFrameStyle.MISSION_CONTROL,
        ClipFrameStyle.CYBER_HEX_SWARM, ClipFrameStyle.TERMINAL_HACKER,
        ClipFrameStyle.NEURAL_SYNAPSE_WEB, ClipFrameStyle.ABYSSAL_SONAR_RADAR,
        ClipFrameStyle.CYBER_KATANA_SLASH, ClipFrameStyle.COBALT_SIGNAL_TOWER,
        ClipFrameStyle.HOLO_GRID_SCANNER, ClipFrameStyle.CHROME_STADIUM_JUMBO,
        ClipFrameStyle.CYBER_MECHA_COCKPIT_V2, ClipFrameStyle.HOLO_SPHERE_MATRIX -> ThumbnailCornerOrnament.HUD_BRACKETS
        ClipFrameStyle.NOKIA_LCD, ClipFrameStyle.GAME_BOY,
        ClipFrameStyle.RETRO_ARCADE, ClipFrameStyle.BROADCAST_TELETEXT_90S -> ThumbnailCornerOrnament.PIXEL_CORNERS
        ClipFrameStyle.PAPER_COLLAGE_CUTOUT, ClipFrameStyle.BRUTAL_CONCRETE_TAPE,
        ClipFrameStyle.POLAROID_WALL, ClipFrameStyle.PUNK_ZINE_RANSOM,
        ClipFrameStyle.MONOCHROME_ZINE_PRESS, ClipFrameStyle.RISO_PUNK_COLLAGE -> ThumbnailCornerOrnament.TAPE_STRIPS
        ClipFrameStyle.VINTAGE_FILM, ClipFrameStyle.VHS_CAMCORDER,
        ClipFrameStyle.ANALOG_DARKROOM_RED, ClipFrameStyle.FILM_NOIR,
        ClipFrameStyle.SILVER_GELATIN_CONTACT, ClipFrameStyle.TOKYO_MIDNIGHT_RAIN_CAR -> ThumbnailCornerOrnament.FILM_TICKS
        ClipFrameStyle.UKIYO_WOODBLOCK, ClipFrameStyle.BOTANICAL_HERBARIUM,
        ClipFrameStyle.INDIGO_INK_SCROLL, ClipFrameStyle.BOTANICAL_GOLD_PRESS -> ThumbnailCornerOrnament.HANKO_STAMP
        ClipFrameStyle.CASSETTE_WALKMAN_CHROME, ClipFrameStyle.LIQUID_CHROME_Y3K,
        ClipFrameStyle.CHROMATIC_LIQUID_MERCURY, ClipFrameStyle.FM_BROADCAST_DECK,
        ClipFrameStyle.COPPER_STUDIO_MIXER, ClipFrameStyle.AMBER_TAPE_REEL_70S,
        ClipFrameStyle.ANALOG_VU_CONSOLE, ClipFrameStyle.RETRO_CASSETTE_DECK_HI_FI -> ThumbnailCornerOrnament.CHROME_RIVETS
        else -> ThumbnailCornerOrnament.NONE
    }

    fun drawThemeMotifLayer(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
    ) {
        val accent = spec.accent
        val ink = spec.inkPrimary

        when (spec.motif) {
            ThumbnailBackdropMotif.SWISS_ARCHITECT -> {
                val gp = Paint().apply { color = ink; alpha = 26; strokeWidth = 1.5f * scale }
                for (i in 1..6) {
                    val x = w * (i / 7f)
                    canvas.drawLine(x, 0f, x, h, gp)
                }
                for (j in 1..4) {
                    val y = h * (j / 5f)
                    canvas.drawLine(0f, y, w, y, gp)
                }
                // Crisp Bauhaus geometric circle/arc watermark
                canvas.drawCircle(
                    w * 0.86f,
                    h * 0.78f,
                    155f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = accent
                        alpha = if (spec.isLightCanvas) 34 else 46
                    },
                )
            }

            ThumbnailBackdropMotif.SUNBURST_DECO -> {
                val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 34; strokeWidth = 2.6f * scale }
                val cx = w * 0.28f
                val cy = h * 0.52f
                val r = w * 0.92f
                for (i in 0 until 24) {
                    val a = i * (PI / 12.0)
                    canvas.drawLine(cx, cy, cx + (cos(a) * r).toFloat(), cy + (sin(a) * r).toFloat(), rp)
                }
            }

            ThumbnailBackdropMotif.RISO_HALFTONE -> {
                val dp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 40 }
                val step = 30f * scale
                var y = step * 0.8f
                while (y < h) {
                    var x = step * 0.8f
                    val rowScale = (1f - abs(y / h - 0.5f)).coerceIn(0.45f, 1.0f)
                    while (x < w) {
                        canvas.drawCircle(x, y, 3.6f * rowScale * scale, dp)
                        x += step
                    }
                    y += step
                }
            }

            ThumbnailBackdropMotif.NEON_HORIZON -> {
                val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 58; strokeWidth = 1.8f * scale }
                val hy = h * 0.65f
                canvas.drawLine(0f, hy, w, hy, gp)
                for (i in 1..5) {
                    val y = hy + i * i * 13f * scale
                    if (y < h) canvas.drawLine(0f, y, w, y, gp)
                }
                val vanishX = w * 0.68f
                for (k in -6..6) {
                    canvas.drawLine(vanishX + k * 42f * scale, hy, vanishX + k * 140f * scale, h, gp.apply { alpha = 38 })
                }
            }

            ThumbnailBackdropMotif.AURORA_STARS -> {
                // Soft diagonal aurora wave + crisp twinkling starfield
                val aurora = Path().apply {
                    moveTo(0f, h * 0.35f)
                    cubicTo(w * 0.28f, h * 0.14f, w * 0.66f, h * 0.48f, w, h * 0.20f)
                    lineTo(w, h * 0.44f)
                    cubicTo(w * 0.66f, h * 0.68f, w * 0.28f, h * 0.34f, 0f, h * 0.55f)
                    close()
                }
                canvas.drawPath(
                    aurora,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, 0f, w, h * 0.5f,
                            intArrayOf((accent and 0x00FFFFFF) or 0x38000000, (ink and 0x00FFFFFF) or 0x16000000, 0x00000000),
                            null, Shader.TileMode.CLAMP,
                        )
                    },
                )
                val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                for (i in 0 until 44) {
                    val sx = ((i * 197 + 41) % w.toInt()).toFloat()
                    val sy = ((i * 119 + 23) % h.toInt()).toFloat()
                    sp.alpha = 85 + (i % 5) * 32
                    canvas.drawCircle(sx, sy, (1.5f + (i % 3) * 0.95f) * scale, sp)
                }
            }

            ThumbnailBackdropMotif.BOTANICAL_PRESSED -> {
                val pp = Paint().apply { color = ink; alpha = 18; strokeWidth = 1.1f * scale }
                var y = 26f * scale
                while (y < h) {
                    canvas.drawLine(0f, y, w, y, pp)
                    y += 38f * scale
                }
                // Organic curved botanical stem + leaves silhouette on corner
                val leafP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    alpha = 46
                    style = Paint.Style.STROKE
                    strokeWidth = 3f * scale
                }
                canvas.drawArc(RectF(w * 0.72f, -h * 0.1f, w * 1.12f, h * 0.65f), 110f, 120f, false, leafP)
                for (i in 0..4) {
                    val lx = w * (0.76f + i * 0.045f)
                    val ly = h * (0.10f + i * 0.085f)
                    canvas.drawOval(RectF(lx - 18f * scale, ly - 8f * scale, lx + 18f * scale, ly + 8f * scale), leafP.apply { style = Paint.Style.FILL; alpha = 30 })
                }
            }

            ThumbnailBackdropMotif.FILM_SPROCKET -> {
                val sp = Paint().apply { color = Color.BLACK; alpha = 115 }
                canvas.drawRect(0f, 0f, w, 30f * scale, sp)
                canvas.drawRect(0f, h - 30f * scale, w, h, sp)
                val perf = Paint().apply { color = 0x62FFFFFF }
                var x = 22f * scale
                while (x < w - 22f * scale) {
                    canvas.drawRoundRect(RectF(x, 7f * scale, x + 18f * scale, 23f * scale), 3f * scale, 3f * scale, perf)
                    canvas.drawRoundRect(RectF(x, h - 23f * scale, x + 18f * scale, h - 7f * scale), 3f * scale, 3f * scale, perf)
                    x += 44f * scale
                }
            }

            ThumbnailBackdropMotif.HARDWARE_BEZEL -> {
                val scanP = Paint().apply { color = Color.BLACK; alpha = 30 }
                var y = 0f
                while (y < h) {
                    canvas.drawRect(0f, y, w, y + 2f * scale, scanP)
                    y += 8f * scale
                }
                // Stepped chassis groove border
                canvas.drawRoundRect(
                    RectF(14f * scale, 14f * scale, w - 14f * scale, h - 14f * scale),
                    18f * scale,
                    18f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = accent
                        alpha = 65
                        style = Paint.Style.STROKE
                        strokeWidth = 2.4f * scale
                    },
                )
            }

            ThumbnailBackdropMotif.CYBER_HUD_GRID -> {
                val gp = Paint().apply { color = accent; alpha = 28; strokeWidth = 1.2f * scale }
                val step = 54f * scale
                var x = step
                while (x < w) {
                    canvas.drawLine(x, 0f, x, h, gp)
                    x += step
                }
                var y = step
                while (y < h) {
                    canvas.drawLine(0f, y, w, y, gp)
                    y += step
                }
            }

            ThumbnailBackdropMotif.LIQUID_CHROME_RIBBON -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 18f * scale
                    shader = LinearGradient(
                        0f, h * 0.2f, w, h * 0.8f,
                        intArrayOf(0x00FFFFFF, 0x55E2E8F0, (accent and 0x00FFFFFF) or 0x66000000, 0x00FFFFFF),
                        null, Shader.TileMode.CLAMP,
                    )
                }
                val ribbon = Path().apply {
                    moveTo(-40f * scale, h * 0.78f)
                    cubicTo(w * 0.30f, h * 0.16f, w * 0.64f, h * 0.92f, w + 40f * scale, h * 0.22f)
                }
                canvas.drawPath(ribbon, p)
            }

            ThumbnailBackdropMotif.WATERCOLOR_BLOOM -> {
                val b1 = (accent and 0x00FFFFFF) or 0x42000000
                canvas.drawCircle(
                    w * 0.80f, h * 0.25f, w * 0.36f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(w * 0.80f, h * 0.25f, w * 0.36f, intArrayOf(b1, 0x00000000), null, Shader.TileMode.CLAMP)
                    },
                )
                canvas.drawCircle(
                    w * 0.14f, h * 0.88f, w * 0.32f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(w * 0.14f, h * 0.88f, w * 0.32f, intArrayOf(b1, 0x00000000), null, Shader.TileMode.CLAMP)
                    },
                )
            }

            ThumbnailBackdropMotif.TELETEXT_MOSAIC -> {
                val blocks = intArrayOf(0xFFFACC15.toInt(), 0xFF22D3EE.toInt(), 0xFFEC4899.toInt(), 0xFF4ADE80.toInt())
                val bw = w / 16f
                for (i in 0 until 16) {
                    canvas.drawRect(
                        i * bw, 0f, (i + 1) * bw, 12f * scale,
                        Paint().apply { color = blocks[i % blocks.size]; alpha = 175 },
                    )
                }
            }

            ThumbnailBackdropMotif.RAIN_PUDDLE_NEON -> {
                val dropP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = 36; strokeWidth = 1.6f * scale }
                for (i in 0 until 26) {
                    val rx = ((i * 173 + 39) % w.toInt()).toFloat()
                    val ry = ((i * 89 + 17) % h.toInt()).toFloat()
                    canvas.drawLine(rx, ry, rx - 14f * scale, ry + 42f * scale, dropP)
                }
                canvas.drawOval(
                    RectF(w * 0.10f, h * 0.82f, w * 0.56f, h * 0.94f),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 42; style = Paint.Style.STROKE; strokeWidth = 2.4f * scale },
                )
            }

            ThumbnailBackdropMotif.SONAR_RADAR -> {
                val rPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 48; style = Paint.Style.STROKE; strokeWidth = 1.8f * scale }
                val cx = w * 0.28f
                val cy = h * 0.50f
                for (k in 1..4) {
                    canvas.drawCircle(cx, cy, k * 135f * scale, rPaint)
                }
            }

            ThumbnailBackdropMotif.TORN_COLLAGE -> {
                val strip = Path().apply {
                    moveTo(0f, h * 0.86f)
                    for (i in 1..14) {
                        val px = w * (i / 14f)
                        val py = h * 0.86f + (if (i % 2 == 0) 9f else -8f) * scale
                        lineTo(px, py)
                    }
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                canvas.drawPath(strip, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 48 })
            }

            ThumbnailBackdropMotif.PRISM_FACETS -> {
                val shard = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 34; style = Paint.Style.STROKE; strokeWidth = 2f * scale }
                canvas.drawLine(0f, h * 0.20f, w * 0.45f, 0f, shard)
                canvas.drawLine(w * 0.58f, h, w, h * 0.35f, shard)
                canvas.drawLine(w * 0.30f, h, w * 0.72f, 0f, shard.apply { alpha = 22 })
            }
        }
    }

    fun drawForegroundThemeFrame(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        spec: ThumbnailPosterSpec,
        typeface: Typeface,
    ) {
        when (spec.ornament) {
            ThumbnailCornerOrnament.NONE -> Unit
            ThumbnailCornerOrnament.DECO_CORNERS -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = spec.accent
                    alpha = 185
                    style = Paint.Style.STROKE
                    strokeWidth = 2.6f * scale
                }
                val m = 20f * scale
                val s = 34f * scale
                // Stepped corner brackets
                canvas.drawLine(m, m + s, m, m, p)
                canvas.drawLine(m, m, m + s, m, p)
                canvas.drawLine(w - m - s, m, w - m, m, p)
                canvas.drawLine(w - m, m, w - m, m + s, p)
                canvas.drawLine(m, h - m - s, m, h - m, p)
                canvas.drawLine(m, h - m, m + s, h - m, p)
                canvas.drawLine(w - m - s, h - m, w - m, h - m, p)
                canvas.drawLine(w - m, h - m, w - m, h - m - s, p)
            }

            ThumbnailCornerOrnament.HUD_BRACKETS -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = spec.accent
                    alpha = 210
                    style = Paint.Style.STROKE
                    strokeWidth = 3f * scale
                }
                val m = 18f * scale
                val arm = 42f * scale
                canvas.drawLine(m, m + arm, m, m, p); canvas.drawLine(m, m, m + arm, m, p)
                canvas.drawLine(w - m - arm, m, w - m, m, p); canvas.drawLine(w - m, m, w - m, m + arm, p)
                canvas.drawLine(m, h - m - arm, m, h - m, p); canvas.drawLine(m, h - m, m + arm, h - m, p)
                canvas.drawLine(w - m - arm, h - m, w - m, h - m, p); canvas.drawLine(w - m, h - m, w - m, h - m - arm, p)
            }

            ThumbnailCornerOrnament.PIXEL_CORNERS -> {
                val p = Paint().apply { color = spec.accent; alpha = 210 }
                val bs = 10f * scale
                val m = 16f * scale
                canvas.drawRect(m, m, m + bs, m + bs, p)
                canvas.drawRect(w - m - bs, m, w - m, m + bs, p)
                canvas.drawRect(m, h - m - bs, m + bs, h - m, p)
                canvas.drawRect(w - m - bs, h - m - bs, w - m, h - m, p)
            }

            ThumbnailCornerOrnament.TAPE_STRIPS -> {
                val tapeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent; alpha = 155 }
                canvas.save()
                canvas.rotate(-14f, 68f * scale, 26f * scale)
                canvas.drawRect(14f * scale, 12f * scale, 120f * scale, 40f * scale, tapeP)
                canvas.restore()
                canvas.save()
                canvas.rotate(12f, w - 68f * scale, h - 26f * scale)
                canvas.drawRect(w - 120f * scale, h - 40f * scale, w - 14f * scale, h - 12f * scale, tapeP)
                canvas.restore()
            }

            ThumbnailCornerOrnament.FILM_TICKS -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFE11D48.toInt()
                    textSize = 16f * scale
                    this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
                    letterSpacing = 0.08f
                }
                canvas.drawCircle(w - 102f * scale, 48f * scale, 6f * scale, p)
                canvas.drawText("REC", w - 88f * scale, 54f * scale, p.apply { color = Color.WHITE; alpha = 210 })
            }

            ThumbnailCornerOrnament.HANKO_STAMP -> {
                val stamp = RectF(w - 64f * scale, h - 88f * scale, w - 26f * scale, h - 34f * scale)
                canvas.drawRoundRect(stamp, 5f * scale, 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFDC2626.toInt()
                    alpha = 215
                })
                canvas.drawText(
                    "音",
                    stamp.centerX(),
                    stamp.centerY() + 8f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.WHITE
                        textSize = 22f * scale
                        textAlign = Paint.Align.CENTER
                        this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
                    },
                )
            }

            ThumbnailCornerOrnament.CHROME_RIVETS -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE2E8F0.toInt(); alpha = 170 }
                val m = 22f * scale
                val r = 5f * scale
                canvas.drawCircle(m, m, r, p)
                canvas.drawCircle(w - m, m, r, p)
                canvas.drawCircle(m, h - m, r, p)
                canvas.drawCircle(w - m, h - m, r, p)
            }
        }
    }

    /**
     * Draws an unmistakable music spectrum waveform graphic tailored to the thumbnail's active theme.
     */
    fun drawThumbnailSpectrumStrip(
        canvas: Canvas,
        rect: RectF,
        scale: Float,
        spec: ThumbnailPosterSpec,
        barCount: Int = 26,
        alphaBoost: Int = 220,
        enabled: Boolean = true,
    ) {
        if (!enabled || rect.width() <= 0f || rect.height() <= 0f) return
        val gap = (rect.width() * 0.24f) / barCount.coerceAtLeast(1)
        val barW = ((rect.width() - gap * (barCount - 1)) / barCount.coerceAtLeast(1)).coerceAtLeast(3f * scale)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (spec.accent and 0x00FFFFFF) or 0x42000000
        }
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.bottom, rect.left, rect.top,
                intArrayOf((spec.accent and 0x00FFFFFF) or (alphaBoost shl 24), (spec.inkPrimary and 0x00FFFFFF) or ((alphaBoost / 2) shl 24)),
                null, Shader.TileMode.CLAMP,
            )
        }
        for (i in 0 until barCount) {
            val t = i.toFloat() / (barCount - 1).coerceAtLeast(1)
            val arch = sin(t * PI).toFloat()
            val harmonic = 0.42f + 0.58f * abs(sin(i * 0.85 + 0.6).toFloat())
            val bh = (rect.height() * (0.16f + 0.84f * arch * harmonic)).coerceIn(6f * scale, rect.height())
            val bx = rect.left + i * (barW + gap)
            val barR = min(barW * 0.5f, 4f * scale)
            canvas.drawRoundRect(
                RectF(bx - 1.5f * scale, rect.bottom - bh - 2f * scale, bx + barW + 1.5f * scale, rect.bottom + 1f * scale),
                barR + 1.5f * scale,
                barR + 1.5f * scale,
                glowPaint,
            )
            canvas.drawRoundRect(
                RectF(bx, rect.bottom - bh, bx + barW, rect.bottom),
                barR,
                barR,
                p,
            )
        }
    }

    /**
     * Radiant multi-ring YouTube Play trigger overlaid near or on hero cover artwork so viewers
     * immediately recognize clickable music content.
     */
    fun drawPlayAccentBadge(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        scale: Float,
        spec: ThumbnailPosterSpec,
    ) {
        val accentRgb = spec.accent and 0x00FFFFFF
        canvas.drawCircle(cx, cy, radius * 1.48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentRgb or 0x36000000 })
        canvas.drawCircle(cx, cy, radius * 1.24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentRgb or 0x58000000 })
        canvas.drawCircle(cx, cy + 4f * scale, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x7A000000 })
        canvas.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.accent })
        canvas.drawCircle(
            cx,
            cy,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xDDFFFFFF.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 2.6f * scale
            },
        )
        val triInk = if (ClipRenderPrimitives.isColorLight(spec.accent)) 0xFF0F172A.toInt() else Color.WHITE
        val tri = Path().apply {
            moveTo(cx - radius * 0.24f, cy - radius * 0.39f)
            lineTo(cx + radius * 0.45f, cy)
            lineTo(cx - radius * 0.24f, cy + radius * 0.39f)
            close()
        }
        canvas.drawPath(tri, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = triInk })
    }
}
