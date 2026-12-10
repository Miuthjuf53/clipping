package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val CyanBlueprintTheme = ClipThemeConfig(
    id = "cyan_blueprint",
    name = "Blueprint",
    tagline = "Architectural Drafting",
    frameStyle = ClipFrameStyle.BLUEPRINT,
    font = ClipFontOption.JETBRAINS_MONO,
    backgroundColorPrimary = 0xFF0A3D7A.toInt(),
    backgroundColorSecondary = 0xFF062854.toInt(),
    surfaceColor = 0xFF0B3F7D.toInt(),
    borderColor = 0xFFEAF4FF.toInt(),
    primaryTextColor = 0xFFBDE0FE.toInt(),
    secondaryTextColor = 0xFF93C5FD.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF38BDF8.toInt(),
    defaultAnimation = LyricAnimationStyle.TYPEWRITER,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = true,
    baseTextSizePx = 50f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "DWG NO. 042 • SCALE 1:1",
    footerBadgeText = "REV C // VERIFIED",
    mood = ClipThemeMood.WILD,
)
