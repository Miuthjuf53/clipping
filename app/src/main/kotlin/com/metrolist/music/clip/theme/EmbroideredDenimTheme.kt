package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val EmbroideredDenimTheme = ClipThemeConfig(
    id = "embroidered_denim",
    name = "Denim Stitch",
    tagline = "Twill Weave & Copper Rivets",
    frameStyle = ClipFrameStyle.EMBROIDERED_DENIM,
    font = ClipFontOption.RIGHTEOUS,
    backgroundColorPrimary = 0xFF1A2F52.toInt(),
    backgroundColorSecondary = 0xFF101E36.toInt(),
    surfaceColor = 0xAA172947.toInt(),
    borderColor = 0xFFF59E0B.toInt(),
    primaryTextColor = 0xCCFDE68A.toInt(),
    secondaryTextColor = 0xFF93C5FD.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFF59E0B.toInt(),
    defaultAnimation = LyricAnimationStyle.BOUNCE_POP,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "SELVEDGE 501",
    footerBadgeText = "STITCHED",
    mood = ClipThemeMood.WILD,
)
