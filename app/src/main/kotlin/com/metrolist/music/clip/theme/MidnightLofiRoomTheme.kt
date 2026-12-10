package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val MidnightLofiRoomTheme = ClipThemeConfig(
    id = "midnight_lofi_room",
    name = "2AM Lo-Fi Desk",
    tagline = "Warm Lamp & Night Window",
    frameStyle = ClipFrameStyle.MIDNIGHT_LOFI_ROOM,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFF1E1612.toInt(),
    backgroundColorSecondary = 0xFF0E131F.toInt(),
    surfaceColor = 0xAA241A14.toInt(),
    borderColor = 0xFFF59E0B.toInt(),
    primaryTextColor = 0xCCFDE68A.toInt(),
    secondaryTextColor = 0xFFF59E0B.toInt(),
    highlightTextColor = 0xFFFFFBEB.toInt(),
    accentColor = 0xFFF59E0B.toInt(),
    defaultAnimation = LyricAnimationStyle.WORD_HIGHLIGHT,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = true,
    baseTextSizePx = 50f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "02:34 AM",
    footerBadgeText = "LO-FI STUDY",
    mood = ClipThemeMood.SAD,
)
