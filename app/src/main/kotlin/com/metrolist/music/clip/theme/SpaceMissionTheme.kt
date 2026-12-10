package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val SpaceMissionTheme = ClipThemeConfig(
    id = "space_mission",
    name = "Mission Control",
    tagline = "Orbital Telemetry HUD",
    frameStyle = ClipFrameStyle.MISSION_CONTROL,
    font = ClipFontOption.JETBRAINS_MONO,
    backgroundColorPrimary = 0xFF030816.toInt(),
    backgroundColorSecondary = 0xFF0B1C3D.toInt(),
    surfaceColor = 0xAA061128.toInt(),
    borderColor = 0xFF38BDF8.toInt(),
    primaryTextColor = 0xCC93C5FD.toInt(),
    secondaryTextColor = 0xFFFBBF24.toInt(),
    highlightTextColor = 0xFFF8FAFC.toInt(),
    accentColor = 0xFF38BDF8.toInt(),
    defaultAnimation = LyricAnimationStyle.TYPEWRITER,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = true,
    baseTextSizePx = 50f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "ORBIT 09 // TELEMETRY",
    footerBadgeText = "SIGNAL LOCK",
)
