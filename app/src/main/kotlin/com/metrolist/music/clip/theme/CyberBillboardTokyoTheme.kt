package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val CyberBillboardTokyoTheme = ClipThemeConfig(
    id = "cyber_billboard_tokyo",
    name = "Tokyo Cyber",
    tagline = "Vertical Neon Street Signs",
    frameStyle = ClipFrameStyle.CYBER_BILLBOARD_TOKYO,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF080A14.toInt(),
    backgroundColorSecondary = 0xFF140924.toInt(),
    surfaceColor = 0x990A0D18.toInt(),
    borderColor = 0xFF00F5D4.toInt(),
    primaryTextColor = 0xCCA5F3FC.toInt(),
    secondaryTextColor = 0xFFFF006E.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFFF006E.toInt(),
    defaultAnimation = LyricAnimationStyle.GLITCH_PULSE,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 48f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "SHIBUYA 2099",
    footerBadgeText = "RAIN ALLEY",
    mood = ClipThemeMood.HYPE,
)
