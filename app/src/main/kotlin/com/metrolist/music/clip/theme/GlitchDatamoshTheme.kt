package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val GlitchDatamoshTheme = ClipThemeConfig(
    id = "glitch_datamosh",
    name = "Datamosh Glitch",
    tagline = "Corrupted GPU Signal",
    frameStyle = ClipFrameStyle.GLITCH_DATAMOSH,
    font = ClipFontOption.VT323,
    backgroundColorPrimary = 0xFF06060B.toInt(),
    backgroundColorSecondary = 0xFF180A24.toInt(),
    surfaceColor = 0xAA08080D.toInt(),
    borderColor = 0xFF00F5FF.toInt(),
    primaryTextColor = 0xFF93C5FD.toInt(),
    secondaryTextColor = 0xFFFF007F.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF39FF14.toInt(),
    defaultAnimation = LyricAnimationStyle.GLITCH_PULSE,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = true,
    baseTextSizePx = 68f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "ERR_0x7FFF",
    footerBadgeText = "SIGNAL CORRUPT",
    mood = ClipThemeMood.WILD,
)
