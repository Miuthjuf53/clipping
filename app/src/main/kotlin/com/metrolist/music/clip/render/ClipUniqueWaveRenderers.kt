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

internal object ClipUniqueWaveRenderers {

    fun drawSwissBrutalist(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val margin = 28f * scale
        val headerH = 82f * scale
        val redBandW = (w - margin * 2f) * 0.34f
        val darkBg = ClipRenderPrimitives.isBackgroundDark(input)
        val ink = if (darkBg) 0xFFF8FAFC.toInt() else 0xFF141414.toInt()
        val vermilion = input.effectiveAccentColor

        // Bold Swiss asymmetric color block top-left
        canvas.drawRect(margin, margin, margin + redBandW, margin + headerH, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = vermilion
        })
        // Architectural grid lines
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            strokeWidth = 2.2f * scale
            style = Paint.Style.STROKE
        }
        canvas.drawRect(margin, margin, w - margin, h - margin, gridPaint)
        canvas.drawLine(margin, margin + headerH, w - margin, margin + headerH, gridPaint)
        canvas.drawLine(margin + redBandW, margin, margin + redBandW, margin + headerH, gridPaint)

        // Giant Swiss numeral inside vermilion block
        canvas.drawText(
            "01",
            margin + 18f * scale,
            margin + headerH - 20f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 44f * scale
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
            },
        )

        // Rotating Bauhaus geometric emblem top-right
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val geoCx = w - margin - 42f * scale
        val geoCy = margin + headerH * 0.5f
        val pulse = 1f + 0.08f * sin(timeMs * 0.0028).toFloat() + 0.16f * reactive.beatPulse + 0.08f * reactive.bass
        canvas.drawCircle(geoCx, geoCy, 18f * scale * pulse, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
        })
        canvas.drawCircle(geoCx - 10f * scale, geoCy, 8f * scale * (1f + 0.14f * reactive.energy), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = vermilion
        })

        // Top-right grid cell carries native branding or Bauhaus edition header
        val brandCenterY = margin + headerH * 0.5f
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = margin + redBandW + 18f * scale,
            centerY = brandCenterY,
            maxWidth = w - margin * 2f - redBandW - 86f * scale,
            scale = scale,
            input = input,
            textColor = ink,
            accentColor = vermilion,
            typeface = typeface,
            textSizeSp = 20f,
            align = Paint.Align.LEFT,
            circularLogo = false,
            shadowColor = if (darkBg) 0x88000000.toInt() else null,
        )
        if (!drewBrand) {
            canvas.drawText(
                "INTERNATIONAL TYPOGRAPHIC",
                margin + redBandW + 18f * scale,
                brandCenterY + 7f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ink
                    textSize = 18f * scale
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                },
            )
        }

        // Bottom Swiss metadata footer strip
        val footTop = h - margin - 42f * scale
        canvas.drawLine(margin, footTop, w - margin, footTop, gridPaint)
        canvas.drawText(
            "GRID // 1957",
            margin + 14f * scale,
            footTop + 27f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ink
                alpha = 200
                textSize = 15f * scale
                this.typeface = typeface
            },
        )

        val inner = RectF(margin + 14f * scale, margin + headerH + 12f * scale, w - margin - 14f * scale, footTop - 10f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = ink,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            coverOnRight = true,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = ink,
            trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
            coverTiltYDeg = 0f,
            lyricTextShadowColor = if (darkBg) 0xAA000000.toInt() else null,
        )
    }

    fun drawBotanicalHerbarium(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val margin = 30f * scale
        val darkBg = ClipRenderPrimitives.isBackgroundDark(input)
        val olive = if (darkBg) 0xFFA7F3D0.toInt() else 0xFF3E563C.toInt()
        val ink = if (darkBg) 0xFFF8FAFC.toInt() else 0xFF213321.toInt()

        // Double archival botanical border
        canvas.drawRect(margin, margin, w - margin, h - margin, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = olive
            style = Paint.Style.STROKE
            strokeWidth = 2.6f * scale
        })
        canvas.drawRect(margin + 8f * scale, margin + 8f * scale, w - margin - 8f * scale, h - margin - 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = olive
            alpha = 120
            style = Paint.Style.STROKE
            strokeWidth = 1.2f * scale
        })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Gently swaying pressed botanical stems at bottom corners
        val sway = sin(timeMs * 0.0014).toFloat() * (6f + 5f * reactive.energy) * scale
        drawPressedFernStem(canvas, margin + 22f * scale, h - margin - 18f * scale, -32f, 150f * scale + sway * 0.3f, scale, olive, (82 + 40 * reactive.energy).toInt())
        drawPressedFernStem(canvas, w - margin - 22f * scale, margin + 26f * scale, 148f, 130f * scale - sway * 0.3f, scale, olive, (74 + 36 * reactive.energy).toInt())

        // Museum specimen header plaque
        val hdrY = margin + 32f * scale
        canvas.drawText(
            "HERBARIUM ACOUSTICA  •  SPECIMEN NO. 042",
            w / 2f,
            hdrY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = olive
                textSize = 15f * scale
                letterSpacing = 0.14f
                textAlign = Paint.Align.CENTER
                this.typeface = Typeface.create(typeface, Typeface.ITALIC)
            },
        )
        canvas.drawLine(margin + 46f * scale, hdrY + 14f * scale, w - margin - 46f * scale, hdrY + 14f * scale, Paint().apply {
            color = olive
            alpha = 90
            strokeWidth = 1.2f * scale
        })

        // Footer collector signature stamp
        val footY = h - margin - 34f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas = canvas,
            centerX = w / 2f,
            centerY = footY,
            maxWidth = w * 0.78f,
            scale = scale,
            input = input,
            textColor = ink,
            accentColor = olive,
            typeface = typeface,
            textSizeSp = 21f,
            drawSideRules = true,
            ruleColor = olive,
            shadowColor = if (darkBg) 0x88000000.toInt() else null,
        )
        if (!drewBrand) {
            canvas.drawText(
                "COLLECTED & PRESERVED",
                w / 2f,
                footY + 5f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = olive
                    alpha = 190
                    textSize = 15f * scale
                    letterSpacing = 0.12f
                    textAlign = Paint.Align.CENTER
                    this.typeface = typeface
                },
            )
        }

        val inner = RectF(margin + 22f * scale, hdrY + 26f * scale, w - margin - 22f * scale, footY - 26f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = ink,
            coverShape = ClipCoverShape.ARCH,
            coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = olive,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.NOTEBOOK_HIGHLIGHT,
            foregroundOverlay = { fg ->
                // Drifting pressed-petal spores
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = olive }
                for (i in 0 until 7) {
                    val px = ((i * 197 + (timeMs * 0.018).toInt()) % w.toInt()).toFloat()
                    val py = ((i * 139 + (timeMs * 0.012).toInt()) % h.toInt()).toFloat()
                    p.alpha = (55 + 65 * reactive.treble).toInt().coerceIn(45, 160)
                    fg.drawOval(RectF(px, py, px + 8f * scale, py + 4f * scale), p)
                }
            },
        )
    }

    fun drawRisographDuotone(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val darkBg = ClipRenderPrimitives.isBackgroundDark(input)
        val cobalt = if (darkBg) 0xFF60A5FA.toInt() else 0xFF1D4ED8.toInt()
        val magenta = input.effectiveAccentColor
        val paperInk = if (darkBg) 0xFFF8FAFC.toInt() else 0xFF1E293B.toInt()

        // Coarse Risograph halftone dot band across top & bottom
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cobalt; alpha = 26 }
        val step = 28f * scale
        var y = 18f * scale
        while (y < h) {
            var x = 18f * scale
            while (x < w) {
                if (((x / step).toInt() + (y / step).toInt()) % 2 == 0) {
                    canvas.drawCircle(x, y, 3.0f * scale, dotPaint)
                }
                x += step
            }
            y += step
        }

        // Deliberate misregistered Risograph offset ink plates
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val shift = (sin(timeMs * 0.0022).toFloat() * 4f + 5f + 6f * reactive.beatPulse) * scale
        val frameRectA = RectF(34f * scale - shift, 34f * scale - shift * 0.5f, w - 34f * scale - shift, h - 34f * scale - shift * 0.5f)
        val frameRectB = RectF(34f * scale + shift, 34f * scale + shift * 0.5f, w - 34f * scale + shift, h - 34f * scale + shift * 0.5f)
        canvas.drawRoundRect(frameRectA, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cobalt; alpha = (165 + 65 * reactive.energy).toInt().coerceIn(145, 240); style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })
        canvas.drawRoundRect(frameRectB, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = magenta; alpha = (175 + 65 * reactive.beatPulse).toInt().coerceIn(150, 245); style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })

        // Registration ink bars top-right
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        listOf(cobalt, magenta, 0xFF0F172A.toInt()).forEachIndexed { idx, col ->
            barPaint.color = col
            canvas.drawRect(
                w - 118f * scale + idx * 24f * scale,
                46f * scale,
                w - 98f * scale + idx * 24f * scale,
                60f * scale,
                barPaint,
            )
        }

        val footY = h - 62f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = w / 2f,
            centerY = footY,
            maxWidth = w * 0.78f,
            scale = scale,
            input = input,
            textColor = Color.WHITE,
            accentColor = Color.WHITE,
            typeface = typeface,
            textSizeSp = 21f,
            align = Paint.Align.CENTER,
            pillBgColor = cobalt,
            pillBorderColor = magenta,
            shadowColor = null,
        )
        if (!drewBrand) {
            canvas.drawText(
                "RISO // INK PLATE A+B",
                w / 2f,
                footY + 6f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = cobalt
                    textSize = 16f * scale
                    textAlign = Paint.Align.CENTER
                    this.typeface = typeface
                },
            )
        }

        val inner = RectF(46f * scale, 70f * scale, w - 46f * scale, footY - 34f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = paperInk,
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE,
            coverShape = ClipCoverShape.DIAMOND,
            coverBorderColor = magenta,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            coverRotationDeg = -4f,
            coverTiltYDeg = 6f,
            lyricAlign = Paint.Align.CENTER,
            lyricRotationDeg = -2.2f,
            lyricTextShadowColor = if (darkBg) 0xAA000000.toInt() else null,
        )
    }

    fun drawArtDecoGold(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val gold = 0xFFD4AF37.toInt()
        val brightGold = 0xFFFEF08A.toInt()
        val m = 26f * scale

        // Radiating Art Deco sunburst rays from top center
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val originX = w * 0.5f
        val originY = h * 0.14f
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, originX, originY, min(w, h) * 0.24f, gold,
            peakAlpha = (48 + 44 * reactive.beatPulse).toInt().coerceIn(36, 108),
        )
        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            strokeWidth = (1.6f + 1.0f * reactive.treble) * scale
        }
        val rayLen = maxOf(w, h) * 1.1f
        for (i in -8..8) {
            val band = reactive.band(abs(i))
            val angle = (PI / 2.0) + i * 0.11 + sin(timeMs * 0.0005) * 0.02
            rayPaint.alpha = ((28 - abs(i) * 2).coerceAtLeast(10) + (55 * band + 25 * reactive.beatPulse).toInt()).coerceIn(10, 125)
            canvas.drawLine(
                originX,
                originY,
                originX + (cos(angle) * rayLen).toFloat(),
                originY + (sin(angle) * rayLen).toFloat(),
                rayPaint,
            )
        }

        // Stepped triple Art Deco border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            style = Paint.Style.STROKE
            strokeWidth = 2.4f * scale
        }
        canvas.drawRect(m, m, w - m, h - m, borderPaint)
        canvas.drawRect(m + 8f * scale, m + 8f * scale, w - m - 8f * scale, h - m - 8f * scale, borderPaint.apply { alpha = 150; strokeWidth = 1.2f * scale })
        // Stepped Deco corners
        val cLen = 30f * scale
        val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = brightGold; style = Paint.Style.STROKE; strokeWidth = 2.6f * scale
        }
        listOf(
            Pair(m, m) to Pair(1f, 1f),
            Pair(w - m, m) to Pair(-1f, 1f),
            Pair(m, h - m) to Pair(1f, -1f),
            Pair(w - m, h - m) to Pair(-1f, -1f),
        ).forEach { (pt, dir) ->
            val (px, py) = pt
            val (dx, dy) = dir
            canvas.drawLine(px, py + dy * cLen, px + dx * cLen, py + dy * cLen, cornerPaint)
            canvas.drawLine(px + dx * cLen, py, px + dx * cLen, py + dy * cLen, cornerPaint)
        }

        val footY = h - m - 34f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas = canvas,
            centerX = w / 2f,
            centerY = footY,
            maxWidth = w * 0.78f,
            scale = scale,
            input = input,
            textColor = brightGold,
            accentColor = gold,
            typeface = typeface,
            textSizeSp = 22f,
            drawSideRules = true,
            ruleColor = gold,
            shadowColor = 0xAA000000.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText(
                "✦  GRAND MARQUEE EDITION  ✦",
                w / 2f,
                footY + 6f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = gold
                    textSize = 15f * scale
                    letterSpacing = 0.16f
                    textAlign = Paint.Align.CENTER
                    this.typeface = typeface
                },
            )
        }

        val inner = RectF(m + 22f * scale, m + 22f * scale, w - m - 22f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = brightGold,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            coverShape = ClipCoverShape.DIAMOND,
            coverBorderColor = gold,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricTextShadowColor = 0xCC000000.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawCandleGlowAndEmbers(
                    fg, w, h, scale, timeMs, brightGold, emberCount = 14,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
            },
        )
    }

    fun drawKineticMonoBlock(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val lime = input.effectiveAccentColor
        val bone = 0xFFFAFAFA.toInt()
        val splitY = h * 0.24f

        // Upper stark bright architectural header block
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        canvas.drawRect(0f, 0f, w, splitY, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bone })
        // Audio-reactive acid-lime seam bar
        val pulseW = (w * (0.20f + 0.56f * reactive.intensity + 0.18f * reactive.beatPulse)).coerceIn(w * 0.14f, w * 0.94f)
        canvas.drawRect(0f, splitY - 5f * scale, w, splitY + 3f * scale, Paint().apply { color = 0x33A3E635 })
        canvas.drawRect(0f, splitY - 5f * scale, pulseW, splitY + 3f * scale, Paint().apply { color = lime })

        // Studio crop marks across corners
        val reticlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = lime
            strokeWidth = (2f + 1.2f * reactive.beatPulse) * scale
        }
        val rx = 28f * scale
        val ry = splitY + 26f * scale
        canvas.drawLine(rx - 10f * scale, ry, rx + 10f * scale, ry, reticlePaint)
        canvas.drawLine(rx, ry - 10f * scale, rx, ry + 10f * scale, reticlePaint)

        // Header block carries branding + track metadata cleanly
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = 28f * scale,
            centerY = splitY * 0.5f,
            maxWidth = w * 0.56f,
            scale = scale,
            input = input,
            textColor = 0xFF09090B.toInt(),
            accentColor = 0xFF09090B.toInt(),
            typeface = typeface,
            textSizeSp = 21f,
            align = Paint.Align.LEFT,
            circularLogo = false,
            shadowColor = null,
        )
        if (!drewBrand) {
            canvas.drawText(
                "SYS // MONO_CUT",
                28f * scale,
                splitY * 0.5f + 7f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF09090B.toInt()
                    textSize = 18f * scale
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                },
            )
        }

        // Sliding horizontal index on right of white header block
        canvas.drawText(
            "REC ${(timeMs / 1000L)}S",
            w - 28f * scale,
            splitY * 0.5f + 7f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF52525B.toInt()
                textSize = 15f * scale
                textAlign = Paint.Align.RIGHT
                this.typeface = typeface
            },
        )

        val inner = RectF(28f * scale, splitY + 18f * scale, w - 28f * scale, h - 26f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = bone,
            lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = lime,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            coverTiltYDeg = -6f,
            lyricTextShadowColor = 0xAA000000.toInt(),
        )
    }

    fun drawUkiyoWoodblock(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val darkBg = ClipRenderPrimitives.isBackgroundDark(input)
        val indigo = 0xFF172554.toInt()
        val frameInk = if (darkBg) 0xFF93C5FD.toInt() else indigo
        val midBlue = 0xFF1D4ED8.toInt()
        val vermilion = 0xFFC81E1E.toInt()

        // Rising vermilion sun
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val sunCx = w * 0.78f
        val sunCy = h * 0.24f
        val sunR = min(w, h) * 0.11f * (1f + 0.10f * reactive.bass)
        canvas.drawCircle(sunCx, sunCy, sunR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = vermilion; alpha = (185 + 45 * reactive.energy).toInt().coerceIn(170, 240)
        })

        // Layered stylized woodblock waves gliding smoothly across bottom
        val wavePhase = (timeMs * 0.0012).toFloat()
        for (layer in 0..2) {
            val baseH = h * (0.80f + layer * 0.06f)
            val amp = (16f - layer * 2.5f + 12f * reactive.energy) * scale
            val p = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseH)
                var x = 0f
                while (x <= w + 24f * scale) {
                    val y = baseH + sin(x * 0.012f + wavePhase + layer * 1.4f) * amp
                    lineTo(x, y)
                    x += 20f * scale
                }
                lineTo(w, h)
                close()
            }
            canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (layer % 2 == 0) indigo else midBlue
                alpha = 90 + layer * 45
            })
        }

        // Authentic woodblock framing rule + cinnabar red Hanko seal stamp bottom-right
        val m = 28f * scale
        canvas.drawRect(m, m, w - m, h - m, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frameInk; style = Paint.Style.STROKE; strokeWidth = 2.4f * scale
        })
        val sealSize = 38f * scale
        val sealRect = RectF(w - m - sealSize - 14f * scale, h - m - sealSize - 14f * scale, w - m - 14f * scale, h - m - 14f * scale)
        canvas.drawRoundRect(sealRect, 4f * scale, 4f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = vermilion })
        canvas.drawText(
            "音",
            sealRect.centerX(),
            sealRect.centerY() + 8f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFF8F2E4.toInt()
                textSize = 22f * scale
                textAlign = Paint.Align.CENTER
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
            },
        )

        val footY = h - m - 32f * scale
        ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = m + 18f * scale,
            centerY = footY,
            maxWidth = w * 0.64f,
            scale = scale,
            input = input,
            textColor = 0xFFF8F2E4.toInt(),
            accentColor = 0xFFFCA5A5.toInt(),
            typeface = typeface,
            textSizeSp = 20f,
            align = Paint.Align.LEFT,
            pillBgColor = 0xAA172554.toInt(),
            pillBorderColor = null,
            shadowColor = null,
        )

        val inner = RectF(m + 18f * scale, m + 18f * scale, w - m - 18f * scale, footY - 36f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = if (darkBg) 0xFFF8FAFC.toInt() else indigo,
            coverShape = ClipCoverShape.STAMP,
            coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = frameInk,
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
        )
    }

    fun drawFmBroadcastDeck(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val m = 24f * scale
        val amber = 0xFFFBBF24.toInt()
        val warmCream = 0xFFFEF3C7.toInt()
        val chassis = RectF(m, m, w - m, h - m)

        // Brushed metallic studio deck border
        ClipDepth3dEffects.drawBeveledMetallicFrame(
            canvas, chassis, 18f * scale, scale = scale,
            primaryRgb = 0x334155, accentRgb = 0xE2E8F0,
        )

        // Top amber backlit FM tuning dial strip
        val dialH = 74f * scale
        val dialRect = RectF(m + 18f * scale, m + 16f * scale, w - m - 18f * scale, m + 16f * scale + dialH)
        canvas.drawRoundRect(dialRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(dialRect.left, dialRect.top, dialRect.right, dialRect.bottom,
                intArrayOf(0xFF45230A.toInt(), 0xFF6B380D.toInt(), 0xFF45230A.toInt()), null, Shader.TileMode.CLAMP)
        })
        canvas.drawRoundRect(dialRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = amber; style = Paint.Style.STROKE; strokeWidth = 1.8f * scale
        })

        // Frequency scale ticks & glowing ruby needle
        val freqLabels = listOf("88", "92", "96", "100", "104", "108")
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = warmCream; alpha = 190; textSize = 13f * scale; textAlign = Paint.Align.CENTER; this.typeface = typeface }
        freqLabels.forEachIndexed { idx, lbl ->
            val fx = dialRect.left + 32f * scale + idx * ((dialRect.width() - 64f * scale) / (freqLabels.size - 1))
            canvas.drawLine(fx, dialRect.bottom - 14f * scale, fx, dialRect.bottom - 4f * scale, tickPaint)
            canvas.drawText(lbl, fx, dialRect.bottom - 20f * scale, tickPaint)
        }
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val needleFrac = (0.32f + 0.50f * reactive.mid + 0.10f * sin(timeMs * 0.0009).toFloat()).coerceIn(0.06f, 0.94f)
        val needleX = dialRect.left + 26f * scale + (dialRect.width() - 52f * scale) * needleFrac
        ClipDepth3dEffects.drawFastNeonLine(
            canvas, needleX, dialRect.top + 6f * scale, needleX, dialRect.bottom - 6f * scale,
            0xFFEF4444.toInt(), coreWidth = 3f * scale, glowIntensity = 0.95f,
        )

        // Glowing ON AIR lamp top-left inside dial
        val onAirRect = RectF(dialRect.left + 12f * scale, dialRect.top + 10f * scale, dialRect.left + 106f * scale, dialRect.top + 34f * scale)
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, onAirRect.centerX(), onAirRect.centerY(), 40f * scale, 0xFFEF4444.toInt(),
            peakAlpha = (44 + 54 * reactive.beatPulse).toInt().coerceIn(32, 112),
        )
        canvas.drawRoundRect(onAirRect, 6f * scale, 6f * scale, Paint().apply {
            color = if (reactive.beatPulse > 0.35f) 0xFFEF4444.toInt() else 0xFFDC2626.toInt()
        })
        canvas.drawText("ON AIR", onAirRect.centerX(), onAirRect.centerY() + 5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 13f * scale; textAlign = Paint.Align.CENTER; this.typeface = Typeface.create(typeface, Typeface.BOLD)
        })

        // Swinging analog VU meter in bottom-left
        val footY = h - m - 36f * scale
        val vuRect = RectF(m + 20f * scale, footY - 28f * scale, m + 128f * scale, footY + 20f * scale)
        canvas.drawRoundRect(vuRect, 8f * scale, 8f * scale, Paint().apply { color = 0xFF3E290F.toInt() })
        canvas.drawRoundRect(vuRect, 8f * scale, 8f * scale, Paint().apply { color = amber; style = Paint.Style.STROKE; strokeWidth = 1.5f * scale })
        val vuLevel = (reactive.intensity * 0.72f + reactive.beatPulse * 0.28f).coerceIn(0f, 1f)
        val vuAngle = (-52f + 98f * vuLevel) * (PI / 180.0)
        val vuCx = vuRect.centerX()
        val vuBy = vuRect.bottom - 4f * scale
        val vuLen = 34f * scale
        canvas.drawLine(vuCx, vuBy, vuCx + (sin(vuAngle) * vuLen).toFloat(), vuBy - (cos(vuAngle) * vuLen).toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (vuLevel > 0.78f) 0xFFEF4444.toInt() else 0xFFFB7185.toInt(); strokeWidth = 2.4f * scale
        })

        // Station faceplate branding right of VU meter
        ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = vuRect.right + 16f * scale,
            centerY = footY - 4f * scale,
            maxWidth = w - vuRect.right - m - 32f * scale,
            scale = scale,
            input = input,
            textColor = warmCream,
            accentColor = amber,
            typeface = typeface,
            textSizeSp = 21f,
            align = Paint.Align.LEFT,
            pillBgColor = 0x55000000,
            pillBorderColor = amber,
            shadowColor = null,
        )

        val inner = RectF(m + 20f * scale, dialRect.bottom + 14f * scale, w - m - 20f * scale, vuRect.top - 12f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = warmCream,
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverFilter = ClipCoverFilter.AMBER_PHOSPHOR,
            coverBorderColor = amber,
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            lyricTextShadowColor = 0xAA000000.toInt(),
        )
    }

    fun drawFrostedGlassPrism(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        // Drifting spatial aurora orbs behind frosted card
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val t = timeMs * 0.001f
        val orbs = listOf(
            Triple(w * (0.24f + 0.06f * sin(t)), h * (0.28f + 0.05f * cos(t * 0.8f)), 0xFF38BDF8.toInt() to reactive.treble),
            Triple(w * (0.78f + 0.05f * cos(t * 0.7f)), h * (0.36f + 0.06f * sin(t * 0.9f)), 0xFFA855F7.toInt() to reactive.mid),
            Triple(w * (0.50f + 0.07f * sin(t * 0.6f)), h * (0.78f + 0.04f * cos(t)), 0xFFFB7185.toInt() to reactive.bass),
        )
        orbs.forEach { (ox, oy, pair) ->
            val (col, band) = pair
            val r = min(w, h) * (0.42f + 0.10f * band + 0.05f * reactive.beatPulse)
            val orbA = (0x6E + (0x38 * band).toInt()).coerceIn(0x5A, 0xB8)
            canvas.drawCircle(ox, oy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    ox, oy, r,
                    intArrayOf((col and 0x00FFFFFF) or (orbA shl 24), 0x00000000),
                    floatArrayOf(0.1f, 1f),
                    Shader.TileMode.CLAMP,
                )
            })
        }

        // Translucent frosted glass main pane with 1px specular border
        val m = 28f * scale
        val pane = RectF(m, m, w - m, h - m)
        val paneR = 30f * scale
        canvas.drawRoundRect(pane, paneR, paneR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x26FFFFFF
        })
        canvas.drawRoundRect(pane, paneR, paneR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                pane.left, pane.top, pane.right, pane.bottom,
                intArrayOf(0xAAFFFFFF.toInt(), 0x22FFFFFF, 0x6638BDF8.toInt()),
                null,
                Shader.TileMode.CLAMP,
            )
            style = Paint.Style.STROKE
            strokeWidth = 2f * scale
        })

        val footY = h - m - 36f * scale
        ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = w / 2f,
            centerY = footY,
            maxWidth = w * 0.74f,
            scale = scale,
            input = input,
            textColor = Color.WHITE,
            accentColor = 0xFF7DD3FC.toInt(),
            typeface = typeface,
            textSizeSp = 21f,
            align = Paint.Align.CENTER,
            pillBgColor = 0x28FFFFFF,
            pillBorderColor = 0x66FFFFFF,
            shadowColor = 0x66000000,
        )

        val inner = RectF(m + 20f * scale, m + 20f * scale, w - m - 20f * scale, footY - 30f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.FLOATING_TAPE_INLAY,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.SCENIC_SCRIM,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = 0xAAFFFFFF.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricTextShadowColor = 0x88000000.toInt(),
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(
                    fg,
                    pane,
                    paneR,
                    sweepFrac = ((timeMs % 4800L) / 4800f),
                    alpha = 26,
                )
                ClipDepth3dEffects.drawAnamorphicLensFlare(
                    fg, w * 0.76f, pane.top + 28f * scale, w * (0.24f + 0.12f * reactive.treble), 0xFF38BDF8.toInt(),
                    intensity = (0.38f + 0.52f * reactive.beatPulse).coerceIn(0.28f, 0.98f), scale = scale,
                )
            },
        )
    }

    private fun drawPressedFernStem(
        canvas: Canvas,
        startX: Float,
        startY: Float,
        angleDeg: Float,
        length: Float,
        scale: Float,
        color: Int,
        alpha: Int,
    ) {
        val rad = angleDeg * (PI / 180.0)
        val endX = startX + (cos(rad) * length).toFloat()
        val endY = startY + (sin(rad) * length).toFloat()
        val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = alpha
            strokeWidth = 2f * scale
            style = Paint.Style.STROKE
        }
        canvas.drawLine(startX, startY, endX, endY, stemPaint)
        val leafPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = (alpha * 0.85f).toInt()
        }
        for (i in 1..6) {
            val t = i / 7f
            val bx = startX + (endX - startX) * t
            val by = startY + (endY - startY) * t
            val leafLen = (18f - i * 1.5f) * scale
            val perpRad = rad + PI / 2.6
            val lx = bx + (cos(perpRad) * leafLen).toFloat()
            val ly = by + (sin(perpRad) * leafLen).toFloat()
            canvas.drawLine(bx, by, lx, ly, stemPaint)
            canvas.drawCircle(lx, ly, 3.2f * scale, leafPaint)
        }
    }
}
