package com.metrolist.music.clip.theme

import android.graphics.Paint
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.model.LyricAnimationStyle

data class ClipThemeConfig(
    val id: String,
    val name: String,
    val tagline: String,
    val frameStyle: ClipFrameStyle,
    val font: ClipFontOption,
    val backgroundColorPrimary: Int,
    val backgroundColorSecondary: Int,
    val surfaceColor: Int,
    val borderColor: Int,
    val primaryTextColor: Int,
    val secondaryTextColor: Int,
    val highlightTextColor: Int,
    val accentColor: Int,
    val defaultAnimation: LyricAnimationStyle,
    val defaultLayout: ClipLayoutStyle,
    val wordByWordDefault: Boolean,
    val baseTextSizePx: Float,
    val textAlign: Paint.Align,
    val headerBadgeText: String,
    val footerBadgeText: String,
    val mood: ClipThemeMood = ClipThemeMood.RETRO,
)
