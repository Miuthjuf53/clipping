package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val MinimalCleanTheme = ClipThemeConfig(
    id = "minimal_clean",
    name = "Minimal Clean",
    tagline = "Swiss Editorial Card",
    frameStyle = ClipFrameStyle.MINIMAL_CLEAN,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFFF7F7F5.toInt(),
    backgroundColorSecondary = 0xFFEAE9E4.toInt(),
    surfaceColor = 0xFFFFFFFF.toInt(),
    borderColor = 0xFF141414.toInt(),
    primaryTextColor = 0xFF9A9A9A.toInt(),
    secondaryTextColor = 0xFF555555.toInt(),
    highlightTextColor = 0xFF111111.toInt(),
    accentColor = 0xFF111111.toInt(),
    defaultAnimation = LyricAnimationStyle.WORD_HIGHLIGHT,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = true,
    baseTextSizePx = 60f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "NOW PLAYING",
    footerBadgeText = "HI-RES AUDIO",
    mood = ClipThemeMood.CHILL,
)
