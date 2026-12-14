package com.metrolist.music.clip.render

import com.metrolist.music.clip.model.AudioReactivityMode
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipThemeAudioProfile

/**
 * Exhaustive theme-to-audio mapping ensuring all 142 Clip Studio themes retain their authentic
 * aesthetic temperament while reacting naturally to bass, vocals/mids, treble, and beat transients.
 */
internal object ClipThemeAudioProfileRegistry {

    fun profileFor(frameStyle: ClipFrameStyle): ClipThemeAudioProfile = when (frameStyle) {
        // ── Luminous Pulse (Neon, Lasers, Club, Synth, Cosmic, Refracted Light) ─────────────────
        ClipFrameStyle.NEON_SYNTHWAVE -> luminous(bass = 1.25f, mid = 0.85f, treble = 1.10f, punch = 1.15f, glow = 1.20f, motion = 1.05f)
        ClipFrameStyle.VAPORWAVE -> luminous(bass = 1.05f, mid = 0.95f, treble = 1.00f, punch = 0.95f, glow = 1.15f, motion = 0.95f)
        ClipFrameStyle.NEON_BAR_SIGN -> luminous(bass = 1.10f, mid = 1.05f, treble = 1.15f, punch = 1.15f, glow = 1.25f, motion = 0.85f)
        ClipFrameStyle.KARAOKE_BAR -> luminous(bass = 1.05f, mid = 1.20f, treble = 0.95f, punch = 1.10f, glow = 1.15f, motion = 0.95f)
        ClipFrameStyle.MISSION_CONTROL -> luminous(bass = 0.95f, mid = 1.05f, treble = 1.20f, punch = 1.00f, glow = 1.05f, motion = 0.90f)
        ClipFrameStyle.KALEIDOSCOPE_PRISM -> luminous(bass = 1.15f, mid = 1.00f, treble = 1.25f, punch = 1.10f, glow = 1.20f, motion = 1.15f)
        ClipFrameStyle.THERMAL_INFRARED -> luminous(bass = 1.20f, mid = 1.05f, treble = 0.95f, punch = 1.15f, glow = 1.18f, motion = 1.00f)
        ClipFrameStyle.LIQUID_CHROME_Y3K -> luminous(bass = 1.15f, mid = 1.00f, treble = 1.20f, punch = 1.10f, glow = 1.15f, motion = 1.10f)
        ClipFrameStyle.BIOLUMINESCENT_ABYSS -> luminous(bass = 1.00f, mid = 1.15f, treble = 1.10f, punch = 0.90f, glow = 1.20f, motion = 0.95f)
        ClipFrameStyle.SOLAR_ECLIPSE -> luminous(bass = 1.25f, mid = 0.95f, treble = 1.15f, punch = 1.20f, glow = 1.30f, motion = 1.00f)
        ClipFrameStyle.SYNTH_OSCILLOSCOPE -> luminous(bass = 1.15f, mid = 1.15f, treble = 1.20f, punch = 1.10f, glow = 1.20f, motion = 1.10f)
        ClipFrameStyle.ANIME_MECHA_HUD -> luminous(bass = 1.10f, mid = 1.10f, treble = 1.15f, punch = 1.20f, glow = 1.10f, motion = 1.05f)
        ClipFrameStyle.GLITCH_DATAMOSH -> luminous(bass = 1.25f, mid = 1.00f, treble = 1.30f, punch = 1.30f, glow = 1.15f, motion = 1.20f)
        ClipFrameStyle.CYBER_HEX_SWARM -> luminous(bass = 1.15f, mid = 1.00f, treble = 1.25f, punch = 1.15f, glow = 1.20f, motion = 1.05f)
        ClipFrameStyle.DISCO_MIRROR_BALL -> luminous(bass = 1.20f, mid = 1.05f, treble = 1.25f, punch = 1.25f, glow = 1.25f, motion = 1.15f)
        ClipFrameStyle.GALAXY_NEBULA -> luminous(bass = 1.05f, mid = 1.10f, treble = 1.15f, punch = 0.95f, glow = 1.20f, motion = 0.95f)
        ClipFrameStyle.CYBER_BILLBOARD_TOKYO -> luminous(bass = 1.20f, mid = 1.05f, treble = 1.20f, punch = 1.20f, glow = 1.25f, motion = 1.05f)
        ClipFrameStyle.FROSTED_GLASS_PRISM -> luminous(bass = 0.95f, mid = 1.10f, treble = 1.20f, punch = 0.95f, glow = 1.15f, motion = 0.90f)
        ClipFrameStyle.PRISM_CAUSTIC_GLASS -> luminous(bass = 1.05f, mid = 1.10f, treble = 1.28f, punch = 1.05f, glow = 1.25f, motion = 1.05f)
        ClipFrameStyle.VELVET_STAGE_SPOTLIGHT -> luminous(bass = 1.15f, mid = 1.15f, treble = 1.00f, punch = 1.15f, glow = 1.25f, motion = 1.00f)
        ClipFrameStyle.NEON_RAIN_PUDDLE -> luminous(bass = 1.20f, mid = 1.00f, treble = 1.20f, punch = 1.18f, glow = 1.22f, motion = 1.05f)
        ClipFrameStyle.SOLAR_HALO_CORONA -> luminous(bass = 1.25f, mid = 1.05f, treble = 1.15f, punch = 1.22f, glow = 1.30f, motion = 1.08f)
        ClipFrameStyle.AMBER_LASER_GRID -> luminous(bass = 1.30f, mid = 0.95f, treble = 1.22f, punch = 1.28f, glow = 1.26f, motion = 1.15f)

        // ── Warm Breathe (Romantic, Candlelight, Sakura, Sunset, Aurora, Lantern, Deco) ────────
        ClipFrameStyle.TAROT_MYSTIC -> warmBreathe(bass = 0.78f, mid = 1.10f, treble = 1.05f, punch = 0.72f, glow = 1.05f, motion = 0.75f)
        ClipFrameStyle.STAINED_GLASS -> warmBreathe(bass = 0.85f, mid = 1.12f, treble = 1.00f, punch = 0.78f, glow = 1.15f, motion = 0.70f)
        ClipFrameStyle.LOVE_LETTER_WAX -> warmBreathe(bass = 0.70f, mid = 1.15f, treble = 0.88f, punch = 0.65f, glow = 0.95f, motion = 0.72f)
        ClipFrameStyle.ROSE_PETAL_VELVET -> warmBreathe(bass = 0.78f, mid = 1.18f, treble = 0.95f, punch = 0.70f, glow = 1.05f, motion = 0.80f)
        ClipFrameStyle.CANDLELIGHT_DINNER -> warmBreathe(bass = 0.75f, mid = 1.15f, treble = 0.92f, punch = 0.68f, glow = 1.15f, motion = 0.74f)
        ClipFrameStyle.STARLIGHT_SERENADE -> warmBreathe(bass = 0.72f, mid = 1.12f, treble = 1.15f, punch = 0.68f, glow = 1.12f, motion = 0.78f)
        ClipFrameStyle.CHERRY_BLOSSOM_SPRING -> warmBreathe(bass = 0.72f, mid = 1.10f, treble = 1.05f, punch = 0.66f, glow = 0.95f, motion = 0.82f)
        ClipFrameStyle.AURORA_BOREALIS -> warmBreathe(bass = 0.88f, mid = 1.15f, treble = 1.12f, punch = 0.78f, glow = 1.18f, motion = 0.88f)
        ClipFrameStyle.GOLDEN_HOUR_DREAM -> warmBreathe(bass = 0.80f, mid = 1.15f, treble = 1.00f, punch = 0.72f, glow = 1.12f, motion = 0.80f)
        ClipFrameStyle.BOTANICAL_HERBARIUM -> warmBreathe(bass = 0.68f, mid = 1.05f, treble = 0.90f, punch = 0.62f, glow = 0.82f, motion = 0.72f)
        ClipFrameStyle.ART_DECO_GOLD -> warmBreathe(bass = 0.92f, mid = 1.08f, treble = 1.10f, punch = 0.88f, glow = 1.12f, motion = 0.82f)
        ClipFrameStyle.LANTERN_RIVER_NIGHT -> warmBreathe(bass = 0.80f, mid = 1.15f, treble = 1.02f, punch = 0.74f, glow = 1.18f, motion = 0.84f)
        ClipFrameStyle.MOONLIT_TIDEPOOL -> warmBreathe(bass = 0.86f, mid = 1.12f, treble = 1.08f, punch = 0.76f, glow = 1.16f, motion = 0.86f)
        ClipFrameStyle.OPAL_AURORA_PEARL -> warmBreathe(bass = 0.82f, mid = 1.15f, treble = 1.18f, punch = 0.76f, glow = 1.18f, motion = 0.84f)

        // ── Atmospheric Drift (Sad, Rain, Lo-fi, Noir, Smoke, Cinema, Watercolor) ─────────────
        ClipFrameStyle.CINEMATIC_CITY -> atmosphericDrift(bass = 0.90f, mid = 1.08f, treble = 0.95f, punch = 0.80f, glow = 1.00f, motion = 0.78f)
        ClipFrameStyle.FILM_NOIR -> atmosphericDrift(bass = 0.82f, mid = 1.05f, treble = 0.85f, punch = 0.72f, glow = 0.88f, motion = 0.70f)
        ClipFrameStyle.MOVIE_SUBTITLE -> atmosphericDrift(bass = 0.78f, mid = 1.08f, treble = 0.85f, punch = 0.68f, glow = 0.85f, motion = 0.65f)
        ClipFrameStyle.FIREWATCH_TOPO -> atmosphericDrift(bass = 0.82f, mid = 1.05f, treble = 0.95f, punch = 0.72f, glow = 0.92f, motion = 0.76f)
        ClipFrameStyle.WATERCOLOR_WASH -> atmosphericDrift(bass = 0.76f, mid = 1.12f, treble = 0.92f, punch = 0.66f, glow = 0.90f, motion = 0.78f)
        ClipFrameStyle.RAINY_WINDOW_BLUES -> atmosphericDrift(bass = 0.84f, mid = 1.10f, treble = 1.08f, punch = 0.74f, glow = 0.96f, motion = 0.82f)
        ClipFrameStyle.BROKEN_NEON_HEART -> atmosphericDrift(bass = 0.95f, mid = 1.12f, treble = 1.05f, punch = 0.90f, glow = 1.16f, motion = 0.85f)
        ClipFrameStyle.MIDNIGHT_LOFI_ROOM -> atmosphericDrift(bass = 0.88f, mid = 1.10f, treble = 0.88f, punch = 0.76f, glow = 0.96f, motion = 0.76f)
        ClipFrameStyle.FADED_MEMORY_ASH -> atmosphericDrift(bass = 0.75f, mid = 1.08f, treble = 0.82f, punch = 0.65f, glow = 0.82f, motion = 0.72f)
        ClipFrameStyle.UKIYO_WOODBLOCK -> atmosphericDrift(bass = 0.86f, mid = 1.05f, treble = 0.90f, punch = 0.74f, glow = 0.82f, motion = 0.80f)

        // ── Analog Mechanical (Vinyl, Cassette, Radio, Split-Flap, FM Deck, Dashboard, CRT) ─────
        ClipFrameStyle.CASSETTE_TAPE -> analogMechanical(bass = 1.05f, mid = 1.05f, treble = 0.95f, punch = 1.05f, glow = 0.88f, motion = 1.05f)
        ClipFrameStyle.VINTAGE_FILM -> analogMechanical(bass = 0.88f, mid = 1.02f, treble = 0.90f, punch = 0.88f, glow = 0.82f, motion = 0.92f)
        ClipFrameStyle.VHS_CAMCORDER -> analogMechanical(bass = 1.05f, mid = 1.00f, treble = 1.15f, punch = 1.10f, glow = 0.95f, motion = 1.02f)
        ClipFrameStyle.VINYL_TURNTABLE -> analogMechanical(bass = 1.12f, mid = 1.05f, treble = 0.95f, punch = 1.08f, glow = 0.90f, motion = 1.12f)
        ClipFrameStyle.CRT_CABINET -> analogMechanical(bass = 1.10f, mid = 1.05f, treble = 1.12f, punch = 1.12f, glow = 1.10f, motion = 1.00f)
        ClipFrameStyle.RETRO_RADIO -> analogMechanical(bass = 1.05f, mid = 1.12f, treble = 0.98f, punch = 1.05f, glow = 0.95f, motion = 1.05f)
        ClipFrameStyle.SPLIT_FLAP -> analogMechanical(bass = 0.95f, mid = 1.08f, treble = 0.92f, punch = 1.05f, glow = 0.75f, motion = 0.95f)
        ClipFrameStyle.HOLOGRAPHIC_CD -> analogMechanical(bass = 1.10f, mid = 1.02f, treble = 1.22f, punch = 1.10f, glow = 1.16f, motion = 1.12f)
        ClipFrameStyle.CAR_DASHBOARD_NIGHT -> analogMechanical(bass = 1.18f, mid = 1.00f, treble = 1.08f, punch = 1.18f, glow = 1.15f, motion = 1.10f)
        ClipFrameStyle.FM_BROADCAST_DECK -> analogMechanical(bass = 1.15f, mid = 1.15f, treble = 1.05f, punch = 1.15f, glow = 1.05f, motion = 1.12f)

        // ── Pixel Stepped (Crisp Quantized Levels, Zero Muddy Blur) ─────────────────────────────
        ClipFrameStyle.NOKIA_LCD -> pixelStepped(bass = 1.05f, mid = 1.05f, treble = 1.00f, punch = 1.10f, steps = 5)
        ClipFrameStyle.RETRO_ARCADE -> pixelStepped(bass = 1.20f, mid = 1.05f, treble = 1.15f, punch = 1.22f, steps = 6)
        ClipFrameStyle.TERMINAL_HACKER -> pixelStepped(bass = 1.05f, mid = 1.10f, treble = 1.20f, punch = 1.12f, steps = 6)
        ClipFrameStyle.GAME_BOY -> pixelStepped(bass = 1.10f, mid = 1.05f, treble = 1.05f, punch = 1.15f, steps = 5)
        ClipFrameStyle.MP3_CLICK_WHEEL -> pixelStepped(bass = 1.08f, mid = 1.10f, treble = 1.05f, punch = 1.10f, steps = 7)
        ClipFrameStyle.MATRIX_MAINFRAME -> pixelStepped(bass = 1.15f, mid = 1.05f, treble = 1.25f, punch = 1.18f, steps = 6)
        ClipFrameStyle.ETCH_A_SKETCH -> pixelStepped(bass = 0.95f, mid = 1.05f, treble = 0.95f, punch = 1.00f, steps = 5)

        // ── Editorial & Tactile (Paper, Print, Swiss, Comic, Denim, Origami, Chat) ──────────────
        ClipFrameStyle.WINDOWS_XP -> editorialTactile(bass = 0.85f, mid = 1.02f, treble = 0.95f, punch = 0.90f, glow = 0.65f, motion = 0.78f)
        ClipFrameStyle.TYPEWRITER_PAPER -> editorialTactile(bass = 0.75f, mid = 1.05f, treble = 0.85f, punch = 0.82f, glow = 0.45f, motion = 0.70f)
        ClipFrameStyle.MINIMAL_CLEAN -> editorialTactile(bass = 0.80f, mid = 1.00f, treble = 0.90f, punch = 0.78f, glow = 0.55f, motion = 0.68f)
        ClipFrameStyle.COMIC_POP -> editorialTactile(bass = 1.15f, mid = 1.05f, treble = 1.05f, punch = 1.25f, glow = 0.65f, motion = 1.05f)
        ClipFrameStyle.CHAT_APP -> editorialTactile(bass = 0.82f, mid = 1.08f, treble = 0.90f, punch = 0.88f, glow = 0.60f, motion = 0.76f)
        ClipFrameStyle.NOTEBOOK_DOODLES -> editorialTactile(bass = 0.78f, mid = 1.05f, treble = 0.88f, punch = 0.82f, glow = 0.50f, motion = 0.78f)
        ClipFrameStyle.NEWSPAPER -> editorialTactile(bass = 0.72f, mid = 1.02f, treble = 0.82f, punch = 0.76f, glow = 0.40f, motion = 0.65f)
        ClipFrameStyle.BLUEPRINT -> editorialTactile(bass = 0.88f, mid = 1.05f, treble = 1.05f, punch = 0.90f, glow = 0.72f, motion = 0.82f)
        ClipFrameStyle.POLAROID_WALL -> editorialTactile(bass = 0.80f, mid = 1.02f, treble = 0.90f, punch = 0.82f, glow = 0.52f, motion = 0.75f)
        ClipFrameStyle.PUNK_ZINE_RANSOM -> editorialTactile(bass = 1.15f, mid = 1.05f, treble = 1.10f, punch = 1.25f, glow = 0.65f, motion = 1.05f)
        ClipFrameStyle.MANGA_SPEED_PANEL -> editorialTactile(bass = 1.15f, mid = 1.05f, treble = 1.15f, punch = 1.25f, glow = 0.65f, motion = 1.08f)
        ClipFrameStyle.RECEIPT_THERMAL -> editorialTactile(bass = 0.76f, mid = 1.02f, treble = 0.86f, punch = 0.80f, glow = 0.42f, motion = 0.68f)
        ClipFrameStyle.ORIGAMI_FOLDED -> editorialTactile(bass = 0.82f, mid = 1.05f, treble = 0.95f, punch = 0.85f, glow = 0.58f, motion = 0.80f)
        ClipFrameStyle.CHALKBOARD_CAFE -> editorialTactile(bass = 0.80f, mid = 1.08f, treble = 0.92f, punch = 0.78f, glow = 0.60f, motion = 0.74f)
        ClipFrameStyle.EMBROIDERED_DENIM -> editorialTactile(bass = 0.85f, mid = 1.02f, treble = 0.92f, punch = 0.85f, glow = 0.55f, motion = 0.76f)
        ClipFrameStyle.SWISS_BRUTALIST -> editorialTactile(bass = 0.98f, mid = 1.00f, treble = 0.95f, punch = 1.05f, glow = 0.48f, motion = 0.86f)
        ClipFrameStyle.RISOGRAPH_DUOTONE -> editorialTactile(bass = 0.96f, mid = 1.02f, treble = 0.98f, punch = 1.02f, glow = 0.52f, motion = 0.88f)
        ClipFrameStyle.KINETIC_MONO_BLOCK -> editorialTactile(bass = 1.02f, mid = 1.05f, treble = 0.98f, punch = 1.10f, glow = 0.55f, motion = 0.95f)

        // ── New 24 Signature & Atmospheric Themes (83..106) ─────────────────────────────────────
        ClipFrameStyle.ANALOG_DARKROOM_RED -> analogMechanical(bass = 0.92f, mid = 1.08f, treble = 0.90f, punch = 0.88f, glow = 0.95f, motion = 0.85f)
        ClipFrameStyle.RAINY_SUBWAY_REFLECTION -> atmosphericDrift(bass = 0.88f, mid = 1.10f, treble = 1.12f, punch = 0.78f, glow = 1.02f, motion = 0.82f)
        ClipFrameStyle.DESERT_MIRAGE_HEAT -> warmBreathe(bass = 1.05f, mid = 1.10f, treble = 1.00f, punch = 0.92f, glow = 1.16f, motion = 0.95f)
        ClipFrameStyle.ABYSSAL_SONAR_RADAR -> luminous(bass = 1.12f, mid = 1.00f, treble = 1.18f, punch = 1.08f, glow = 1.12f, motion = 0.92f)
        ClipFrameStyle.MONOLITH_OBSIDIAN_GOLD -> warmBreathe(bass = 0.90f, mid = 1.12f, treble = 1.05f, punch = 0.85f, glow = 1.10f, motion = 0.78f)
        ClipFrameStyle.BAUHAUS_KINETIC_PRIMARY -> editorialTactile(bass = 1.08f, mid = 1.05f, treble = 1.02f, punch = 1.18f, glow = 0.58f, motion = 1.05f)
        ClipFrameStyle.ALABASTER_GALLERY_PLINTH -> editorialTactile(bass = 0.74f, mid = 1.04f, treble = 0.92f, punch = 0.72f, glow = 0.52f, motion = 0.68f)
        ClipFrameStyle.BRUTAL_CONCRETE_TAPE -> editorialTactile(bass = 1.22f, mid = 1.05f, treble = 1.08f, punch = 1.28f, glow = 0.68f, motion = 1.12f)
        ClipFrameStyle.NEURAL_SYNAPSE_WEB -> luminous(bass = 1.18f, mid = 1.08f, treble = 1.26f, punch = 1.16f, glow = 1.24f, motion = 1.10f)
        ClipFrameStyle.QUANTUM_WIREFRAME_VOID -> luminous(bass = 1.22f, mid = 1.00f, treble = 1.28f, punch = 1.20f, glow = 1.22f, motion = 1.15f)
        ClipFrameStyle.CHROMATIC_LIQUID_MERCURY -> luminous(bass = 1.20f, mid = 1.04f, treble = 1.22f, punch = 1.18f, glow = 1.26f, motion = 1.12f)
        ClipFrameStyle.HOLO_PRISM_SHATTER -> luminous(bass = 1.20f, mid = 1.06f, treble = 1.30f, punch = 1.22f, glow = 1.28f, motion = 1.15f)
        ClipFrameStyle.PASTEL_CLOUDS_DAYDREAM -> warmBreathe(bass = 0.82f, mid = 1.14f, treble = 1.05f, punch = 0.74f, glow = 1.12f, motion = 0.84f)
        ClipFrameStyle.VELVET_MIDNIGHT_RAIN -> atmosphericDrift(bass = 0.86f, mid = 1.14f, treble = 1.08f, punch = 0.78f, glow = 1.05f, motion = 0.82f)
        ClipFrameStyle.FIREFLY_MEADOW_DUSK -> warmBreathe(bass = 0.78f, mid = 1.12f, treble = 1.14f, punch = 0.72f, glow = 1.14f, motion = 0.86f)
        ClipFrameStyle.FROSTED_WINTER_GLASS -> atmosphericDrift(bass = 0.80f, mid = 1.10f, treble = 1.18f, punch = 0.74f, glow = 1.04f, motion = 0.78f)
        ClipFrameStyle.TOPOGRAPHIC_GOLD_CONTOUR -> editorialTactile(bass = 0.96f, mid = 1.06f, treble = 1.00f, punch = 0.95f, glow = 0.82f, motion = 0.84f)
        ClipFrameStyle.KINETIC_OP_ART_WAVE -> luminous(bass = 1.28f, mid = 1.02f, treble = 1.18f, punch = 1.26f, glow = 1.12f, motion = 1.22f)
        ClipFrameStyle.STAINED_OIL_IMPRESSION -> warmBreathe(bass = 0.84f, mid = 1.16f, treble = 1.02f, punch = 0.76f, glow = 1.10f, motion = 0.82f)
        ClipFrameStyle.PAPER_COLLAGE_CUTOUT -> editorialTactile(bass = 0.95f, mid = 1.08f, treble = 1.02f, punch = 1.06f, glow = 0.56f, motion = 0.94f)
        ClipFrameStyle.ACID_RAVE_STROBE -> luminous(bass = 1.35f, mid = 1.00f, treble = 1.30f, punch = 1.36f, glow = 1.32f, motion = 1.25f)
        ClipFrameStyle.CASSETTE_WALKMAN_CHROME -> analogMechanical(bass = 1.10f, mid = 1.08f, treble = 1.02f, punch = 1.10f, glow = 0.96f, motion = 1.06f)
        ClipFrameStyle.BROADCAST_TELETEXT_90S -> pixelStepped(bass = 1.08f, mid = 1.10f, treble = 1.15f, punch = 1.14f, steps = 6)
        ClipFrameStyle.JUKEBOX_NEON_CHROME -> analogMechanical(bass = 1.18f, mid = 1.12f, treble = 1.16f, punch = 1.20f, glow = 1.24f, motion = 1.12f)

        // ── New 24 Editorial, Gallery, Orbital & Kinetic Themes (107..130) ───────────────────────
        ClipFrameStyle.OBSIDIAN_VINYL_GALLERY -> analogMechanical(bass = 1.04f, mid = 1.10f, treble = 0.96f, punch = 1.02f, glow = 0.98f, motion = 0.95f)
        ClipFrameStyle.SWISS_KINETIC_POSTER -> editorialTactile(bass = 1.12f, mid = 1.06f, treble = 1.00f, punch = 1.22f, glow = 0.62f, motion = 1.08f)
        ClipFrameStyle.PARISIAN_CAFE_JOURNAL -> warmBreathe(bass = 0.72f, mid = 1.14f, treble = 0.92f, punch = 0.68f, glow = 0.90f, motion = 0.74f)
        ClipFrameStyle.MIDNIGHT_JAZZ_CLUB -> warmBreathe(bass = 0.92f, mid = 1.18f, treble = 1.04f, punch = 0.88f, glow = 1.16f, motion = 0.86f)
        ClipFrameStyle.SCANDI_FROST_STUDIO -> atmosphericDrift(bass = 0.84f, mid = 1.10f, treble = 1.12f, punch = 0.76f, glow = 1.02f, motion = 0.78f)
        ClipFrameStyle.MONOCHROME_ZINE_PRESS -> editorialTactile(bass = 1.16f, mid = 1.05f, treble = 1.12f, punch = 1.24f, glow = 0.60f, motion = 1.06f)
        ClipFrameStyle.TERRACOTTA_SUN_VILLA -> warmBreathe(bass = 0.86f, mid = 1.14f, treble = 1.02f, punch = 0.80f, glow = 1.14f, motion = 0.84f)
        ClipFrameStyle.BROADWAY_MARQUEE_GOLD -> luminous(bass = 1.15f, mid = 1.10f, treble = 1.14f, punch = 1.18f, glow = 1.22f, motion = 1.02f)
        ClipFrameStyle.INDIGO_INK_SCROLL -> atmosphericDrift(bass = 0.82f, mid = 1.12f, treble = 0.98f, punch = 0.72f, glow = 0.96f, motion = 0.78f)
        ClipFrameStyle.SILVER_GELATIN_CONTACT -> analogMechanical(bass = 0.90f, mid = 1.06f, treble = 0.94f, punch = 0.90f, glow = 0.82f, motion = 0.82f)
        ClipFrameStyle.CRIMSON_VELVET_THEATER -> warmBreathe(bass = 0.96f, mid = 1.18f, treble = 1.04f, punch = 0.92f, glow = 1.18f, motion = 0.88f)
        ClipFrameStyle.COPPER_STUDIO_MIXER -> analogMechanical(bass = 1.14f, mid = 1.12f, treble = 1.04f, punch = 1.14f, glow = 1.04f, motion = 1.08f)
        ClipFrameStyle.PRISM_ORBITAL_RING -> luminous(bass = 1.18f, mid = 1.06f, treble = 1.24f, punch = 1.18f, glow = 1.24f, motion = 1.12f)
        ClipFrameStyle.CYBER_KATANA_SLASH -> luminous(bass = 1.26f, mid = 1.02f, treble = 1.28f, punch = 1.30f, glow = 1.24f, motion = 1.20f)
        ClipFrameStyle.LASER_CHAMBER_VIOLET -> luminous(bass = 1.30f, mid = 1.00f, treble = 1.24f, punch = 1.28f, glow = 1.30f, motion = 1.18f)
        ClipFrameStyle.COBALT_SIGNAL_TOWER -> luminous(bass = 1.14f, mid = 1.12f, treble = 1.20f, punch = 1.12f, glow = 1.16f, motion = 1.04f)
        ClipFrameStyle.HOLO_GRID_SCANNER -> luminous(bass = 1.16f, mid = 1.05f, treble = 1.26f, punch = 1.18f, glow = 1.20f, motion = 1.12f)
        ClipFrameStyle.AMBER_TAPE_REEL_70S -> analogMechanical(bass = 1.10f, mid = 1.10f, treble = 0.98f, punch = 1.08f, glow = 1.00f, motion = 1.08f)
        ClipFrameStyle.EMERALD_GLASS_ATRIUM -> warmBreathe(bass = 0.84f, mid = 1.14f, treble = 1.10f, punch = 0.76f, glow = 1.12f, motion = 0.84f)
        ClipFrameStyle.HYPER_POP_CAPSULE -> luminous(bass = 1.24f, mid = 1.08f, treble = 1.28f, punch = 1.26f, glow = 1.26f, motion = 1.18f)
        ClipFrameStyle.CELESTIAL_ORRERY_BLUE -> warmBreathe(bass = 0.86f, mid = 1.15f, treble = 1.16f, punch = 0.78f, glow = 1.18f, motion = 0.86f)
        ClipFrameStyle.VAPOR_PALM_RESORT -> luminous(bass = 1.08f, mid = 1.04f, treble = 1.12f, punch = 1.04f, glow = 1.18f, motion = 0.98f)
        ClipFrameStyle.CHROME_STADIUM_JUMBO -> luminous(bass = 1.28f, mid = 1.06f, treble = 1.22f, punch = 1.30f, glow = 1.24f, motion = 1.16f)
        ClipFrameStyle.STORM_LIGHTNING_MONO -> atmosphericDrift(bass = 1.10f, mid = 1.04f, treble = 1.26f, punch = 1.22f, glow = 1.18f, motion = 1.04f)

        // ── New 12 Avant-Garde, Architectural, Print & Analog Hi-Fi Themes (131..142) ──────────
        ClipFrameStyle.OBSIDIAN_ECLIPSE_RING -> luminous(bass = 1.24f, mid = 1.06f, treble = 1.14f, punch = 1.20f, glow = 1.26f, motion = 1.06f)
        ClipFrameStyle.KINETIC_SWISS_TYPE_RED -> editorialTactile(bass = 1.14f, mid = 1.04f, treble = 1.02f, punch = 1.24f, glow = 0.56f, motion = 1.10f)
        ClipFrameStyle.CYBER_MECHA_COCKPIT_V2 -> luminous(bass = 1.18f, mid = 1.10f, treble = 1.24f, punch = 1.22f, glow = 1.18f, motion = 1.10f)
        ClipFrameStyle.LIQUID_AMBER_LAVA -> warmBreathe(bass = 1.02f, mid = 1.14f, treble = 1.00f, punch = 0.90f, glow = 1.20f, motion = 0.94f)
        ClipFrameStyle.AURORA_CRYSTAL_CATHEDRAL -> warmBreathe(bass = 0.90f, mid = 1.16f, treble = 1.18f, punch = 0.84f, glow = 1.22f, motion = 0.88f)
        ClipFrameStyle.RISO_PUNK_COLLAGE -> editorialTactile(bass = 1.18f, mid = 1.06f, treble = 1.12f, punch = 1.26f, glow = 0.62f, motion = 1.08f)
        ClipFrameStyle.ANALOG_VU_CONSOLE -> analogMechanical(bass = 1.16f, mid = 1.12f, treble = 1.02f, punch = 1.16f, glow = 1.04f, motion = 1.08f)
        ClipFrameStyle.TOKYO_MIDNIGHT_RAIN_CAR -> atmosphericDrift(bass = 0.92f, mid = 1.10f, treble = 1.14f, punch = 0.86f, glow = 1.10f, motion = 0.84f)
        ClipFrameStyle.VELVET_OPERA_STAGE -> warmBreathe(bass = 0.94f, mid = 1.18f, treble = 1.04f, punch = 0.90f, glow = 1.18f, motion = 0.86f)
        ClipFrameStyle.HOLO_SPHERE_MATRIX -> luminous(bass = 1.20f, mid = 1.04f, treble = 1.28f, punch = 1.20f, glow = 1.24f, motion = 1.14f)
        ClipFrameStyle.BOTANICAL_GOLD_PRESS -> editorialTactile(bass = 0.78f, mid = 1.08f, treble = 0.96f, punch = 0.76f, glow = 0.72f, motion = 0.78f)
        ClipFrameStyle.RETRO_CASSETTE_DECK_HI_FI -> analogMechanical(bass = 1.12f, mid = 1.08f, treble = 1.00f, punch = 1.10f, glow = 0.98f, motion = 1.10f)
    }

    private fun luminous(
        bass: Float,
        mid: Float,
        treble: Float,
        punch: Float,
        glow: Float,
        motion: Float,
    ) = ClipThemeAudioProfile(
        mode = AudioReactivityMode.LUMINOUS_PULSE,
        bassWeight = bass,
        midWeight = mid,
        trebleWeight = treble,
        beatPunchScale = punch,
        glowResponsiveness = glow,
        motionScale = motion,
        smoothness = 0.35f,
    )

    private fun warmBreathe(
        bass: Float,
        mid: Float,
        treble: Float,
        punch: Float,
        glow: Float,
        motion: Float,
    ) = ClipThemeAudioProfile(
        mode = AudioReactivityMode.WARM_BREATHE,
        bassWeight = bass,
        midWeight = mid,
        trebleWeight = treble,
        beatPunchScale = punch,
        glowResponsiveness = glow,
        motionScale = motion,
        smoothness = 0.75f,
    )

    private fun atmosphericDrift(
        bass: Float,
        mid: Float,
        treble: Float,
        punch: Float,
        glow: Float,
        motion: Float,
    ) = ClipThemeAudioProfile(
        mode = AudioReactivityMode.ATMOSPHERIC_DRIFT,
        bassWeight = bass,
        midWeight = mid,
        trebleWeight = treble,
        beatPunchScale = punch,
        glowResponsiveness = glow,
        motionScale = motion,
        smoothness = 0.65f,
    )

    private fun analogMechanical(
        bass: Float,
        mid: Float,
        treble: Float,
        punch: Float,
        glow: Float,
        motion: Float,
    ) = ClipThemeAudioProfile(
        mode = AudioReactivityMode.ANALOG_MECHANICAL,
        bassWeight = bass,
        midWeight = mid,
        trebleWeight = treble,
        beatPunchScale = punch,
        glowResponsiveness = glow,
        motionScale = motion,
        smoothness = 0.45f,
    )

    private fun pixelStepped(
        bass: Float,
        mid: Float,
        treble: Float,
        punch: Float,
        steps: Int,
    ) = ClipThemeAudioProfile(
        mode = AudioReactivityMode.PIXEL_STEPPED,
        bassWeight = bass,
        midWeight = mid,
        trebleWeight = treble,
        beatPunchScale = punch,
        glowResponsiveness = 0.85f,
        motionScale = 0.90f,
        smoothness = 0.15f,
        steppedLevels = steps,
    )

    private fun editorialTactile(
        bass: Float,
        mid: Float,
        treble: Float,
        punch: Float,
        glow: Float,
        motion: Float,
    ) = ClipThemeAudioProfile(
        mode = AudioReactivityMode.EDITORIAL_TACTILE,
        bassWeight = bass,
        midWeight = mid,
        trebleWeight = treble,
        beatPunchScale = punch,
        glowResponsiveness = glow,
        motionScale = motion,
        smoothness = 0.30f,
    )
}
