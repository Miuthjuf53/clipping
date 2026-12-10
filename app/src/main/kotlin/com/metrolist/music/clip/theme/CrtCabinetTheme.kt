package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val CrtCabinetTheme = ClipThemeConfig(
    id = "crt_cabinet",
    name = "CRT Cabinet",
    tagline = "Amber Scanline Arcade",
    frameStyle = ClipFrameStyle.CRT_CABINET,
    font = ClipFontOption.VT323,
    backgroundColorPrimary = 0xFF0B0A08.toInt(),
    backgroundColorSecondary = 0xFF22160A.toInt(),
    surfaceColor = 0xFF14110B.toInt(),
    borderColor = 0xFFFFB000.toInt(),
    primaryTextColor = 0xFFA67818.toInt(),
    secondaryTextColor = 0xFFD99B26.toInt(),
    highlightTextColor = 0xFFFFD166.toInt(),
    accentColor = 0xFFFF7B00.toInt(),
    defaultAnimation = LyricAnimationStyle.STATIC_CLEAN,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 68f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "CABINET 84",
    footerBadgeText = "CREDIT 02",
)
