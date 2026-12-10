package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val ChalkboardCafeTheme = ClipThemeConfig(
    id = "chalkboard_cafe",
    name = "Chalkboard",
    tagline = "Cafe Slate & Chalk Dust",
    frameStyle = ClipFrameStyle.CHALKBOARD_CAFE,
    font = ClipFontOption.PERMANENT_MARKER,
    backgroundColorPrimary = 0xFF1E332A.toInt(),
    backgroundColorSecondary = 0xFF15241E.toInt(),
    surfaceColor = 0xFF1C3028.toInt(),
    borderColor = 0xFF784B2A.toInt(),
    primaryTextColor = 0xCCCBD5E1.toInt(),
    secondaryTextColor = 0xFFFDE047.toInt(),
    highlightTextColor = 0xFFF8FAFC.toInt(),
    accentColor = 0xFFFDE047.toInt(),
    defaultAnimation = LyricAnimationStyle.WORD_HIGHLIGHT,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 52f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "CAFE SPECIAL",
    footerBadgeText = "ACOUSTIC SET",
    mood = ClipThemeMood.CHILL,
)
