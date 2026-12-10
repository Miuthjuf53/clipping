package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val LiquidChromeY3kTheme = ClipThemeConfig(
    id = "liquid_chrome_y3k",
    name = "Liquid Chrome Y3K",
    tagline = "Molten Mercury Sigil",
    frameStyle = ClipFrameStyle.LIQUID_CHROME_Y3K,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF0A0E18.toInt(),
    backgroundColorSecondary = 0xFF1E293B.toInt(),
    surfaceColor = 0xAA0C101B.toInt(),
    borderColor = 0xFFE2E8F0.toInt(),
    primaryTextColor = 0xFF94A3B8.toInt(),
    secondaryTextColor = 0xFF38BDF8.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF38BDF8.toInt(),
    defaultAnimation = LyricAnimationStyle.SLIDE_UP,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "Y3K CHROME",
    footerBadgeText = "MERCURY OS",
    mood = ClipThemeMood.WILD,
)
