package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val SplitFlapBoardTheme = ClipThemeConfig(
    id = "split_flap_board",
    name = "Departure Board",
    tagline = "Split-Flap Terminal",
    frameStyle = ClipFrameStyle.SPLIT_FLAP,
    font = ClipFontOption.JETBRAINS_MONO,
    backgroundColorPrimary = 0xFF111317.toInt(),
    backgroundColorSecondary = 0xFF1D2128.toInt(),
    surfaceColor = 0xFF171A20.toInt(),
    borderColor = 0xFFFFD166.toInt(),
    primaryTextColor = 0xFF9CA3AF.toInt(),
    secondaryTextColor = 0xFFD1D5DB.toInt(),
    highlightTextColor = 0xFFFFD166.toInt(),
    accentColor = 0xFFFFD166.toInt(),
    defaultAnimation = LyricAnimationStyle.STATIC_CLEAN,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = true,
    baseTextSizePx = 52f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "GATE A12 // ON TIME",
    footerBadgeText = "BOARDING",
)
