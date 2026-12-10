package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val ChatMessengerTheme = ClipThemeConfig(
    id = "chat_messenger",
    name = "Chat Thread",
    tagline = "Direct Message Lyrics",
    frameStyle = ClipFrameStyle.CHAT_APP,
    font = ClipFontOption.NOTO_SANS,
    backgroundColorPrimary = 0xFFE2ECF8.toInt(),
    backgroundColorSecondary = 0xFFD5E3F3.toInt(),
    surfaceColor = 0xFFF2F7FD.toInt(),
    borderColor = 0xFF0284C7.toInt(),
    primaryTextColor = 0xFF64748B.toInt(),
    secondaryTextColor = 0xFF475569.toInt(),
    highlightTextColor = 0xFF0F172A.toInt(),
    accentColor = 0xFF0EA5E9.toInt(),
    defaultAnimation = LyricAnimationStyle.SLIDE_UP,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = false,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "ACTIVE NOW",
    footerBadgeText = "READ • JUST NOW",
)
