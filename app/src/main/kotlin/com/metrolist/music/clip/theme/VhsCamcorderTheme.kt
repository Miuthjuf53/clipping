package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val VhsCamcorderTheme = ClipThemeConfig(
    id = "vhs_camcorder",
    name = "VHS Camcorder",
    tagline = "SP Tracking OSD",
    frameStyle = ClipFrameStyle.VHS_CAMCORDER,
    font = ClipFontOption.JETBRAINS_MONO,
    backgroundColorPrimary = 0xFF0A1128.toInt(),
    backgroundColorSecondary = 0xFF1C2541.toInt(),
    surfaceColor = 0xAA0B132B.toInt(),
    borderColor = 0xFF3BF4FB.toInt(),
    primaryTextColor = 0xFFA5B4FC.toInt(),
    secondaryTextColor = 0xFF5BC0BE.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFFF3355.toInt(),
    defaultAnimation = LyricAnimationStyle.GLITCH_PULSE,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = false,
    baseTextSizePx = 52f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "● REC  SP",
    footerBadgeText = "T-120 HI-FI",
)
