package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val RuledNotebookTheme = ClipThemeConfig(
    id = "ruled_notebook",
    name = "Spiral Notebook",
    tagline = "Ballpoint Margin Notes",
    frameStyle = ClipFrameStyle.NOTEBOOK_DOODLES,
    font = ClipFontOption.PERMANENT_MARKER,
    backgroundColorPrimary = 0xFFFDFBF2.toInt(),
    backgroundColorSecondary = 0xFFEEE8D5.toInt(),
    surfaceColor = 0xFFFFFDF7.toInt(),
    borderColor = 0xFF1D4ED8.toInt(),
    primaryTextColor = 0xFF64748B.toInt(),
    secondaryTextColor = 0xFF475569.toInt(),
    highlightTextColor = 0xFF1E3A8A.toInt(),
    accentColor = 0xFFDC2626.toInt(),
    defaultAnimation = LyricAnimationStyle.TYPEWRITER,
    defaultLayout = ClipLayoutStyle.MINIMAL_EDITORIAL,
    wordByWordDefault = true,
    baseTextSizePx = 58f,
    textAlign = Paint.Align.LEFT,
    headerBadgeText = "PAGE 07 // SKETCH",
    footerBadgeText = "INK NOTES",
    mood = ClipThemeMood.CHILL,
)
