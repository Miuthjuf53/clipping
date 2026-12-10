package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val PolaroidWallTheme = ClipThemeConfig(
    id = "polaroid_wall",
    name = "Instant Frame",
    tagline = "Pinned Photo Print",
    frameStyle = ClipFrameStyle.POLAROID_WALL,
    font = ClipFontOption.PERMANENT_MARKER,
    backgroundColorPrimary = 0xFFEDE4D4.toInt(),
    backgroundColorSecondary = 0xFFD9CCBA.toInt(),
    surfaceColor = 0xFFFCFAF5.toInt(),
    borderColor = 0xFF292524.toInt(),
    primaryTextColor = 0xFF78716C.toInt(),
    secondaryTextColor = 0xFF57534E.toInt(),
    highlightTextColor = 0xFF1C1917.toInt(),
    accentColor = 0xFFE11D48.toInt(),
    defaultAnimation = LyricAnimationStyle.SLIDE_UP,
    defaultLayout = ClipLayoutStyle.SPLIT_COVER_TOP,
    wordByWordDefault = false,
    baseTextSizePx = 58f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "INSTANT PRINT",
    footerBadgeText = "SNAPSHOT // 2026",
    mood = ClipThemeMood.ROMANTIC,
)
