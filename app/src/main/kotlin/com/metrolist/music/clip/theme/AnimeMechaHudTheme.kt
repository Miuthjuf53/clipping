package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val AnimeMechaHudTheme = ClipThemeConfig(
    id = "anime_mecha_hud",
    name = "Mecha Cockpit",
    tagline = "Hazard Sync Telemetry",
    frameStyle = ClipFrameStyle.ANIME_MECHA_HUD,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF0A0B0E.toInt(),
    backgroundColorSecondary = 0xFF1E130B.toInt(),
    surfaceColor = 0xB8090B10.toInt(),
    borderColor = 0xFFFF6B00.toInt(),
    primaryTextColor = 0xFFFDBA74.toInt(),
    secondaryTextColor = 0xFF22C55E.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFFF6B00.toInt(),
    defaultAnimation = LyricAnimationStyle.GLITCH_PULSE,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "UNIT-01 // SYNC 99%",
    footerBadgeText = "CAUTION // ACTIVE",
    mood = ClipThemeMood.HYPE,
)
