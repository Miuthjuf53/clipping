package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val VaporwaveTheme = ClipThemeConfig(
    id = "vaporwave",
    name = "Vaporwave",
    tagline = "Pastel VHS Dream",
    frameStyle = ClipFrameStyle.VAPORWAVE,
    font = ClipFontOption.RIGHTEOUS,
    backgroundColorPrimary = 0xFFFF71CE.toInt(),
    backgroundColorSecondary = 0xFF01CDFE.toInt(),
    surfaceColor = 0x992D1457.toInt(),
    borderColor = 0xFF05FFA1.toInt(),
    primaryTextColor = 0xCCF4D9FF.toInt(),
    secondaryTextColor = 0xFF05FFA1.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF05FFA1.toInt(),
    defaultAnimation = LyricAnimationStyle.GLITCH_PULSE,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 58f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "PLAY ►",
    footerBadgeText = "SP • HI-FI",
    mood = ClipThemeMood.WILD,
)
