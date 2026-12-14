package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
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
        val (px, py) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.8f, scale)

        val cx = w * 0.5f + px * 0.45f
        val cy = h * 0.48f + py * 0.45f
        val r = min(w, h) * (0.34f + 0.05f * reactive.bass)

        // Deep cosmic nebula core glow + floating motes
        ClipDepth3dEffects.drawFastGlowOrb(canvas, cx - r * 0.35f, cy - r * 0.2f, r * 0.95f, purple, (56 + 44 * reactive.energy).toInt())
        ClipDepth3dEffects.drawFastGlowOrb(canvas, cx + r * 0.3f, cy + r * 0.25f, r * 0.85f, cyan, (54 + 52 * reactive.beatPulse).toInt())
        ClipAtmosphericEffects.drawVolumetricDustMotes(
            canvas, w, h, scale, timeMs, 0xFFE0F2FE.toInt(),
            count = 18, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
        )

        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (2.2f + 1.1f * reactive.beatPulse) * scale }
        val planetP = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0..2) {
            val tilt = (i * 42f) + (timeMs * 0.015f) * (if (i % 2 == 0) 1f else -1f)
            val ringColor = if (i % 2 == 0) cyan else purple
            canvas.save()
            canvas.rotate(tilt, cx, cy)
            val rx = r * (0.86f + i * 0.12f)
            val ry = rx * 0.44f
            ringP.color = ringColor
            ringP.alpha = (110 + 95 * reactive.energy).toInt().coerceIn(70, 225)
            canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), ringP)

            // Orbiting planet satellite on each ring
            val orbitAngle = timeMs * 0.0011 * (if (i % 2 == 0) 1.0 else -0.8) + i * 2.1
            val ox = cx + cos(orbitAngle).toFloat() * rx
            val oy = cy + sin(orbitAngle).toFloat() * ry
            val orbR = (4.5f + 2.5f * reactive.beatPulse) * scale
            ClipDepth3dEffects.drawFastGlowOrb(canvas, ox, oy, orbR * 3.8f, ringColor, (125 + 65 * reactive.beatPulse).toInt())
            planetP.color = Color.WHITE
            planetP.alpha = 230
            canvas.drawCircle(ox, oy, orbR, planetP)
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
        val (px, py) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.7f, scale)

        // Subtle tactical HUD diagonal grid ticks
        val gridP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = crimson; alpha = 28; strokeWidth = 1f * scale }
        for (i in 1..4) {
            val gx = w * (i * 0.2f) + px * 0.3f
            canvas.drawLine(gx, 0f, gx - w * 0.08f, h, gridP)
        }

        // Neon katana slash paths + energy sparks
        val slash1 = Path().apply {
            moveTo(-w * 0.04f, h * 0.26f + py * 0.4f)
            quadTo(w * 0.42f, h * 0.13f, w * 0.90f, -h * 0.02f)
        }
        val slash2 = Path().apply {
            moveTo(w * 0.12f, h * 1.02f)
            quadTo(w * 0.56f, h * 0.84f, w * 1.04f, h * 0.66f + py * 0.4f)
        }
        ClipDepth3dEffects.drawFastNeonPath(canvas, slash1, crimson, (2.6f + 2.2f * reactive.beatPulse) * scale, 0.95f + 0.55f * reactive.beatPulse)
        ClipDepth3dEffects.drawFastNeonPath(canvas, slash2, cyan, (2.1f + 1.8f * reactive.treble) * scale, 0.85f + 0.45f * reactive.treble)

        val sparkP = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeWidth = 1.8f * scale }
        for (s in 0..7) {
            val t = ((timeMs * 0.0005f + s * 0.17f) % 1f)
            val sx = w * (0.14f + 0.72f * t) + px * 0.5f
            val sy = h * (0.23f - 0.19f * t) + sin(timeMs * 0.004 + s).toFloat() * 14f * scale
            ClipDepth3dEffects.drawFastGlowOrb(canvas, sx, sy, 12f * scale, if (s % 2 == 0) crimson else cyan, (85 + 75 * reactive.beatPulse).toInt())
            sparkP.color = Color.WHITE
            sparkP.alpha = (120 + 95 * reactive.treble).toInt().coerceIn(80, 235)
            canvas.drawLine(sx, sy, sx - 10f * scale, sy + 4f * scale, sparkP)
        }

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
        val violet = 0xFF8B5CF6.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val sweep = sin(timeMs * 0.0022).toFloat() * w * 0.14f

        // Volumetric concert laser cones from top truss
        for (k in -2..2) {
            val targetLeft = w * 0.5f + k * w * 0.16f + sweep
            val targetRight = w * 0.5f - k * w * 0.16f - sweep
            ClipDepth3dEffects.drawLightBeamCone(
                canvas, w * 0.15f, 0f, targetLeft, h, (26f + 16f * reactive.bass) * scale,
                if (k % 2 == 0) magenta else violet, (34 + 34 * reactive.energy).toInt(),
            )
            ClipDepth3dEffects.drawLightBeamCone(
                canvas, w * 0.85f, 0f, targetRight, h, (26f + 16f * reactive.bass) * scale,
                if (k % 2 == 0) violet else magenta, (34 + 34 * reactive.energy).toInt(),
            )
            ClipDepth3dEffects.drawFastNeonLine(
                canvas, w * 0.15f, 0f, targetLeft, h, magenta, (1.4f + 1.2f * reactive.beatPulse) * scale, 0.7f + 0.5f * reactive.beatPulse,
            )
            ClipDepth3dEffects.drawFastNeonLine(
                canvas, w * 0.85f, 0f, targetRight, h, 0xFFF0ABFC.toInt(), (1.2f + 1.1f * reactive.treble) * scale, 0.65f + 0.45f * reactive.treble,
            )
        }

        // Truss emitter flares + concert haze motes
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.15f, 6f * scale, 56f * scale, magenta, (110 + 70 * reactive.beatPulse).toInt())
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.85f, 6f * scale, 56f * scale, violet, (110 + 70 * reactive.beatPulse).toInt())
        ClipAtmosphericEffects.drawVolumetricDustMotes(
            canvas, w, h, scale, timeMs, 0xFFF0ABFC.toInt(),
            count = 20, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
        )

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
        val sky = 0xFF60A5FA.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val rcx = w * 0.22f
        val rcy = h * 0.28f

        // Sweeping radar cone & beacon bloom
        val radarAngle = (timeMs * 0.0016)
        val targetX = rcx + cos(radarAngle).toFloat() * w * 0.55f
        val targetY = rcy + sin(radarAngle).toFloat() * h * 0.55f
        ClipDepth3dEffects.drawLightBeamCone(
            canvas, rcx, rcy, targetX, targetY, 54f * scale, sky, (36 + 38 * reactive.energy).toInt(),
        )
        ClipDepth3dEffects.drawFastGlowOrb(canvas, rcx, rcy, (42f + 14f * reactive.beatPulse) * scale, blue, (130 + 65 * reactive.beatPulse).toInt())

        // Tower lattice legs under beacon
        val towerP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = sky; alpha = 120; strokeWidth = 1.6f * scale; style = Paint.Style.STROKE }
        canvas.drawLine(rcx, rcy, rcx - 26f * scale, h * 0.56f, towerP)
        canvas.drawLine(rcx, rcy, rcx + 26f * scale, h * 0.56f, towerP)
        canvas.drawLine(rcx - 14f * scale, rcy + h * 0.14f, rcx + 14f * scale, rcy + h * 0.14f, towerP)

        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blue; style = Paint.Style.STROKE; strokeWidth = 1.6f * scale }
        for (i in 1..5) {
            ringP.alpha = (115 - i * 16 + 48 * reactive.energy).toInt().coerceIn(24, 185)
            canvas.drawCircle(rcx, rcy, i * (36f + 8f * reactive.bass) * scale, ringP)
        }

        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFEFF6FF.toInt(), blue, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFEFF6FF.toInt(),
            lyricPresentation = ClipLyricPresentation.SPOTLIGHT_TICKER_MARQUEE,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = sky,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawHoloGridScanner(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val teal = 0xFF2DD4BF.toInt()
        val cyan = 0xFF22D3EE.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Perspective wireframe floor + hologram scan beam
        ClipDepth3dEffects.drawPerspectiveHorizonGrid(
            canvas = canvas, w = w, h = h, horizonY = h * 0.62f, bottomY = h,
            phase = (timeMs * 0.0007f) % 1f, lineColor = teal, accentColor = cyan,
            columns = 12, rows = 8, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
        )

        val scanY = ((timeMs % 2800L) / 2800f) * h
        canvas.drawRect(
            0f, scanY - 18f * scale, w, scanY + 18f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, scanY - 18f * scale, 0f, scanY + 18f * scale,
                    intArrayOf(0x00000000, (teal and 0x00FFFFFF) or ((95 + (70 * reactive.energy).toInt()) shl 24), 0x00000000),
                    null, Shader.TileMode.CLAMP,
                )
            },
        )
        ClipDepth3dEffects.drawFastNeonLine(canvas, 0f, scanY, w, scanY, teal, 1.8f * scale, 0.8f + 0.45f * reactive.beatPulse)
        ClipDepth3dEffects.drawFastGlowOrb(canvas, 18f * scale, scanY, 22f * scale, cyan, 125)
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w - 18f * scale, scanY, 22f * scale, cyan, 125)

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
        val warmGold = 0xFFFDE68A.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 24f * scale
        val deckRect = RectF(m, m, w - m, h - m)
        val corner = 22f * scale

        ClipDepth3dEffects.drawLayeredDropShadow(canvas, deckRect, corner, 0f, 8f * scale, 0x66000000)
        canvas.drawRoundRect(
            deckRect, corner, corner,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(m, m, w - m, h - m, intArrayOf(0xFF261A0E.toInt(), 0xFF171008.toInt(), 0xFF22160A.toInt()), null, Shader.TileMode.CLAMP)
            },
        )
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, deckRect, corner, scale, 0xFFB45309.toInt(), amber,
            sweepFrac = ((timeMs % 4800L) / 4800f), alphaScale = 0.95f,
        )

        // Two spinning metallic tape reels + magnetic tape path threading between them
        val reelR = min(w, h) * 0.085f
        val spin = (timeMs * 0.09f) % 360f
        val leftRx = m + reelR + 18f * scale
        val rightRx = w - m - reelR - 18f * scale
        val ry = m + reelR + 14f * scale

        val tapeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x8878350F.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.2f * scale }
        val tapePath = Path().apply {
            moveTo(leftRx - reelR * 0.85f, ry + reelR * 0.35f)
            lineTo(leftRx + reelR * 0.2f, ry + reelR * 1.15f)
            lineTo(rightRx - reelR * 0.2f, ry + reelR * 1.15f)
            lineTo(rightRx + reelR * 0.85f, ry + reelR * 0.35f)
        }
        canvas.drawPath(tapePath, tapeP)

        val flangeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55FDE68A; style = Paint.Style.STROKE; strokeWidth = 2.2f * scale }
        val spokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = amber; strokeWidth = 2.2f * scale; strokeCap = Paint.Cap.ROUND }
        val hubP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = warmGold }
        listOf(leftRx, rightRx).forEach { rx ->
            ClipDepth3dEffects.drawFastGlowOrb(canvas, rx, ry, reelR * 1.35f, amber, (42 + 40 * reactive.beatPulse).toInt())
            canvas.drawCircle(rx, ry, reelR, flangeP)
            canvas.drawCircle(rx, ry, reelR * 0.72f, flangeP)
            for (sp in 0..2) {
                val a = (spin + sp * 120f) * (PI / 180.0)
                spokeP.alpha = (145 + 90 * reactive.beatPulse).toInt().coerceIn(110, 245)
                canvas.drawLine(rx, ry, rx + (cos(a) * reelR * 0.84f).toFloat(), ry + (sin(a) * reelR * 0.84f).toFloat(), spokeP)
            }
            canvas.drawCircle(rx, ry, reelR * 0.22f, hubP)
        }
        ClipDepth3dEffects.drawGlassSpecularOverlay(canvas, deckRect, corner, sweepFrac = 0.28f, alpha = 28)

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
        val mint = 0xFF6EE7B7.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 28f * scale
        val atriumRect = RectF(m, m, w - m, h - m)
        val archCorner = 46f * scale

        // Skylight sunbeam + emerald greenhouse glow
        ClipDepth3dEffects.drawLightBeamCone(
            canvas, w * 0.72f, m, w * 0.34f, h - m, w * 0.26f, mint, (34 + 30 * reactive.mid).toInt(),
        )
        val orbR = min(w, h) * (0.38f + 0.06f * reactive.mid)
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.72f, h * 0.28f, orbR, mint, (62 + 38 * reactive.mid).toInt())

        // Conservatory glass ironwork ribs + beveled frame
        val ribP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emerald; alpha = 64; style = Paint.Style.STROKE; strokeWidth = 1.4f * scale }
        canvas.drawLine(w * 0.5f, m, w * 0.5f, m + archCorner * 1.4f, ribP)
        canvas.drawLine(m, h * 0.26f, m + 26f * scale, h * 0.26f, ribP)
        canvas.drawLine(w - m, h * 0.26f, w - m - 26f * scale, h * 0.26f, ribP)

        canvas.drawRoundRect(
            atriumRect, archCorner, archCorner,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emerald; alpha = (105 + 85 * reactive.energy).toInt().coerceIn(85, 210); style = Paint.Style.STROKE; strokeWidth = 2.2f * scale },
        )
        ClipDepth3dEffects.drawGlassSpecularOverlay(canvas, atriumRect, archCorner, sweepFrac = 0.22f + 0.1f * sin(timeMs * 0.0005).toFloat(), alpha = 34)
        ClipAtmosphericEffects.drawVolumetricDustMotes(
            canvas, w, h, scale, timeMs, mint, count = 22, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
        )

        val footY = h - m - 24f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.78f, scale, input, 0xFFECFDF5.toInt(), emerald, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.archGalleryStageLayout(
            inner, scale, input, 0xFFECFDF5.toInt(),
            lyricPresentation = ClipLyricPresentation.CHAR_CASCADE_REVEAL,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = mint,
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
        val capRect = RectF(m, m, w - m, h - m)
        val capCorner = 44f * scale

        // Glossy Y2K corner aura blooms
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.18f, h * 0.22f, min(w, h) * 0.34f, pink, (56 + 44 * reactive.beatPulse).toInt())
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.82f, h * 0.78f, min(w, h) * 0.34f, cyan, (56 + 44 * reactive.treble).toInt())

        canvas.drawRoundRect(
            capRect, capCorner, capCorner,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(m, m, w - m, h - m, intArrayOf(pink, cyan, pink), null, Shader.TileMode.CLAMP)
                style = Paint.Style.STROKE; strokeWidth = (3.4f + 2f * reactive.beatPulse) * scale
            },
        )
        ClipDepth3dEffects.drawGlassSpecularOverlay(canvas, capRect, capCorner, sweepFrac = 0.65f, alpha = 42)

        // Twinkling Y2K 4-point chrome sparkles + lens flare glint
        val starP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = (160 + 90 * reactive.treble).toInt().coerceIn(135, 252); strokeCap = Paint.Cap.ROUND }
        listOf(w * 0.14f to h * 0.16f, w * 0.86f to h * 0.20f, w * 0.84f to h * 0.84f).forEachIndexed { idx, (sx, sy) ->
            val sr = (12f + 4f * reactive.treble) * scale
            ClipDepth3dEffects.drawAnamorphicLensFlare(canvas, sx, sy, sr * 4.5f, if (idx % 2 == 0) cyan else pink, 0.55f + 0.35f * reactive.treble, scale)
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
        val (px, py) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.6f, scale)

        ClipAtmosphericEffects.drawTwinklingStars(
            canvas, w, h, scale, timeMs, 0xFFFEF08A.toInt(),
            count = 36, includeShootingStar = true, audioEnergy = reactive.energy, audioTreble = reactive.treble, audioBeat = reactive.beatPulse,
        )

        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; alpha = (85 + 75 * reactive.mid).toInt().coerceIn(60, 175); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale }
        val planetP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
        val cx = w * 0.5f + px * 0.35f
        val cy = h * 0.44f + py * 0.35f
        for (i in 1..3) {
            val orbitR = min(w, h) * (0.18f + i * 0.10f)
            canvas.drawCircle(cx, cy, orbitR, ringP)
            val ang = timeMs * (0.00055 * (4 - i)) * (if (i % 2 == 0) -1.0 else 1.0) + i * 1.4
            val ox = cx + cos(ang).toFloat() * orbitR
            val oy = cy + sin(ang).toFloat() * orbitR
            ClipDepth3dEffects.drawFastGlowOrb(canvas, ox, oy, 16f * scale, gold, (115 + 65 * reactive.beatPulse).toInt())
            canvas.drawCircle(ox, oy, (4.2f + 1.8f * reactive.beatPulse) * scale, planetP)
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

        // Perspective synth grid floor
        ClipDepth3dEffects.drawPerspectiveHorizonGrid(
            canvas = canvas, w = w, h = h, horizonY = h * 0.56f, bottomY = h,
            phase = (timeMs * 0.00055f) % 1f, lineColor = cyan, accentColor = coral,
            columns = 12, rows = 8, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
        )

        // Twilight striped synth sun + horizon lens flare
        val sunCx = w * 0.5f
        val sunCy = h * 0.36f
        val sunR = min(w, h) * (0.20f + 0.03f * reactive.bass)
        ClipDepth3dEffects.drawFastGlowOrb(canvas, sunCx, sunCy, sunR * 1.65f, coral, (72 + 45 * reactive.beatPulse).toInt())
        canvas.drawCircle(
            sunCx, sunCy, sunR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(sunCx, sunCy - sunR, sunCx, sunCy + sunR, intArrayOf(0x88FDE047.toInt(), 0x88FB7185.toInt()), null, Shader.TileMode.CLAMP)
            },
        )
        // Retro sun horizontal scan bars
        val cutP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAA160C28.toInt() }
        for (b in 1..4) {
            val barY = sunCy + sunR * (0.14f * b)
            val barH = (1.6f + b * 1.1f) * scale
            canvas.drawRect(sunCx - sunR, barY, sunCx + sunR, barY + barH, cutP)
        }
        ClipDepth3dEffects.drawAnamorphicLensFlare(canvas, w * 0.5f, h * 0.56f, w * 0.72f, coral, 0.55f + 0.35f * reactive.beatPulse, scale)

        // Minimalist silhouette palm fronds at left & right edges
        val palmP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0F0820.toInt(); style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        val sway = sin(timeMs * 0.0014).toFloat() * (6f + 6f * reactive.energy) * scale
        listOf(w * 0.08f to 1f, w * 0.92f to -1f).forEach { (baseX, dir) ->
            val topX = baseX + dir * 18f * scale + sway
            val topY = h * 0.30f
            palmP.strokeWidth = 6f * scale
            canvas.drawLine(baseX, h * 0.62f, topX, topY, palmP)
            palmP.strokeWidth = 3f * scale
            for (f in -2..2) {
                val ang = -0.35 + f * 0.42
                canvas.drawLine(topX, topY, topX + cos(ang).toFloat() * 48f * scale * dir, topY + sin(ang).toFloat() * 28f * scale + 14f * scale, palmP)
            }
        }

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
        val bezel = RectF(m, m, w - m, h - m)
        val corner = 16f * scale

        ClipDepth3dEffects.drawLayeredDropShadow(canvas, bezel, corner, 0f, 8f * scale, 0x66000000)
        canvas.drawRoundRect(bezel, corner, corner, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0A101B.toInt() })
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, bezel, corner, scale, 0xFF1E293B.toInt(), blue,
            sweepFrac = ((timeMs % 4200L) / 4200f), alphaScale = 0.9f + 0.25f * reactive.beatPulse,
        )

        // Arena floodlight beams & anamorphic flares from top stadium towers
        listOf(w * 0.12f to w * 0.36f, w * 0.88f to w * 0.64f).forEach { (fx, tx) ->
            ClipDepth3dEffects.drawLightBeamCone(
                canvas, fx, 0f, tx, h * 0.75f, w * 0.22f, blue, (34 + 34 * reactive.energy).toInt(),
            )
            ClipDepth3dEffects.drawAnamorphicLensFlare(
                canvas, fx, m * 0.45f, w * 0.36f, blue, 0.7f + 0.35f * reactive.beatPulse, scale,
            )
        }
        ClipAtmosphericEffects.drawVolumetricDustMotes(
            canvas, w, h, scale, timeMs, 0xFFBAE6FD.toInt(), count = 16, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
        )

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
        val electric = 0xFF60A5FA.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Storm cloud glow + rain streaks
        ClipDepth3dEffects.drawFastGlowOrb(canvas, w * 0.72f, h * 0.14f, min(w, h) * 0.36f, electric, (42 + 88 * reactive.beatPulse).toInt())
        ClipAtmosphericEffects.drawRainStreaksAndDroplets(
            canvas, w, h, scale, timeMs, 0xFF93C5FD.toInt(),
            count = 32, drawGlassBeads = false, audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
        )

        // Dramatic branched jagged lightning arc reacting to snare/bass pulse
        val bolt = Path().apply {
            moveTo(w * 0.78f, 0f)
            lineTo(w * 0.71f, h * 0.18f)
            lineTo(w * 0.76f, h * 0.22f)
            lineTo(w * 0.66f, h * 0.44f)
        }
        val branch = Path().apply {
            moveTo(w * 0.71f, h * 0.18f)
            lineTo(w * 0.62f, h * 0.27f)
            lineTo(w * 0.65f, h * 0.31f)
        }
        val boltGlow = 0.45f + 0.95f * reactive.beatPulse
        ClipDepth3dEffects.drawFastNeonPath(canvas, bolt, boltBlue, (1.8f + 1.6f * reactive.beatPulse) * scale, boltGlow)
        ClipDepth3dEffects.drawFastNeonPath(canvas, branch, electric, (1.1f + 0.9f * reactive.beatPulse) * scale, boltGlow * 0.75f)
        ClipDepth3dEffects.drawCornerVignette(canvas, w, h, strengthAlpha = 95)

        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFF8FAFC.toInt(), electric, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, hdrY + 22f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFF8FAFC.toInt(),
            coverBorderColor = 0xFF93C5FD.toInt(), trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.CHROMATIC_ECHO_TRAIL,
        )
    }
}
