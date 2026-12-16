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

    fun getStyled(font: ClipFontOption, style: Int): Typeface =
        resolveStyled(get(font), style)

    companion object {
        private data class StyledKey(val baseIdentity: Int, val style: Int)

        private val styledCache = ConcurrentHashMap<StyledKey, Typeface>()

        fun resolveStyled(base: Typeface, style: Int): Typeface {
            if (style == Typeface.NORMAL || base.style == style) return base
            val key = StyledKey(System.identityHashCode(base), style)
            styledCache[key]?.let { return it }
            if (styledCache.size > 96) {
                styledCache.clear()
            }
            val created = Typeface.create(base, style)
            return styledCache.putIfAbsent(key, created) ?: created
        }
    }
}
