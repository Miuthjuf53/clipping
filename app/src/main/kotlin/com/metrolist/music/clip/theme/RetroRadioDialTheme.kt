package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.LyricAnimationStyle

val RetroRadioDialTheme = ClipThemeConfig(
    id = "retro_radio_dial",
    name = "FM Radio Dial",
    tagline = "Warm Walnut Receiver",
    frameStyle = ClipFrameStyle.RETRO_RADIO,
    font = ClipFontOption.ORBITRON,
    backgroundColorPrimary = 0xFF1C1612.toInt(),
    backgroundColorSecondary = 0xFF33261D.toInt(),
    surfaceColor = 0xFFF5EBDC.toInt(),
    borderColor = 0xFFFF9F1C.toInt(),
    primaryTextColor = 0xFFBDA990.toInt(),
    secondaryTextColor = 0xFFD9B282.toInt(),
    highlightTextColor = 0xFFFFD166.toInt(),
    accentColor = 0xFFFF9F1C.toInt(),
    defaultAnimation = LyricAnimationStyle.KARAOKE_FILL,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 50f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "FM 104.5 MHz",
    footerBadgeText = "STEREO TUNER",
)
