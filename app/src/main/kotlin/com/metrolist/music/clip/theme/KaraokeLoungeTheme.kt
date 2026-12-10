package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val KaraokeLoungeTheme = ClipThemeConfig(
    id = "karaoke_lounge",
    name = "Karaoke Stage",
    tagline = "Spotlight Sing-Along",
    frameStyle = ClipFrameStyle.KARAOKE_BAR,
    font = ClipFontOption.RIGHTEOUS,
    backgroundColorPrimary = 0xFF190B33.toInt(),
    backgroundColorSecondary = 0xFF6B185A.toInt(),
    surfaceColor = 0xFF120724.toInt(),
    borderColor = 0xFFFFE066.toInt(),
    primaryTextColor = 0xCCE9D5FF.toInt(),
    secondaryTextColor = 0xFFFDE047.toInt(),
    highlightTextColor = 0xFFFFE066.toInt(),
    accentColor = 0xFFFF4D9D.toInt(),
    defaultAnimation = LyricAnimationStyle.KARAOKE_FILL,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = true,
    baseTextSizePx = 62f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "KARAOKE • ROOM 08",
    footerBadgeText = "SING ALONG",
    mood = ClipThemeMood.HYPE,
)
