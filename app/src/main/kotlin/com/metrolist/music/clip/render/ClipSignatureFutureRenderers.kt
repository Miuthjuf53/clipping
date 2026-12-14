package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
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

internal object ClipSignatureFutureRenderers {

    fun drawNeuralSynapseWeb(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val blue = 0xFF38BDF8.toInt()
        val cyan = 0xFF22D3EE.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (pDx, pDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 7f)

        val nodePts = Array(12) { i ->
            val nx = w * (0.08f + ((i * 0.19f) % 0.84f)) + sin(timeMs * 0.001 + i).toFloat() * 14f * scale + pDx * 0.4f
            val ny = h * (0.10f + ((i * 0.27f) % 0.80f)) + cos(timeMs * 0.0009 + i * 1.4).toFloat() * 12f * scale + pDy * 0.4f
            nx to ny
        }
        val linkP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blue; strokeWidth = 1.4f * scale }
        val pulseT = (timeMs * 0.0014f) % 1f
        for (i in nodePts.indices) {
            val (x1, y1) = nodePts[i]
            for (j in i + 1 until min(i + 4, nodePts.size)) {
                val (x2, y2) = nodePts[j]
                linkP.alpha = (42 + 80 * reactive.energy).toInt().coerceIn(28, 150)
                canvas.drawLine(x1, y1, x2, y2, linkP)
                // Firing synaptic packet gliding along edge
                if ((i + j) % 2 == 0) {
                    val t = (pulseT + (i * 0.17f)) % 1f
                    val px = x1 + (x2 - x1) * t
                    val py = y1 + (y2 - y1) * t
                    canvas.drawCircle(px, py, (2.4f + 1.8f * reactive.treble) * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = cyan; alpha = (110 + 115 * reactive.beatPulse).toInt().coerceIn(80, 240)
                    })
                }
            }
            ClipDepth3dEffects.drawFastGlowOrb(canvas, x1, y1, (14f + 8f * reactive.band(i)) * scale, blue, peakAlpha = 68)
            canvas.drawCircle(x1, y1, (3.4f + 2.4f * reactive.beatPulse) * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFBAE6FD.toInt() })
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
        val cyan = 0xFF22D3EE.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val horizonY = h * 0.60f

        ClipDepth3dEffects.drawPerspectiveHorizonGrid(
            canvas, w, h, horizonY = horizonY, phase = timeMs * 0.00055f,
            lineColor = violet, accentColor = cyan,
            audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
        )

        // Floating rotating quantum octahedron wireframe in upper sky
        val qCx = w * 0.22f
        val qCy = h * 0.26f
        val qR = min(w, h) * (0.11f + 0.025f * reactive.beatPulse)
        val rot = timeMs * 0.0012f
        val topPt = qCx to (qCy - qR)
        val botPt = qCx to (qCy + qR)
        val midPts = Array(4) { i ->
            val a = rot + i * (PI.toFloat() / 2f)
            (qCx + cos(a) * qR * 0.9f) to (qCy + sin(a) * qR * 0.28f)
        }
        val wireP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cyan; style = Paint.Style.STROKE; strokeWidth = 1.6f * scale; alpha = 165 }
        for (i in 0..3) {
            val next = midPts[(i + 1) % 4]
            canvas.drawLine(midPts[i].first, midPts[i].second, next.first, next.second, wireP)
            canvas.drawLine(topPt.first, topPt.second, midPts[i].first, midPts[i].second, wireP)
            canvas.drawLine(botPt.first, botPt.second, midPts[i].first, midPts[i].second, wireP)
        }

        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFFAF5FF.toInt(), violet, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFAF5FF.toInt(),
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = violet, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            lyricPresentation = ClipLyricPresentation.PERSPECTIVE_HORIZON_SCROLL,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawAnamorphicLensFlare(
                    fg, w * 0.5f, horizonY, w * (0.34f + 0.14f * reactive.beatPulse), violet,
                    intensity = (0.36f + 0.44f * reactive.beatPulse).coerceIn(0.25f, 0.96f), scale = scale,
                )
            },
        )
    }

    fun drawChromaticLiquidMercury(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val chrome = 0xFFE2E8F0.toInt()
        val cyan = 0xFF67E8F9.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 26f * scale
        val frame = RectF(m, m, w - m, h - m)

        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, frame, 30f * scale, scale = scale,
            primaryRgb = 0x334155, accentRgb = 0xFFFFFF,
        )

        // Two undulating chromatic liquid mercury drops
        val t = timeMs * 0.0014f
        val b1x = w * (0.22f + 0.04f * sin(t))
        val b1y = h * (0.24f + 0.03f * cos(t * 1.2f))
        val b1r = min(w, h) * (0.22f + 0.07f * reactive.bass)
        canvas.drawCircle(b1x, b1y, b1r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(b1x - b1r * 0.25f, b1y - b1r * 0.25f, b1r, intArrayOf(0x66FFFFFF, 0x3367E8F9, 0x00000000), null, Shader.TileMode.CLAMP)
        })
        val b2x = w * (0.78f - 0.04f * cos(t * 0.9f))
        val b2y = h * (0.76f - 0.04f * sin(t))
        val b2r = min(w, h) * (0.20f + 0.06f * reactive.treble)
        canvas.drawCircle(b2x, b2y, b2r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(b2x - b2r * 0.2f, b2y - b2r * 0.2f, b2r, intArrayOf(0x55E2E8F0, 0x2EA855F7, 0x00000000), null, Shader.TileMode.CLAMP)
        })

        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.72f, scale, input, 0xFFFFFFFF.toInt(), cyan, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, chrome,
            lyricPresentation = ClipLyricPresentation.KARAOKE_BOUNCING_STAGE, coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = chrome, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, frame, 30f * scale, sweepFrac = ((timeMs % 3800L) / 3800f), alpha = 28)
                ClipDepth3dEffects.drawAnamorphicLensFlare(
                    fg, b1x, b1y, w * 0.26f, cyan,
                    intensity = (0.34f + 0.42f * reactive.beatPulse).coerceIn(0.24f, 0.92f), scale = scale,
                )
            },
        )
    }

    fun drawHoloPrismShatter(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val pink = 0xFFF472B6.toInt()
        val teal = 0xFF2DD4BF.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (pDx, pDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.35f, scale, 9f)

        val shardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val shardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.8f * scale }
        for (i in 0 until 8) {
            val cx = w * (0.10f + i * 0.115f) + pDx * (if (i % 2 == 0) 0.6f else -0.5f)
            val cy = h * (0.20f + (i % 3) * 0.26f) + pDy * 0.5f
            val sz = (46f + (i % 3) * 24f + 16f * reactive.treble) * scale
            val spin = (i * 22f) + sin(timeMs * 0.0012 + i).toFloat() * 14f
            canvas.save()
            canvas.rotate(spin, cx, cy)
            val path = Path().apply {
                moveTo(cx, cy - sz)
                lineTo(cx + sz * 0.85f, cy + sz * 0.3f)
                lineTo(cx - sz * 0.6f, cy + sz * 0.7f)
                close()
            }
            val col = if (i % 2 == 0) pink else teal
            shardFill.color = (col and 0x00FFFFFF) or ((18 + (24 * reactive.energy).toInt()) shl 24)
            shardStroke.color = col
            shardStroke.alpha = (90 + 95 * reactive.beatPulse).toInt().coerceIn(60, 210)
            canvas.drawPath(path, shardFill)
            canvas.drawPath(path, shardStroke)
            canvas.restore()
        }

        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, hdrY, w * 0.78f, scale, input, 0xFFFDF4FF.toInt(), pink, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 8f * scale, hdrY + 24f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFFDF4FF.toInt(),
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON, coverOnRight = true,
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = teal, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * 0.18f, 0f, w * 0.72f, h, w * 0.28f, teal,
                    peakAlpha = (24 + 34 * reactive.beatPulse).toInt().coerceIn(18, 76),
                )
            },
        )
    }

    fun drawTopographicGoldContour(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFFBBF24.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (pDx, pDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 8f)

        val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; style = Paint.Style.STROKE; strokeWidth = 1.4f * scale }
        val cx = w * 0.74f + pDx * 0.5f
        val cy = h * 0.34f + pDy * 0.5f
        for (i in 1..9) {
            lineP.alpha = (36 + (i % 3) * 18 + 38 * reactive.band(i)).toInt().coerceIn(28, 145)
            val rx = i * 52f * scale
            val ry = i * 36f * scale
            canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), lineP)
        }
        // Subtle cartographic elevation crosshair & beacon orb on summit
        ClipDepth3dEffects.drawFastGlowOrb(canvas, cx, cy, 26f * scale, gold, peakAlpha = (68 + 52 * reactive.beatPulse).toInt().coerceIn(48, 130))
        canvas.drawLine(cx - 12f * scale, cy, cx + 12f * scale, cy, lineP.apply { alpha = 180 })
        canvas.drawLine(cx, cy - 12f * scale, cx, cy + 12f * scale, lineP)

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
        val waveP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = white; style = Paint.Style.STROKE; strokeWidth = 2.1f * scale }
        for (row in 0..10) {
            val baseY = h * (row / 10f)
            val path = Path()
            var x = 0f
            while (x <= w + 24f) {
                val y = baseY + sin(x * 0.015 + row * 0.55 + timeMs * 0.0025).toFloat() * (10f + 18f * reactive.bass) * scale
                if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                x += 24f
            }
            waveP.alpha = if (row % 2 == 0) (52 + 40 * reactive.energy).toInt().coerceIn(40, 110) else 28
            canvas.drawPath(path, waveP)
        }
        // Focal optical crimson target ring pulsing on beats
        val discR = (38f + 16f * reactive.beatPulse) * scale
        canvas.drawCircle(w * 0.86f, h * 0.16f, discR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = red; alpha = 165 })
        canvas.drawCircle(w * 0.86f, h * 0.16f, discR * 0.52f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = white; alpha = 190 })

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
        val (pDx, pDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 7f)

        val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeWidth = 11f * scale }
        for (i in 0 until 24) {
            val bx = ((i * 151) % w.toInt()).toFloat() + pDx * (if (i % 2 == 0) 0.4f else -0.4f)
            val by = ((i * 97) % h.toInt()).toFloat() + pDy * 0.3f
            strokeP.color = when (i % 3) { 0 -> gold; 1 -> blue; else -> 0xFFF472B6.toInt() }
            strokeP.alpha = (42 + 48 * reactive.band(i)).toInt().coerceIn(32, 110)
            canvas.drawLine(bx, by, bx + (44f + 12f * reactive.mid) * scale, by - 14f * scale, strokeP)
        }
        val m = 28f * scale
        canvas.drawRect(m, m, w - m, h - m, Paint().apply { color = 0x44FDE68A; style = Paint.Style.STROKE; strokeWidth = 1.6f * scale })
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFFFFBEB.toInt(), gold, typeface, 19f, true, gold)
        val inner = RectF(m + 10f * scale, hdrY + 24f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFFFFBEB.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, coverOnRight = false,
            coverShape = ClipCoverShape.ARCH, coverFilter = ClipCoverFilter.SEPIA_WARM, coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT, lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, 0xFFFDE68A.toInt(), count = 12,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawPaperCollageCutout(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val ink = 0xFF1C1917.toInt()
        val rose = 0xFFE11D48.toInt()
        val teal = 0xFF0D9488.toInt()
        val gold = 0xFFD97706.toInt()

        // Layered paper scraps with shadows & reactive tilt
        val tilt = (reactive.beatPulse - 0.5f) * 2.2f
        canvas.save()
        canvas.rotate(-3f + tilt, w * 0.8f, h * 0.2f)
        canvas.drawRect(w * 0.65f + 4f * scale, 22f * scale, w * 0.96f + 4f * scale, 122f * scale, Paint().apply { color = 0x22000000 })
        canvas.drawRect(w * 0.65f, 18f * scale, w * 0.96f, 118f * scale, Paint().apply { color = 0x550D9488 })
        canvas.restore()

        canvas.save()
        canvas.rotate(2.5f - tilt, w * 0.2f, h * 0.85f)
        canvas.drawRect(22f * scale, h * 0.78f + 4f * scale, w * 0.44f, h * 0.95f + 4f * scale, Paint().apply { color = 0x22000000 })
        canvas.drawRect(18f * scale, h * 0.78f, w * 0.44f, h * 0.95f, Paint().apply { color = 0x4CE11D48 })
        canvas.restore()

        // Stamped paper cutout EQ bars along lower-right margin
        val eqP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; alpha = 185 }
        for (i in 0 until 7) {
            val bx = w * 0.60f + i * 16f * scale
            val bh = (10f + 22f * reactive.band(i)) * scale
            canvas.drawRect(bx, h - 24f * scale - bh, bx + 10f * scale, h - 24f * scale, eqP)
        }

        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, ink, rose, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 10f * scale, hdrY + 22f * scale, w - m - 10f * scale, h - m - 22f * scale)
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
        val frame = RectF(m, m, w - m, h - m)

        // Warehouse rave strobe laser beams + beat-synced corner flashes
        val sweep = sin(timeMs * 0.0026).toFloat() * w * 0.22f
        ClipDepth3dEffects.drawLightBeamCone(
            canvas, w * 0.16f, 0f, w * 0.45f + sweep, h, w * 0.24f, acid,
            peakAlpha = (28 + 52 * reactive.beatPulse).toInt().coerceIn(20, 96),
        )
        ClipDepth3dEffects.drawLightBeamCone(
            canvas, w * 0.84f, 0f, w * 0.55f - sweep, h, w * 0.24f, 0xFF22D3EE.toInt(),
            peakAlpha = (24 + 44 * reactive.treble).toInt().coerceIn(18, 86),
        )

        ClipDepth3dEffects.drawFastNeonLine(
            canvas, frame.left, frame.top, frame.right, frame.top, acid,
            coreWidth = (3.2f + 1.8f * reactive.beatPulse) * scale,
            glowIntensity = (0.65f + 0.75f * reactive.beatPulse).coerceIn(0.45f, 1.5f),
        )
        canvas.drawRect(frame, Paint().apply {
            color = acid; style = Paint.Style.STROKE; strokeWidth = (3f + 2f * reactive.beatPulse) * scale
            alpha = (55 + 145 * reactive.beatPulse).toInt().coerceIn(40, 225)
        })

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
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val sky = 0xFF38BDF8.toInt()
        val orange = 0xFFF97316.toInt()
        val m = 24f * scale
        val casing = RectF(m, m, w - m, h - m)

        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, casing, 20f * scale, scale = scale,
            primaryRgb = 0x334155, accentRgb = 0xE2E8F0,
        )
        // Metallic Sony-style left badge accent stripe + reactive LED battery pips
        canvas.drawRect(m + 10f * scale, m + 16f * scale, m + 16f * scale, h - m - 16f * scale, Paint().apply { color = sky })
        for (i in 0 until 5) {
            val lit = reactive.band(i) > 0.30f
            canvas.drawCircle(
                w - m - 24f * scale - i * 14f * scale, m + 28f * scale, 3.8f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (lit) orange else 0x44CBD5E1 },
            )
        }

        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 28f * scale, hdrY, w - m * 2f - 108f * scale, scale, input, 0xFFF1F5F9.toInt(), orange, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 24f * scale, hdrY + 22f * scale, w - m - 12f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFF1F5F9.toInt(),
            lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY, coverOnRight = true,
            coverBorderColor = sky, trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, casing, 20f * scale, sweepFrac = ((timeMs % 4600L) / 4600f), alpha = 22)
            },
        )
    }

    fun drawBroadcastTeletext90s(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val yellow = 0xFFFFFF00.toInt()
        val cyan = 0xFF00FFFF.toInt()
        val green = 0xFF00FF66.toInt()
        val m = 22f * scale
        val headerH = 42f * scale

        canvas.drawRect(m, m, w - m, m + headerH, Paint().apply { color = 0xFF0000AA.toInt() })
        val sec = ((timeMs / 1000L) % 99L).toString().padStart(2, '0')
        canvas.drawText(
            "P888 METRO-TEXT  10:$sec",
            m + 12f * scale, m + 28f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = yellow; textSize = 15f * scale; this.typeface = typeface },
        )
        // Stepped Teletext 4-bit mosaic EQ blocks in top-right header
        val blockColors = intArrayOf(0xFFFF0000.toInt(), yellow, green, cyan, 0xFFFF00FF.toInt())
        for (i in 0 until 5) {
            val active = reactive.band(i) > 0.25f
            canvas.drawRect(
                w - m - 98f * scale + i * 17f * scale, m + 12f * scale,
                w - m - 84f * scale + i * 17f * scale, m + 30f * scale,
                Paint().apply { color = blockColors[i]; alpha = if (active) 240 else 65 },
            )
        }

        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w - m * 2f, scale, input, cyan, green, typeface, 16f, Paint.Align.CENTER)
        val inner = RectF(m + 10f * scale, m + headerH + 14f * scale, w - m - 10f * scale, footY - 18f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFFFFFF.toInt(),
            coverBorderColor = yellow, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            lyricPresentation = ClipLyricPresentation.SPLIT_FLAP_BOARD_GRID, lyricSurfaceStyle = ClipLyricSurfaceStyle.MONOCHROME_PIXEL,
            foregroundOverlay = { fg ->
                val scanP = Paint().apply { color = 0x16000000; strokeWidth = 1.4f * scale }
                var sy = 0f
                val step = 6f * scale
                while (sy < h) { fg.drawLine(0f, sy, w, sy, scanP); sy += step }
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 70)
            },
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

        // Outer neon glow halo + beveled chrome inner arch
        val archPath = Path().apply { addRoundRect(arch, 90f * scale, 90f * scale, Path.Direction.CW) }
        ClipDepth3dEffects.drawFastNeonPath(
            canvas, archPath, rose, coreWidth = (4f + 2f * reactive.beatPulse) * scale,
            glowIntensity = (0.72f + 0.54f * reactive.beatPulse).coerceIn(0.55f, 1.45f),
        )
        val tubeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (3.4f + 1.4f * reactive.beatPulse) * scale }
        tubeP.shader = LinearGradient(arch.left, arch.top, arch.right, arch.top, intArrayOf(rose, yellow, cyan, rose), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(arch, 90f * scale, 90f * scale, tubeP)

        // Glowing Wurlitzer side bubble tubes pulsing with bass/treble
        for (i in 0 until 5) {
            val by = h * (0.28f + i * 0.11f)
            val bAlpha = (90 + 110 * reactive.band(i)).toInt().coerceIn(70, 225)
            ClipDepth3dEffects.drawFastGlowOrb(canvas, m + 16f * scale, by, 14f * scale, cyan, peakAlpha = bAlpha / 2)
            ClipDepth3dEffects.drawFastGlowOrb(canvas, w - m - 16f * scale, by, 14f * scale, yellow, peakAlpha = bAlpha / 2)
            canvas.drawCircle(m + 16f * scale, by, 4.2f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cyan; alpha = bAlpha })
            canvas.drawCircle(w - m - 16f * scale, by, 4.2f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = yellow; alpha = bAlpha })
        }

        val footY = h - m - 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.70f, scale, input, 0xFFFFF1F2.toInt(), cyan, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 26f * scale, m + 22f * scale, w - m - 26f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFFFF1F2.toInt(),
            lyricPresentation = ClipLyricPresentation.KARAOKE_BOUNCING_STAGE, coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = cyan, trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
        )
    }
}
