package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val TypewriterPaperTheme = ClipThemeConfig(
    id = "typewriter_paper",
    name = "Typewriter",
    tagline = "Inked Manuscript",
    frameStyle = ClipFrameStyle.TYPEWRITER_PAPER,
    font = ClipFontOption.SPECIAL_ELITE,
    backgroundColorPrimary = 0xFFF5ECD7.toInt(),
    backgroundColorSecondary = 0xFFE2D3B3.toInt(),
    surfaceColor = 0xFFFAF4E6.toInt(),
    borderColor = 0xFFB84A39.toInt(),
    primaryTextColor = 0xFF6B5E4E.toInt(),
    secondaryTextColor = 0xFF7D6F5D.toInt(),
    highlightTextColor = 0xFF1D1A16.toInt(),
    accentColor = 0xFFB84A39.toInt(),
    defaultAnimation = LyricAnimationStyle.TYPEWRITER,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = true,
    baseTextSizePx = 58f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "MANUSCRIPT // 01",
    footerBadgeText = "SIGNED",
    mood = ClipThemeMood.CHILL,
)
