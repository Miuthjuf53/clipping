package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val FirewatchTopoTheme = ClipThemeConfig(
    id = "firewatch_topo",
    name = "Topo Ridge",
    tagline = "Alpine Lookout Sunset",
    frameStyle = ClipFrameStyle.FIREWATCH_TOPO,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFFC2410C.toInt(),
    backgroundColorSecondary = 0xFF431407.toInt(),
    surfaceColor = 0x551F0B04.toInt(),
    borderColor = 0xFFFDBA74.toInt(),
    primaryTextColor = 0xFFFED7AA.toInt(),
    secondaryTextColor = 0xFFFB923C.toInt(),
    highlightTextColor = 0xFFFFF7ED.toInt(),
    accentColor = 0xFFFB923C.toInt(),
    defaultAnimation = LyricAnimationStyle.SLIDE_UP,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = false,
    baseTextSizePx = 60f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "LOOKOUT // ELEV 2410M",
    footerBadgeText = "TRAILHEAD",
    mood = ClipThemeMood.CHILL,
)
