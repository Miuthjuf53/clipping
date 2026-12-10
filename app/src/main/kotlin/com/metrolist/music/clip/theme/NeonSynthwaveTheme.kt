package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val NeonSynthwaveTheme = ClipThemeConfig(
    id = "neon_synthwave",
    name = "Neon Synthwave",
    tagline = "Laser Horizon Grid",
    frameStyle = ClipFrameStyle.NEON_SYNTHWAVE,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF0A0118.toInt(),
    backgroundColorSecondary = 0xFF2B084F.toInt(),
    surfaceColor = 0x9916052E.toInt(),
    borderColor = 0xFF00F5FF.toInt(),
    primaryTextColor = 0xCC9E9EFF.toInt(),
    secondaryTextColor = 0xFFFF6EC7.toInt(),
    highlightTextColor = 0xFF00F5FF.toInt(),
    accentColor = 0xFFFF2A9D.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "SYNTH // 1984",
    footerBadgeText = "OUTRUN FM",
    mood = ClipThemeMood.HYPE,
)
