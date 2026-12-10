package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val CyberHexSwarmTheme = ClipThemeConfig(
    id = "cyber_hex_swarm",
    name = "Cyber Hex Grid",
    tagline = "Kinetic Honeycomb Pulse",
    frameStyle = ClipFrameStyle.CYBER_HEX_SWARM,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF050A0E.toInt(),
    backgroundColorSecondary = 0xFF0A1914.toInt(),
    surfaceColor = 0xCA060B10.toInt(),
    borderColor = 0xFF84CC16.toInt(),
    primaryTextColor = 0xFFBEF264.toInt(),
    secondaryTextColor = 0xFF22D3EE.toInt(),
    highlightTextColor = 0xFFF7FEE7.toInt(),
    accentColor = 0xFF84CC16.toInt(),
    defaultAnimation = LyricAnimationStyle.WORD_HIGHLIGHT,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "HEX SWARM V4",
    footerBadgeText = "HIVE PULSE",
    mood = ClipThemeMood.HYPE,
)
