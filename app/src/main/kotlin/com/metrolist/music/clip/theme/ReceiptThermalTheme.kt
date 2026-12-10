package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val ReceiptThermalTheme = ClipThemeConfig(
    id = "receipt_thermal",
    name = "Thermal Receipt",
    tagline = "POS Barcode Paper",
    frameStyle = ClipFrameStyle.RECEIPT_THERMAL,
    font = ClipFontOption.JETBRAINS_MONO,
    backgroundColorPrimary = 0xFF262626.toInt(),
    backgroundColorSecondary = 0xFF171717.toInt(),
    surfaceColor = 0xFFFAF8F2.toInt(),
    borderColor = 0xFF18181B.toInt(),
    primaryTextColor = 0xFF52525B.toInt(),
    secondaryTextColor = 0xFF3F3F46.toInt(),
    highlightTextColor = 0xFF111827.toInt(),
    accentColor = 0xFFDC2626.toInt(),
    defaultAnimation = LyricAnimationStyle.TYPEWRITER,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = true,
    baseTextSizePx = 50f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "POS RECEIPT // #04",
    footerBadgeText = "THANK YOU",
    mood = ClipThemeMood.WILD,
)
