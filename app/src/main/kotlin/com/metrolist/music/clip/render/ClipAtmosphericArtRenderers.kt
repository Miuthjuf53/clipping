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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipAtmosphericArtRenderers {

    fun drawAnalogDarkroomRed(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val red = 0xFFEF4444.toInt()
        val crimson = 0xFFDC2626.toInt()
        val dimRed = 0xFF991B1B.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (pDx, pDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 6f)

        // Overhead safelight bulb + volumetric red beam cone
        val lampX = w * 0.5f + pDx * 0.4f
        val lampY = h * 0.08f
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, lampX, lampY, min(w, h) * (0.42f + 0.12f * reactive.bass), crimson,
            peakAlpha = (66 + 44 * reactive.energy).toInt().coerceIn(50, 128),
        )
        ClipDepth3dEffects.drawLightBeamCone(
            canvas, lampX, lampY, w * 0.5f, h * 0.92f, w * 0.44f, crimson,
            peakAlpha = (36 + 34 * reactive.beatPulse).toInt().coerceIn(28, 86),
        )

        val m = 28f * scale
        // Dual film sprocket strips along edges with subtle frame tick marks
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF450A0A.toInt() }
        val step = 34f * scale
        var sy = m
        while (sy < h - m) {
            canvas.drawRoundRect(RectF(m * 0.32f, sy, m * 0.84f, sy + 18f * scale), 3f * scale, 3f * scale, holePaint)
            canvas.drawRoundRect(RectF(w - m * 0.84f, sy, w - m * 0.32f, sy + 18f * scale), 3f * scale, 3f * scale, holePaint)
            sy += step
        }
        canvas.drawRect(m, m, w - m, h - m, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dimRed; style = Paint.Style.STROKE; strokeWidth = 2.2f * scale
        })

        // Hanging negative clothesline wire + live exposure timer readout top-right
        val wireY = m + 16f * scale + pDy * 0.3f
        canvas.drawLine(m, wireY, w - m, wireY + 6f * scale, Paint().apply { color = 0x66FCA5A5; strokeWidth = 1.4f * scale })
        val exposureSec = String.format("EXP %02d.%ds", ((timeMs / 1000L) % 60).toInt(), ((timeMs / 100L) % 10).toInt())
        canvas.drawText(exposureSec, w - m - 14f * scale, m + 36f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFCA5A5.toInt(); textSize = 14f * scale; textAlign = Paint.Align.RIGHT; this.typeface = Typeface.MONOSPACE
        })

        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.72f, scale, input, 0xFFFEE2E2.toInt(), red, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 38f * scale, w - m - 14f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFEE2E2.toInt(),
            coverShape = ClipCoverShape.STAMP, coverFilter = ClipCoverFilter.SEPIA_WARM, coverBorderColor = red,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG, lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, 0xFFFCA5A5.toInt(), count = 16,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 95)
            },
        )
    }

    fun drawRainySubwayReflection(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val cyan = input.effectiveAccentColor
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (pDx, _) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.3f, scale, 8f)

        // Subway ceramic wall tile grid + recessed platform pillars
        val tilePaint = Paint().apply { color = 0x1A7DD3FC; strokeWidth = 1f * scale }
        val tileStep = 44f * scale
        var x = (pDx % tileStep)
        while (x < w) { canvas.drawLine(x, 0f, x, h * 0.64f, tilePaint); x += tileStep }
        var y = 0f
        while (y < h * 0.64f) { canvas.drawLine(0f, y, w, y, tilePaint); y += tileStep }

        // Overhead sodium platform lamps casting light cones
        for (i in 0..1) {
            val lx = w * (0.25f + i * 0.50f)
            ClipDepth3dEffects.drawFastGlowOrb(canvas, lx, 22f * scale, 70f * scale, cyan, peakAlpha = (44 + 40 * reactive.beatPulse).toInt().coerceIn(32, 98))
            ClipDepth3dEffects.drawLightBeamCone(canvas, lx, 16f * scale, lx, h * 0.72f, w * 0.24f, cyan, peakAlpha = 26)
        }

        // Wet platform horizon + vertical neon reflection streaks
        val floorY = h * 0.64f
        canvas.drawLine(0f, floorY, w, floorY, Paint().apply {
            color = 0xFFFACC15.toInt(); alpha = (110 + 70 * reactive.bass).toInt().coerceIn(80, 210); strokeWidth = 3f * scale
        })
        for (i in 0 until 14) {
            val rx = ((i * 137 + timeMs * 0.025).toInt() % w.toInt()).toFloat()
            val ry = h * (0.66f + (i % 4) * 0.08f)
            val rw = (36f + (i % 3) * 28f + 24f * reactive.bass) * scale
            canvas.drawRoundRect(
                RectF(rx, ry, rx + rw, ry + 3.5f * scale), 1.8f * scale, 1.8f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cyan; alpha = (52 + 78 * reactive.treble).toInt().coerceIn(36, 155) },
            )
        }

        val m = 26f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFE2E8F0.toInt(), cyan, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 24f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFE2E8F0.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            coverFilter = ClipCoverFilter.COLD_BLUE_SAD, coverBorderColor = cyan, trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawWaterRippleRings(
                    fg, w * 0.30f, h * 0.80f, maxRadius = 42f * scale, scale = scale, timeMs = timeMs,
                    colorRgb = cyan, ringCount = 3, audioBass = reactive.bass, audioBeat = reactive.beatPulse,
                )
                ClipAtmosphericEffects.drawRainStreaksAndDroplets(
                    fg, w, h, scale, timeMs, cyan, count = 20, drawGlassBeads = false,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
            },
        )
    }

    fun drawDesertMirageHeat(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val amber = 0xFFFBBF24.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (sunDx, sunDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 6f)
        val sunCx = w * 0.5f + sunDx
        val sunCy = h * 0.28f + sunDy
        val sunR = min(w, h) * (0.18f + 0.04f * reactive.bass)

        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, sunCx, sunCy, sunR * 2.2f, 0xFFEA580C.toInt(),
            peakAlpha = (60 + 54 * reactive.energy).toInt().coerceIn(48, 130),
        )
        canvas.drawCircle(
            sunCx, sunCy, sunR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(sunCx, sunCy, sunR, intArrayOf(0xFFFDE68A.toInt(), 0xCCEA580C.toInt(), 0x00000000), null, Shader.TileMode.CLAMP)
            },
        )

        // 3 parallax rolling desert dune ridges
        for (layer in 0 until 3) {
            val (lDx, _) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.22f, scale, (layer + 1) * 5f)
            val baseH = h * (0.62f + layer * 0.11f)
            val path = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseH)
                var px = 0f
                while (px <= w + 24f) {
                    val py = baseH + sin(px * 0.005 + layer * 1.4 + lDx * 0.015 + timeMs * 0.0004).toFloat() * (18f + 12f * reactive.energy) * scale
                    lineTo(px, py)
                    px += 24f
                }
                lineTo(w, h)
                close()
            }
            val tone = when (layer) { 0 -> 0x997C2D12.toInt(); 1 -> 0xBB431407.toInt(); else -> 0xDD270B03.toInt() }
            canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tone })
        }

        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFFFF7ED.toInt(), amber, typeface, 18f, true, amber)
        val inner = RectF(m + 8f * scale, hdrY + 24f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFFFF7ED.toInt(),
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON, coverShape = ClipCoverShape.ARCH,
            coverFilter = ClipCoverFilter.SEPIA_WARM, coverBorderColor = amber, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawAnamorphicLensFlare(
                    fg, sunCx, sunCy, w * (0.34f + 0.14f * reactive.beatPulse), amber,
                    intensity = (0.42f + 0.48f * reactive.beatPulse).coerceIn(0.32f, 1.0f), scale = scale,
                )
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, 0xFFFDE68A.toInt(), count = 14,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawAbyssalSonarRadar(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val teal = 0xFF2DD4BF.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val cx = w * 0.5f
        val cy = h * 0.5f
        val maxR = min(w, h) * 0.44f

        // Subtle hydrophone grid crosshairs
        val crossP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x222DD4BF; strokeWidth = 1f * scale }
        canvas.drawLine(cx - maxR, cy, cx + maxR, cy, crossP)
        canvas.drawLine(cx, cy - maxR, cx, cy + maxR, crossP)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f * scale }
        for (i in 1..4) {
            ringPaint.color = teal
            ringPaint.alpha = (46 + 44 * reactive.bass).toInt().coerceIn(32, 118)
            canvas.drawCircle(cx, cy, maxR * (i / 4f) * (1f + 0.045f * reactive.beatPulse), ringPaint)
        }
        val sweepAngle = ((timeMs * 0.08) % 360.0).toFloat()
        val sweepRad = Math.toRadians(sweepAngle.toDouble())
        canvas.drawArc(
            RectF(cx - maxR, cy - maxR, cx + maxR, cy + maxR),
            sweepAngle - 38f, 38f, true,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = teal; alpha = (32 + 34 * reactive.energy).toInt().coerceIn(24, 80)
            },
        )
        ClipDepth3dEffects.drawFastNeonLine(
            canvas, cx, cy, cx + cos(sweepRad).toFloat() * maxR, cy + sin(sweepRad).toFloat() * maxR,
            teal, coreWidth = 2.4f * scale, glowIntensity = 0.88f,
        )
        // Sonar contact blips pulsing on mid/treble
        for (b in 0 until 4) {
            val br = maxR * (0.28f + b * 0.17f)
            val ba = Math.toRadians((b * 82.0 + 25.0))
            val bx = cx + cos(ba).toFloat() * br
            val by = cy + sin(ba).toFloat() * br
            ClipDepth3dEffects.drawFastGlowOrb(canvas, bx, by, (10f + 8f * reactive.band(b)) * scale, teal, peakAlpha = 95)
            canvas.drawCircle(bx, by, (3.2f + 2f * reactive.beatPulse) * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFCCFBF1.toInt() })
        }

        val m = 24f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, hdrY, w - m * 2f, scale, input, 0xFFCCFBF1.toInt(), teal, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 8f * scale, hdrY + 22f * scale, w - m - 8f * scale, h - m - 12f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFCCFBF1.toInt(),
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK, coverOnRight = false,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = teal, trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
        )
    }

    fun drawMonolithObsidianGold(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFD4AF37.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 28f * scale
        val outer = RectF(m, m, w - m, h - m)

        // Overhead golden architectural light cone + backlit obsidian monolith aura
        ClipDepth3dEffects.drawLightBeamCone(
            canvas, w * 0.5f, 0f, w * 0.5f, h * 0.92f, w * (0.36f + 0.08f * reactive.bass), gold,
            peakAlpha = (28 + 32 * reactive.beatPulse).toInt().coerceIn(22, 74),
        )
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, outer, 4f * scale, scale = scale,
            primaryRgb = 0x78350F, accentRgb = 0xFDE68A,
        )
        canvas.drawRect(m + 8f * scale, m + 8f * scale, w - m - 8f * scale, h - m - 8f * scale, Paint().apply {
            color = gold; alpha = 85; style = Paint.Style.STROKE; strokeWidth = 1f * scale
        })
        // Gold corner diamond medallions
        val diaP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFDE68A.toInt(); alpha = (145 + 80 * reactive.beatPulse).toInt().coerceIn(120, 240) }
        listOf(m to m, w - m to m, m to h - m, w - m to h - m).forEach { (dx, dy) ->
            canvas.drawCircle(dx, dy, 4.5f * scale, diaP)
        }

        val hdrY = m + 36f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFFAF5E4.toInt(), gold, typeface, 20f, true, gold)
        val inner = RectF(m + 20f * scale, hdrY + 28f * scale, w - m - 20f * scale, h - m - 22f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFAF5E4.toInt(),
            coverShape = ClipCoverShape.DIAMOND, coverBorderColor = gold, trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, 0xFFFDE68A.toInt(), count = 14,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawBauhausKineticPrimary(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val black = 0xFF111827.toInt()
        val red = 0xFFDC2626.toInt()
        val yellow = 0xFFEAB308.toInt()
        val blue = 0xFF2563EB.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (pDx, pDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.3f, scale, 10f)
        val pulse = 1f + 0.14f * reactive.beatPulse

        // Geometric Bauhaus planes + rotating crosshair circle
        canvas.drawCircle(w * 0.86f + pDx * 0.5f, h * 0.14f + pDy * 0.4f, 44f * scale * pulse, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = yellow; alpha = 220 })
        val triPath = Path().apply {
            moveTo(w * 0.76f, h * 0.86f)
            lineTo(w * 0.96f, h * (0.94f - 0.04f * reactive.mid))
            lineTo(w * 0.84f, h * 0.72f)
            close()
        }
        canvas.drawPath(triPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x332563EB })
        canvas.drawRect(0f, h * (0.82f - 0.03f * reactive.bass), w * 0.18f, h, Paint().apply { color = red; alpha = 220 })
        canvas.drawRect(w * 0.18f, h * (0.90f - 0.02f * reactive.treble), w * 0.42f, h, Paint().apply { color = blue; alpha = 220 })

        val m = 28f * scale
        canvas.drawRect(m, m, w - m, h - m, Paint().apply { color = black; style = Paint.Style.STROKE; strokeWidth = 3f * scale })
        // Hairline geometric divider
        canvas.drawLine(m, m + 56f * scale, w - m, m + 56f * scale, Paint().apply { color = 0x44111827; strokeWidth = 1.6f * scale })
        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 16f * scale, hdrY, w - m * 2f - 48f * scale, scale, input, black, red, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 14f * scale, hdrY + 34f * scale, w - m - 14f * scale, h - m - 16f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, black,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE, coverOnRight = true,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = black, trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
        )
    }

    fun drawAlabasterGalleryPlinth(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val ink = 0xFF1C1917.toInt()
        val bronze = 0xFFB45309.toInt()
        val m = 34f * scale
        val frameRect = RectF(m, m, w - m, h - m)

        // Museum gallery skylight beam + elevated alabaster plinth shadow
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, frameRect, 2f * scale, 5f * scale, 8f * scale, 0x201C1917)
        ClipDepth3dEffects.drawLightBeamCone(
            canvas, w * 0.65f, 0f, w * 0.56f, h * 0.85f, w * 0.34f, 0xFFFDE68A.toInt(),
            peakAlpha = (24 + 26 * reactive.energy).toInt().coerceIn(18, 62),
        )
        canvas.drawRect(frameRect, Paint().apply { color = 0xFFD6D3D1.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.2f * scale })
        canvas.drawRect(m + 10f * scale, m + 10f * scale, w - m - 10f * scale, h - m - 10f * scale, Paint().apply {
            color = 0x66B45309; style = Paint.Style.STROKE; strokeWidth = 1f * scale
        })

        // Subtle gallery catalog pill + bronze audio-level hairline rule
        val meterW = (w - m * 2.4f) * (0.28f + 0.56f * reactive.intensity).coerceIn(0.24f, 0.90f)
        canvas.drawLine(m + 18f * scale, m + 22f * scale, m + 18f * scale + meterW, m + 22f * scale, Paint().apply {
            color = bronze; alpha = 155; strokeWidth = 2f * scale
        })

        val plaqueY = h - m - 32f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, plaqueY, w * 0.68f, scale, input, ink, bronze, typeface, 18f, true, bronze)
        val inner = RectF(m + 18f * scale, m + 32f * scale, w - m - 18f * scale, plaqueY - 22f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, ink,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE, coverShape = ClipCoverShape.ARCH,
            coverBorderColor = 0xFF78716C.toInt(), trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverRotationDeg = 0f, coverTiltYDeg = 0f,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, 0xFFB45309.toInt(), count = 10,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawBrutalConcreteTape(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val hazard = 0xFFFACC15.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val stripeH = 18f * scale
        val stripePaint = Paint().apply { color = hazard; alpha = (185 + 65 * reactive.beatPulse).toInt().coerceIn(160, 255) }
        var sx = -stripeH
        while (sx < w + stripeH) {
            val p = Path().apply {
                moveTo(sx, 0f); lineTo(sx + 16f * scale, 0f); lineTo(sx + 6f * scale, stripeH); lineTo(sx - 10f * scale, stripeH); close()
            }
            canvas.drawPath(p, stripePaint)
            val pB = Path().apply {
                moveTo(sx, h - stripeH); lineTo(sx + 16f * scale, h - stripeH); lineTo(sx + 6f * scale, h); lineTo(sx - 10f * scale, h); close()
            }
            canvas.drawPath(pB, stripePaint)
            sx += 28f * scale
        }

        // Architectural brutalist concrete slab crossbars + steel bolts
        val m = 26f * scale
        canvas.drawRect(m, stripeH + 10f * scale, w - m, h - stripeH - 10f * scale, Paint().apply {
            color = 0x44CBD5E1; style = Paint.Style.STROKE; strokeWidth = 2f * scale
        })
        val boltP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF94A3B8.toInt() }
        listOf(m + 10f * scale to stripeH + 20f * scale, w - m - 10f * scale to stripeH + 20f * scale).forEach { (bx, by) ->
            canvas.drawCircle(bx, by, 4.5f * scale, boltP)
        }

        val footY = h - stripeH - m - 14f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, m + 12f * scale, footY, w - m * 2f, scale, input, 0xFFFAFAFA.toInt(), hazard, typeface, 18f, Paint.Align.LEFT)
        val inner = RectF(m + 10f * scale, stripeH + 24f * scale, w - m - 10f * scale, footY - 20f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFFAFAFA.toInt(),
            lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH, coverShape = ClipCoverShape.STAMP,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverBorderColor = hazard, trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 70)
            },
        )
    }

    fun drawPastelCloudsDaydream(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val pink = 0xFFF9A8D4.toInt()
        val sky = 0xFF93C5FD.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (cDx, cDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 12f)

        // Soft multi-puff daydream clouds with subtle rainbow rim shimmer
        for (i in 0 until 6) {
            val cx = w * (0.12f + i * 0.16f) + cDx * (if (i % 2 == 0) 1f else -1f)
            val cy = h * (0.18f + (i % 3) * 0.24f) + cDy * 0.5f
            val cr = (92f + (i % 2) * 38f + 18f * reactive.energy) * scale
            canvas.drawCircle(
                cx, cy, cr,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(cx, cy, cr, intArrayOf(if (i % 2 == 0) 0x62F9A8D4 else 0x6293C5FD, 0x00000000), null, Shader.TileMode.CLAMP)
                },
            )
            // Soft cloud puff highlight crest
            canvas.drawCircle(cx - cr * 0.2f, cy - cr * 0.15f, cr * 0.35f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x18FFFFFF
            })
        }

        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFFFFBFE.toInt(), pink, typeface, 18f, false, sky)
        val inner = RectF(m + 8f * scale, hdrY + 24f * scale, w - m - 8f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner, scale, input, 0xFFFFFBFE.toInt(),
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = pink, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricPresentation = ClipLyricPresentation.KARAOKE_BOUNCING_STAGE,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawTwinklingStars(
                    fg, w, h * 0.68f, scale, timeMs, 0xFFFFFFFF.toInt(), count = 22, includeShootingStar = false,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
            },
        )
    }

    fun drawVelvetMidnightRain(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val rose = 0xFFFB7185.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Velvet crimson spotlight glow + falling neon-rose rain
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, w * 0.5f, h * 0.35f, min(w, h) * (0.45f + 0.08f * reactive.bass), 0xFF9F1239.toInt(),
            peakAlpha = (46 + 40 * reactive.energy).toInt().coerceIn(32, 102),
        )
        val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rose; strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 26) {
            val rx = ((i * 89 + 40) % w.toInt()).toFloat()
            val fall = ((timeMs * (0.28f + (i % 4) * 0.05f) + i * 71f) % h)
            rainPaint.alpha = (50 + 75 * reactive.treble).toInt().coerceIn(34, 155)
            rainPaint.strokeWidth = 1.5f * scale
            canvas.drawLine(rx, fall, rx - 3f * scale, fall + 22f * scale, rainPaint)
        }

        val m = 28f * scale
        val footY = h - m - 24f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, footY, w * 0.74f, scale, input, 0xFFFFF1F2.toInt(), rose, typeface, 18f, true, rose)
        val inner = RectF(m + 10f * scale, m + 16f * scale, w - m - 10f * scale, footY - 22f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner, scale, input, 0xFFFFF1F2.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, coverOnRight = false,
            coverShape = ClipCoverShape.HEART, coverFilter = ClipCoverFilter.ROMANTIC_SOFT, coverBorderColor = rose,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT, lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawWaterRippleRings(
                    fg, w * 0.72f, h * 0.82f, maxRadius = 40f * scale, scale = scale, timeMs = timeMs,
                    colorRgb = rose, ringCount = 3, audioBass = reactive.bass, audioBeat = reactive.beatPulse,
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 85)
            },
        )
    }

    fun drawFireflyMeadowDusk(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val firefly = 0xFFFDE047.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (gDx, _) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 8f)

        // Silhouetted swaying meadow grass blades along bottom edge
        val grassP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xCC142612.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale; strokeCap = Paint.Cap.ROUND
        }
        val bladeStep = 22f * scale
        var gx = 0f
        var idx = 0
        while (gx < w) {
            val bh = (36f + (idx % 4) * 14f) * scale
            val sway = sin(timeMs * 0.0018 + idx * 0.7).toFloat() * (6f + 6f * reactive.energy) * scale + gDx * 0.3f
            canvas.drawLine(gx, h, gx + sway, h - bh, grassP)
            gx += bladeStep
            idx++
        }

        for (i in 0 until 20) {
            val fx = w * ((i * 0.137f + sin(timeMs * 0.0008 + i).toFloat() * 0.04f) % 1f)
            val fy = h * ((0.16f + i * 0.091f + cos(timeMs * 0.0009 + i * 1.3).toFloat() * 0.03f) % 0.85f)
            val pulse = 0.4f + 0.6f * abs(sin(timeMs * 0.003 + i * 1.1)).toFloat()
            val r = (4f + 4.5f * reactive.treble) * scale * pulse
            ClipDepth3dEffects.drawFastGlowOrb(canvas, fx, fy, r * 2.8f, 0xFFFEF08A.toInt(), peakAlpha = (110 + 70 * reactive.beatPulse).toInt().coerceIn(80, 195))
            canvas.drawCircle(fx, fy, r * 0.55f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = firefly })
        }

        val m = 28f * scale
        val hdrY = m + 28f * scale
        ClipRenderPrimitives.drawSignatureBranding(canvas, w * 0.5f, hdrY, w * 0.72f, scale, input, 0xFFECFCCB.toInt(), firefly, typeface, 18f, true, 0xFF84CC16.toInt())
        val inner = RectF(m + 10f * scale, hdrY + 24f * scale, w - m - 10f * scale, h - m - 14f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner, scale, input, 0xFFECFCCB.toInt(),
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES, coverShape = ClipCoverShape.ARCH,
            coverBorderColor = 0xFFA3E635.toInt(), trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, firefly, count = 12,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawFrostedWinterGlass(
        canvas: Canvas, w: Float, h: Float, scale: Float, input: ClipRenderInput, timeMs: Long, typeface: Typeface,
    ): ClipContentRegion {
        val ice = 0xFFBAE6FD.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val m = 26f * scale
        val frostFrame = RectF(m, m, w - m, h - m)
        val r = 24f * scale

        canvas.drawRoundRect(frostFrame, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x18E0F2FE })
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, frostFrame, r, scale = scale,
            primaryRgb = 0x0284C7, accentRgb = 0xF0F9FF,
        )
        canvas.drawRoundRect(
            RectF(m + 8f * scale, m + 8f * scale, w - m - 8f * scale, h - m - 8f * scale), 18f * scale, 18f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ice
                alpha = (95 + 75 * reactive.treble).toInt().coerceIn(75, 200)
                style = Paint.Style.STROKE
                strokeWidth = 1.6f * scale
                pathEffect = DashPathEffect(floatArrayOf(12f * scale, 6f * scale), 0f)
            },
        )

        val footY = h - m - 26f * scale
        ClipRenderPrimitives.drawInlineBranding(canvas, w * 0.5f, footY, w * 0.72f, scale, input, 0xFFF0F9FF.toInt(), ice, typeface, 18f, Paint.Align.CENTER)
        val inner = RectF(m + 14f * scale, m + 16f * scale, w - m - 14f * scale, footY - 20f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner, scale, input, 0xFFF0F9FF.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA, coverShape = ClipCoverShape.ROUNDED_RECT,
            coverFilter = ClipCoverFilter.COLD_BLUE_SAD, coverBorderColor = ice, trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawSnowOrAshFlakes(
                    fg, w, h, scale, timeMs, 0xFFF0F9FF.toInt(), count = 24, windStrength = 1.0f,
                    audioEnergy = reactive.energy, audioTreble = reactive.treble,
                )
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, frostFrame, r, sweepFrac = ((timeMs % 5200L) / 5200f), alpha = 24)
            },
        )
    }
}
