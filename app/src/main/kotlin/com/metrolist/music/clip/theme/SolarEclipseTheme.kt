package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val SolarEclipseTheme = ClipThemeConfig(
    id = "solar_eclipse",
    name = "Corona Eclipse",
    tagline = "Diamond Ring Totality",
    frameStyle = ClipFrameStyle.SOLAR_ECLIPSE,
    font = ClipFontOption.CORMORANT,
    backgroundColorPrimary = 0xFF05040A.toInt(),
    backgroundColorSecondary = 0xFF1A0F0A.toInt(),
    surfaceColor = 0xAA07050C.toInt(),
    borderColor = 0xFFF59E0B.toInt(),
    primaryTextColor = 0xFFFDE68A.toInt(),
    secondaryTextColor = 0xFFF59E0B.toInt(),
    highlightTextColor = 0xFFFFFBEB.toInt(),
    accentColor = 0xFFF59E0B.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.BOTTOM_THIRD,
    wordByWordDefault = false,
    baseTextSizePx = 66f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "TOTALITY // CORONA",
    footerBadgeText = "SOLAR OBSERVATORY",
    mood = ClipThemeMood.SAD,
)
