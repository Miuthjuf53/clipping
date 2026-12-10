package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val ComicPopTheme = ClipThemeConfig(
    id = "comic_pop",
    name = "Comic Pop",
    tagline = "Halftone Speech Bubble",
    frameStyle = ClipFrameStyle.COMIC_POP,
    font = ClipFontOption.BANGERS,
    backgroundColorPrimary = 0xFFFFE135.toInt(),
    backgroundColorSecondary = 0xFF00C2FF.toInt(),
    surfaceColor = 0xFFFFFFFF.toInt(),
    borderColor = 0xFF111111.toInt(),
    primaryTextColor = 0xFF6B6B6B.toInt(),
    secondaryTextColor = 0xFF111111.toInt(),
    highlightTextColor = 0xFFFF1E56.toInt(),
    accentColor = 0xFFFF1E56.toInt(),
    defaultAnimation = LyricAnimationStyle.BOUNCE_POP,
    defaultLayout = ClipLayoutStyle.CARD_FLOATING,
    wordByWordDefault = true,
    baseTextSizePx = 74f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "POW!",
    footerBadgeText = "ISSUE #1",
    mood = ClipThemeMood.HYPE,
)
