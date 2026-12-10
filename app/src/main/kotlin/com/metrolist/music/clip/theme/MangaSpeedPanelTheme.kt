package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val MangaSpeedPanelTheme = ClipThemeConfig(
    id = "manga_speed_panel",
    name = "Shonen Manga",
    tagline = "Speedline Ink Gutter",
    frameStyle = ClipFrameStyle.MANGA_SPEED_PANEL,
    font = ClipFontOption.BANGERS,
    backgroundColorPrimary = 0xFF111111.toInt(),
    backgroundColorSecondary = 0xFF27272A.toInt(),
    surfaceColor = 0xFFFAFAFA.toInt(),
    borderColor = 0xFF111111.toInt(),
    primaryTextColor = 0xFF404040.toInt(),
    secondaryTextColor = 0xFF737373.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFDC2626.toInt(),
    defaultAnimation = LyricAnimationStyle.BOUNCE_POP,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 68f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "SHONEN VOL. 01",
    footerBadgeText = "CHAPTER 99",
    mood = ClipThemeMood.WILD,
)
