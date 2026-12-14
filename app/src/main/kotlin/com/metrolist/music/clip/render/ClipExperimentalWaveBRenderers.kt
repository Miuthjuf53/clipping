package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipExperimentalWaveBRenderers {

    fun drawAnimeMechaHud(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val hexPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFF5500.toInt()
            alpha = (38 + 64 * reactive.energy + 34 * reactive.beatPulse).toInt().coerceIn(32, 145)
            style = Paint.Style.STROKE
            strokeWidth = (1.6f + 0.9f * reactive.beatPulse) * scale
        }
        drawHexagonRing(canvas, w * 0.5f, h * 0.5f, min(w, h) * (0.36f + 0.025f * reactive.bass), hexPaint)
        drawHexagonRing(canvas, w * 0.5f, h * 0.5f, min(w, h) * 0.25f, hexPaint)

        val stripeH = 26f * scale
        drawHazardBar(canvas, 0f, 0f, w, stripeH, scale, 0xFFFF6B00.toInt(), 0xFF141418.toInt())
        drawHazardBar(canvas, 0f, h - stripeH, w, h, scale, 0xFFFF6B00.toInt(), 0xFF141418.toInt())

        val hud = RectF(w * 0.045f, stripeH + 14f * scale, w * 0.955f, h - stripeH - 14f * scale)
        canvas.drawRect(hud, Paint().apply { color = 0xA8090B10.toInt() })
        canvas.drawRect(hud, Paint().apply { color = 0xFFFF6B00.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale })

        val syncRatio = 94.0f + 5.8f * reactive.intensity
        val hdrY = hud.top + 34f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, hud.left + 18f * scale, hdrY, hud.width() * 0.62f, scale, input,
            0xFFFFE4C4.toInt(), 0xFFFF3B30.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT,
            circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("UNIT-01 // COCKPIT HUD", hud.left + 18f * scale, hdrY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFF6B00.toInt(); textSize = 19f * scale; this.typeface = typeface
            })
        }
        canvas.drawText(String.format("SYNC %.1f%%", syncRatio), hud.right - 18f * scale, hdrY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF22C55E.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(hud.left + 18f * scale, hdrY + 26f * scale, hud.right - 18f * scale, hud.bottom - 18f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFF7ED.toInt(),
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK,
            coverOnRight = false, lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.HEXAGON, coverBorderColor = 0xFFFF6B00.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX, coverTiltYDeg = 10f,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, hud, 0f, sweepFrac = 0.22f, alpha = 28)
            },
        )
    }

    fun drawReceiptThermal(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val left = w * 0.095f
        val right = w * 0.905f
        val top = h * 0.045f
        val bottom = h * 0.955f

        val zig = 16f * scale
        val paperPath = Path().apply {
            moveTo(left, top + zig)
            var x = left
            var up = true
            while (x < right) {
                val nx = (x + zig).coerceAtMost(right)
                lineTo(nx, if (up) top else top + zig)
                up = !up
                x = nx
            }
            lineTo(right, bottom - zig)
            x = right
            while (x > left) {
                val nx = (x - zig).coerceAtLeast(left)
                lineTo(nx, if (up) bottom else bottom - zig)
                up = !up
                x = nx
            }
            close()
        }
        canvas.drawPath(paperPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFAF8F2.toInt() })

        val ink = 0xFF18181B.toInt()
        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; textSize = 18f * scale; this.typeface = Typeface.MONOSPACE }

        val hdrY = top + 48f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, (left + right) / 2f, hdrY, (right - left) * 0.88f, scale, input,
            ink, ink, typeface, textSizeSp = 21f, logoFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("METROLIST RECORDS // POS #04", (left + right) / 2f, hdrY + 6f * scale, Paint(inkPaint).apply {
                textAlign = Paint.Align.CENTER; this.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            })
        }
        canvas.drawText("--------------------------------", (left + right) / 2f, hdrY + 28f * scale, Paint(inkPaint).apply {
            textAlign = Paint.Align.CENTER; alpha = 150
        })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val barAreaBottom = bottom - 34f * scale
        val barAreaTop = barAreaBottom - 36f * scale
        val barWTotal = (right - left) * 0.62f
        val barStartX = (left + right) / 2f - barWTotal / 2f
        val seed = input.title.hashCode()
        var bx = barStartX
        var idx = 0
        while (bx < barStartX + barWTotal) {
            val bw = (((seed shr (idx % 16)) and 3) + 1.5f) * 1.8f * scale
            if (idx % 2 == 0) {
                val bandBoost = reactive.band(idx) * 10f * scale
                canvas.drawRect(bx, (barAreaTop - bandBoost).coerceAtLeast(barAreaTop - 12f * scale), (bx + bw).coerceAtMost(barStartX + barWTotal), barAreaBottom, Paint().apply { color = ink })
            }
            bx += bw + 1.8f * scale
            idx++
        }
        // Subtle thermal meter dots at receipt top
        val meterY = hdrY + 34f * scale
        for (i in 0 until 8) {
            val lit = reactive.band(i) > 0.35f
            canvas.drawCircle(
                (left + right) / 2f + (i - 3.5f) * 14f * scale,
                meterY,
                (2.2f + if (lit) 1.4f * reactive.beatPulse else 0f) * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; alpha = if (lit) 215 else 60 },
            )
        }
        canvas.drawText("* THANK YOU FOR LISTENING *", (left + right) / 2f, bottom - 16f * scale, Paint(inkPaint).apply {
            textSize = 13f * scale; textAlign = Paint.Align.CENTER
        })

        val inner = RectF(left + 20f * scale, hdrY + 46f * scale, right - 20f * scale, barAreaTop - 16f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner, scale = scale, input = input, headerColor = ink,
            lyricPresentation = ClipLyricPresentation.VERTICAL_RECEIPT_ITEMS,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverBorderColor = ink,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
        )
    }

    fun drawStainedGlass(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val panes = intArrayOf(
                0xFF991B1B.toInt(), 0xFF1D4ED8.toInt(), 0xFF047857.toInt(),
                0xFFD97706.toInt(), 0xFF6D28D9.toInt(), 0xFF0E7490.toInt(),
            )
            val cols = 4
            val rows = 5
            val cw = w / cols
            val rh = h / rows
            val leadP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF09090B.toInt(); style = Paint.Style.STROKE; strokeWidth = 6f * scale }
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val paneRect = RectF(c * cw, r * rh, (c + 1) * cw, (r + 1) * rh)
                    canvas.drawRect(paneRect, Paint().apply { color = panes[(r * 3 + c) % panes.size] })
                    canvas.drawRect(paneRect, leadP)
                }
            }
        }

        val frame = RectF(w * 0.06f, h * 0.05f, w * 0.94f, h * 0.95f)
        val archH = frame.width() * 0.44f
        val gothicPath = Path().apply {
            moveTo(frame.left, frame.bottom)
            lineTo(frame.left, frame.top + archH)
            arcTo(RectF(frame.left, frame.top, frame.right, frame.top + archH * 2f), 180f, 180f, false)
            lineTo(frame.right, frame.bottom)
            close()
        }
        canvas.drawPath(gothicPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCA0B0A12.toInt() })
        canvas.drawPath(gothicPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFDE047.toInt(); style = Paint.Style.STROKE; strokeWidth = 4.5f * scale
        })

        val footY = frame.bottom - 30f * scale
        ClipRenderPrimitives.drawSignatureBranding(
            canvas, frame.centerX(), footY, frame.width() - 48f * scale, scale, input,
            0xFFFEF9C3.toInt(), 0xFFFDE047.toInt(), typeface, textSizeSp = 22f,
            drawSideRules = true, ruleColor = 0xFFFDE047.toInt(),
        )

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(frame.left + 26f * scale, frame.top + archH * 0.34f, frame.right - 26f * scale, footY - 26f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFEF9C3.toInt(),
            coverShape = ClipCoverShape.ARCH, coverBorderColor = 0xFFFDE047.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA,
            foregroundOverlay = { fg ->
                val shift = (sin(timeMs * 0.0014) * 0.16 + 0.5).toFloat()
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * shift, 0f, w * (shift + 0.15f), h, w * (0.22f + 0.06f * reactive.energy), 0xFFFBEB,
                    peakAlpha = (32 + 34 * reactive.energy + 18 * reactive.beatPulse).toInt().coerceIn(26, 84),
                )
                ClipAtmosphericEffects.drawVolumetricDustMotes(
                    fg, w, h, scale, timeMs, 0xFFFEF08A.toInt(), count = 16,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse,
                )
            },
        )
    }

    fun drawFirewatchTopo(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val contourP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x30FFF7ED
                alpha = (44 + 34 * reactive.energy).toInt().coerceIn(36, 88)
                style = Paint.Style.STROKE
                strokeWidth = 1.8f * scale
            }
            val (cDx, cDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.25f, scale, 8f)
            for (r in 1..6) {
                val loop = Path()
                val baseR = min(w, h) * (0.14f * r)
                for (a in 0..36) {
                    val rad = Math.toRadians((a * 10).toDouble())
                    val disp = (1f + 0.14f * sin(rad * 3 + r).toFloat() + 0.08f * cos(rad * 5).toFloat())
                    val px = w * 0.5f + cDx + cos(rad).toFloat() * baseR * disp
                    val py = h * 0.42f + cDy + sin(rad).toFloat() * baseR * 0.72f * disp
                    if (a == 0) loop.moveTo(px, py) else loop.lineTo(px, py)
                }
                loop.close()
                canvas.drawPath(loop, contourP)
            }

            val ridgeColors = intArrayOf(0xAA7C2D12.toInt(), 0xCC451A03.toInt(), 0xEE1E110A.toInt())
            ridgeColors.forEachIndexed { idx, col ->
                val (rDx, _) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.22f, scale, (idx + 1) * 4f)
                val baseY = h * (0.68f + idx * 0.08f)
                val ridge = Path().apply {
                    moveTo(0f, h); lineTo(0f, baseY)
                    for (xStep in 1..8) {
                        val px = w * (xStep / 8f)
                        val py = baseY - (sin(xStep * 1.4 + idx * 1.9 + rDx * 0.02).toFloat() * 34f * scale)
                        lineTo(px, py)
                    }
                    lineTo(w, h); close()
                }
                canvas.drawPath(ridge, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col })
            }
            ClipDepth3dEffects.drawFastGlowOrb(
                canvas, w * 0.78f, h * 0.71f, 34f * scale, 0xFFFB923C.toInt(),
                peakAlpha = (44 + 44 * reactive.beatPulse).toInt().coerceIn(32, 100),
            )
        }

        val footY = h - 38f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.84f, scale, input,
            0xFFFFF7ED.toInt(), 0xFFFB923C.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFFFDBA74.toInt(), shadowColor = 0xCC1E110A.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("LOOKOUT TOWER // ELEV 2,410M", w / 2f, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFDBA74.toInt(); textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(34f * scale, 34f * scale, w - 34f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFF7ED.toInt(),
            coverShape = ClipCoverShape.ROUNDED_RECT, coverBorderColor = 0xFFFB923C.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.SUBTITLE_WIDESCREEN_CINEMA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            foregroundOverlay = { fg ->
                if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
                    ClipAtmosphericEffects.drawCandleGlowAndEmbers(
                        fg, w, h, scale, timeMs, 0xFFFB923C.toInt(), emberCount = 14,
                        audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                    )
                }
            },
        )
    }

    fun drawGlitchDatamosh(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val smpte = intArrayOf(0xFFE2E8F0.toInt(), 0xFFFACC15.toInt(), 0xFF22D3EE.toInt(), 0xFF4ADE80.toInt(), 0xFFE879F9.toInt(), 0xFFEF4444.toInt(), 0xFF3B82F6.toInt())
        val bw = w / smpte.size
        smpte.forEachIndexed { idx, col ->
            canvas.drawRect(idx * bw, 0f, (idx + 1) * bw, 12f * scale, Paint().apply { color = col })
        }

        val frame = RectF(w * 0.05f, 24f * scale, w * 0.95f, h - 22f * scale)
        canvas.drawRect(frame, Paint().apply { color = 0xAA08080D.toInt() })
        canvas.drawRect(frame, Paint().apply { color = 0xFF00F5FF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale })

        val hdrY = frame.top + 32f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, frame.left + 18f * scale, hdrY, frame.width() * 0.68f, scale, input,
            Color.WHITE, 0xFFFF007F.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("ERR_0x7FFF // DATAMOSH", frame.left + 18f * scale, hdrY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF39FF14.toInt(); textSize = 19f * scale; this.typeface = typeface
            })
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(frame.left + 20f * scale, hdrY + 24f * scale, frame.right - 20f * scale, frame.bottom - 18f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.TERMINAL_LOG_STREAM,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.VHS_CHROMATIC,
            coverShape = ClipCoverShape.ROUNDED_RECT, coverBorderColor = 0xFF00F5FF.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            coverRotationDeg = -5f, coverTiltYDeg = -14f,
            foregroundOverlay = { fg ->
                val tick = (timeMs / 130L).toInt()
                val glitchColors = intArrayOf(0x3CFF007F, 0x3C00F5FF, 0x3C39FF14)
                val glitchCount = 5 + (reactive.beatPulse * 5f).toInt()
                for (i in 0..glitchCount) {
                    val gx = ((i * 211 + tick * 73) % 800) / 1000f * w
                    val gy = ((i * 157 + tick * 41) % 900) / 1000f * h
                    val gw = (60f + (i % 3) * 70f + 50f * reactive.treble) * scale
                    val gh = (8f + (i % 2) * 10f + 6f * reactive.beatPulse) * scale
                    val baseRgb = glitchColors[i % glitchColors.size] and 0x00FFFFFF
                    val alpha = (0x30 + (0x45 * reactive.beatPulse).toInt()).coerceIn(0x28, 0x86)
                    fg.drawRect(gx, gy, (gx + gw).coerceAtMost(w), (gy + gh).coerceAtMost(h), Paint().apply { color = (alpha shl 24) or baseRgb })
                }
            },
        )
    }

    fun drawEtchASketch(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val toy = RectF(w * 0.045f, h * 0.05f, w * 0.955f, h * 0.95f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, toy, 36f * scale, 6f * scale, 10f * scale, 0x55000000)
        canvas.drawRoundRect(toy, 36f * scale, 36f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD91E2A.toInt() })
        canvas.drawRoundRect(toy, 36f * scale, 36f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF99111B.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f * scale
        })

        val screen = RectF(toy.left + 32f * scale, toy.top + 38f * scale, toy.right - 32f * scale, toy.bottom - 88f * scale)
        canvas.drawRoundRect(screen, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(screen.left, screen.top, screen.right, screen.bottom, 0xFFD3D7DC.toInt(), 0xFFB8BEC5.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawRoundRect(screen, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF7D848D.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })

        val etchRect = RectF(screen.left + 12f * scale, screen.top + 12f * scale, screen.right - 12f * scale, screen.bottom - 12f * scale)
        canvas.drawRect(etchRect, Paint().apply { color = 0xFF2E3238.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val knobR = 26f * scale
        val knobY = (screen.bottom + toy.bottom) / 2f
        val leftKx = toy.left + 58f * scale
        val rightKx = toy.right - 58f * scale
        listOf(leftKx to 1f, rightKx to -1.3f).forEachIndexed { idx, (kx, dir) ->
            canvas.drawCircle(kx, knobY, knobR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF8FAFC.toInt() })
            canvas.drawCircle(kx, knobY, knobR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFCBD5E1.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale })
            val boost = if (idx == 0) reactive.bass * 38f else reactive.treble * 42f
            val rad = Math.toRadians(((timeMs / 18f) * dir + boost).toDouble())
            canvas.drawLine(kx, knobY, kx + cos(rad).toFloat() * knobR * 0.75f, knobY + sin(rad).toFloat() * knobR * 0.75f, Paint().apply {
                color = 0xFF94A3B8.toInt(); strokeWidth = 3f * scale
            })
        }

        // Graphite Etch-a-Sketch audio trace near bottom bezel of screen
        val traceY = etchRect.bottom - 16f * scale
        val tracePath = Path()
        for (i in 0..32) {
            val f = i / 32f
            val px = etchRect.left + 16f * scale + (etchRect.width() - 32f * scale) * f
            val amp = (2f + 10f * reactive.band(i)) * sin(f * 18f + timeMs * 0.005f).toFloat() * scale
            if (i == 0) tracePath.moveTo(px, traceY + amp) else tracePath.lineTo(px, traceY + amp)
        }
        canvas.drawPath(tracePath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x661F2329.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale
        })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, toy.centerX(), knobY, rightKx - leftKx - knobR * 2.4f, scale, input,
            0xFFFEF08A.toInt(), 0xFFFEF08A.toInt(), typeface, textSizeSp = 22f,
        )
        if (!drewBrand) {
            canvas.drawText("MAGIC SKETCH", toy.centerX(), knobY + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFEF08A.toInt(); textSize = 22f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD_ITALIC); textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(etchRect.left + 16f * scale, etchRect.top + 14f * scale, etchRect.right - 16f * scale, traceY - 12f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF1F2329.toInt(),
            lyricPresentation = ClipLyricPresentation.HANDWRITTEN_STAGGER_NOTES,
            coverOnRight = true, coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, screen, 16f * scale, sweepFrac = 0.24f, alpha = 30)
            },
        )
    }

    fun drawWatercolorWash(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val drift = sin(timeMs * 0.0014).toFloat() * 14f * scale
        val bloom1R = min(w, h) * (0.36f + 0.08f * reactive.bass)
        val bloom2R = min(w, h) * (0.34f + 0.08f * reactive.mid)
        val bloom3R = min(w, h) * (0.38f + 0.08f * reactive.treble)
        val alphaBoost = (0x38 + (0x2A * reactive.energy).toInt()).coerceIn(0x30, 0x72)
        canvas.drawCircle(w * 0.24f + drift, h * 0.22f, bloom1R, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (alphaBoost shl 24) or 0x00F472B6
        })
        canvas.drawCircle(w * 0.78f - drift, h * 0.30f, bloom2R, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (alphaBoost shl 24) or 0x0038BDF8
        })
        canvas.drawCircle(w * 0.52f, h * 0.78f + drift, bloom3R, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (alphaBoost shl 24) or 0x00FBBF24
        })
        val splatterP = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 8) {
            val sx = w * (0.10f + ((i * 37) % 80) / 100f)
            val sy = h * (0.14f + ((i * 53) % 72) / 100f)
            splatterP.color = (if (i % 2 == 0) 0x00DB2777 else 0x000284C7) or (((0x28 + (0x38 * reactive.band(i)).toInt()) shl 24))
            canvas.drawCircle(sx, sy, (6f + 10f * reactive.band(i)) * scale, splatterP)
        }

        val darkBg = ClipRenderPrimitives.isBackgroundDark(input)
        val footY = h - 38f * scale
        ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.84f, scale, input,
            if (darkBg) 0xFFF8FAFC.toInt() else 0xFF3F2E26.toInt(),
            if (darkBg) 0xFFF472B6.toInt() else 0xFFDB2777.toInt(),
            typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFFD97706.toInt(),
            shadowColor = if (darkBg) 0x88000000.toInt() else null,
        )

        val inner = RectF(34f * scale, 34f * scale, w - 34f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner, scale = scale, input = input,
            headerColor = if (darkBg) 0xFFF8FAFC.toInt() else 0xFF292524.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            coverShape = ClipCoverShape.ARCH, coverBorderColor = 0xFFDB2777.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
            coverRotationDeg = -4f, coverTiltYDeg = -8f,
            lyricTextShadowColor = if (darkBg) 0xAA000000.toInt() else null,
        )
    }

    fun drawCyberHexSwarm(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val r = 42f * scale
        val dx = r * 1.65f
        val dy = r * 1.45f
        val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (2f + 0.8f * reactive.beatPulse) * scale }
        var row = 0
        var cy = 0f
        while (cy < h + r) {
            var cx = if (row % 2 == 0) 0f else dx * 0.5f
            while (cx < w + r) {
                val band = reactive.band(row + (cx / dx).toInt())
                val wave = sin(cx * 0.01 + cy * 0.01 - timeMs * 0.004).toFloat()
                val threshold = 0.42f - 0.30f * reactive.beatPulse - 0.16f * band
                strokeP.color = if (wave > threshold) ((0x48 + (0x54 * band).toInt()) shl 24) or 0x0084CC16 else 0x2422D3EE
                drawHexagonRing(canvas, cx, cy, r * 0.86f, strokeP)
                cx += dx
            }
            cy += dy
            row++
        }
        canvas.drawColor(0x78060B10)

        val hdrY = 44f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, 32f * scale, hdrY, w * 0.72f, scale, input,
            0xFFECFCCB.toInt(), 0xFF84CC16.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
            shadowColor = 0xCC000000.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("HEX SWARM // V4.2", 32f * scale, hdrY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF84CC16.toInt(); textSize = 19f * scale; this.typeface = typeface
            })
        }

        val inner = RectF(30f * scale, hdrY + 26f * scale, w - 30f * scale, h - 26f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFF7FEE7.toInt(),
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON,
            coverOnRight = false, lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.HEXAGON, coverBorderColor = 0xFF84CC16.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX, coverTiltYDeg = 0f,
        )
    }

    fun drawCarDashboardNight(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val roadH = h * 0.24f
        val dashShift = ((timeMs * 0.14f) % (64f * scale))
        val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x26FFFFFF; strokeWidth = 3f * scale }
        var dy = -64f * scale + dashShift
        while (dy < roadH) {
            canvas.drawLine(w * 0.5f, dy, w * 0.5f, (dy + 26f * scale).coerceAtMost(roadH), roadPaint)
            dy += 64f * scale
        }

        val dash = RectF(w * 0.045f, h * 0.055f, w * 0.955f, h * 0.945f)
        canvas.drawRoundRect(dash, 34f * scale, 34f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC080A12.toInt() })
        canvas.drawRoundRect(dash, 34f * scale, 34f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFEF4444.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val gaugeR = 46f * scale
        val gaugeY = dash.bottom - 58f * scale
        val leftGx = dash.left + 72f * scale
        val rightGx = dash.right - 72f * scale
        val rpmArcP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF38BDF8.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f * scale; strokeCap = Paint.Cap.ROUND }
        val redArcP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEF4444.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f * scale; strokeCap = Paint.Cap.ROUND }
        val rpmLevel = (0.38f + 0.48f * reactive.bass + 0.14f * reactive.beatPulse).coerceIn(0.15f, 1.0f)
        val boostLevel = (0.34f + 0.50f * reactive.intensity + 0.14f * reactive.treble).coerceIn(0.15f, 1.0f)
        listOf(leftGx to rpmLevel, rightGx to boostLevel).forEach { (gx, sweepFrac) ->
            val oval = RectF(gx - gaugeR, gaugeY - gaugeR, gx + gaugeR, gaugeY + gaugeR)
            canvas.drawArc(oval, 135f, 270f, false, Paint(rpmArcP).apply { color = 0x33FFFFFF })
            canvas.drawArc(oval, 135f, (240f * sweepFrac).coerceIn(25f, 265f), false, rpmArcP)
            canvas.drawArc(oval, 340f, 65f, false, redArcP)
            val needleA = Math.toRadians(135.0 + 240.0 * sweepFrac)
            canvas.drawLine(gx, gaugeY, gx + cos(needleA).toFloat() * gaugeR * 0.82f, gaugeY + sin(needleA).toFloat() * gaugeR * 0.82f, Paint().apply {
                color = 0xFFFF3B30.toInt(); strokeWidth = 3f * scale; strokeCap = Paint.Cap.ROUND
            })
        }

        val speed = 88 + (92f * reactive.intensity + 16f * reactive.beatPulse).toInt()
        canvas.drawText("D4  $speed KM/H", dash.centerX(), gaugeY - 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF38BDF8.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
        })
        ClipRenderPrimitives.drawInlineBranding(
            canvas, dash.centerX(), gaugeY + 20f * scale, rightGx - leftGx - gaugeR * 2.0f, scale, input,
            0xFFF8FAFC.toInt(), 0xFFEF4444.toInt(), typeface, textSizeSp = 21f,
        )

        val inner = RectF(dash.left + 22f * scale, dash.top + 22f * scale, dash.right - 22f * scale, gaugeY - gaugeR - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFFEF4444.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, dash, 34f * scale, sweepFrac = 0.30f, alpha = 22)
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 70)
            },
        )
    }

    fun drawOrigamiFolded(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (pDx, pDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.3f, scale, 6f)
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val triA = Path().apply { moveTo(0f, 0f); lineTo(w * 0.55f + pDx, 0f); lineTo(0f, h * 0.42f + pDy); close() }
            val triB = Path().apply { moveTo(w, h); lineTo(w * 0.42f - pDx, h); lineTo(w, h * 0.55f - pDy); close() }
            val triC = Path().apply { moveTo(w, 0f); lineTo(w * 0.65f, 0f); lineTo(w, h * (0.30f + 0.04f * reactive.bass)); close() }
            canvas.drawPath(triA, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE6DED0.toInt() })
            canvas.drawPath(triB, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD9CFC0.toInt() })
            canvas.drawPath(triC, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFEA580C.toInt(); alpha = (185 + 65 * reactive.beatPulse).toInt().coerceIn(170, 250)
            })
        }

        val sheet = RectF(w * 0.06f, h * 0.06f, w * 0.94f, h * 0.94f)
        val foldSize = (56f + 8f * reactive.beatPulse) * scale
        val cardPath = Path().apply {
            moveTo(sheet.left, sheet.top)
            lineTo(sheet.right - foldSize, sheet.top)
            lineTo(sheet.right, sheet.top + foldSize)
            lineTo(sheet.right, sheet.bottom)
            lineTo(sheet.left, sheet.bottom)
            close()
        }
        canvas.save()
        canvas.translate(5f * scale, 7f * scale)
        canvas.drawPath(cardPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x2A1C1917 })
        canvas.restore()
        canvas.drawPath(cardPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFCF9F2.toInt() })
        canvas.drawPath(cardPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD6CEC2.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale
        })
        // Diagonal origami valley fold line across paper corner
        canvas.drawLine(sheet.left, sheet.top + sheet.height() * 0.14f, sheet.left + sheet.width() * 0.18f, sheet.top, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x22EA580C; strokeWidth = 1.6f * scale
        })
        val flap = Path().apply {
            moveTo(sheet.right - foldSize, sheet.top)
            lineTo(sheet.right - foldSize, sheet.top + foldSize)
            lineTo(sheet.right, sheet.top + foldSize)
            close()
        }
        canvas.drawPath(flap, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE2DAD0.toInt() })

        val footY = sheet.bottom - 28f * scale
        ClipRenderPrimitives.drawSignatureBranding(
            canvas, sheet.centerX(), footY, sheet.width() - 48f * scale, scale, input,
            0xFF292524.toInt(), 0xFFEA580C.toInt(), typeface, textSizeSp = 22f,
            drawSideRules = true, ruleColor = 0xFFEA580C.toInt(), shadowColor = null,
        )

        val inner = RectF(sheet.left + 22f * scale, sheet.top + 32f * scale, sheet.right - 22f * scale, footY - 26f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF1C1917.toInt(),
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            coverOnRight = true, coverShape = ClipCoverShape.STAMP,
            coverBorderColor = 0xFFEA580C.toInt(), trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            coverRotationDeg = -3f, coverTiltYDeg = 0f,
        )
    }

    private fun drawHazardBar(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float, scale: Float, colA: Int, colB: Int) {
        val save = canvas.save()
        canvas.clipRect(left, top, right, bottom)
        canvas.drawRect(left, top, right, bottom, Paint().apply { color = colB })
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colA }
        val h = bottom - top
        val step = 36f * scale
        var x = left - h
        while (x < right + h) {
            val stripe = Path().apply {
                moveTo(x, bottom); lineTo(x + step * 0.5f, bottom)
                lineTo(x + step * 0.5f + h, top); lineTo(x + h, top); close()
            }
            canvas.drawPath(stripe, p)
            x += step
        }
        canvas.restoreToCount(save)
    }

    private fun drawHexagonRing(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val p = Path()
        for (i in 0 until 6) {
            val rad = Math.toRadians((60 * i - 30).toDouble())
            val x = cx + cos(rad).toFloat() * r
            val y = cy + sin(rad).toFloat() * r
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        canvas.drawPath(p, paint)
    }
}
