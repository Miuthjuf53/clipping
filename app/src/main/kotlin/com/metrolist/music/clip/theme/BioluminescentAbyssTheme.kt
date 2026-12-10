package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val BioluminescentAbyssTheme = ClipThemeConfig(
    id = "bioluminescent_abyss",
    name = "Deep Abyss",
    tagline = "Bioluminescent Trench",
    frameStyle = ClipFrameStyle.BIOLUMINESCENT_ABYSS,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFF01040D.toInt(),
    backgroundColorSecondary = 0xFF041C32.toInt(),
    surfaceColor = 0x7A020B16.toInt(),
    borderColor = 0xFF00F5D4.toInt(),
    primaryTextColor = 0xFF67E8F9.toInt(),
    secondaryTextColor = 0xFFA855F7.toInt(),
    highlightTextColor = 0xFFE6FFFA.toInt(),
    accentColor = 0xFF00F5D4.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 58f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "DEPTH 4,200M",
    footerBadgeText = "ABYSSAL SONAR",
    mood = ClipThemeMood.CHILL,
)
