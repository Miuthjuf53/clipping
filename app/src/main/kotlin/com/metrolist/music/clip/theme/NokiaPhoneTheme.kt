package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val NokiaPhoneTheme = ClipThemeConfig(
    id = "nokia_phone",
    name = "Retro 3310",
    tagline = "Monochrome Pixel LCD",
    frameStyle = ClipFrameStyle.NOKIA_LCD,
    font = ClipFontOption.VT323,
    backgroundColorPrimary = 0xFF282E38.toInt(),
    backgroundColorSecondary = 0xFF171A21.toInt(),
    surfaceColor = 0xFF9BBC0F.toInt(),
    borderColor = 0xFF0F380F.toInt(),
    primaryTextColor = 0xFF2C5A2C.toInt(),
    secondaryTextColor = 0xFF426E38.toInt(),
    highlightTextColor = 0xFF0F380F.toInt(),
    accentColor = 0xFF0F380F.toInt(),
    defaultAnimation = LyricAnimationStyle.TYPEWRITER,
    defaultLayout = ClipLayoutStyle.CARD_FLOATING,
    wordByWordDefault = true,
    baseTextSizePx = 76f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "CELL 3310",
    footerBadgeText = "Menu",
)
