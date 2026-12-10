package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val CarDashboardNightTheme = ClipThemeConfig(
    id = "car_dashboard_night",
    name = "Night Drive",
    tagline = "Midnight Cockpit Gauges",
    frameStyle = ClipFrameStyle.CAR_DASHBOARD_NIGHT,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF05060C.toInt(),
    backgroundColorSecondary = 0xFF111827.toInt(),
    surfaceColor = 0xD8080A12.toInt(),
    borderColor = 0xFFEF4444.toInt(),
    primaryTextColor = 0xFF93C5FD.toInt(),
    secondaryTextColor = 0xFFEF4444.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFF38BDF8.toInt(),
    defaultAnimation = LyricAnimationStyle.KARAOKE_FILL,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "NIGHT CLUSTER",
    footerBadgeText = "OVERDRIVE",
    mood = ClipThemeMood.SAD,
)
