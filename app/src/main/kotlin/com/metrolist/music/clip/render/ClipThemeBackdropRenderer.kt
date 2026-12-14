package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipRenderInput

internal object ClipThemeBackdropRenderer {

    fun drawBackdropAndFrame(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        ClipRenderPrimitives.drawBackgroundBase(canvas, w, h, input)

        val region = when (input.theme.frameStyle) {
            ClipFrameStyle.NOKIA_LCD -> ClipRetroDeviceRenderers.drawNokiaLcd(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.RETRO_ARCADE -> ClipRetroDeviceRenderers.drawRetroArcade(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.WINDOWS_XP -> ClipRetroDeviceRenderers.drawWindowsXp(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CRT_CABINET -> ClipRetroDeviceRenderers.drawCrtCabinet(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.GAME_BOY -> ClipRetroDeviceRenderers.drawGameBoy(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MP3_CLICK_WHEEL -> ClipRetroDeviceRenderers.drawMp3ClickWheel(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CASSETTE_TAPE -> ClipRetroDeviceRenderers.drawCassetteTape(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.VINYL_TURNTABLE -> ClipRetroDeviceRenderers.drawVinylTurntable(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.RETRO_RADIO -> ClipRetroDeviceRenderers.drawRetroRadio(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.HOLOGRAPHIC_CD -> ClipRetroDeviceRenderers.drawHolographicCd(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.TYPEWRITER_PAPER -> ClipPrintEditorialRenderers.drawTypewriterPaper(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.NOTEBOOK_DOODLES -> ClipPrintEditorialRenderers.drawNotebookDoodles(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.NEWSPAPER -> ClipPrintEditorialRenderers.drawNewspaper(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.COMIC_POP -> ClipPrintEditorialRenderers.drawComicPop(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MINIMAL_CLEAN -> ClipPrintEditorialRenderers.drawMinimalClean(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.POLAROID_WALL -> ClipPrintEditorialRenderers.drawPolaroidWall(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.BLUEPRINT -> ClipPrintEditorialRenderers.drawBlueprint(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CHAT_APP -> ClipPrintEditorialRenderers.drawChatApp(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.SPLIT_FLAP -> ClipPrintEditorialRenderers.drawSplitFlap(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.TERMINAL_HACKER -> ClipPrintEditorialRenderers.drawTerminalHacker(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.NEON_SYNTHWAVE -> ClipCinemaNeonRenderers.drawNeonSynthwave(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CINEMATIC_CITY -> ClipCinemaNeonRenderers.drawCinematicCity(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.VINTAGE_FILM -> ClipCinemaNeonRenderers.drawVintageFilm(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.VAPORWAVE -> ClipCinemaNeonRenderers.drawVaporwave(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.VHS_CAMCORDER -> ClipCinemaNeonRenderers.drawVhsCamcorder(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.NEON_BAR_SIGN -> ClipCinemaNeonRenderers.drawNeonBarSign(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.FILM_NOIR -> ClipCinemaNeonRenderers.drawFilmNoir(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.KARAOKE_BAR -> ClipCinemaNeonRenderers.drawKaraokeBar(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MISSION_CONTROL -> ClipCinemaNeonRenderers.drawMissionControl(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MOVIE_SUBTITLE -> ClipCinemaNeonRenderers.drawMovieSubtitle(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.KALEIDOSCOPE_PRISM -> ClipExperimentalWaveARenderers.drawKaleidoscopePrism(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MATRIX_MAINFRAME -> ClipExperimentalWaveARenderers.drawMatrixMainframe(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.THERMAL_INFRARED -> ClipExperimentalWaveARenderers.drawThermalInfrared(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.PUNK_ZINE_RANSOM -> ClipExperimentalWaveARenderers.drawPunkZineRansom(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.LIQUID_CHROME_Y3K -> ClipExperimentalWaveARenderers.drawLiquidChromeY3k(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MANGA_SPEED_PANEL -> ClipExperimentalWaveARenderers.drawMangaSpeedPanel(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.BIOLUMINESCENT_ABYSS -> ClipExperimentalWaveARenderers.drawBioluminescentAbyss(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.SOLAR_ECLIPSE -> ClipExperimentalWaveARenderers.drawSolarEclipse(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.SYNTH_OSCILLOSCOPE -> ClipExperimentalWaveARenderers.drawSynthOscilloscope(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.TAROT_MYSTIC -> ClipExperimentalWaveARenderers.drawTarotMystic(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.ANIME_MECHA_HUD -> ClipExperimentalWaveBRenderers.drawAnimeMechaHud(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.RECEIPT_THERMAL -> ClipExperimentalWaveBRenderers.drawReceiptThermal(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.STAINED_GLASS -> ClipExperimentalWaveBRenderers.drawStainedGlass(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.FIREWATCH_TOPO -> ClipExperimentalWaveBRenderers.drawFirewatchTopo(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.GLITCH_DATAMOSH -> ClipExperimentalWaveBRenderers.drawGlitchDatamosh(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.ETCH_A_SKETCH -> ClipExperimentalWaveBRenderers.drawEtchASketch(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.WATERCOLOR_WASH -> ClipExperimentalWaveBRenderers.drawWatercolorWash(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CYBER_HEX_SWARM -> ClipExperimentalWaveBRenderers.drawCyberHexSwarm(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CAR_DASHBOARD_NIGHT -> ClipExperimentalWaveBRenderers.drawCarDashboardNight(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.ORIGAMI_FOLDED -> ClipExperimentalWaveBRenderers.drawOrigamiFolded(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.LOVE_LETTER_WAX -> ClipRomanticRenderers.drawLoveLetterWax(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.ROSE_PETAL_VELVET -> ClipRomanticRenderers.drawRosePetalVelvet(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CANDLELIGHT_DINNER -> ClipRomanticRenderers.drawCandlelightDinner(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.STARLIGHT_SERENADE -> ClipRomanticRenderers.drawStarlightSerenade(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CHERRY_BLOSSOM_SPRING -> ClipRomanticRenderers.drawCherryBlossomSpring(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.RAINY_WINDOW_BLUES -> ClipSadRenderers.drawRainyWindowBlues(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.BROKEN_NEON_HEART -> ClipSadRenderers.drawBrokenNeonHeart(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MIDNIGHT_LOFI_ROOM -> ClipSadRenderers.drawMidnightLofiRoom(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.FADED_MEMORY_ASH -> ClipSadRenderers.drawFadedMemoryAsh(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.AURORA_BOREALIS -> ClipChillWildRenderers.drawAuroraBorealis(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.GOLDEN_HOUR_DREAM -> ClipChillWildRenderers.drawGoldenHourDream(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.DISCO_MIRROR_BALL -> ClipChillWildRenderers.drawDiscoMirrorBall(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CHALKBOARD_CAFE -> ClipChillWildRenderers.drawChalkboardCafe(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.GALAXY_NEBULA -> ClipChillWildRenderers.drawGalaxyNebula(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CYBER_BILLBOARD_TOKYO -> ClipChillWildRenderers.drawCyberBillboardTokyo(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.EMBROIDERED_DENIM -> ClipChillWildRenderers.drawEmbroideredDenim(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.SWISS_BRUTALIST -> ClipUniqueWaveRenderers.drawSwissBrutalist(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.BOTANICAL_HERBARIUM -> ClipUniqueWaveRenderers.drawBotanicalHerbarium(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.RISOGRAPH_DUOTONE -> ClipUniqueWaveRenderers.drawRisographDuotone(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.ART_DECO_GOLD -> ClipUniqueWaveRenderers.drawArtDecoGold(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.KINETIC_MONO_BLOCK -> ClipUniqueWaveRenderers.drawKineticMonoBlock(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.UKIYO_WOODBLOCK -> ClipUniqueWaveRenderers.drawUkiyoWoodblock(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.FM_BROADCAST_DECK -> ClipUniqueWaveRenderers.drawFmBroadcastDeck(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.FROSTED_GLASS_PRISM -> ClipUniqueWaveRenderers.drawFrostedGlassPrism(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.PRISM_CAUSTIC_GLASS -> ClipLuminousRenderers.drawPrismCausticGlass(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.VELVET_STAGE_SPOTLIGHT -> ClipLuminousRenderers.drawVelvetStageSpotlight(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.LANTERN_RIVER_NIGHT -> ClipLuminousRenderers.drawLanternRiverNight(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MOONLIT_TIDEPOOL -> ClipLuminousRenderers.drawMoonlitTidepool(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.NEON_RAIN_PUDDLE -> ClipLuminousRenderers.drawNeonRainPuddle(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.OPAL_AURORA_PEARL -> ClipLuminousRenderers.drawOpalAuroraPearl(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.SOLAR_HALO_CORONA -> ClipLuminousRenderers.drawSolarHaloCorona(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.AMBER_LASER_GRID -> ClipLuminousRenderers.drawAmberLaserGrid(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.ANALOG_DARKROOM_RED -> ClipAtmosphericArtRenderers.drawAnalogDarkroomRed(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.RAINY_SUBWAY_REFLECTION -> ClipAtmosphericArtRenderers.drawRainySubwayReflection(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.DESERT_MIRAGE_HEAT -> ClipAtmosphericArtRenderers.drawDesertMirageHeat(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.ABYSSAL_SONAR_RADAR -> ClipAtmosphericArtRenderers.drawAbyssalSonarRadar(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MONOLITH_OBSIDIAN_GOLD -> ClipAtmosphericArtRenderers.drawMonolithObsidianGold(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.BAUHAUS_KINETIC_PRIMARY -> ClipAtmosphericArtRenderers.drawBauhausKineticPrimary(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.ALABASTER_GALLERY_PLINTH -> ClipAtmosphericArtRenderers.drawAlabasterGalleryPlinth(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.BRUTAL_CONCRETE_TAPE -> ClipAtmosphericArtRenderers.drawBrutalConcreteTape(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.PASTEL_CLOUDS_DAYDREAM -> ClipAtmosphericArtRenderers.drawPastelCloudsDaydream(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.VELVET_MIDNIGHT_RAIN -> ClipAtmosphericArtRenderers.drawVelvetMidnightRain(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.FIREFLY_MEADOW_DUSK -> ClipAtmosphericArtRenderers.drawFireflyMeadowDusk(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.FROSTED_WINTER_GLASS -> ClipAtmosphericArtRenderers.drawFrostedWinterGlass(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.NEURAL_SYNAPSE_WEB -> ClipSignatureFutureRenderers.drawNeuralSynapseWeb(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.QUANTUM_WIREFRAME_VOID -> ClipSignatureFutureRenderers.drawQuantumWireframeVoid(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CHROMATIC_LIQUID_MERCURY -> ClipSignatureFutureRenderers.drawChromaticLiquidMercury(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.HOLO_PRISM_SHATTER -> ClipSignatureFutureRenderers.drawHoloPrismShatter(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.TOPOGRAPHIC_GOLD_CONTOUR -> ClipSignatureFutureRenderers.drawTopographicGoldContour(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.KINETIC_OP_ART_WAVE -> ClipSignatureFutureRenderers.drawKineticOpArtWave(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.STAINED_OIL_IMPRESSION -> ClipSignatureFutureRenderers.drawStainedOilImpression(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.PAPER_COLLAGE_CUTOUT -> ClipSignatureFutureRenderers.drawPaperCollageCutout(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.ACID_RAVE_STROBE -> ClipSignatureFutureRenderers.drawAcidRaveStrobe(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CASSETTE_WALKMAN_CHROME -> ClipSignatureFutureRenderers.drawCassetteWalkmanChrome(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.BROADCAST_TELETEXT_90S -> ClipSignatureFutureRenderers.drawBroadcastTeletext90s(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.JUKEBOX_NEON_CHROME -> ClipSignatureFutureRenderers.drawJukeboxNeonChrome(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.OBSIDIAN_VINYL_GALLERY -> ClipEditorialCinemaRenderers.drawObsidianVinylGallery(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.SWISS_KINETIC_POSTER -> ClipEditorialCinemaRenderers.drawSwissKineticPoster(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.PARISIAN_CAFE_JOURNAL -> ClipEditorialCinemaRenderers.drawParisianCafeJournal(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MIDNIGHT_JAZZ_CLUB -> ClipEditorialCinemaRenderers.drawMidnightJazzClub(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.SCANDI_FROST_STUDIO -> ClipEditorialCinemaRenderers.drawScandiFrostStudio(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.MONOCHROME_ZINE_PRESS -> ClipEditorialCinemaRenderers.drawMonochromeZinePress(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.TERRACOTTA_SUN_VILLA -> ClipEditorialCinemaRenderers.drawTerracottaSunVilla(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.BROADWAY_MARQUEE_GOLD -> ClipEditorialCinemaRenderers.drawBroadwayMarqueeGold(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.INDIGO_INK_SCROLL -> ClipEditorialCinemaRenderers.drawIndigoInkScroll(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.SILVER_GELATIN_CONTACT -> ClipEditorialCinemaRenderers.drawSilverGelatinContact(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CRIMSON_VELVET_THEATER -> ClipEditorialCinemaRenderers.drawCrimsonVelvetTheater(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.COPPER_STUDIO_MIXER -> ClipEditorialCinemaRenderers.drawCopperStudioMixer(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.PRISM_ORBITAL_RING -> ClipFutureKineticRenderers.drawPrismOrbitalRing(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CYBER_KATANA_SLASH -> ClipFutureKineticRenderers.drawCyberKatanaSlash(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.LASER_CHAMBER_VIOLET -> ClipFutureKineticRenderers.drawLaserChamberViolet(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.COBALT_SIGNAL_TOWER -> ClipFutureKineticRenderers.drawCobaltSignalTower(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.HOLO_GRID_SCANNER -> ClipFutureKineticRenderers.drawHoloGridScanner(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.AMBER_TAPE_REEL_70S -> ClipFutureKineticRenderers.drawAmberTapeReel70s(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.EMERALD_GLASS_ATRIUM -> ClipFutureKineticRenderers.drawEmeraldGlassAtrium(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.HYPER_POP_CAPSULE -> ClipFutureKineticRenderers.drawHyperPopCapsule(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CELESTIAL_ORRERY_BLUE -> ClipFutureKineticRenderers.drawCelestialOrreryBlue(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.VAPOR_PALM_RESORT -> ClipFutureKineticRenderers.drawVaporPalmResort(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CHROME_STADIUM_JUMBO -> ClipFutureKineticRenderers.drawChromeStadiumJumbo(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.STORM_LIGHTNING_MONO -> ClipFutureKineticRenderers.drawStormLightningMono(canvas, w, h, scale, input, timeMs, typeface)

            ClipFrameStyle.OBSIDIAN_ECLIPSE_RING -> ClipAvantGardeRenderers.drawObsidianEclipseRing(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.KINETIC_SWISS_TYPE_RED -> ClipAvantGardeRenderers.drawKineticSwissTypeRed(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.CYBER_MECHA_COCKPIT_V2 -> ClipAvantGardeRenderers.drawCyberMechaCockpitV2(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.LIQUID_AMBER_LAVA -> ClipAvantGardeRenderers.drawLiquidAmberLava(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.AURORA_CRYSTAL_CATHEDRAL -> ClipAvantGardeRenderers.drawAuroraCrystalCathedral(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.RISO_PUNK_COLLAGE -> ClipAvantGardeRenderers.drawRisoPunkCollage(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.ANALOG_VU_CONSOLE -> ClipAvantGardeRenderers.drawAnalogVuConsole(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.TOKYO_MIDNIGHT_RAIN_CAR -> ClipAvantGardeRenderers.drawTokyoMidnightRainCar(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.VELVET_OPERA_STAGE -> ClipAvantGardeRenderers.drawVelvetOperaStage(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.HOLO_SPHERE_MATRIX -> ClipAvantGardeRenderers.drawHoloSphereMatrix(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.BOTANICAL_GOLD_PRESS -> ClipAvantGardeRenderers.drawBotanicalGoldPress(canvas, w, h, scale, input, timeMs, typeface)
            ClipFrameStyle.RETRO_CASSETTE_DECK_HI_FI -> ClipAvantGardeRenderers.drawRetroCassetteDeckHiFi(canvas, w, h, scale, input, timeMs, typeface)
        }

        drawThemeNativeAudioAtmosphere(
            canvas = canvas,
            w = w,
            h = h,
            scale = scale,
            input = input,
            region = region,
            timeMs = timeMs,
        )
        return region
    }

    private fun drawThemeNativeAudioAtmosphere(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        region: ClipContentRegion,
        timeMs: Long,
    ) {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        if (!reactive.hasMotion()) return

        val accent = region.trackAccentColor ?: input.effectiveAccentColor
        val highlight = input.effectiveHighlightTextColor
        val stageIsDark = ClipRenderPrimitives.isLyricStageDark(input)
        val cx = region.lyricBounds.centerX()
        val cy = region.lyricBounds.centerY()

        when (reactive.mode) {
            com.metrolist.music.clip.model.AudioReactivityMode.LUMINOUS_PULSE -> {
                // Cohesive ambient stage wash behind the active lyric area that blooms on bass/beats + drops
                val radius = maxOf(w, h) * (0.42f + 0.14f * reactive.accentPulse + 0.10f * reactive.dropIntensity)
                val alphaCenter = (14 + (34 * reactive.accentPulse).toInt() + (20 * reactive.dropIntensity).toInt()).coerceIn(10, 74)
                val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    shader = android.graphics.RadialGradient(
                        cx,
                        cy,
                        radius,
                        intArrayOf(
                            (accent and 0x00FFFFFF) or (alphaCenter shl 24),
                            (highlight and 0x00FFFFFF) or (((alphaCenter * (0.30f + 0.25f * reactive.brightness)).toInt()).coerceIn(6, 38) shl 24),
                            0x00000000,
                        ),
                        floatArrayOf(0f, 0.55f, 1f),
                        android.graphics.Shader.TileMode.CLAMP,
                    )
                }
                canvas.drawCircle(cx, cy, radius, p)
                if (reactive.dropIntensity > 0.25f) {
                    ClipDepth3dEffects.drawAnamorphicLensFlare(
                        canvas, cx, cy, region.contentBounds.width() * (0.42f + 0.16f * reactive.dropIntensity),
                        accent, intensity = (0.35f + 0.55f * reactive.dropIntensity).coerceIn(0.25f, 0.95f), scale = scale,
                    )
                }
                if (reactive.dropIntensity > 0.2f || reactive.beatPulse > 0.45f) {
                    val cornerAlpha = ((reactive.beatPulse * 48f + reactive.dropIntensity * 60f).toInt()).coerceIn(12, 95)
                    val cornerP = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = accent
                        alpha = cornerAlpha
                        style = android.graphics.Paint.Style.STROKE
                        strokeWidth = 2.2f * scale
                    }
                    val pad = 10f * scale
                    val arm = 18f * scale
                    val cb = region.contentBounds
                    canvas.drawLine(cb.left + pad, cb.top + pad + arm, cb.left + pad, cb.top + pad, cornerP)
                    canvas.drawLine(cb.left + pad, cb.top + pad, cb.left + pad + arm, cb.top + pad, cornerP)
                    canvas.drawLine(cb.right - pad - arm, cb.bottom - pad, cb.right - pad, cb.bottom - pad, cornerP)
                    canvas.drawLine(cb.right - pad, cb.bottom - pad, cb.right - pad, cb.bottom - pad - arm, cornerP)
                }
            }
            com.metrolist.music.clip.model.AudioReactivityMode.WARM_BREATHE -> {
                // Soft vocal warmth aura + gentle stage warmth gradient on dark stages
                if (stageIsDark) {
                    val radius = maxOf(w, h) * (0.46f + 0.10f * reactive.mid + 0.06f * reactive.presence)
                    val alphaCenter = (12 + (26 * reactive.accentPulse).toInt() + (10 * reactive.sectionEnergy).toInt()).coerceIn(8, 52)
                    val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        shader = android.graphics.RadialGradient(
                            cx,
                            cy,
                            radius,
                            intArrayOf((accent and 0x00FFFFFF) or (alphaCenter shl 24), 0x00000000),
                            floatArrayOf(0f, 1f),
                            android.graphics.Shader.TileMode.CLAMP,
                        )
                    }
                    canvas.drawCircle(cx, cy, radius, p)
                    val stageTopAlpha = (8 + (18 * reactive.presence).toInt()).coerceIn(6, 30)
                    val stageP = android.graphics.Paint().apply {
                        shader = android.graphics.LinearGradient(
                            0f, region.contentBounds.top, 0f, region.contentBounds.bottom,
                            intArrayOf((accent and 0x00FFFFFF) or (stageTopAlpha shl 24), 0x00000000, (highlight and 0x00FFFFFF) or ((stageTopAlpha / 2) shl 24)),
                            null,
                            android.graphics.Shader.TileMode.CLAMP,
                        )
                    }
                    canvas.drawRect(region.contentBounds, stageP)
                }
            }
            com.metrolist.music.clip.model.AudioReactivityMode.ATMOSPHERIC_DRIFT -> {
                // Delicate atmospheric shimmer + cool perimeter shimmer around lyric region on dark stages
                if (stageIsDark) {
                    val radius = maxOf(w, h) * (0.40f + 0.08f * reactive.energy)
                    val alphaCenter = (10 + (20 * reactive.intensity).toInt()).coerceIn(8, 36)
                    val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        shader = android.graphics.RadialGradient(
                            cx,
                            cy,
                            radius,
                            intArrayOf((accent and 0x00FFFFFF) or (alphaCenter shl 24), 0x00000000),
                            floatArrayOf(0f, 1f),
                            android.graphics.Shader.TileMode.CLAMP,
                        )
                    }
                    canvas.drawCircle(cx, cy, radius, p)
                    val ringAlpha = (16 + (28 * reactive.brightness).toInt()).coerceIn(10, 48)
                    val ringP = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = highlight
                        alpha = ringAlpha
                        style = android.graphics.Paint.Style.STROKE
                        strokeWidth = 1.4f * scale
                    }
                    canvas.drawCircle(cx, cy, minOf(region.contentBounds.width(), region.contentBounds.height()) * (0.36f + 0.04f * reactive.energy), ringP)
                    ClipAtmosphericEffects.drawVolumetricDustMotes(
                        canvas, w, h, scale, timeMs, highlight, count = 10,
                        audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                    )
                }
            }
            com.metrolist.music.clip.model.AudioReactivityMode.ANALOG_MECHANICAL -> {
                // Warm lamp/meter stereo resonance rails along bottom of content region
                val barW = region.contentBounds.width() * 0.42f
                val activeW = barW * reactive.energy
                val y = region.contentBounds.bottom - 3f * scale
                val x0 = region.contentBounds.centerX() - barW / 2f
                val trackP = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    alpha = 32
                    strokeWidth = 2.4f * scale
                    strokeCap = android.graphics.Paint.Cap.ROUND
                }
                canvas.drawLine(x0, y, x0 + barW, y, trackP)
                trackP.alpha = (110 + (120 * reactive.beatPulse).toInt()).coerceIn(80, 235)
                canvas.drawLine(x0, y, x0 + activeW, y, trackP)
                // Twin stereo calibration ticks
                val tickP = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = highlight
                    alpha = (45 + (70 * reactive.treble).toInt()).coerceIn(35, 130)
                    strokeWidth = 1.4f * scale
                }
                for (t in 0..4) {
                    val tx = x0 + barW * (t / 4f)
                    canvas.drawLine(tx, y - 4f * scale, tx, y + 4f * scale, tickP)
                }
            }
            com.metrolist.music.clip.model.AudioReactivityMode.PIXEL_STEPPED -> {
                // Crisp stepped LCD spectrum pips tucked cleanly along bottom content margin
                val pipCount = 8
                val pipW = 10f * scale
                val gap = 4f * scale
                val totalW = pipCount * pipW + (pipCount - 1) * gap
                val startX = region.contentBounds.centerX() - totalW / 2f
                val baseY = region.contentBounds.bottom - 2f * scale
                val pipPaint = android.graphics.Paint().apply { color = accent }
                for (i in 0 until pipCount) {
                    val v = reactive.bands.getOrElse(i) { reactive.energy }
                    val hPip = (3f + 9f * v) * scale
                    pipPaint.alpha = (95 + (140 * v).toInt()).coerceIn(60, 235)
                    val px = startX + i * (pipW + gap)
                    canvas.drawRect(px, baseY - hPip, px + pipW, baseY, pipPaint)
                }
            }
            com.metrolist.music.clip.model.AudioReactivityMode.EDITORIAL_TACTILE -> {
                // Twin opposing editorial registration hairline rules pulsing delicately with beat cadence
                val halfSpan = region.contentBounds.width() * (0.12f + 0.16f * reactive.intensity)
                val yBottom = region.lyricBounds.bottom - 2f * scale
                val yTop = region.lyricBounds.top + 2f * scale
                val ruleP = android.graphics.Paint().apply {
                    color = accent
                    alpha = (60 + (90 * reactive.beatPulse).toInt()).coerceIn(40, 175)
                    strokeWidth = 2f * scale
                }
                canvas.drawLine(cx - halfSpan, yBottom, cx + halfSpan, yBottom, ruleP)
                ruleP.alpha = (ruleP.alpha * 0.55f).toInt().coerceIn(24, 110)
                canvas.drawLine(cx - halfSpan * 0.6f, yTop, cx + halfSpan * 0.6f, yTop, ruleP)
            }
        }
    }
}
