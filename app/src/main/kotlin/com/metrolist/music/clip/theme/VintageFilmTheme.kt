package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val VintageFilmTheme = ClipThemeConfig(
    id = "vintage_film",
    name = "Vintage Film",
    tagline = "35mm Celluloid Reel",
    frameStyle = ClipFrameStyle.VINTAGE_FILM,
    font = ClipFontOption.CORMORANT,
    backgroundColorPrimary = 0xFF171310.toInt(),
    backgroundColorSecondary = 0xFF292119.toInt(),
    surfaceColor = 0xFF211A14.toInt(),
    borderColor = 0xFFD4B483.toInt(),
    primaryTextColor = 0xAAEADBC8.toInt(),
    secondaryTextColor = 0xFFC5A880.toInt(),
    highlightTextColor = 0xFFF9EEDB.toInt(),
    accentColor = 0xFFD4B483.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.SPLIT_COVER_TOP,
    wordByWordDefault = false,
    baseTextSizePx = 68f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "CINE 400TX",
    footerBadgeText = "35MM • 24FPS",
)
