package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val BrokenNeonHeartTheme = ClipThemeConfig(
    id = "broken_neon_heart",
    name = "Broken Heart",
    tagline = "Cracked Neon Glow & Static",
    frameStyle = ClipFrameStyle.BROKEN_NEON_HEART,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFF14071A.toInt(),
    backgroundColorSecondary = 0xFF090814.toInt(),
    surfaceColor = 0x88180920.toInt(),
    borderColor = 0xFFFF2E7E.toInt(),
    primaryTextColor = 0xCCF472B6.toInt(),
    secondaryTextColor = 0xFF38BDF8.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFFF2E7E.toInt(),
    defaultAnimation = LyricAnimationStyle.GLITCH_PULSE,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "HEARTBREAK",
    footerBadgeText = "NEON STATIC",
    mood = ClipThemeMood.SAD,
)
