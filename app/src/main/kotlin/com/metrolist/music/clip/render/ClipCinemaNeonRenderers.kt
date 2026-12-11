package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput

internal object ClipCinemaNeonRenderers {

    fun drawNeonSynthwave(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipNeonWorldRenderers.drawNeonSynthwave(canvas, w, h, scale, input, timeMs, typeface)

    fun drawCinematicCity(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipFilmStageRenderers.drawCinematicCity(canvas, w, h, scale, input, timeMs, typeface)

    fun drawVintageFilm(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipFilmStageRenderers.drawVintageFilm(canvas, w, h, scale, input, timeMs, typeface)

    fun drawVaporwave(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipNeonWorldRenderers.drawVaporwave(canvas, w, h, scale, input, timeMs, typeface)

    fun drawVhsCamcorder(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipFilmStageRenderers.drawVhsCamcorder(canvas, w, h, scale, input, timeMs, typeface)

    fun drawNeonBarSign(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipNeonWorldRenderers.drawNeonBarSign(canvas, w, h, scale, input, timeMs, typeface)

    fun drawFilmNoir(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipFilmStageRenderers.drawFilmNoir(canvas, w, h, scale, input, timeMs, typeface)

    fun drawKaraokeBar(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipNeonWorldRenderers.drawKaraokeBar(canvas, w, h, scale, input, timeMs, typeface)

    fun drawMissionControl(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipNeonWorldRenderers.drawMissionControl(canvas, w, h, scale, input, timeMs, typeface)

    fun drawMovieSubtitle(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion = ClipFilmStageRenderers.drawMovieSubtitle(canvas, w, h, scale, input, timeMs, typeface)
}
