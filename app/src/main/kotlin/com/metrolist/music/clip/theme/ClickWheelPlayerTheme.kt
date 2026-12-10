package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val ClickWheelPlayerTheme = ClipThemeConfig(
    id = "click_wheel",
    name = "Click Wheel",
    tagline = "2006 Pocket MP3 Deck",
    frameStyle = ClipFrameStyle.MP3_CLICK_WHEEL,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFFD9DEE6.toInt(),
    backgroundColorSecondary = 0xFFB8C0CC.toInt(),
    surfaceColor = 0xFFF7F9FC.toInt(),
    borderColor = 0xFF1F2937.toInt(),
    primaryTextColor = 0xFF7D8796.toInt(),
    secondaryTextColor = 0xFF4B5563.toInt(),
    highlightTextColor = 0xFF111827.toInt(),
    accentColor = 0xFF2563EB.toInt(),
    defaultAnimation = LyricAnimationStyle.KARAOKE_FILL,
    defaultLayout = ClipLayoutStyle.SPLIT_COVER_TOP,
    wordByWordDefault = true,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "NOW PLAYING",
    footerBadgeText = "MENU  ◄◄  ►❚❚  ►►",
)
