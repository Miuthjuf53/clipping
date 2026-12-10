package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val CandlelightDinnerTheme = ClipThemeConfig(
    id = "candlelight_dinner",
    name = "Candlelight",
    tagline = "Warm Amber Flame & Embers",
    frameStyle = ClipFrameStyle.CANDLELIGHT_DINNER,
    font = ClipFontOption.CORMORANT,
    backgroundColorPrimary = 0xFF281309.toInt(),
    backgroundColorSecondary = 0xFF120703.toInt(),
    surfaceColor = 0x88200F06.toInt(),
    borderColor = 0xFFFFB74D.toInt(),
    primaryTextColor = 0xCCFFCC80.toInt(),
    secondaryTextColor = 0xFFFFE0B2.toInt(),
    highlightTextColor = 0xFFFFF8E7.toInt(),
    accentColor = 0xFFFF9800.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = false,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "TABLE FOR TWO",
    footerBadgeText = "CANDLELIGHT",
    mood = ClipThemeMood.ROMANTIC,
)
