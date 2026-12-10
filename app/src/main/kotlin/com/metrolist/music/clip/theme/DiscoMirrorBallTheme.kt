package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val DiscoMirrorBallTheme = ClipThemeConfig(
    id = "disco_mirror_ball",
    name = "Disco Ball",
    tagline = "Spinning Mirror & Club Rays",
    frameStyle = ClipFrameStyle.DISCO_MIRROR_BALL,
    font = ClipFontOption.RIGHTEOUS,
    backgroundColorPrimary = 0xFF140529.toInt(),
    backgroundColorSecondary = 0xFF070212.toInt(),
    surfaceColor = 0x881B0736.toInt(),
    borderColor = 0xFFE879F9.toInt(),
    primaryTextColor = 0xCCF0ABFC.toInt(),
    secondaryTextColor = 0xFF38BDF8.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFE879F9.toInt(),
    defaultAnimation = LyricAnimationStyle.BOUNCE_POP,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "STUDIO DISCO",
    footerBadgeText = "124 BPM",
    mood = ClipThemeMood.HYPE,
)
