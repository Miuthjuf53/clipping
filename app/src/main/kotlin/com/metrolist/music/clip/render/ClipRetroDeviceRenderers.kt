package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput

internal object ClipRetroDeviceRenderers {

    fun drawNokiaLcd(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroHandheldRenderers.drawNokiaLcd(canvas, w, h, scale, input, timeMs, typeface)

    fun drawRetroArcade(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroHandheldRenderers.drawRetroArcade(canvas, w, h, scale, input, timeMs, typeface)

    fun drawCrtCabinet(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroHandheldRenderers.drawCrtCabinet(canvas, w, h, scale, input, timeMs, typeface)

    fun drawGameBoy(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroHandheldRenderers.drawGameBoy(canvas, w, h, scale, input, timeMs, typeface)

    fun drawMp3ClickWheel(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroHandheldRenderers.drawMp3ClickWheel(canvas, w, h, scale, input, timeMs, typeface)

    fun drawWindowsXp(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroAudioOsRenderers.drawWindowsXp(canvas, w, h, scale, input, timeMs, typeface)

    fun drawCassetteTape(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroAudioOsRenderers.drawCassetteTape(canvas, w, h, scale, input, timeMs, typeface)

    fun drawVinylTurntable(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroAudioOsRenderers.drawVinylTurntable(canvas, w, h, scale, input, timeMs, typeface)

    fun drawRetroRadio(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroAudioOsRenderers.drawRetroRadio(canvas, w, h, scale, input, timeMs, typeface)

    fun drawHolographicCd(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipRetroAudioOsRenderers.drawHolographicCd(canvas, w, h, scale, input, timeMs, typeface)
}
