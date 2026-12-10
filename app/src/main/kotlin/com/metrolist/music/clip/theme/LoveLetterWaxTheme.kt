package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val LoveLetterWaxTheme = ClipThemeConfig(
    id = "love_letter_wax",
    name = "Love Letter",
    tagline = "Wax Seal & Ivory Parchment",
    frameStyle = ClipFrameStyle.LOVE_LETTER_WAX,
    font = ClipFontOption.CORMORANT,
    backgroundColorPrimary = 0xFF4A1E2A.toInt(),
    backgroundColorSecondary = 0xFF2B1018.toInt(),
    surfaceColor = 0xFFFBF5EC.toInt(),
    borderColor = 0xFFC59B5F.toInt(),
    primaryTextColor = 0xFF7D5A62.toInt(),
    secondaryTextColor = 0xFF8C5D66.toInt(),
    highlightTextColor = 0xFF3A141D.toInt(),
    accentColor = 0xFF9E1B32.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = false,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "HANDWRITTEN NOTE",
    footerBadgeText = "WITH LOVE",
    mood = ClipThemeMood.ROMANTIC,
)
