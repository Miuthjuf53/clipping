package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renderers for the 12 distinctive Avant-Garde, Architectural, Print & Hi-Fi Analog themes.
 * Uses zero CPU BlurMaskFilter/setShadowLayer so multi-worker MP4 export stays fast.
 */
internal object ClipAvantGardeRenderers {

    fun drawObsidianEclipseRing(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFF59E0B.toInt()
        val rose = 0xFFFB7185.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val cx = w * 0.5f
        val cy = h * 0.44f
        val r = min(w, h) * (0.31f + 0.045f * reactive.bass + 0.03f * reactive.dropIntensity)

        // Radiant corona flare
        canvas.drawCircle(
            cx, cy, r * 1.48f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx, cy, r * 1.48f,
                    intArrayOf((gold and 0x00FFFFFF) or ((70 + (60 * reactive.energy).toInt()) shl 24), (rose and 0x00FFFFFF) or 0x26000000, 0x00000000),
                    floatArrayOf(0.35f, 0.72f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        // Rotating eclipse corona arcs
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        val rot = (timeMs * 0.025f) % 360f
        canvas.save()
        canvas.rotate(rot, cx, cy)
        ringP.color = gold; ringP.strokeWidth = (3.5f + 2f * reactive.beatPulse) * scale; ringP.alpha = 210
        canvas.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), -35f, 130f, false, ringP)
        canvas.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), 145f, 130f, false, ringP)
        ringP.color = rose; ringP.strokeWidth = 2.2f * scale; ringP.alpha = 165
        canvas.drawArc(RectF(cx - r * 1.14f, cy - r * 1.14f, cx + r * 1.14f, cy + r * 1.14f), 40f, 110f, false, ringP)
        canvas.drawArc(RectF(cx - r * 1.14f, cy - r * 1.14f, cx + r * 1.14f, cy + r * 1.14f), 220f, 110f, false, ringP)
        canvas.restore()

        val m = 26f * scale
        val footY = h - m - 24f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFFFFBEB.toInt(), gold, typeface, 18f)
        val inner = RectF(m + 12f * scale, m + 16f * scale, w - m - 12f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFFFFBEB.toInt(),
            lyricPresentation = ClipLyricPresentation.ORBITAL_ARC_STANZA,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawKineticSwissTypeRed(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val red = 0xFFDC2626.toInt()
        val ink = 0xFF111827.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        canvas.drawColor(0xFFF4F1EA.toInt())

        val m = 28f * scale
        val gridP = Paint().apply { color = ink; alpha = 195; strokeWidth = 2.2f * scale }
        canvas.drawRect(m, m, w - m, h - m, Paint(gridP).apply { style = Paint.Style.STROKE })
        val topH = 66f * scale
        canvas.drawLine(m, m + topH, w - m, m + topH, gridP)

        // Dynamic reactive vermilion gauge block in top-left cell
        val blockW = (118f + 44f * reactive.beatPulse) * scale
        canvas.drawRect(m, m, m + blockW, m + topH, Paint().apply { color = red })
        canvas.drawText(
            "04",
            m + 18f * scale,
            m + topH - 18f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = 36f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
            },
        )
        ClipRenderPrimitives.drawInlineBranding(canvas, w - m - 18f * scale, m + topH * 0.56f, w - m * 2f - blockW - 36f * scale, scale, input, ink, red, typeface, 18f, Paint.Align.RIGHT)

        val inner = RectF(m + 14f * scale, m + topH + 14f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, ink,
            lyricPresentation = ClipLyricPresentation.KINETIC_STACKED_POSTER,
            coverOnRight = true, coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = red, trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
        )
    }

    fun drawCyberMechaCockpitV2(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val cyan = 0xFF38BDF8.toInt()
        val amber = 0xFFFACC15.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 22f * scale

        // Angled cockpit canopy corner bevels
        val hudP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cyan; style = Paint.Style.STROKE; strokeWidth = 2.4f * scale; alpha = 185 }
        val bevel = 46f * scale
        val frame = Path().apply {
            moveTo(m + bevel, m); lineTo(w - m - bevel, m); lineTo(w - m, m + bevel)
            lineTo(w - m, h - m - bevel); lineTo(w - m - bevel, h - m); lineTo(m + bevel, h - m)
            lineTo(m, h - m - bevel); lineTo(m, m + bevel); close()
        }
        canvas.drawPath(frame, hudP)

        // Reactive side wing pitch ladders
        val ladderP = Paint().apply { color = cyan; alpha = 115; strokeWidth = 1.6f * scale }
        val shift = (reactive.bass - 0.5f) * 16f * scale
        for (i in -3..3) {
            val ly = h * 0.5f + i * 44f * scale + shift
            canvas.drawLine(m + 14f * scale, ly, m + 36f * scale, ly, ladderP)
            canvas.drawLine(w - m - 36f * scale, ly, w - m - 14f * scale, ly, ladderP)
        }

        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 52f * scale, hdrY, w - m * 2f - 104f * scale, scale, input, 0xFFE0F2FE.toInt(), amber, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 38f * scale, hdrY + 20f * scale, w - m - 38f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFE0F2FE.toInt(),
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK,
            coverShape = ClipCoverShape.HEXAGON, coverBorderColor = amber,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawLiquidAmberLava(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val orange = 0xFFF97316.toInt()
        val gold = 0xFFFBBF24.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val t = timeMs * 0.0012

        val blobs = listOf(
            Triple(0.24f + 0.06f * sin(t).toFloat(), 0.30f + 0.05f * cos(t * 1.3).toFloat(), 0.24f + 0.06f * reactive.bass),
            Triple(0.76f + 0.05f * cos(t * 0.9).toFloat(), 0.66f + 0.06f * sin(t * 1.1).toFloat(), 0.28f + 0.05f * reactive.mid),
            Triple(0.52f + 0.07f * sin(t * 0.7).toFloat(), 0.82f - 0.04f * cos(t).toFloat(), 0.20f + 0.04f * reactive.energy),
        )
        blobs.forEachIndexed { idx, (bx, by, br) ->
            val cx = w * bx
            val cy = h * by
            val radius = min(w, h) * br
            val col = if (idx % 2 == 0) orange else gold
            canvas.drawCircle(
                cx, cy, radius,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        cx, cy, radius,
                        intArrayOf((col and 0x00FFFFFF) or 0x7A000000, (col and 0x00FFFFFF) or 0x26000000, 0x00000000),
                        floatArrayOf(0.15f, 0.62f, 1f),
                        Shader.TileMode.CLAMP,
                    )
                },
            )
        }

        val m = 26f * scale
        val hdrY = m + 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFFFF7ED.toInt(), gold, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, hdrY + 20f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, 0xFFFFF7ED.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
        )
    }

    fun drawAuroraCrystalCathedral(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val emerald = 0xFF34D399.toInt()
        val cyan = 0xFF67E8F9.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Tall Gothic lancet arches across background
        val archP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            alpha = (75 + 75 * reactive.treble).toInt().coerceIn(55, 165)
            style = Paint.Style.STROKE
            strokeWidth = 2.2f * scale
        }
        for (i in -1..1) {
            val ax = w * 0.5f + i * w * 0.24f
            val aw = w * 0.19f
            canvas.drawRoundRect(RectF(ax - aw * 0.5f, h * 0.08f, ax + aw * 0.5f, h * 0.92f), aw * 0.5f, aw * 0.5f, archP)
        }
        // Aurora vertical prism curtains
        canvas.drawRect(
            0f, 0f, w, h * 0.48f,
            Paint().apply {
                shader = LinearGradient(
                    0f, 0f, w, h * 0.48f,
                    intArrayOf((emerald and 0x00FFFFFF) or 0x3A000000, (cyan and 0x00FFFFFF) or 0x26000000, 0x00000000),
                    null, Shader.TileMode.CLAMP,
                )
            },
        )

        val m = 26f * scale
        val footY = h - m - 24f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFF8FAFC.toInt(), cyan, typeface, 18f)
        val inner = RectF(m + 12f * scale, m + 16f * scale, w - m - 12f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.CHAR_CASCADE_REVEAL,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = emerald,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawRisoPunkCollage(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val blue = 0xFF1D4ED8.toInt()
        val coral = 0xFFF43F5E.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        canvas.drawColor(0xFFFBF6EE.toInt())

        // Risograph halftone cluster top-left & bottom-right
        val dotP = Paint(Paint.ANTI_ALIAS_FLAG)
        val step = 28f * scale
        val pulse = 1f + 0.35f * reactive.beatPulse
        for (row in 0..4) {
            for (col in 0..5) {
                dotP.color = blue; dotP.alpha = 56
                canvas.drawCircle(24f * scale + col * step, 24f * scale + row * step, 4.5f * pulse * scale, dotP)
                dotP.color = coral; dotP.alpha = 64
                canvas.drawCircle(w - 24f * scale - col * step, h - 24f * scale - row * step, 4.5f * pulse * scale, dotP)
            }
        }
        // Angled collage ink tape strip
        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFF111827.toInt(), blue, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 12f * scale, hdrY + 22f * scale, w - m - 12f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, 0xFF111827.toInt(),
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON,
            coverShape = ClipCoverShape.STAMP, coverBorderColor = coral,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
        )
    }

    fun drawAnalogVuConsole(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val amber = 0xFFF59E0B.toInt()
        val cream = 0xFFFEF3C7.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 24f * scale
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF131720.toInt() })
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = amber; alpha = 155; style = Paint.Style.STROKE; strokeWidth = 2.4f * scale })

        // Twin glowing amber VU meter dials at top left & right
        val dialW = min(w * 0.28f, 190f * scale)
        val dialH = 74f * scale
        val levels = floatArrayOf(reactive.bass, reactive.energy)
        listOf(m + 18f * scale, w - m - 18f * scale - dialW).forEachIndexed { idx, dx ->
            val dialRect = RectF(dx, m + 16f * scale, dx + dialW, m + 16f * scale + dialH)
            canvas.drawRoundRect(dialRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2B1C08.toInt() })
            canvas.drawRoundRect(dialRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = amber; style = Paint.Style.STROKE; strokeWidth = 2f * scale })
            // Scale arc + pivoting needle
            val pivotX = dialRect.centerX()
            val pivotY = dialRect.bottom - 8f * scale
            val needleR = dialH * 0.78f
            val arcP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cream; alpha = 125; style = Paint.Style.STROKE; strokeWidth = 1.8f * scale }
            canvas.drawArc(RectF(pivotX - needleR, pivotY - needleR, pivotX + needleR, pivotY + needleR), -135f, 90f, false, arcP)
            val angleDeg = -130f + levels[idx].coerceIn(0f, 1f) * 82f
            val rad = angleDeg * (PI / 180.0)
            canvas.drawLine(
                pivotX, pivotY,
                pivotX + (cos(rad) * needleR * 0.94f).toFloat(),
                pivotY + (sin(rad) * needleR * 0.94f).toFloat(),
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (levels[idx] > 0.75f) 0xFFEF4444.toInt() else cream; strokeWidth = 2.4f * scale; strokeCap = Paint.Cap.ROUND },
            )
        }

        val hdrY = m + 16f * scale + dialH * 0.55f
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w - m * 2f - dialW * 2.2f, scale, input, cream, amber, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + dialH + 26f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, cream,
            lyricPresentation = ClipLyricPresentation.TYPEWRITER_INK_STAMP,
            coverBorderColor = amber, trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
        )
    }

    fun drawTokyoMidnightRainCar(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val blue = 0xFF38BDF8.toInt()
        val red = 0xFFF43F5E.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Blurred urban tail-light & streetlamp bokeh orbs
        val bokehP = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0..9) {
            val bx = ((i * 157 + (timeMs / 40).toInt()) % w.toInt()).toFloat()
            val by = h * (0.14f + (i % 5) * 0.13f)
            val br = (18f + (i % 3) * 14f + 8f * reactive.bass) * scale
            val col = if (i % 2 == 0) red else blue
            bokehP.shader = RadialGradient(bx, by, br, intArrayOf((col and 0x00FFFFFF) or 0x52000000, 0x00000000), null, Shader.TileMode.CLAMP)
            canvas.drawCircle(bx, by, br, bokehP)
        }
        // Fine diagonal windshield rain streaks
        val rainP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE0F2FE.toInt(); alpha = (48 + 55 * reactive.treble).toInt().coerceIn(40, 120); strokeWidth = 1.4f * scale }
        for (k in 0..22) {
            val rx = ((k * 173 + (timeMs / 5).toInt()) % w.toInt()).toFloat()
            val ry = ((k * 109 + (timeMs / 4).toInt()) % h.toInt()).toFloat()
            canvas.drawLine(rx, ry, rx - 10f * scale, ry + 34f * scale, rainP)
        }

        val m = 24f * scale
        val hdrY = m + 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFF8FAFC.toInt(), blue, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, hdrY + 20f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFF8FAFC.toInt(),
            coverBorderColor = blue, trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.SUBTITLE_WIDESCREEN_CINEMA,
        )
    }

    fun drawVelvetOperaStage(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFF59E0B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Draped gold opera curtain valances across upper left/right
        val valanceP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; alpha = (115 + 65 * reactive.mid).toInt().coerceIn(90, 200); style = Paint.Style.STROKE; strokeWidth = 3.2f * scale }
        canvas.drawArc(RectF(-w * 0.1f, -h * 0.18f, w * 0.54f, h * 0.20f), 10f, 155f, false, valanceP)
        canvas.drawArc(RectF(w * 0.46f, -h * 0.18f, w * 1.1f, h * 0.20f), 15f, 155f, false, valanceP)
        // Warm footlight glow from bottom center
        val footR = min(w, h) * (0.48f + 0.08f * reactive.mid)
        canvas.drawCircle(
            w * 0.5f, h * 1.04f, footR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(w * 0.5f, h * 1.04f, footR, intArrayOf(0x52FCD34D, 0x00000000), null, Shader.TileMode.CLAMP)
            },
        )

        val m = 28f * scale
        val footY = h - m - 22f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFFFF1F2.toInt(), gold, typeface, 18f)
        val inner = RectF(m + 14f * scale, m + 36f * scale, w - m - 14f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFFFF1F2.toInt(),
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawHoloSphereMatrix(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val teal = 0xFF2DD4BF.toInt()
        val purple = 0xFFA855F7.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val cx = w * 0.5f
        val cy = h * 0.52f
        val r = min(w, h) * (0.34f + 0.04f * reactive.bass)
        val wireP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f * scale; alpha = (75 + 75 * reactive.energy).toInt().coerceIn(55, 165) }
        wireP.color = teal
        canvas.drawCircle(cx, cy, r, wireP)
        val phase = ((timeMs * 0.0018) % PI).toFloat()
        for (i in 1..3) {
            val rx = r * abs(cos(phase + i * 0.75f))
            wireP.color = if (i % 2 == 0) purple else teal
            canvas.drawOval(RectF(cx - rx, cy - r, cx + rx, cy + r), wireP)
            val ry = r * (i * 0.25f)
            canvas.drawOval(RectF(cx - r, cy - ry, cx + r, cy + ry), wireP)
        }

        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFECFEFF.toInt(), teal, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, hdrY + 20f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, 0xFFECFEFF.toInt(),
            lyricPresentation = ClipLyricPresentation.CHROMATIC_ECHO_TRAIL,
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = teal,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawBotanicalGoldPress(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFB4832C.toInt()
        val sageInk = 0xFF1F291E.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        canvas.drawColor(0xFFF2F4EC.toInt())

        val m = 28f * scale
        val borderP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; alpha = 170; style = Paint.Style.STROKE; strokeWidth = 2f * scale }
        canvas.drawRect(m, m, w - m, h - m, borderP)
        canvas.drawRect(m + 8f * scale, m + 8f * scale, w - m - 8f * scale, h - m - 8f * scale, borderP.apply { alpha = 85; strokeWidth = 1f * scale })

        // Swaying gold-pressed foliage stems on top-right & bottom-left corners
        val sway = sin(timeMs * 0.0018).toFloat() * (4f + 6f * reactive.mid) * scale
        val leafP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; alpha = 88; style = Paint.Style.STROKE; strokeWidth = 2.4f * scale }
        canvas.drawArc(RectF(w - 170f * scale + sway, -30f * scale, w + 40f * scale, 220f * scale), 95f, 110f, false, leafP)
        canvas.drawArc(RectF(-40f * scale, h - 220f * scale, 170f * scale - sway, h + 30f * scale), -85f, 110f, false, leafP)

        val hdrY = m + 36f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 20f * scale, hdrY, w - m * 2f - 40f * scale, scale, input, sageInk, gold, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 14f * scale, hdrY + 22f * scale, w - m - 14f * scale, h - m - 16f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, sageInk,
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawRetroCassetteDeckHiFi(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val cyan = 0xFF22D3EE.toInt()
        val silver = 0xFFF1F5F9.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 22f * scale
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF171C26.toInt() })
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF94A3B8.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale })

        // Fluorescent cyan segmented horizontal peak meter bar across top deck fascia
        val meterTop = m + 18f * scale
        val meterH = 22f * scale
        val meterLeft = m + 24f * scale
        val meterRight = w - m - 24f * scale
        val segs = 20
        val gap = 5f * scale
        val segW = ((meterRight - meterLeft) - gap * (segs - 1)) / segs
        val activeCount = (segs * (0.28f + 0.72f * reactive.energy)).toInt().coerceIn(2, segs)
        val segP = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until segs) {
            val sx = meterLeft + i * (segW + gap)
            val isPeakZone = i >= segs - 3
            segP.color = if (isPeakZone) 0xFFF43F5E.toInt() else cyan
            segP.alpha = if (i < activeCount) 235 else 42
            canvas.drawRoundRect(RectF(sx, meterTop, sx + segW, meterTop + meterH), 3f * scale, 3f * scale, segP)
        }

        val hdrY = meterTop + meterH + 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w - m * 2f - 48f * scale, scale, input, silver, cyan, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, hdrY + 20f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, silver,
            lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY,
            coverBorderColor = cyan, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }
}
