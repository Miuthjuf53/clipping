package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val CassetteTapeTheme = ClipThemeConfig(
    id = "cassette_tape",
    name = "Cassette Tape",
    tagline = "Analog Mixtape C-90",
    frameStyle = ClipFrameStyle.CASSETTE_TAPE,
    font = ClipFontOption.PERMANENT_MARKER,
    backgroundColorPrimary = 0xFF1A191D.toInt(),
    backgroundColorSecondary = 0xFF2B2724.toInt(),
    surfaceColor = 0xFFF4EFE0.toInt(),
    borderColor = 0xFFE85D04.toInt(),
    primaryTextColor = 0xFFB0A899.toInt(),
    secondaryTextColor = 0xFF5A5247.toInt(),
    highlightTextColor = 0xFFF4EFE0.toInt(),
    accentColor = 0xFFE85D04.toInt(),
    defaultAnimation = LyricAnimationStyle.KARAOKE_FILL,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = true,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "SIDE A • C-90",
    footerBadgeText = "HI-BIAS TYPE II",
)
