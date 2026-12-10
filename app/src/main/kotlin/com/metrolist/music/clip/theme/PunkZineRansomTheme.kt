package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val PunkZineRansomTheme = ClipThemeConfig(
    id = "punk_zine_ransom",
    name = "Ransom Punk Zine",
    tagline = "Cutout Street Collage",
    frameStyle = ClipFrameStyle.PUNK_ZINE_RANSOM,
    font = ClipFontOption.BANGERS,
    backgroundColorPrimary = 0xFF1F1F23.toInt(),
    backgroundColorSecondary = 0xFF111114.toInt(),
    surfaceColor = 0xFFF5F0E6.toInt(),
    borderColor = 0xFF111111.toInt(),
    primaryTextColor = 0xFF1F2937.toInt(),
    secondaryTextColor = 0xFF4B5563.toInt(),
    highlightTextColor = 0xFFFFE600.toInt(),
    accentColor = 0xFFFF1E56.toInt(),
    defaultAnimation = LyricAnimationStyle.BOUNCE_POP,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 66f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "ZINE VOL. 01",
    footerBadgeText = "XEROX PRESS",
    mood = ClipThemeMood.WILD,
)
