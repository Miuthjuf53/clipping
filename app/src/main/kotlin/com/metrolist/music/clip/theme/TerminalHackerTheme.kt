package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val TerminalHackerTheme = ClipThemeConfig(
    id = "terminal_hacker",
    name = "Terminal",
    tagline = "Matrix Phosphor Shell",
    frameStyle = ClipFrameStyle.TERMINAL_HACKER,
    font = ClipFontOption.JETBRAINS_MONO,
    backgroundColorPrimary = 0xFF040905.toInt(),
    backgroundColorSecondary = 0xFF091A0D.toInt(),
    surfaceColor = 0xFF071209.toInt(),
    borderColor = 0xFF00FF66.toInt(),
    primaryTextColor = 0xFF2E8B57.toInt(),
    secondaryTextColor = 0xFF3CB371.toInt(),
    highlightTextColor = 0xFF00FF66.toInt(),
    accentColor = 0xFF00FF66.toInt(),
    defaultAnimation = LyricAnimationStyle.TYPEWRITER,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = true,
    baseTextSizePx = 50f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "bash — lyrics.sh",
    footerBadgeText = "[EOF]",
)
