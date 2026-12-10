package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val StarlightSerenadeTheme = ClipThemeConfig(
    id = "starlight_serenade",
    name = "Starlight",
    tagline = "Crescent Moon & Shooting Stars",
    frameStyle = ClipFrameStyle.STARLIGHT_SERENADE,
    font = ClipFontOption.CORMORANT,
    backgroundColorPrimary = 0xFF0E1236.toInt(),
    backgroundColorSecondary = 0xFF1D1542.toInt(),
    surfaceColor = 0x88101433.toInt(),
    borderColor = 0xFFC7D2FE.toInt(),
    primaryTextColor = 0xCCA5B4FC.toInt(),
    secondaryTextColor = 0xFFE0E7FF.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF818CF8.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "MIDNIGHT SKY",
    footerBadgeText = "SERENADE",
    mood = ClipThemeMood.ROMANTIC,
)
