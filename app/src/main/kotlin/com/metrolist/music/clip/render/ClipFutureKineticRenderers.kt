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
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipFutureKineticRenderers {

    fun drawPrismOrbitalRing(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val cyan = 0xFF22D3EE.toInt()
        val purple = 0xFFA855F7.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val cx = w * 0.5f
        val cy = h * 0.48f
        val r = min(w, h) * (0.34f + 0.05f * reactive.bass)
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.2f * scale }
        for (i in 0..2) {
            canvas.save()
            canvas.rotate((i * 42f) + (timeMs * 0.015f) * (if (i % 2 == 0) 1f else -1f), cx, cy)
            ringP.color = if (i % 2 == 0) cyan else purple
            ringP.alpha = (110 + 95 * reactive.energy).toInt().coerceIn(70, 220)
            canvas.drawOval(RectF(cx - r, cy - r * 0.48f, cx + r, cy + r * 0.48f), ringP)
            canvas.restore()
        }

        val m = 26f * scale
        val hdrY = m + 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFF8FAFC.toInt(), cyan, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, hdrY + 20f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.ORBITAL_ARC_STANZA,
            coverShape = ClipCoverShape.HEXAGON, coverBorderColor = cyan,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawCyberKatanaSlash(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val crimson = 0xFFF43F5E.toInt()
        val cyan = 0xFF22D3EE.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Diagonal razor slash streaks across frame
        val slashP = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        slashP.color = crimson
        slashP.strokeWidth = (3f + 4f * reactive.beatPulse) * scale
        slashP.alpha = (130 + 115 * reactive.beatPulse).toInt().coerceIn(100, 250)
        canvas.drawLine(0f, h * 0.24f, w * 0.88f, 0f, slashP)
        slashP.color = cyan
        slashP.strokeWidth = (2f + 2.5f * reactive.treble) * scale
        canvas.drawLine(w * 0.14f, h, w, h * 0.68f, slashP)

        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFFFF1F2.toInt(), crimson, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFFFF1F2.toInt(),
            lyricPresentation = ClipLyricPresentation.SPLIT_DUOTONE_SLICE,
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = crimson,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawLaserChamberViolet(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val magenta = 0xFFD946EF.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val beamP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = magenta
            strokeWidth = (2.2f + 2.5f * reactive.beatPulse) * scale
            alpha = (75 + 125 * reactive.bass).toInt().coerceIn(55, 225)
        }
        val sweep = sin(timeMs * 0.0022).toFloat() * w * 0.14f
        for (k in -2..2) {
            canvas.drawLine(w * 0.15f, 0f, w * 0.5f + k * w * 0.16f + sweep, h, beamP)
            canvas.drawLine(w * 0.85f, 0f, w * 0.5f - k * w * 0.16f - sweep, h, beamP)
        }
        val m = 24f * scale
        val hdrY = m + 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFFAF5FF.toInt(), magenta, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFAF5FF.toInt(),
            coverBorderColor = 0xFFF0ABFC.toInt(), trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricPresentation = ClipLyricPresentation.CHROMATIC_ECHO_TRAIL,
        )
    }

    fun drawCobaltSignalTower(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val blue = 0xFF3B82F6.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blue; style = Paint.Style.STROKE; strokeWidth = 1.6f * scale }
        val rcx = w * 0.22f
        val rcy = h * 0.28f
        for (i in 1..5) {
            ringP.alpha = (110 - i * 16 + 45 * reactive.energy).toInt().coerceIn(24, 175)
            canvas.drawCircle(rcx, rcy, i * (36f + 8f * reactive.bass) * scale, ringP)
        }
        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFEFF6FF.toInt(), blue, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFEFF6FF.toInt(),
            lyricPresentation = ClipLyricPresentation.SPOTLIGHT_TICKER_MARQUEE,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFF60A5FA.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawHoloGridScanner(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val teal = 0xFF2DD4BF.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val scanY = ((timeMs % 2800L) / 2800f) * h
        canvas.drawRect(
            0f, scanY - 14f * scale, w, scanY + 14f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, scanY - 14f * scale, 0f, scanY + 14f * scale, intArrayOf(0x00000000, (teal and 0x00FFFFFF) or ((95 + (70 * reactive.energy).toInt()) shl 24), 0x00000000), null, Shader.TileMode.CLAMP)
            },
        )
        canvas.drawLine(0f, scanY, w, scanY, Paint().apply { color = teal; alpha = 195; strokeWidth = 2f * scale })

        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFECFEFF.toInt(), teal, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFECFEFF.toInt(),
            lyricPresentation = ClipLyricPresentation.CHROMATIC_ECHO_TRAIL,
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = teal,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawAmberTapeReel70s(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val amber = 0xFFF59E0B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 24f * scale
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 22f * scale, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1D140B.toInt() })
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 22f * scale, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = amber; style = Paint.Style.STROKE; strokeWidth = 2.6f * scale })

        // Two subtle spinning metallic tape reels at upper corners
        val reelR = min(w, h) * 0.085f
        val spin = (timeMs * 0.09f) % 360f
        listOf(m + reelR + 18f * scale, w - m - reelR - 18f * scale).forEach { rx ->
            val ry = m + reelR + 14f * scale
            canvas.drawCircle(rx, ry, reelR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x44FDE68A; style = Paint.Style.STROKE; strokeWidth = 2f * scale })
            for (sp in 0..2) {
                val a = (spin + sp * 120f) * (PI / 180.0)
                canvas.drawLine(rx, ry, rx + (cos(a) * reelR * 0.82f).toFloat(), ry + (sin(a) * reelR * 0.82f).toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = amber; alpha = (140 + 90 * reactive.beatPulse).toInt().coerceIn(110, 240); strokeWidth = 2f * scale })
            }
        }

        val hdrY = m + reelR + 14f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w - m * 2f - reelR * 4.6f, scale, input, 0xFFFFFBEB.toInt(), amber, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + reelR * 2f + 26f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFFFFBEB.toInt(),
            lyricPresentation = ClipLyricPresentation.SPOTLIGHT_TICKER_MARQUEE,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = amber,
            trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
        )
    }

    fun drawEmeraldGlassAtrium(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val emerald = 0xFF34D399.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 28f * scale
        // Botanical conservatory arch outline
        canvas.drawRoundRect(
            RectF(m, m, w - m, h - m), 46f * scale, 46f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emerald; alpha = (95 + 85 * reactive.energy).toInt().coerceIn(80, 200); style = Paint.Style.STROKE; strokeWidth = 2f * scale },
        )
        val orbR = min(w, h) * (0.38f + 0.06f * reactive.mid)
        canvas.drawCircle(
            w * 0.72f, h * 0.28f, orbR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = RadialGradient(w * 0.72f, h * 0.28f, orbR, intArrayOf(0x366EE7B7, 0x00000000), null, Shader.TileMode.CLAMP) },
        )
        val footY = h - m - 24f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFECFDF5.toInt(), emerald, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFECFDF5.toInt(),
            lyricPresentation = ClipLyricPresentation.CHAR_CASCADE_REVEAL,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = 0xFF6EE7B7.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawHyperPopCapsule(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val pink = 0xFFFF4D9D.toInt()
        val cyan = 0xFF00F0FF.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 24f * scale
        canvas.drawRoundRect(
            RectF(m, m, w - m, h - m), 44f * scale, 44f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(m, m, w - m, h - m, intArrayOf(pink, cyan, pink), null, Shader.TileMode.CLAMP)
                style = Paint.Style.STROKE; strokeWidth = (3.4f + 2f * reactive.beatPulse) * scale
            },
        )
        // Twinkling Y2K 4-point chrome sparkles
        val starP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = (150 + 95 * reactive.treble).toInt().coerceIn(130, 250) }
        listOf(w * 0.14f to h * 0.16f, w * 0.86f to h * 0.20f, w * 0.84f to h * 0.84f).forEach { (sx, sy) ->
            val sr = 12f * scale
            canvas.drawLine(sx - sr, sy, sx + sr, sy, starP.apply { strokeWidth = 2.4f * scale })
            canvas.drawLine(sx, sy - sr, sx, sy + sr, starP)
        }
        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.76f, scale, input, Color.WHITE, cyan, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, hdrY + 20f * scale, w - m - 14f * scale, h - m - 16f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, Color.WHITE,
            lyricPresentation = ClipLyricPresentation.KINETIC_STACKED_POSTER, coverOnRight = true,
            coverShape = ClipCoverShape.HEART, coverBorderColor = cyan,
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
        )
    }

    fun drawCelestialOrreryBlue(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFFBBF24.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; alpha = (75 + 75 * reactive.mid).toInt().coerceIn(55, 165); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale }
        val cx = w * 0.5f
        val cy = h * 0.44f
        for (i in 1..3) {
            canvas.drawCircle(cx, cy, min(w, h) * (0.18f + i * 0.10f), ringP)
        }
        val m = 26f * scale
        val footY = h - m - 24f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFFEFCE8.toInt(), gold, typeface, 18f)
        val inner = RectF(m + 10f * scale, m + 12f * scale, w - m - 10f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFFEFCE8.toInt(),
            lyricPresentation = ClipLyricPresentation.ORBITAL_ARC_STANZA,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        )
    }

    fun drawVaporPalmResort(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val cyan = 0xFF67E8F9.toInt()
        val coral = 0xFFFB7185.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Twilight striped synth sun
        val sunCx = w * 0.5f
        val sunCy = h * 0.36f
        val sunR = min(w, h) * (0.20f + 0.03f * reactive.bass)
        canvas.drawCircle(
            sunCx, sunCy, sunR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(sunCx, sunCy - sunR, sunCx, sunCy + sunR, intArrayOf(0x66FDE047, 0x66FB7185), null, Shader.TileMode.CLAMP)
            },
        )
        val m = 24f * scale
        val hdrY = m + 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFFFF1F2.toInt(), cyan, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, hdrY + 20f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFFF1F2.toInt(),
            coverBorderColor = coral, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricPresentation = ClipLyricPresentation.NEON_MARQUEE_SIGN,
        )
    }

    fun drawChromeStadiumJumbo(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val blue = 0xFF38BDF8.toInt()
        val yellow = 0xFFFACC15.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 22f * scale
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0A101B.toInt() })
        canvas.drawRoundRect(RectF(m, m, w - m, h - m), 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blue; style = Paint.Style.STROKE; strokeWidth = (3f + 1.8f * reactive.beatPulse) * scale })
        // Arena floodlight blooms in top corners
        val flareR = min(w, h) * (0.28f + 0.08f * reactive.energy)
        listOf(w * 0.10f, w * 0.90f).forEach { fx ->
            canvas.drawCircle(fx, 0f, flareR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(fx, 0f, flareR, intArrayOf(0x4438BDF8, 0x00000000), null, Shader.TileMode.CLAMP)
            })
        }
        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, Color.WHITE, yellow, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, hdrY + 22f * scale, w - m - 14f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.wideSplitPosterLayout(
            inner, scale, input, Color.WHITE,
            lyricPresentation = ClipLyricPresentation.KINETIC_STACKED_POSTER,
            coverBorderColor = blue, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawStormLightningMono(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val boltBlue = 0xFFE0F2FE.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Dramatic jagged lightning arc reacting to snare/bass pulse
        val boltAlpha = (45 + 175 * reactive.beatPulse).toInt().coerceIn(35, 225)
        val bolt = Path().apply {
            moveTo(w * 0.78f, 0f)
            lineTo(w * 0.71f, h * 0.18f)
            lineTo(w * 0.76f, h * 0.22f)
            lineTo(w * 0.66f, h * 0.44f)
        }
        canvas.drawPath(bolt, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = boltBlue; alpha = boltAlpha; style = Paint.Style.STROKE; strokeWidth = (2.4f + 2f * reactive.beatPulse) * scale; strokeJoin = Paint.Join.ROUND
        })

        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFF8FAFC.toInt(), 0xFF60A5FA.toInt(), typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, hdrY + 22f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFF8FAFC.toInt(),
            coverBorderColor = 0xFF93C5FD.toInt(), trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.CHROMATIC_ECHO_TRAIL,
        )
    }
}
