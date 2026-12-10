package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val MovieSubtitleTheme = ClipThemeConfig(
    id = "movie_subtitle",
    name = "Cinema Subtitle",
    tagline = "Theater Widescreen Cue",
    frameStyle = ClipFrameStyle.MOVIE_SUBTITLE,
    font = ClipFontOption.PLUS_JAKARTA,
    backgroundColorPrimary = 0xFF0A0D14.toInt(),
    backgroundColorSecondary = 0xFF1A2233.toInt(),
    surfaceColor = 0xFF07090F.toInt(),
    borderColor = 0xFFFDE68A.toInt(),
    primaryTextColor = 0xCCA8B3C4.toInt(),
    secondaryTextColor = 0xFFE5E7EB.toInt(),
    highlightTextColor = 0xFFFEF08A.toInt(),
    accentColor = 0xFFFACC15.toInt(),
    defaultAnimation = LyricAnimationStyle.STATIC_CLEAN,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = false,
    baseTextSizePx = 56f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "FEATURE PRESENTATION",
    footerBadgeText = "DOLBY 5.1",
    mood = ClipThemeMood.SAD,
)
