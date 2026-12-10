package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val RetroArcadeTheme = ClipThemeConfig(
    id = "retro_arcade",
    name = "8-Bit Arcade",
    tagline = "Pixel Coin-Op HUD",
    frameStyle = ClipFrameStyle.RETRO_ARCADE,
    font = ClipFontOption.PRESS_START,
    backgroundColorPrimary = 0xFF0E0829.toInt(),
    backgroundColorSecondary = 0xFF1E0B4B.toInt(),
    surfaceColor = 0xFF160E38.toInt(),
    borderColor = 0xFFFFD60A.toInt(),
    primaryTextColor = 0xFF8BE9FD.toInt(),
    secondaryTextColor = 0xFF9D8DF1.toInt(),
    highlightTextColor = 0xFFFFD60A.toInt(),
    accentColor = 0xFFFF2A85.toInt(),
    defaultAnimation = LyricAnimationStyle.BOUNCE_POP,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 44f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "PLAYER 1",
    footerBadgeText = "INSERT COIN",
)
