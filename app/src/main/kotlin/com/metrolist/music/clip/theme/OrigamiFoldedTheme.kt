package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val OrigamiFoldedTheme = ClipThemeConfig(
    id = "origami_folded",
    name = "Origami Paper",
    tagline = "Architectural Paper Fold",
    frameStyle = ClipFrameStyle.ORIGAMI_FOLDED,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFFF2ECE1.toInt(),
    backgroundColorSecondary = 0xFFE2D7C6.toInt(),
    surfaceColor = 0xFFFCF9F2.toInt(),
    borderColor = 0xFFEA580C.toInt(),
    primaryTextColor = 0xFF78716C.toInt(),
    secondaryTextColor = 0xFFEA580C.toInt(),
    highlightTextColor = 0xFF1C1917.toInt(),
    accentColor = 0xFFEA580C.toInt(),
    defaultAnimation = LyricAnimationStyle.SLIDE_UP,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = false,
    baseTextSizePx = 58f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "ORIGAMI PRESS",
    footerBadgeText = "FOLDED EDITION",
    mood = ClipThemeMood.CHILL,
)
