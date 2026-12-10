package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val StainedGlassTheme = ClipThemeConfig(
    id = "stained_glass",
    name = "Cathedral Prism",
    tagline = "Leaded Stained Glass",
    frameStyle = ClipFrameStyle.STAINED_GLASS,
    font = ClipFontOption.CORMORANT,
    backgroundColorPrimary = 0xFF111827.toInt(),
    backgroundColorSecondary = 0xFF09090B.toInt(),
    surfaceColor = 0xC60B0A12.toInt(),
    borderColor = 0xFFFDE047.toInt(),
    primaryTextColor = 0xFFFEF08A.toInt(),
    secondaryTextColor = 0xFF93C5FD.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFFDE047.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = false,
    baseTextSizePx = 66f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "ROSE WINDOW",
    footerBadgeText = "LEADED GLASS",
    mood = ClipThemeMood.ROMANTIC,
)
