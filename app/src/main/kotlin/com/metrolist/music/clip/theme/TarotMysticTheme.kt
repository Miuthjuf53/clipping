package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val TarotMysticTheme = ClipThemeConfig(
    id = "tarot_mystic",
    name = "Arcana Tarot",
    tagline = "Gilded Celestial Card",
    frameStyle = ClipFrameStyle.TAROT_MYSTIC,
    font = ClipFontOption.PLAYFAIR,
    backgroundColorPrimary = 0xFF080518.toInt(),
    backgroundColorSecondary = 0xFF1B123A.toInt(),
    surfaceColor = 0xFF0E0B22.toInt(),
    borderColor = 0xFFEAB308.toInt(),
    primaryTextColor = 0xFFD8B4FE.toInt(),
    secondaryTextColor = 0xFFFACC15.toInt(),
    highlightTextColor = 0xFFFEF3C7.toInt(),
    accentColor = 0xFFEAB308.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.SPLIT_COVER_TOP,
    wordByWordDefault = false,
    baseTextSizePx = 62f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "XXI • THE MELODY",
    footerBadgeText = "CELESTIAL FOIL",
    mood = ClipThemeMood.WILD,
)
