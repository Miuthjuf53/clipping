package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val HolographicCdTheme = ClipThemeConfig(
    id = "holographic_cd",
    name = "Y2K Jewel Case",
    tagline = "Holographic CD Disc",
    frameStyle = ClipFrameStyle.HOLOGRAPHIC_CD,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF0F172A.toInt(),
    backgroundColorSecondary = 0xFF1E293B.toInt(),
    surfaceColor = 0xCC1E293B.toInt(),
    borderColor = 0xFF7DD3FC.toInt(),
    primaryTextColor = 0xFFCBD5E1.toInt(),
    secondaryTextColor = 0xFF94A3B8.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF38BDF8.toInt(),
    defaultAnimation = LyricAnimationStyle.WORD_HIGHLIGHT,
    defaultLayout = ClipLayoutStyle.SPLIT_COVER_TOP,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "24-BIT DIGITAL AUDIO",
    footerBadgeText = "CD-ROM // 2001",
    mood = ClipThemeMood.WILD,
)
