package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val KaleidoscopePrismTheme = ClipThemeConfig(
    id = "kaleidoscope_prism",
    name = "Prism Kaleidoscope",
    tagline = "Refracted Crystal Shards",
    frameStyle = ClipFrameStyle.KALEIDOSCOPE_PRISM,
    font = ClipFontOption.RIGHTEOUS,
    backgroundColorPrimary = 0xFF1E0B36.toInt(),
    backgroundColorSecondary = 0xFF0A0418.toInt(),
    surfaceColor = 0xAA0A0618.toInt(),
    borderColor = 0xFF67E8F9.toInt(),
    primaryTextColor = 0xFFE9D5FF.toInt(),
    secondaryTextColor = 0xFFF472B6.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF67E8F9.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 60f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "REFRACTION PRISM",
    footerBadgeText = "CRYSTAL OPTICS",
    mood = ClipThemeMood.WILD,
)
