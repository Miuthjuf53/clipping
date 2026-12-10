package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val PocketHandheldTheme = ClipThemeConfig(
    id = "pocket_handheld",
    name = "Pocket 89",
    tagline = "Dot Matrix Handheld",
    frameStyle = ClipFrameStyle.GAME_BOY,
    font = ClipFontOption.PRESS_START,
    backgroundColorPrimary = 0xFFD6D2C4.toInt(),
    backgroundColorSecondary = 0xFF9C9889.toInt(),
    surfaceColor = 0xFF8BAC0F.toInt(),
    borderColor = 0xFF306230.toInt(),
    primaryTextColor = 0xFF306230.toInt(),
    secondaryTextColor = 0xFF457335.toInt(),
    highlightTextColor = 0xFF0F380F.toInt(),
    accentColor = 0xFF8C1D40.toInt(),
    defaultAnimation = LyricAnimationStyle.WORD_HIGHLIGHT,
    defaultLayout = ClipLayoutStyle.CARD_FLOATING,
    wordByWordDefault = true,
    baseTextSizePx = 42f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "DOT MATRIX 89",
    footerBadgeText = "START • A/B",
)
