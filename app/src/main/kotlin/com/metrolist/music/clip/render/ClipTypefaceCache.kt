package com.metrolist.music.clip.render

import android.content.Context
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.metrolist.music.clip.model.ClipFontOption
import java.util.concurrent.ConcurrentHashMap

class ClipTypefaceCache(private val context: Context) {
    private val cache = ConcurrentHashMap<ClipFontOption, Typeface>()

    fun get(font: ClipFontOption): Typeface {
        return cache.getOrPut(font) {
            runCatching {
                ResourcesCompat.getFont(context, font.fontRes) ?: Typeface.DEFAULT_BOLD
            }.getOrDefault(Typeface.DEFAULT_BOLD)
        }
    }
}
