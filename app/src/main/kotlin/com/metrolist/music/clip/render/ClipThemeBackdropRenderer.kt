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

        return when (input.theme.frameStyle) {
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
        }
    }
}
