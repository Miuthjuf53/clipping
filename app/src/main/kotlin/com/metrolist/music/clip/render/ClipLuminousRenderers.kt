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

internal object ClipLuminousRenderers {

    fun drawPrismCausticGlass(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val cyan = 0xFF22D3EE.toInt()
        val magenta = input.effectiveAccentColor
        val violet = 0xFFA855F7.toInt()
        val t = timeMs * 0.001f
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Diagonal refracted prism caustic dispersion bands
        val prismColors = intArrayOf(cyan, violet, magenta, 0xFF38BDF8.toInt())
        for (i in 0 until 4) {
            val bandEnergy = reactive.band(i * 2)
            val drift = sin(t * 0.7f + i * 1.1f) * (38f + 22f * reactive.energy) * scale
            val x1 = w * (0.12f + i * 0.24f) + drift
            val spreadBoost = 1f + 0.40f * bandEnergy + 0.25f * reactive.beatPulse
            val ray = Path().apply {
                moveTo(x1 - 54f * spreadBoost * scale, 0f)
                lineTo(x1 + 36f * spreadBoost * scale, 0f)
                lineTo(x1 + 190f * spreadBoost * scale, h)
                lineTo(x1 + 76f * scale, h)
                close()
            }
            val rgb = prismColors[i] and 0x00FFFFFF
            val peakA = (0x3A + (0x46 * (bandEnergy * 0.6f + reactive.beatPulse * 0.4f)).toInt()).coerceIn(0x28, 0x8A)
            canvas.drawPath(
                ray,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        x1,
                        0f,
                        x1 + 140f * scale,
                        h,
                        intArrayOf(0x00000000, (peakA shl 24) or rgb, 0x00000000),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP,
                    )
                },
            )
        }

        // Luminous caustic intersection orbs
        for (i in 0 until 6) {
            val ox = w * (0.14f + i * 0.15f) + cos(t * 0.9f + i) * 24f * scale
            val oy = h * (0.22f + (i % 3) * 0.28f) + sin(t * 0.8f + i * 1.5f) * 20f * scale
            val or = (85f + (i % 3) * 35f) * scale * (1f + 0.28f * reactive.bass + 0.16f * reactive.treble)
            val cRgb = prismColors[i % prismColors.size] and 0x00FFFFFF
            val orbA = (0x40 + (0x38 * reactive.energy).toInt()).coerceIn(0x30, 0x84)
            canvas.drawCircle(
                ox,
                oy,
                or,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        ox,
                        oy,
                        or,
                        intArrayOf((orbA shl 24) or cRgb, 0x00000000),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                },
            )
        }

        // Translucent frosted glass outer bezel with chromatic rim highlight
        val m = 24f * scale
        val frame = RectF(m, m, w - m, h - m)
        val r = 26f * scale
        canvas.drawRoundRect(frame, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                frame.left,
                frame.top,
                frame.right,
                frame.bottom,
                intArrayOf(cyan, violet, magenta),
                null,
                Shader.TileMode.CLAMP,
            )
            style = Paint.Style.STROKE
            strokeWidth = (2.6f + 1.5f * reactive.beatPulse) * scale
        })

        // Top chromatic prism pill header
        val hdrY = m + 28f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = w * 0.5f,
            centerY = hdrY,
            maxWidth = w - m * 2f - 40f * scale,
            scale = scale,
            input = input,
            textColor = 0xFFF8FAFC.toInt(),
            accentColor = cyan,
            typeface = typeface,
            textSizeSp = 19f,
            align = Paint.Align.CENTER,
            pillBgColor = 0x33FFFFFF,
            pillBorderColor = cyan,
            shadowColor = 0x99000000.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText(
                "OPTIC PRISM  •  DISPERSION",
                w * 0.5f,
                hdrY + 6f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cyan
                    textSize = 16f * scale
                    letterSpacing = 0.14f
                    textAlign = Paint.Align.CENTER
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                },
            )
        }

        val inner = RectF(m + 18f * scale, hdrY + 26f * scale, w - m - 18f * scale, h - m - 18f * scale)
        val sweep = ((timeMs % 3600L) / 3600f)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON,
            coverOnRight = true,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
            coverShape = ClipCoverShape.DIAMOND,
            coverBorderColor = cyan,
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            coverTiltYDeg = -6f,
            lyricTextShadowColor = 0xCC000000.toInt(),
            foregroundOverlay = { c ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(c, frame, r, sweepFrac = sweep, alpha = 28)
            },
        )
    }

    fun drawVelvetStageSpotlight(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val gold = input.effectiveAccentColor
        val warmCream = 0xFFFFFBEB.toInt()
        val t = timeMs * 0.0011f
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Overhead lighting truss silhouette
        val trussY = 26f * scale
        canvas.drawLine(0f, trussY, w, trussY, Paint().apply {
            color = 0xFF3B1E3D.toInt()
            strokeWidth = 5f * scale
        })
        val fixtureX1 = w * 0.24f
        val fixtureX2 = w * 0.76f
        val beamTarget1 = w * (0.44f + sin(t) * (0.18f + 0.08f * reactive.energy))
        val beamTarget2 = w * (0.56f - sin(t * 0.85f) * (0.18f + 0.08f * reactive.energy))
        val coneSpread = w * (0.28f + 0.09f * reactive.bass + 0.06f * reactive.beatPulse)

        // Sweeping volumetric spotlight cones
        ClipDepth3dEffects.drawLightBeamCone(
            canvas = canvas,
            originX = fixtureX1,
            originY = trussY,
            targetX = beamTarget1,
            targetY = h * 0.96f,
            halfSpreadPx = coneSpread,
            colorRgb = gold,
            peakAlpha = (72 + 54 * reactive.beatPulse + 32 * reactive.energy).toInt().coerceIn(55, 165),
        )
        ClipDepth3dEffects.drawLightBeamCone(
            canvas = canvas,
            originX = fixtureX2,
            originY = trussY,
            targetX = beamTarget2,
            targetY = h * 0.96f,
            halfSpreadPx = coneSpread,
            colorRgb = 0xFFF472B6.toInt(),
            peakAlpha = (52 + 46 * reactive.treble + 28 * reactive.beatPulse).toInt().coerceIn(40, 145),
        )

        // Glowing stage floor reflection pool
        val floorCy = h * 0.92f
        val poolA = (0x55 + (0x45 * reactive.bass).toInt()).coerceIn(0x40, 0xAA)
        canvas.drawOval(
            RectF(w * 0.10f, floorCy - 46f * scale, w * 0.90f, floorCy + 64f * scale),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.5f,
                    floorCy,
                    w * (0.42f + 0.08f * reactive.bass),
                    intArrayOf((gold and 0x00FFFFFF) or (poolA shl 24), 0x00000000),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )

        // Illuminated stage truss lamps
        val lampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
        val lampR = (9f + 4f * reactive.beatPulse) * scale
        ClipDepth3dEffects.drawFastGlowOrb(canvas, fixtureX1, trussY + 4f * scale, lampR * 3.4f, gold, peakAlpha = (70 + 60 * reactive.beatPulse).toInt().coerceIn(55, 150))
        ClipDepth3dEffects.drawFastGlowOrb(canvas, fixtureX2, trussY + 4f * scale, lampR * 3.4f, 0xFFF472B6.toInt(), peakAlpha = (64 + 54 * reactive.treble).toInt().coerceIn(50, 140))
        canvas.drawCircle(fixtureX1, trussY + 4f * scale, lampR, lampPaint)
        canvas.drawCircle(fixtureX2, trussY + 4f * scale, lampR, lampPaint)

        // Floating stage dust motes illuminated inside beams
        ClipAtmosphericEffects.drawCandleGlowAndEmbers(
            canvas = canvas,
            w = w,
            h = h,
            scale = scale,
            timeMs = timeMs,
            warmColor = gold,
            emberCount = 14,
            audioEnergy = reactive.energy,
            audioBeat = reactive.beatPulse,
            audioTreble = reactive.treble,
        )

        val hdrY = trussY + 34f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = w * 0.5f,
            centerY = hdrY,
            maxWidth = w - 72f * scale,
            scale = scale,
            input = input,
            textColor = warmCream,
            accentColor = gold,
            typeface = typeface,
            textSizeSp = 19f,
            align = Paint.Align.CENTER,
            pillBgColor = 0x551F0B24,
            pillBorderColor = gold,
            shadowColor = 0xCC000000.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText(
                "LIVE SPOTLIGHT STAGE",
                w * 0.5f,
                hdrY + 6f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = gold
                    textSize = 17f * scale
                    letterSpacing = 0.16f
                    textAlign = Paint.Align.CENTER
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                },
            )
        }

        val inner = RectF(26f * scale, hdrY + 26f * scale, w - 26f * scale, h - 24f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = warmCream,
            lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricTextShadowColor = 0xE6000000.toInt(),
            foregroundOverlay = { c -> ClipDepth3dEffects.drawCornerVignette(c, w, h, strengthAlpha = 85) },
        )
    }

    fun drawLanternRiverNight(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val lanternAmber = input.effectiveAccentColor
        val warmGold = 0xFFFDE68A.toInt()
        val ivory = 0xFFFEF9EF.toInt()
        val t = timeMs * 0.001f
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Distant stars in upper sky
        ClipAtmosphericEffects.drawTwinklingStars(
            canvas = canvas,
            w = w,
            h = h * 0.56f,
            scale = scale,
            timeMs = timeMs,
            starColor = warmGold,
            count = 28,
            includeShootingStar = false,
            audioEnergy = reactive.energy,
            audioBeat = reactive.beatPulse,
            audioTreble = reactive.treble,
        )

        // Shimmering river water reflection zone at bottom third
        val waterTop = h * 0.62f
        canvas.drawRect(
            0f,
            waterTop,
            w,
            h,
            Paint().apply {
                shader = LinearGradient(
                    0f,
                    waterTop,
                    0f,
                    h,
                    intArrayOf(0x660B1736, 0xCC060A18.toInt()),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawLine(0f, waterTop, w, waterTop, Paint().apply {
            color = warmGold
            alpha = (90 + 65 * reactive.energy).toInt().coerceIn(70, 180)
            strokeWidth = 1.6f * scale
        })

        // Floating glowing paper lanterns + mirrored water reflections
        for (i in 0 until 7) {
            val seed = (i * 53 + 17) % 100
            val band = reactive.band(i)
            val lx = ((i * 0.142f + 0.08f) % 0.86f + 0.07f) * w + sin(t * 0.9f + i * 1.7f) * 14f * scale
            val ly = h * (0.14f + (seed % 4) * 0.10f) + cos(t * 0.7f + i) * 10f * scale - band * 8f * scale
            val lw = (18f + (i % 3) * 6f) * scale * (1f + 0.08f * reactive.energy)
            val lh = lw * 1.32f
            val haloR = lw * (3.1f + 1.1f * reactive.energy + 0.7f * band)
            val haloA = (0x5A + (0x40 * (band * 0.6f + reactive.beatPulse * 0.4f)).toInt()).coerceIn(0x48, 0xAA)

            // Ambient halo around each lantern
            canvas.drawCircle(
                lx,
                ly,
                haloR,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        lx,
                        ly,
                        haloR,
                        intArrayOf((lanternAmber and 0x00FFFFFF) or (haloA shl 24), 0x00000000),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                },
            )
            // Lantern silhouette body
            canvas.drawRoundRect(
                RectF(lx - lw * 0.5f, ly - lh * 0.5f, lx + lw * 0.5f, ly + lh * 0.5f),
                5f * scale,
                5f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = warmGold },
            )
            canvas.drawCircle(lx, ly + lh * 0.18f, lw * (0.24f + 0.06f * band), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
            })

            // Shimmering water reflection streaks below horizon
            val ry = waterTop + (waterTop - ly) * 0.48f
            if (ry < h - 16f * scale) {
                val shimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = lanternAmber
                    strokeCap = Paint.Cap.ROUND
                }
                for (r in 0..3) {
                    val waveW = (lw * (1.2f - r * 0.2f + 0.35f * band)) + sin(t * 2.2f + i + r) * 6f * scale
                    val sy = ry + r * 9f * scale
                    shimPaint.alpha = (115 - r * 24 + (45 * reactive.energy).toInt()).coerceIn(30, 210)
                    shimPaint.strokeWidth = (2.6f + 1.2f * reactive.beatPulse) * scale
                    canvas.drawLine(lx - waveW * 0.5f, sy, lx + waveW * 0.5f, sy, shimPaint)
                }
            }
        }

        // Bottom lantern water vignette brand strip
        val brandY = h - 28f * scale
        ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = w * 0.5f,
            centerY = brandY,
            maxWidth = w - 64f * scale,
            scale = scale,
            input = input,
            textColor = warmGold,
            accentColor = lanternAmber,
            typeface = typeface,
            textSizeSp = 18f,
            align = Paint.Align.CENTER,
            shadowColor = 0xCC000000.toInt(),
        )

        val inner = RectF(26f * scale, 26f * scale, w - 26f * scale, h - 54f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = ivory,
            coverShape = ClipCoverShape.ARCH,
            coverBorderColor = warmGold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
        )
    }

    fun drawMoonlitTidepool(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val silver = 0xFFBAE6FD.toInt()
        val cyan = input.effectiveAccentColor
        val mist = 0xFFF0F9FF.toInt()
        val t = timeMs * 0.001f
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Luminous moon glow top-left
        val moonX = w * 0.16f
        val moonY = h * 0.15f
        val moonR = 30f * scale
        val moonHaloR = moonR * (4.5f + 1.1f * reactive.energy)
        val moonHaloA = (0x52 + (0x38 * reactive.beatPulse).toInt()).coerceIn(0x40, 0x98)
        canvas.drawCircle(
            moonX,
            moonY,
            moonHaloR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    moonX,
                    moonY,
                    moonHaloR,
                    intArrayOf((silver and 0x00FFFFFF) or (moonHaloA shl 24), 0x00000000),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawCircle(moonX, moonY, moonR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF0F9FF.toInt() })
        canvas.drawCircle(
            moonX + moonR * 0.34f,
            moonY - moonR * 0.16f,
            moonR * 0.88f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = input.effectiveBgPrimary },
        )

        // Concentric caustic tidepool ripple rings
        val poolCx = w * 0.5f
        val poolCy = h * 0.72f
        ClipAtmosphericEffects.drawWaterRippleRings(
            canvas, poolCx, poolCy, maxRadius = w * (0.44f + 0.08f * reactive.bass), scale = scale, timeMs = timeMs,
            colorRgb = cyan, ringCount = 5, audioBass = reactive.bass, audioBeat = reactive.beatPulse,
        )

        // Moonlight water column shimmer
        val colPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = silver
            strokeCap = Paint.Cap.ROUND
        }
        for (r in 0 until 12) {
            val sy = h * (0.48f + r * 0.042f)
            val band = reactive.band(r)
            val sw = (42f + (r % 3) * 18f + 22f * band + sin(t * 2f + r) * 12f) * scale
            colPaint.alpha = (40 + (r % 4) * 14 + (55 * band).toInt()).coerceIn(28, 175)
            colPaint.strokeWidth = (2.2f + 0.8f * reactive.mid) * scale
            canvas.drawLine(moonX + 36f * scale - sw * 0.5f, sy, moonX + 36f * scale + sw * 0.5f, sy, colPaint)
        }

        val footY = h - 30f * scale
        ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = w * 0.5f,
            centerY = footY,
            maxWidth = w - 64f * scale,
            scale = scale,
            input = input,
            textColor = silver,
            accentColor = cyan,
            typeface = typeface,
            textSizeSp = 18f,
            align = Paint.Align.CENTER,
            shadowColor = 0xCC000000.toInt(),
        )

        val inner = RectF(26f * scale, 28f * scale, w - 26f * scale, h - 54f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = mist,
            lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            coverShape = ClipCoverShape.CIRCLE,
            coverFilter = ClipCoverFilter.COLD_BLUE_SAD,
            coverBorderColor = silver,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricAlign = Paint.Align.LEFT,
            lyricTextShadowColor = 0xD8000000.toInt(),
        )
    }

    fun drawNeonRainPuddle(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val magenta = 0xFFF43F5E.toInt()
        val cyan = input.effectiveAccentColor
        val t = timeMs * 0.001f
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Wet asphalt reflection street horizon
        val streetY = h * 0.72f
        canvas.drawRect(
            0f,
            streetY,
            w,
            h,
            Paint().apply {
                shader = LinearGradient(
                    0f,
                    streetY,
                    0f,
                    h,
                    intArrayOf(0x880B1226.toInt(), 0xEE04060D.toInt()),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawLine(0f, streetY, w, streetY, Paint().apply {
            color = cyan
            alpha = (130 + 95 * reactive.beatPulse).toInt().coerceIn(110, 245)
            strokeWidth = (2f + 1.4f * reactive.bass) * scale
        })

        // Blurred vertical neon reflections across wet pavement
        val reflSpots = listOf(0.14f to magenta, 0.34f to cyan, 0.62f to magenta, 0.84f to cyan)
        reflSpots.forEachIndexed { idx, (xf, col) ->
            val rx = w * xf
            val band = reactive.band(idx * 2)
            val rw = (42f + 24f * reactive.bass + 16f * band) * scale
            val shimmer = sin(t * 2.4f + idx) * (8f + 10f * reactive.energy) * scale
            val rgb = col and 0x00FFFFFF
            val topA = (0x58 + (0x52 * (band * 0.6f + reactive.beatPulse * 0.4f)).toInt()).coerceIn(0x44, 0xB8)
            canvas.drawRect(
                rx - rw,
                streetY + 4f * scale,
                rx + rw,
                h,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        rx,
                        streetY,
                        rx + shimmer,
                        h,
                        intArrayOf((topA shl 24) or rgb, (0x1C shl 24) or rgb, 0x00000000),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                },
            )
            // Puddle droplet ring
            val rp = ((t * (0.55f + 0.16f * reactive.energy) + idx * 0.25f) % 1f)
            val pr = (12f + rp * (44f + 22f * reactive.beatPulse)) * scale
            canvas.drawOval(
                RectF(rx - pr, streetY + 34f * scale - pr * 0.28f, rx + pr, streetY + 34f * scale + pr * 0.28f),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = col
                    alpha = (((1f - rp) * (165 + 65 * reactive.beatPulse))).toInt().coerceIn(0, 235)
                    style = Paint.Style.STROKE
                    strokeWidth = (1.6f + 0.8f * reactive.treble) * scale
                },
            )
        }

        // Slanted neon rain streaks
        ClipAtmosphericEffects.drawRainStreaksAndDroplets(
            canvas = canvas,
            w = w,
            h = streetY + 20f * scale,
            scale = scale,
            timeMs = timeMs,
            streakColor = cyan,
            count = 32,
            drawGlassBeads = false,
            audioEnergy = reactive.energy,
            audioBeat = reactive.beatPulse,
            audioTreble = reactive.treble,
        )

        val hdrY = 34f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = 32f * scale,
            centerY = hdrY,
            maxWidth = w - 64f * scale,
            scale = scale,
            input = input,
            textColor = 0xFFF8FAFC.toInt(),
            accentColor = magenta,
            typeface = typeface,
            textSizeSp = 19f,
            align = Paint.Align.LEFT,
            pillBgColor = 0x550F172A,
            pillBorderColor = magenta,
            shadowColor = 0xCC000000.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText(
                "MIDNIGHT RAIN  //  DISTRICT 09",
                32f * scale,
                hdrY + 6f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = magenta
                    textSize = 15f * scale
                    letterSpacing = 0.14f
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                },
            )
        }

        val inner = RectF(24f * scale, hdrY + 26f * scale, w - 24f * scale, h - 22f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.VERTICAL_TOKYO_NEON,
            coverOnRight = false,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = magenta,
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            coverTiltYDeg = 5f,
            lyricTextShadowColor = 0xE0000000.toInt(),
        )
    }

    fun drawOpalAuroraPearl(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val mint = 0xFF6EE7B7.toInt()
        val lavender = input.effectiveAccentColor
        val pink = 0xFFF9A8D4.toInt()
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Multi-layered iridescent aurora ribbons
        ClipAtmosphericEffects.drawAuroraWaves(
            canvas = canvas,
            w = w,
            h = h,
            scale = scale,
            timeMs = timeMs,
            colorA = mint,
            colorB = lavender,
            audioEnergy = reactive.energy,
            audioBeat = reactive.beatPulse,
        )

        // Pearlescent soft bokeh globes
        val t = timeMs * 0.0008f
        val orbColors = intArrayOf(mint, lavender, pink)
        for (i in 0 until 5) {
            val ox = w * (0.18f + i * 0.16f) + sin(t + i * 1.4f) * 26f * scale
            val oy = h * (0.28f + (i % 2) * 0.42f) + cos(t * 0.8f + i) * 22f * scale
            val r = (90f + (i % 3) * 32f) * scale * (1f + 0.24f * reactive.energy + 0.12f * reactive.treble)
            val orbA = (0x36 + (0x34 * reactive.band(i)).toInt()).coerceIn(0x28, 0x76)
            val rgb = orbColors[i % orbColors.size] and 0x00FFFFFF
            canvas.drawCircle(
                ox,
                oy,
                r,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        ox,
                        oy,
                        r,
                        intArrayOf((orbA shl 24) or rgb, 0x00000000),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                },
            )
        }

        // Frosted pearl container card with iridescent gradient border
        val m = 24f * scale
        val card = RectF(m, m, w - m, h - m)
        val r = 32f * scale
        canvas.drawRoundRect(card, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x26FFFFFF })
        canvas.drawRoundRect(
            card,
            r,
            r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    card.left,
                    card.top,
                    card.right,
                    card.bottom,
                    intArrayOf(mint, lavender, pink),
                    null,
                    Shader.TileMode.CLAMP,
                )
                style = Paint.Style.STROKE
                strokeWidth = 2.4f * scale
            },
        )

        val hdrY = m + 30f * scale
        ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = w * 0.5f,
            centerY = hdrY,
            maxWidth = card.width() - 44f * scale,
            scale = scale,
            input = input,
            textColor = Color.WHITE,
            accentColor = mint,
            typeface = typeface,
            textSizeSp = 19f,
            align = Paint.Align.CENTER,
            pillBgColor = 0x38FFFFFF,
            pillBorderColor = mint,
            shadowColor = 0x88000000.toInt(),
        )

        val inner = RectF(m + 20f * scale, hdrY + 28f * scale, w - m - 20f * scale, h - m - 20f * scale)
        val sweep = ((timeMs % 4200L) / 4200f)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = mint,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricTextShadowColor = 0xC8000000.toInt(),
            foregroundOverlay = { c ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(c, card, r, sweepFrac = sweep, alpha = 26)
            },
        )
    }

    fun drawSolarHaloCorona(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFFBBF24.toInt()
        val plasma = input.effectiveAccentColor
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val pulse = 1f + 0.05f * sin(timeMs * 0.0024).toFloat() + 0.15f * reactive.bass + 0.08f * reactive.beatPulse

        // Solar corona burst anchored on upper-right edge
        val sunX = w * 0.82f
        val sunY = h * 0.24f
        val coronaR = min(w, h) * 0.52f * pulse
        val coreA = (0x76 + (0x44 * reactive.energy).toInt()).coerceIn(0x60, 0xCC)
        val midA = (0x30 + (0x36 * reactive.beatPulse).toInt()).coerceIn(0x28, 0x7A)
        canvas.drawCircle(
            sunX,
            sunY,
            coronaR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    sunX,
                    sunY,
                    coronaR,
                    intArrayOf(
                        (gold and 0x00FFFFFF) or (coreA shl 24),
                        (plasma and 0x00FFFFFF) or (midA shl 24),
                        0x00000000,
                    ),
                    floatArrayOf(0.08f, 0.52f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )

        // Radiant corona flare rays
        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            strokeWidth = (2f + 1.4f * reactive.treble) * scale
        }
        val rotOffset = timeMs * 0.00025
        for (i in 0 until 20) {
            val band = reactive.band(i)
            val a = i * (PI / 10.0) + rotOffset
            val rIn = 46f * scale
            val rOut = coronaR * (0.78f + (i % 3) * 0.14f + 0.20f * band)
            rayPaint.alpha = (46 + 80 * band + 40 * reactive.beatPulse).toInt().coerceIn(32, 195)
            canvas.drawLine(
                sunX + (cos(a) * rIn).toFloat(),
                sunY + (sin(a) * rIn).toFloat(),
                sunX + (cos(a) * rOut).toFloat(),
                sunY + (sin(a) * rOut).toFloat(),
                rayPaint,
            )
        }

        // Orbiting glowing solar dust ring across canvas
        canvas.save()
        canvas.rotate(-16f, w * 0.5f, h * 0.54f)
        canvas.drawOval(
            RectF(-w * 0.1f, h * 0.42f, w * 1.1f, h * 0.66f),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = gold
                alpha = (85 + 90 * reactive.energy).toInt().coerceIn(65, 200)
                style = Paint.Style.STROKE
                strokeWidth = (2.2f + 1.2f * reactive.beatPulse) * scale
            },
        )
        canvas.restore()

        val footY = h - 30f * scale
        ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = 30f * scale,
            centerY = footY,
            maxWidth = w - 60f * scale,
            scale = scale,
            input = input,
            textColor = gold,
            accentColor = plasma,
            typeface = typeface,
            textSizeSp = 18f,
            align = Paint.Align.LEFT,
            shadowColor = 0xCC000000.toInt(),
        )

        val inner = RectF(26f * scale, 28f * scale, w - 26f * scale, h - 54f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFFFBEB.toInt(),
            lyricPresentation = ClipLyricPresentation.PERSPECTIVE_HORIZON_SCROLL,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
            coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricAlign = Paint.Align.LEFT,
            lyricTextShadowColor = 0xD8000000.toInt(),
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawAnamorphicLensFlare(
                    fg, sunX, sunY, w * (0.36f + 0.16f * reactive.beatPulse), gold,
                    intensity = (0.46f + 0.50f * reactive.beatPulse).coerceIn(0.32f, 1.0f), scale = scale,
                )
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, gold, count = 18,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawAmberLaserGrid(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val amber = input.effectiveAccentColor
        val brightYellow = 0xFFFDE047.toInt()
        val t = timeMs * 0.0014f
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)

        // Precision laser fan emanating from top corners
        val laserPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = amber
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0 until 6) {
            val band = reactive.band(i)
            val angleSpread = (i - 2.5f) * (0.14f + 0.04f * reactive.energy) + sin(t + i * 0.5f) * (0.04f + 0.03f * reactive.beatPulse)
            val targetX = w * 0.5f + angleSpread * w * 0.72f
            laserPaint.alpha = (80 - (i % 2) * 20 + 95 * band + 50 * reactive.beatPulse).toInt().coerceIn(48, 235)
            laserPaint.strokeWidth = (2.2f + 1.8f * band + 1.2f * reactive.treble) * scale
            canvas.drawLine(w * 0.12f, 0f, targetX, h * 0.92f, laserPaint)
            canvas.drawLine(w * 0.88f, 0f, w - targetX, h * 0.92f, laserPaint)
        }

        // Architectural perspective horizon laser grid along bottom
        ClipDepth3dEffects.drawPerspectiveHorizonGrid(
            canvas, w, h, horizonY = h * 0.70f, phase = timeMs * 0.00055f,
            lineColor = amber, accentColor = brightYellow,
            audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
        )

        // Corner laser telemetry brackets
        val m = 22f * scale
        val brk = 26f * scale
        val bPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = brightYellow
            strokeWidth = 2.6f * scale
            style = Paint.Style.STROKE
        }
        canvas.drawLine(m, m + brk, m, m, bPaint)
        canvas.drawLine(m, m, m + brk, m, bPaint)
        canvas.drawLine(w - m - brk, m, w - m, m, bPaint)
        canvas.drawLine(w - m, m, w - m, m + brk, bPaint)

        val hdrY = m + 22f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = w * 0.5f,
            centerY = hdrY,
            maxWidth = w - 120f * scale,
            scale = scale,
            input = input,
            textColor = 0xFFFFFBEB.toInt(),
            accentColor = amber,
            typeface = typeface,
            textSizeSp = 18f,
            align = Paint.Align.CENTER,
            pillBgColor = 0x661C140A,
            pillBorderColor = amber,
            shadowColor = 0xCC000000.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText(
                "VECTOR BEAM  //  08",
                w * 0.5f,
                hdrY + 6f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = brightYellow
                    textSize = 15f * scale
                    letterSpacing = 0.14f
                    textAlign = Paint.Align.CENTER
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                },
            )
        }

        val inner = RectF(26f * scale, hdrY + 24f * scale, w - 26f * scale, h - 26f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFFFFBEB.toInt(),
            coverShape = ClipCoverShape.HEXAGON,
            coverBorderColor = brightYellow,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
        )
    }
}
