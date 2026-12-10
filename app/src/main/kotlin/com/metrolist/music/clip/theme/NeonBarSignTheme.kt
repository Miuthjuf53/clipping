package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val NeonBarSignTheme = ClipThemeConfig(
    id = "neon_bar_sign",
    name = "Neon Lounge",
    tagline = "Late-Night Tube Sign",
    frameStyle = ClipFrameStyle.NEON_BAR_SIGN,
    font = ClipFontOption.RIGHTEOUS,
    backgroundColorPrimary = 0xFF140710.toInt(),
    backgroundColorSecondary = 0xFF280B1E.toInt(),
    surfaceColor = 0x99190814.toInt(),
    borderColor = 0xFFFF9F1C.toInt(),
    primaryTextColor = 0xCCFDE68A.toInt(),
    secondaryTextColor = 0xFF38BDF8.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFFF9F1C.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 62f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "OPEN LATE // LIVE",
    footerBadgeText = "LOUNGE 24H",
    mood = ClipThemeMood.HYPE,
)
