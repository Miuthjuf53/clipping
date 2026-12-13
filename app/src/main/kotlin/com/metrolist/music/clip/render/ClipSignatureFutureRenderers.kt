package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipSignatureFutureRenderers {

    fun drawNeuralSynapseWeb(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val blue = 0xFF38BDF8.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val nodePts = Array(10) { i ->
            val nx = w * (0.08f + ((i * 0.19f) % 0.84f)) + sin(timeMs * 0.001 + i).toFloat() * 14f * scale
            val ny = h * (0.10f + ((i * 0.27f) % 0.80f)) + cos(timeMs * 0.0009 + i * 1.4).toFloat() * 12f * scale
            nx to ny
        }
        val linkP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blue; strokeWidth = 1.3f * scale }
        for (i in nodePts.indices) {
            for (j in i + 1 until min(i + 4, nodePts.size)) {
                linkP.alpha = (45 + 75 * reactive.energy).toInt().coerceIn(30, 145)
                canvas.drawLine(nodePts[i].first, nodePts[i].second, nodePts[j].first, nodePts[j].second, linkP)
            }
            canvas.drawCircle(
                nodePts[i].first, nodePts[i].second, (3.2f + 2.4f * reactive.beatPulse) * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF93C5FD.toInt() },
            )
        }
        val m = 26f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFF8FAFC.toInt(), blue, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK, coverShape = ClipCoverShape.HEXAGON,
            coverBorderColor = blue, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawQuantumWireframeVoid(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val violet = 0xFFE879F9.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val gridP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = violet; strokeWidth = 1.2f * scale; alpha = (68 + 80 * reactive.bass).toInt().coerceIn(45, 175) }
        val horizonY = h * 0.60f
        for (i in -6..6) {
            canvas.drawLine(w * 0.5f + i * 28f * scale, horizonY, w * 0.5f + i * 115f * scale, h, gridP)
        }
        for (r in 1..6) {
            val fy = horizonY + (h - horizonY) * ((r / 6f) * (r / 6f))
            canvas.drawLine(0f, fy, w, fy, gridP)
        }
        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFFAF5FF.toInt(), violet, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFAF5FF.toInt(),
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = violet, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            lyricPresentation = ClipLyricPresentation.PERSPECTIVE_HORIZON_SCROLL,
        )
    }

    fun drawChromaticLiquidMercury(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val chrome = 0xFFE2E8F0.toInt()
        val cyan = 0xFF67E8F9.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 26f * scale
        canvas.drawRoundRect(
            RectF(m, m, w - m, h - m), 30f * scale, 30f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(m, m, w - m, h - m, intArrayOf(0xFF94A3B8.toInt(), 0xFFFFFFFF.toInt(), cyan, 0xFF64748B.toInt()), null, Shader.TileMode.CLAMP)
                style = Paint.Style.STROKE
                strokeWidth = (3.5f + 1.8f * reactive.beatPulse) * scale
            },
        )
        val blobR = min(w, h) * (0.22f + 0.06f * reactive.bass)
        canvas.drawCircle(
            w * 0.22f, h * 0.24f, blobR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(w * 0.22f, h * 0.24f, blobR, intArrayOf(0x44FFFFFF, 0x2267E8F9, 0x00000000), null, Shader.TileMode.CLAMP)
            },
        )
        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.72f, scale, input, 0xFFFFFFFF.toInt(), cyan, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, chrome,
            lyricPresentation = ClipLyricPresentation.KARAOKE_BOUNCING_STAGE, coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = chrome, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
        )
    }

    fun drawHoloPrismShatter(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val pink = 0xFFF472B6.toInt()
        val teal = 0xFF2DD4BF.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val shardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f * scale }
        for (i in 0 until 7) {
            val cx = w * (0.12f + i * 0.13f)
            val cy = h * (0.22f + (i % 3) * 0.26f)
            val sz = (48f + (i % 3) * 26f + 16f * reactive.treble) * scale
            val path = Path().apply {
                moveTo(cx, cy - sz)
                lineTo(cx + sz * 0.85f, cy + sz * 0.3f)
                lineTo(cx - sz * 0.6f, cy + sz * 0.7f)
                close()
            }
            shardPaint.color = if (i % 2 == 0) pink else teal
            shardPaint.alpha = (85 + 90 * reactive.beatPulse).toInt().coerceIn(55, 195)
            canvas.drawPath(path, shardPaint)
        }
        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFFDF4FF.toInt(), pink, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 8f * scale, hdrY + 24f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFFDF4FF.toInt(),
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON, coverOnRight = true,
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = teal, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
        )
    }

    fun drawTopographicGoldContour(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFFBBF24.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; style = Paint.Style.STROKE; strokeWidth = 1.4f * scale }
        val cx = w * 0.74f
        val cy = h * 0.34f
        for (i in 1..8) {
            lineP.alpha = (36 + (i % 3) * 18 + 30 * reactive.bass).toInt().coerceIn(28, 120)
            val rx = i * 54f * scale
            val ry = i * 38f * scale
            canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), lineP)
        }
        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFFEFCE8.toInt(), gold, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 24f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFFEFCE8.toInt(),
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
        )
    }

    fun drawKineticOpArtWave(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val red = 0xFFEF4444.toInt()
        val white = 0xFFFFFFFF.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val waveP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = white; style = Paint.Style.STROKE; strokeWidth = 2f * scale }
        for (row in 0..9) {
            val baseY = h * (row / 9f)
            val path = Path()
            var x = 0f
            while (x <= w + 24f) {
                val y = baseY + sin(x * 0.015 + row * 0.55 + timeMs * 0.0025).toFloat() * (10f + 16f * reactive.bass) * scale
                if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                x += 24f
            }
            waveP.alpha = if (row % 2 == 0) 48 else 26
            canvas.drawPath(path, waveP)
        }
        val m = 24f * scale
        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.72f, scale, input, white, red, typeface, 19f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, m + 14f * scale, w - m - 10f * scale, footY - 20f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, white,
            coverShape = ClipCoverShape.CIRCLE, coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverBorderColor = red,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG, lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE,
        )
    }

    fun drawStainedOilImpression(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFF59E0B.toInt()
        val blue = 0xFF60A5FA.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeWidth = 10f * scale }
        for (i in 0 until 20) {
            val bx = ((i * 151) % w.toInt()).toFloat()
            val by = ((i * 97) % h.toInt()).toFloat()
            strokeP.color = if (i % 3 == 0) gold else blue
            strokeP.alpha = (38 + 42 * reactive.mid).toInt().coerceIn(28, 95)
            canvas.drawLine(bx, by, bx + 42f * scale, by - 14f * scale, strokeP)
        }
        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFFFFBEB.toInt(), gold, typeface, 19f, true, gold)
        val inner = RectF(m + 10f * scale, hdrY + 24f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFFFFBEB.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, coverOnRight = false,
            coverShape = ClipCoverShape.ARCH, coverFilter = ClipCoverFilter.SEPIA_WARM, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT, lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
        )
    }

    fun drawPaperCollageCutout(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val ink = 0xFF1C1917.toInt()
        val rose = 0xFFE11D48.toInt()
        val teal = 0xFF0D9488.toInt()
        canvas.save()
        canvas.rotate(-3f, w * 0.8f, h * 0.2f)
        canvas.drawRect(w * 0.66f, 18f * scale, w * 0.96f, 118f * scale, Paint().apply { color = 0x440D9488 })
        canvas.restore()
        canvas.save()
        canvas.rotate(2.5f, w * 0.2f, h * 0.85f)
        canvas.drawRect(18f * scale, h * 0.78f, w * 0.42f, h * 0.95f, Paint().apply { color = 0x38E11D48 })
        canvas.restore()
        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, ink, rose, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 10f * scale, hdrY + 22f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, ink,
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES, coverShape = ClipCoverShape.STAMP,
            coverBorderColor = teal, trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.RANSOM_CUTOUT,
        )
    }

    fun drawAcidRaveStrobe(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val acid = 0xFFBEFF00.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 22f * scale
        val strobeA = (45 + 150 * reactive.beatPulse).toInt().coerceIn(35, 225)
        canvas.drawRect(m, m, w - m, h - m, Paint().apply { color = acid; style = Paint.Style.STROKE; strokeWidth = (3.5f + 2f * reactive.beatPulse) * scale; alpha = strobeA })
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.80f, scale, input, acid, acid, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, hdrY + 22f * scale, w - m - 10f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFECFCCB.toInt(),
            lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH, coverShape = ClipCoverShape.HEXAGON,
            coverBorderColor = acid, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.MATRIX_PHOSPHOR,
        )
    }

    fun drawCassetteWalkmanChrome(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val sky = 0xFF38BDF8.toInt()
        val orange = 0xFFF97316.toInt()
        val m = 24f * scale
        val casing = RectF(m, m, w - m, h - m)
        canvas.drawRoundRect(
            casing, 20f * scale, 20f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(casing.left, casing.top, casing.right, casing.bottom, intArrayOf(0xFF94A3B8.toInt(), 0xFF334155.toInt(), 0xFFCBD5E1.toInt()), null, Shader.TileMode.CLAMP)
                style = Paint.Style.STROKE
                strokeWidth = 3.2f * scale
            },
        )
        // Metallic Sony-style left badge accent stripe
        canvas.drawRect(m + 10f * scale, m + 16f * scale, m + 16f * scale, h - m - 16f * scale, Paint().apply { color = sky })
        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 28f * scale, hdrY, w - m * 2f - 24f * scale, scale, input, 0xFFF1F5F9.toInt(), orange, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 24f * scale, hdrY + 22f * scale, w - m - 12f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFF1F5F9.toInt(),
            lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY, coverOnRight = true,
            coverBorderColor = sky, trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
        )
    }

    fun drawBroadcastTeletext90s(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val yellow = 0xFFFFFF00.toInt()
        val cyan = 0xFF00FFFF.toInt()
        val green = 0xFF00FF66.toInt()
        val m = 22f * scale
        val headerH = 42f * scale
        canvas.drawRect(m, m, w - m, m + headerH, Paint().apply { color = 0xFF0000AA.toInt() })
        canvas.drawText(
            "P888 METRO-TEXT  100%",
            m + 12f * scale, m + 28f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = yellow; textSize = 15f * scale; this.typeface = typeface },
        )
        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w - m * 2f, scale, input, cyan, green, typeface, 16f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, m + headerH + 14f * scale, w - m - 10f * scale, footY - 18f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFFFFFF.toInt(),
            coverBorderColor = yellow, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            lyricPresentation = ClipLyricPresentation.SPLIT_FLAP_BOARD_GRID, lyricSurfaceStyle = ClipLyricSurfaceStyle.MONOCHROME_PIXEL,
        )
    }

    fun drawJukeboxNeonChrome(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val rose = 0xFFF43F5E.toInt()
        val cyan = 0xFF22D3EE.toInt()
        val yellow = 0xFFFDE047.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 26f * scale
        val arch = RectF(m, m, w - m, h - m)
        val tubeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (4f + 2f * reactive.beatPulse) * scale }
        tubeP.shader = LinearGradient(arch.left, arch.top, arch.right, arch.top, intArrayOf(rose, yellow, cyan, rose), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(arch, 90f * scale, 90f * scale, tubeP)
        val footY = h - m - 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.70f, scale, input, 0xFFFFF1F2.toInt(), cyan, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 16f * scale, m + 22f * scale, w - m - 16f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFFFF1F2.toInt(),
            lyricPresentation = ClipLyricPresentation.KARAOKE_BOUNCING_STAGE, coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = cyan, trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
        )
    }
}
