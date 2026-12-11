package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput

internal object ClipPrintEditorialRenderers {

    fun drawTypewriterPaper(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintPaperRenderers.drawTypewriterPaper(canvas, w, h, scale, input, timeMs, typeface)

    fun drawNotebookDoodles(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintPaperRenderers.drawNotebookDoodles(canvas, w, h, scale, input, timeMs, typeface)

    fun drawNewspaper(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintPaperRenderers.drawNewspaper(canvas, w, h, scale, input, timeMs, typeface)

    fun drawComicPop(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintPaperRenderers.drawComicPop(canvas, w, h, scale, input, timeMs, typeface)

    fun drawMinimalClean(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintPaperRenderers.drawMinimalClean(canvas, w, h, scale, input, timeMs, typeface)

    fun drawPolaroidWall(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintPaperRenderers.drawPolaroidWall(canvas, w, h, scale, input, timeMs, typeface)

    fun drawBlueprint(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintTechRenderers.drawBlueprint(canvas, w, h, scale, input, timeMs, typeface)

    fun drawChatApp(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintTechRenderers.drawChatApp(canvas, w, h, scale, input, timeMs, typeface)

    fun drawSplitFlap(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintTechRenderers.drawSplitFlap(canvas, w, h, scale, input, timeMs, typeface)

    fun drawTerminalHacker(canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface) =
        ClipPrintTechRenderers.drawTerminalHacker(canvas, w, h, scale, input, timeMs, typeface)
}
