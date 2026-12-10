package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val RosePetalVelvetTheme = ClipThemeConfig(
    id = "rose_petal_velvet",
    name = "Rose Velvet",
    tagline = "Crimson Petals & Gold",
    frameStyle = ClipFrameStyle.ROSE_PETAL_VELVET,
    font = ClipFontOption.PLAYFAIR,
    backgroundColorPrimary = 0xFF3D061B.toInt(),
    backgroundColorSecondary = 0xFF17020A.toInt(),
    surfaceColor = 0x88360516.toInt(),
    borderColor = 0xFFEAB308.toInt(),
    primaryTextColor = 0xCCFDA4AF.toInt(),
    secondaryTextColor = 0xFFFECDD3.toInt(),
    highlightTextColor = 0xFFFFFFFF.toInt(),
    accentColor = 0xFFF43F5E.toInt(),
    defaultAnimation = LyricAnimationStyle.FADE_GLOW,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 54f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "VELVET ROMANCE",
    footerBadgeText = "ROSE EDITION",
    mood = ClipThemeMood.ROMANTIC,
)
