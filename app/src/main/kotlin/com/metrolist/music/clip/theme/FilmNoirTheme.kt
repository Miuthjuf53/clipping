package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val FilmNoirTheme = ClipThemeConfig(
    id = "film_noir",
    name = "Film Noir",
    tagline = "1948 Silver Halide",
    frameStyle = ClipFrameStyle.FILM_NOIR,
    font = ClipFontOption.PLAYFAIR,
    backgroundColorPrimary = 0xFF0A0A0C.toInt(),
    backgroundColorSecondary = 0xFF1F2024.toInt(),
    surfaceColor = 0xFF141418.toInt(),
    borderColor = 0xFFD4D4D8.toInt(),
    primaryTextColor = 0xFF8E8E98.toInt(),
    secondaryTextColor = 0xFFA1A1AA.toInt(),
    highlightTextColor = 0xFFFAFAFA.toInt(),
    accentColor = 0xFFE4E4E7.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = false,
    baseTextSizePx = 62f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "NOIR • REEL IV",
    footerBadgeText = "MONO 24FPS",
    mood = ClipThemeMood.SAD,
)
