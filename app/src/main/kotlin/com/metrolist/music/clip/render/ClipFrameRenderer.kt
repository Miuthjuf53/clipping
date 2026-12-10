package com.metrolist.music.clip.render

import android.graphics.Canvas
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.min

/**
 * Single shared Android Canvas rendering pipeline used by BOTH the live Clip Studio preview
 * and the offline MP4 frame encoder, guaranteeing pixel-proportional 1:1 visual parity.
 */
object ClipFrameRenderer {
    fun drawFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        input: ClipRenderInput,
        timeMs: Long,
        typefaceCache: ClipTypefaceCache,
    ) {
        if (width <= 0 || height <= 0) return

        val w = width.toFloat()
        val h = height.toFloat()
        val scale = min(w, h) / 1080f
        val typeface = typefaceCache.get(input.effectiveFont)

        val region = ClipThemeBackdropRenderer.drawBackdropAndFrame(
            canvas = canvas,
            w = w,
            h = h,
            scale = scale,
            input = input,
            timeMs = timeMs,
            typeface = typeface,
        )

        ClipLyricTextRenderer.drawContent(
            canvas = canvas,
            region = region,
            scale = scale,
            input = input,
            timeMs = timeMs,
            typeface = typeface,
        )
    }
}
