package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

val SynthOscilloscopeTheme = ClipThemeConfig(
    id = "synth_oscilloscope",
    name = "Eurorack Synth",
    tagline = "Dual-Trace Patch Rack",
    frameStyle = ClipFrameStyle.SYNTH_OSCILLOSCOPE,
    font = ClipFontOption.JETBRAINS_MONO,
    backgroundColorPrimary = 0xFF0D0F14.toInt(),
    backgroundColorSecondary = 0xFF1C2029.toInt(),
    surfaceColor = 0xFF06140E.toInt(),
    borderColor = 0xFF10B981.toInt(),
    primaryTextColor = 0xFF6EE7B7.toInt(),
    secondaryTextColor = 0xFF38BDF8.toInt(),
    highlightTextColor = 0xFFECFDF5.toInt(),
    accentColor = 0xFF34D399.toInt(),
    defaultAnimation = LyricAnimationStyle.WORD_HIGHLIGHT,
    defaultLayout = ClipLayoutStyle.CENTERED_HERO,
    wordByWordDefault = true,
    baseTextSizePx = 52f,
    textAlign = Paint.Align.CENTER,
    headerBadgeText = "VCO-1 // PATCHBAY",
    footerBadgeText = "ANALOG CV",
    mood = ClipThemeMood.WILD,
)
