package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val VinylTurntableTheme = ClipThemeConfig(
    id = "vinyl_turntable",
    name = "Vinyl Turntable",
    tagline = "33⅓ RPM Wax Groove",
    frameStyle = ClipFrameStyle.VINYL_TURNTABLE,
    font = ClipFontOption.CORMORANT,
    backgroundColorPrimary = 0xFF1F140E.toInt(),
    backgroundColorSecondary = 0xFF3A2418.toInt(),
    surfaceColor = 0xFFF3E7D3.toInt(),
    borderColor = 0xFFD4A359.toInt(),
    primaryTextColor = 0xFFC7B299.toInt(),
    secondaryTextColor = 0xFFD4A359.toInt(),
    highlightTextColor = 0xFFFFF8EC.toInt(),
    accentColor = 0xFFD4A359.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.SPLIT_COVER_TOP,
    wordByWordDefault = false,
    baseTextSizePx = 64f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "33⅓ RPM • LP",
    footerBadgeText = "STEREO GROOVE",
    mood = ClipThemeMood.CHILL,
)
