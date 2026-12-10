package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val CinematicSunsetTheme = ClipThemeConfig(
    id = "cinematic_sunset",
    name = "Sunset City",
    tagline = "Anamorphic Dusk",
    frameStyle = ClipFrameStyle.CINEMATIC_CITY,
    font = ClipFontOption.PLAYFAIR,
    backgroundColorPrimary = 0xFF1F0D2E.toInt(),
    backgroundColorSecondary = 0xFFE06D53.toInt(),
    surfaceColor = 0xFF0D0814.toInt(),
    borderColor = 0xFFFFC875.toInt(),
    primaryTextColor = 0xCCFFEAD0.toInt(),
    secondaryTextColor = 0xFFEBA87C.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFFFB26B.toInt(),
    defaultAnimation = LyricAnimationStyle.SLIDE_UP,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = false,
    baseTextSizePx = 62f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "2.39:1 ANAMORPHIC",
    footerBadgeText = "SKYLINE CUT",
    mood = ClipThemeMood.ROMANTIC,
)
