package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val WindowsXpTheme = ClipThemeConfig(
    id = "windows_xp",
    name = "Luna Desktop",
    tagline = "2001 Glossy Window",
    frameStyle = ClipFrameStyle.WINDOWS_XP,
    font = ClipFontOption.NOTO_SANS,
    backgroundColorPrimary = 0xFF2E6FD9.toInt(),
    backgroundColorSecondary = 0xFF4BA32A.toInt(),
    surfaceColor = 0xFFECE9D8.toInt(),
    borderColor = 0xFF0055EA.toInt(),
    primaryTextColor = 0xFF566070.toInt(),
    secondaryTextColor = 0xFF4A505C.toInt(),
    highlightTextColor = 0xFF0B296E.toInt(),
    accentColor = 0xFF3C9B2A.toInt(),
    defaultAnimation = LyricAnimationStyle.KARAOKE_FILL,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = true,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "Retro Media Player",
    footerBadgeText = "start",
)
