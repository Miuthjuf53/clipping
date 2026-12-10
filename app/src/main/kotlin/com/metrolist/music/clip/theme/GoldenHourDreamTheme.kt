package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val GoldenHourDreamTheme = ClipThemeConfig(
    id = "golden_hour_dream",
    name = "Golden Hour",
    tagline = "Sunflare Dust & Warm Glow",
    frameStyle = ClipFrameStyle.GOLDEN_HOUR_DREAM,
    font = ClipFontOption.PLAYFAIR,
    backgroundColorPrimary = 0xFFD97706.toInt(),
    backgroundColorSecondary = 0xFF9A3412.toInt(),
    surfaceColor = 0x887C2D12.toInt(),
    borderColor = 0xFFFEF3C7.toInt(),
    primaryTextColor = 0xCCFDE68A.toInt(),
    secondaryTextColor = 0xFFFEF3C7.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFFBBF24.toInt(),
    defaultAnimation = LyricAnimationStyle.SLIDE_UP,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "SUNSET DREAM",
    footerBadgeText = "6:48 PM",
    mood = ClipThemeMood.CHILL,
)
