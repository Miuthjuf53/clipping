package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val EtchASketchTheme = ClipThemeConfig(
    id = "etch_a_sketch",
    name = "Red Sketch Toy",
    tagline = "Graphite Dial Screen",
    frameStyle = ClipFrameStyle.ETCH_A_SKETCH,
    font = ClipFontOption.SPECIAL_ELITE,
    backgroundColorPrimary = 0xFF450A0A.toInt(),
    backgroundColorSecondary = 0xFF7F1D1D.toInt(),
    surfaceColor = 0xFFC5C9CC.toInt(),
    borderColor = 0xFF99111B.toInt(),
    primaryTextColor = 0xFF4B5563.toInt(),
    secondaryTextColor = 0xFF374151.toInt(),
    highlightTextColor = 0xFF111827.toInt(),
    accentColor = 0xFFD91E2A.toInt(),
    defaultAnimation = LyricAnimationStyle.TYPEWRITER,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "MAGIC SKETCH",
    footerBadgeText = "SHAKE TO CLEAR",
)
