package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val GalaxyNebulaTheme = ClipThemeConfig(
    id = "galaxy_nebula",
    name = "Galaxy Nebula",
    tagline = "Deep Cosmos & Star Clusters",
    frameStyle = ClipFrameStyle.GALAXY_NEBULA,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF060418.toInt(),
    backgroundColorSecondary = 0xFF18082E.toInt(),
    surfaceColor = 0x880B0722.toInt(),
    borderColor = 0xFF38BDF8.toInt(),
    primaryTextColor = 0xCCF0ABFC.toInt(),
    secondaryTextColor = 0xFF67E8F9.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF38BDF8.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 50f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "SECTOR M-42",
    footerBadgeText = "DEEP SPACE",
    mood = ClipThemeMood.WILD,
)
