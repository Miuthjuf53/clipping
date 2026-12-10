package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val WatercolorWashTheme = ClipThemeConfig(
    id = "watercolor_wash",
    name = "Aquarelle Wash",
    tagline = "Cold-Press Botanical Ink",
    frameStyle = ClipFrameStyle.WATERCOLOR_WASH,
    font = ClipFontOption.CORMORANT,
    backgroundColorPrimary = 0xFFFAF6F0.toInt(),
    backgroundColorSecondary = 0xFFEFE6DC.toInt(),
    surfaceColor = 0xAAFFFDF9.toInt(),
    borderColor = 0xFFD97706.toInt(),
    primaryTextColor = 0xFF78716C.toInt(),
    secondaryTextColor = 0xFFDB2777.toInt(),
    highlightTextColor = 0xFF1C1917.toInt(),
    accentColor = 0xFFDB2777.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = false,
    baseTextSizePx = 66f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "AQUARELLE STUDIO",
    footerBadgeText = "COLD PRESS 300G",
    mood = ClipThemeMood.ROMANTIC,
)
