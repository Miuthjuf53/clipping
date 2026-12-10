package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val CherryBlossomSpringTheme = ClipThemeConfig(
    id = "cherry_blossom_spring",
    name = "Sakura Drift",
    tagline = "Blossom Branch & Soft Petals",
    frameStyle = ClipFrameStyle.CHERRY_BLOSSOM_SPRING,
    font = ClipFontOption.PLAYFAIR,
    backgroundColorPrimary = 0xFFFDE8EF.toInt(),
    backgroundColorSecondary = 0xFFFAD1DF.toInt(),
    surfaceColor = 0xAAFFF5F8.toInt(),
    borderColor = 0xFFEC4899.toInt(),
    primaryTextColor = 0xFF9D4E6D.toInt(),
    secondaryTextColor = 0xFF831843.toInt(),
    highlightTextColor = 0xFF431328.toInt(),
    accentColor = 0xFFDB2777.toInt(),
    defaultAnimation = LyricAnimationStyle.SLIDE_UP,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "SPRING BLOOM",
    footerBadgeText = "SAKURA DRIFT",
    mood = ClipThemeMood.ROMANTIC,
)
