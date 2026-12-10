package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val MatrixMainframeTheme = ClipThemeConfig(
    id = "matrix_mainframe",
    name = "Neural Matrix",
    tagline = "Cascading Cipher Rain",
    frameStyle = ClipFrameStyle.MATRIX_MAINFRAME,
    font = ClipFontOption.JETBRAINS_MONO,
    backgroundColorPrimary = 0xFF010A04.toInt(),
    backgroundColorSecondary = 0xFF041C0C.toInt(),
    surfaceColor = 0xCC020C05.toInt(),
    borderColor = 0xFF00FF66.toInt(),
    primaryTextColor = 0xFF4ADE80.toInt(),
    secondaryTextColor = 0xFF22C55E.toInt(),
    highlightTextColor = 0xFFD9FFE2.toInt(),
    accentColor = 0xFF00FF66.toInt(),
    defaultAnimation = LyricAnimationStyle.TYPEWRITER,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = true,
    baseTextSizePx = 52f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "MAINFRAME // NODE_09",
    footerBadgeText = "DECRYPTED",
    mood = ClipThemeMood.WILD,
)
