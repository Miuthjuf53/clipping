package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val RainyWindowBluesTheme = ClipThemeConfig(
    id = "rainy_window_blues",
    name = "Rainy Glass",
    tagline = "Sliding Droplets & Blue Mist",
    frameStyle = ClipFrameStyle.RAINY_WINDOW_BLUES,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFF0F1B2E.toInt(),
    backgroundColorSecondary = 0xFF1E293B.toInt(),
    surfaceColor = 0x88111E33.toInt(),
    borderColor = 0xFF7DD3FC.toInt(),
    primaryTextColor = 0xBB93C5FD.toInt(),
    secondaryTextColor = 0xFFBAE6FD.toInt(),
    highlightTextColor = 0xFFF0F9FF.toInt(),
    accentColor = 0xFF38BDF8.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = false,
    baseTextSizePx = 52f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "LATE RAIN",
    footerBadgeText = "BLUE HOUR",
    mood = ClipThemeMood.SAD,
)
