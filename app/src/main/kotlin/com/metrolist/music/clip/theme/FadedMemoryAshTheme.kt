package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val FadedMemoryAshTheme = ClipThemeConfig(
    id = "faded_memory_ash",
    name = "Faded Memory",
    tagline = "Smoke Wisps & Torn Snapshot",
    frameStyle = ClipFrameStyle.FADED_MEMORY_ASH,
    font = ClipFontOption.CORMORANT,
    backgroundColorPrimary = 0xFF1F2329.toInt(),
    backgroundColorSecondary = 0xFF101216.toInt(),
    surfaceColor = 0x881B1E24.toInt(),
    borderColor = 0xFFCBD5E1.toInt(),
    primaryTextColor = 0xCC94A3B8.toInt(),
    secondaryTextColor = 0xFFCBD5E1.toInt(),
    highlightTextColor = 0xFFF8FAFC.toInt(),
    accentColor = 0xFF94A3B8.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = false,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "ARCHIVE // FADED",
    footerBadgeText = "MEMORY ASH",
    mood = ClipThemeMood.SAD,
)
