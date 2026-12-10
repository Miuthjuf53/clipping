package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val AuroraBorealisTheme = ClipThemeConfig(
    id = "aurora_borealis",
    name = "Aurora Sky",
    tagline = "Polar Ribbons & Ridge",
    frameStyle = ClipFrameStyle.AURORA_BOREALIS,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFF041C24.toInt(),
    backgroundColorSecondary = 0xFF0B0E26.toInt(),
    surfaceColor = 0x88041A24.toInt(),
    borderColor = 0xFF2DD4BF.toInt(),
    primaryTextColor = 0xCC99F6E4.toInt(),
    secondaryTextColor = 0xFFC4B5FD.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF2DD4BF.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 52f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "68°N POLAR",
    footerBadgeText = "AURORA LIGHTS",
    mood = ClipThemeMood.CHILL,
)
