package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val ThermalInfraredTheme = ClipThemeConfig(
    id = "thermal_infrared",
    name = "Thermal Vision",
    tagline = "FLIR Heat Spectrum",
    frameStyle = ClipFrameStyle.THERMAL_INFRARED,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF120438.toInt(),
    backgroundColorSecondary = 0xFF3E0342.toInt(),
    surfaceColor = 0xAA16043A.toInt(),
    borderColor = 0xFFFF5E00.toInt(),
    primaryTextColor = 0xFFFCA5A5.toInt(),
    secondaryTextColor = 0xFFFDBA74.toInt(),
    highlightTextColor = 0xFFFFF799.toInt(),
    accentColor = 0xFFFF5E00.toInt(),
    defaultAnimation = LyricAnimationStyle.WORD_HIGHLIGHT,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "THERMAL LOCK",
    footerBadgeText = "IR SPECTRUM",
    mood = ClipThemeMood.WILD,
)
