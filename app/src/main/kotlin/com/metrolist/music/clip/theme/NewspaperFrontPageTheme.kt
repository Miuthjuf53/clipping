package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val NewspaperFrontPageTheme = ClipThemeConfig(
    id = "newspaper_press",
    name = "Morning Press",
    tagline = "Broadsheet Headline",
    frameStyle = ClipFrameStyle.NEWSPAPER,
    font = ClipFontOption.PLAYFAIR,
    backgroundColorPrimary = 0xFFECE7DA.toInt(),
    backgroundColorSecondary = 0xFFD8D0BE.toInt(),
    surfaceColor = 0xFFF4F0E6.toInt(),
    borderColor = 0xFF1C1917.toInt(),
    primaryTextColor = 0xFF57534E.toInt(),
    secondaryTextColor = 0xFF44403C.toInt(),
    highlightTextColor = 0xFF111111.toInt(),
    accentColor = 0xFF991B1B.toInt(),
    defaultAnimation = LyricAnimationStyle.STATIC_CLEAN,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = false,
    baseTextSizePx = 60f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "DAILY CHRONICLE • VOL. XL",
    footerBadgeText = "FRONT PAGE",
)
