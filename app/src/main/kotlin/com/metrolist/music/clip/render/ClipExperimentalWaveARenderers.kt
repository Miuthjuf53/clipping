package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipExperimentalWaveARenderers {

    fun drawKaleidoscopePrism(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val cx = w / 2f
        val cy = h / 2f
        val maxR = min(w, h) * 0.72f
        val rot = (timeMs / 1000f) * 18f

        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            canvas.drawCircle(
                cx, cy, maxR * 1.15f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = SweepGradient(
                        cx, cy,
                        intArrayOf(
                            0xFF4C1D95.toInt(), 0xFFDB2777.toInt(), 0xFF06B6D4.toInt(),
                            0xFFF59E0B.toInt(), 0xFF7C3AED.toInt(), 0xFF4C1D95.toInt(),
                        ),
                        null,
                    )
                }
            )
        }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val petalCount = 12
        val save = canvas.save()
        canvas.rotate(rot, cx, cy)
        val facetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            alpha = (110 + 95 * reactive.treble).toInt().coerceIn(90, 225)
            style = Paint.Style.STROKE
            strokeWidth = (2f + 1.0f * reactive.beatPulse) * scale
        }
        val colors = intArrayOf(0x3CF472B6, 0x3C38BDF8, 0x3CFACC15, 0x3CA78BFA)
        for (i in 0 until petalCount) {
            val band = reactive.band(i)
            val a1 = Math.toRadians((i * 360.0 / petalCount))
            val a2 = Math.toRadians(((i + 1) * 360.0 / petalCount))
            val midA = (a1 + a2) / 2.0
            val rOuter = maxR * (0.74f + 0.10f * sin(timeMs * 0.002 + i).toFloat() + 0.16f * band + 0.08f * reactive.beatPulse)
            val shard = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + cos(a1).toFloat() * rOuter * 0.72f, cy + sin(a1).toFloat() * rOuter * 0.72f)
                lineTo(cx + cos(midA).toFloat() * rOuter, cy + sin(midA).toFloat() * rOuter)
                lineTo(cx + cos(a2).toFloat() * rOuter * 0.72f, cy + sin(a2).toFloat() * rOuter * 0.72f)
                close()
            }
            val a = (0x38 + (0x46 * band).toInt()).coerceIn(0x2A, 0x86)
            facetPaint.color = (a shl 24) or (colors[i % colors.size] and 0x00FFFFFF)
            canvas.drawPath(shard, facetPaint)
            canvas.drawPath(shard, edgePaint)
        }
        canvas.restoreToCount(save)
        canvas.drawColor(0x52090418)

        val footY = h - 38f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, cx, footY, w * 0.84f, scale, input,
            Color.WHITE, 0xFF67E8F9.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFFF472B6.toInt(), shadowColor = 0xCC000000.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("◇ REFRACTION PRISM ◇", cx, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF67E8F9.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(36f * scale, 36f * scale, w - 36f * scale, footY - 30f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFFF472B6.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            coverRotationDeg = 0f, coverTiltYDeg = 0f, lyricAlign = Paint.Align.CENTER,
            lyricTextShadowColor = 0xCC060212.toInt(),
            foregroundOverlay = { fg ->
                val sweep = (sin(timeMs * 0.0014) * 0.5 + 0.5).toFloat()
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * 0.25f, 0f, w * (0.3f + sweep * 0.45f), h, w * 0.28f, 0x67E8F9,
                    peakAlpha = (24 + 34 * reactive.beatPulse + 18 * reactive.energy).toInt().coerceIn(20, 82),
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 75)
            },
        )
    }

    fun drawMatrixMainframe(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        drawMatrixRain(canvas, w, h, scale, timeMs, alphaScale = 0.85f + 0.35f * reactive.energy)
        canvas.drawColor(0x88010A04.toInt())

        val hdrY = 44f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, 28f * scale, hdrY, w * 0.68f, scale, input,
            0xFF86EFAC.toInt(), 0xFF00FF66.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.MONOCHROME_GREEN, circularLogo = false, shadowColor = 0xFF002B11.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("MAINFRAME // NODE_09", 28f * scale, hdrY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF00FF66.toInt(); this.typeface = Typeface.MONOSPACE; textSize = 19f * scale; alpha = 230
            })
        }
        val statusCol = if (reactive.beatPulse > 0.55f) 0xFFD9FFE2.toInt() else 0xFF22C55E.toInt()
        canvas.drawText("SYNC ${(94 + (5 * reactive.energy).toInt())}%", w - 28f * scale, hdrY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = statusCol; this.typeface = Typeface.MONOSPACE; textSize = 18f * scale; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(28f * scale, hdrY + 26f * scale, w - 28f * scale, h - 26f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFD9FFE2.toInt(),
            lyricPresentation = ClipLyricPresentation.TERMINAL_LOG_STREAM,
            coverOnRight = false, lyricSurfaceStyle = ClipLyricSurfaceStyle.MATRIX_PHOSPHOR,
            coverFilter = ClipCoverFilter.MONOCHROME_GREEN, coverShape = ClipCoverShape.HEXAGON,
            coverBorderColor = 0xFF00FF66.toInt(), trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            coverTiltYDeg = 0f,
            foregroundOverlay = { fg ->
                drawMatrixRain(fg, w, h, scale, timeMs + 420L, alphaScale = 0.22f + 0.16f * reactive.treble, sparseStep = 3)
            },
        )
    }

    fun drawThermalInfrared(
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
            val radA = min(w, h) * (0.45f + 0.12f * reactive.bass)
            canvas.drawCircle(
                w * (0.35f + 0.12f * sin(timeMs * 0.0012).toFloat()),
                h * 0.35f, radA,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(w * 0.4f, h * 0.35f, radA, 0xAAFF4500.toInt(), 0x00120438, Shader.TileMode.CLAMP)
                }
            )
            val radB = min(w, h) * (0.38f + 0.10f * reactive.treble)
            canvas.drawCircle(
                w * 0.70f, h * 0.72f, radB,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(w * 0.7f, h * 0.72f, radB, 0x88FF007F.toInt(), 0x00120438, Shader.TileMode.CLAMP)
                }
            )
        }

        val m = 24f * scale
        val barW = 14f * scale
        val barRect = RectF(w - m - barW - 10f * scale, h * 0.25f, w - m - 10f * scale, h * 0.75f)
        canvas.drawRoundRect(barRect, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                barRect.left, barRect.top, barRect.left, barRect.bottom,
                intArrayOf(0xFFFFF799.toInt(), 0xFFFF5E00.toInt(), 0xFF9D0066.toInt(), 0xFF150445.toInt()),
                null, Shader.TileMode.CLAMP
            )
        })
        val tempReadout = String.format("%.1f°C", 34.8f + 5.8f * reactive.energy + 1.8f * reactive.beatPulse)
        canvas.drawText("PEAK $tempReadout", w - m - 12f * scale, m + 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFF799.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        ClipRenderPrimitives.drawInlineBranding(
            canvas, m + 12f * scale, m + 26f * scale, w * 0.58f, scale, input,
            0xFFFFF799.toInt(), 0xFFFF5E00.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.THERMAL_HEAT, shadowColor = 0xCC000000.toInt(),
        )

        val inner = RectF(m + 14f * scale, m + 50f * scale, barRect.left - 14f * scale, h - m - 18f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFF799.toInt(),
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK,
            coverOnRight = true, lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverFilter = ClipCoverFilter.THERMAL_HEAT, coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFFFF5E00.toInt(), trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            foregroundOverlay = { fg ->
                val hudP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x99FFF7AE.toInt(); strokeWidth = 2f * scale; style = Paint.Style.STROKE }
                fg.drawRect(m, m, w - m, h - m, hudP)
                val crossSize = 18f * scale
                fg.drawCircle(w / 2f, h * 0.5f, 36f * scale, Paint(hudP).apply { alpha = 65 })
                fg.drawLine(w / 2f - crossSize, h * 0.5f, w / 2f + crossSize, h * 0.5f, Paint(hudP).apply { alpha = 75 })
                fg.drawLine(w / 2f, h * 0.5f - crossSize, w / 2f, h * 0.5f + crossSize, Paint(hudP).apply { alpha = 75 })
            },
        )
    }

    fun drawPunkZineRansom(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val sheet = RectF(w * 0.055f, h * 0.055f, w * 0.945f, h * 0.945f)
        canvas.drawRect(sheet.left + 10f * scale, sheet.top + 10f * scale, sheet.right + 10f * scale, sheet.bottom + 10f * scale, Paint().apply { color = 0xFF111111.toInt() })

        val save = canvas.save()
        canvas.rotate(-1.1f + (reactive.beatPulse - 0.5f) * 0.8f, sheet.centerX(), sheet.centerY())
        canvas.drawRect(sheet, Paint().apply { color = input.theme.surfaceColor })

        val cutTop = RectF(sheet.left + 46f * scale, sheet.top + 18f * scale, sheet.right - 24f * scale, sheet.top + 66f * scale)
        canvas.drawRect(cutTop, Paint().apply { color = 0xFF111111.toInt() })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, cutTop.centerX(), cutTop.centerY(), cutTop.width() - 24f * scale, scale, input,
            0xFFFFE600.toInt(), 0xFFFF1E56.toInt(), typeface, textSizeSp = 22f,
            logoFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("ZINE // VOL. 01 // NO FUTURE", cutTop.centerX(), cutTop.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFE600.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }
        canvas.restoreToCount(save)

        val inner = RectF(sheet.left + 22f * scale, cutTop.bottom + 18f * scale, sheet.right - 22f * scale, sheet.bottom - 24f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF111111.toInt(),
            lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.RANSOM_CUTOUT,
            coverShape = ClipCoverShape.STAMP, coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST,
            coverBorderColor = 0xFF111111.toInt(), trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            coverRotationDeg = -4f,
            foregroundOverlay = { fg ->
                val inkDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFF1E56.toInt()
                    alpha = (46 + 74 * reactive.beatPulse).toInt().coerceIn(36, 130)
                }
                for (i in 0 until 6) {
                    val sx = sheet.left + (0.12f + i * 0.15f) * sheet.width()
                    val sy = sheet.bottom - (26f + (i % 2) * 14f) * scale
                    fg.drawCircle(sx, sy, (2.5f + 4.5f * reactive.band(i)) * scale, inkDot)
                }
                val tapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xEEFFE600.toInt() }
                fg.save()
                fg.rotate(-22f, sheet.left + 40f * scale, sheet.top + 20f * scale)
                fg.drawRect(sheet.left - 14f * scale, sheet.top + 8f * scale, sheet.left + 96f * scale, sheet.top + 36f * scale, tapePaint)
                fg.restore()
                fg.save()
                fg.rotate(-18f, sheet.right - 40f * scale, sheet.bottom - 20f * scale)
                fg.drawRect(sheet.right - 96f * scale, sheet.bottom - 36f * scale, sheet.right + 14f * scale, sheet.bottom - 8f * scale, tapePaint)
                fg.restore()
            },
        )
    }

    fun drawLiquidChromeY3k(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val phase = timeMs * 0.0018
        val blobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, intArrayOf(0xFFFFFFFF.toInt(), 0xFFA5B4FC.toInt(), 0xFF38BDF8.toInt(), 0xFF1E293B.toInt()), null, Shader.TileMode.MIRROR)
        }
        val b1Scale = 1f + 0.16f * reactive.bass + 0.08f * reactive.beatPulse
        val b1x = w * (0.22f + 0.08f * sin(phase).toFloat())
        val b1y = h * (0.20f + 0.06f * cos(phase * 1.3).toFloat())
        canvas.drawOval(RectF(b1x - 140f * b1Scale * scale, b1y - 84f * b1Scale * scale, b1x + 140f * b1Scale * scale, b1y + 84f * b1Scale * scale), Paint(blobPaint).apply { alpha = 125 })

        val b2Scale = 1f + 0.16f * reactive.treble + 0.08f * reactive.energy
        val b2x = w * (0.78f - 0.08f * cos(phase * 0.9).toFloat())
        val b2y = h * (0.82f - 0.06f * sin(phase * 1.1).toFloat())
        canvas.drawOval(RectF(b2x - 160f * b2Scale * scale, b2y - 94f * b2Scale * scale, b2x + 160f * b2Scale * scale, b2y + 94f * b2Scale * scale), Paint(blobPaint).apply { alpha = 115 })

        drawFourPointStar(canvas, 44f * scale, 44f * scale, (18f + 5f * reactive.treble) * scale, 0xFFE2E8F0.toInt())
        drawFourPointStar(canvas, w - 44f * scale, 44f * scale, (18f + 5f * reactive.treble) * scale, 0xFFE2E8F0.toInt())

        val topY = 46f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, topY, w - 130f * scale, scale, input,
            0xFFF8FAFC.toInt(), 0xFF38BDF8.toInt(), typeface, textSizeSp = 22f,
            drawSideRules = true, ruleColor = 0xFFCBD5E1.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("Y3K // CHROME LIQUID", w / 2f, topY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFE2E8F0.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(34f * scale, topY + 30f * scale, w - 34f * scale, h - 30f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner, scale = scale, input = input, headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.ROUNDED_RECT, coverBorderColor = 0xFFE2E8F0.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            coverRotationDeg = 2f, coverTiltYDeg = -6f, lyricAlign = Paint.Align.CENTER,
            lyricTextShadowColor = 0xAA080B14.toInt(),
            foregroundOverlay = { fg ->
                val sweep = ((timeMs % 4200L) / 4200f)
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, RectF(0f, 0f, w, h), 0f, sweepFrac = sweep, alpha = 28)
                ClipDepth3dEffects.drawAnamorphicLensFlare(
                    fg, w * 0.22f, topY, w * (0.24f + 0.14f * reactive.beatPulse), 0xFF38BDF8.toInt(),
                    intensity = 0.45f + 0.35f * reactive.beatPulse, scale = scale,
                )
            },
        )
    }

    fun drawMangaSpeedPanel(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val page = RectF(w * 0.045f, h * 0.045f, w * 0.955f, h * 0.955f)
        canvas.drawRect(page, Paint().apply { color = 0xFFFAFAFA.toInt() })

        val ink = 0xFF111111.toInt()
        canvas.drawRect(page, Paint().apply { color = ink; style = Paint.Style.STROKE; strokeWidth = 6f * scale })
        val topGutterY = page.top + 60f * scale
        canvas.drawLine(page.left, topGutterY, page.right, topGutterY, Paint().apply { color = ink; strokeWidth = 4.5f * scale })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, page.left + 16f * scale, (page.top + topGutterY) / 2f, page.width() * 0.64f, scale, input,
            ink, 0xFFDC2626.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("SHONEN VOL. 01", page.left + 18f * scale, page.top + 38f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ink; textSize = 20f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
            })
        }
        canvas.drawText("BAM!!", page.right - 20f * scale, page.top + 40f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFDC2626.toInt(); textSize = 24f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val inner = RectF(page.left + 20f * scale, topGutterY + 18f * scale, page.right - 20f * scale, page.bottom - 18f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner, scale = scale, input = input, headerColor = ink,
            lyricPresentation = ClipLyricPresentation.SINGLE_WORD_SMASH,
            coverOnRight = false, lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE,
            coverFilter = ClipCoverFilter.NOIR_HIGH_CONTRAST, coverBorderColor = ink,
            trackInfoStyle = ClipTrackInfoStyle.STAMP_TAG,
            foregroundOverlay = { fg ->
                val speedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF111111.toInt()
                    alpha = (36 + 52 * reactive.beatPulse + 26 * reactive.energy).toInt().coerceIn(28, 120)
                    strokeWidth = (2.4f + 1.2f * reactive.beatPulse) * scale
                }
                val pulse = ((timeMs / 120L) % 4).toInt()
                for (i in 0 until 36) {
                    val rad = Math.toRadians((i * 10 + pulse * 2).toDouble())
                    val innerR = min(w, h) * (0.38f - 0.04f * reactive.beatPulse)
                    val outerR = min(w, h) * 0.72f
                    fg.drawLine(
                        w / 2f + cos(rad).toFloat() * innerR, h / 2f + sin(rad).toFloat() * innerR,
                        w / 2f + cos(rad).toFloat() * outerR, h / 2f + sin(rad).toFloat() * outerR,
                        speedPaint,
                    )
                }
            },
        )
    }

    fun drawBioluminescentAbyss(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val (jDx, jDy) = ClipDepth3dEffects.parallaxOffset(timeMs, reactive.energy, reactive.beatPulse, 0.35f, scale, 8f)
        val jellyX = w * 0.82f + jDx
        val jellyY = h * (0.24f + 0.04f * sin(timeMs * 0.002).toFloat()) + jDy
        val bellR = (42f + 6f * reactive.bass) * scale
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, jellyX, jellyY - 6f * scale, bellR * 1.9f, 0xFF00F5D4.toInt(),
            peakAlpha = (46 + 44 * reactive.energy).toInt().coerceIn(32, 108),
        )
        canvas.drawArc(RectF(jellyX - bellR, jellyY - 34f * scale, jellyX + bellR, jellyY + 26f * scale), 180f, 180f, true, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ((0x3A + (0x36 * reactive.energy).toInt()) shl 24) or 0x0000F5D4
        })
        val tendrilP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x66A855F7; style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        }
        for (t in -2..2) {
            val tx = jellyX + t * 13f * scale
            canvas.drawLine(tx, jellyY, tx + sin(timeMs * 0.003 + t).toFloat() * (8f + 5f * reactive.treble) * scale, jellyY + (46f + 10f * reactive.band(t + 2)) * scale, tendrilP)
        }

        val footY = h - 38f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, 34f * scale, footY, w * 0.65f, scale, input,
            0xFFCCFBF1.toInt(), 0xFF00F5D4.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
            shadowColor = 0xCC010A14.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("DEPTH 4,200M // SONAR", 34f * scale, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF2DD4BF.toInt(); textSize = 18f * scale; this.typeface = typeface
            })
        }
        canvas.drawText("O2 98%", w - 34f * scale, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA855F7.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(34f * scale, 34f * scale, w - 34f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFE6FFFA.toInt(),
            lyricPresentation = ClipLyricPresentation.POETIC_DRIFT_STANZA,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFF00F5D4.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL, lyricTextShadowColor = 0xCC010812.toInt(),
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawWaterRippleRings(
                    fg, jellyX, jellyY + 28f * scale, maxRadius = 48f * scale, scale = scale, timeMs = timeMs,
                    colorRgb = 0xFF00F5D4.toInt(), ringCount = 2, audioBass = reactive.bass, audioBeat = reactive.beatPulse,
                )
                val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                for (i in 0 until 14) {
                    val seed = i * 97
                    val ox = ((seed * 13) % 1000) / 1000f * w + sin(timeMs * 0.0015 + i).toFloat() * 18f * scale
                    val oy = (h - ((timeMs * 0.04f + seed * 3) % (h + 80f * scale)))
                    val r = (4f + (i % 4) * 3.5f + 2.5f * reactive.band(i)) * scale
                    val haloA = (0x36 + (0x36 * reactive.beatPulse).toInt()).coerceIn(0x28, 0x76)
                    orbPaint.color = (haloA shl 24) or (if (i % 3 == 0) 0x00A855F7 else 0x0000F5D4)
                    fg.drawCircle(ox, oy, r * 2.1f, orbPaint)
                    orbPaint.color = if (i % 3 == 0) 0xAAE9D5FF.toInt() else 0xAA99F6E4.toInt()
                    fg.drawCircle(ox, oy, r * 0.60f, orbPaint)
                }
            },
        )
    }

    fun drawSolarEclipse(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val cx = w * 0.5f
        val cy = h * 0.30f
        val discR = min(w, h) * 0.19f
        val coronaR = discR * (2.15f + 0.35f * reactive.bass + 0.22f * reactive.beatPulse)

        canvas.drawCircle(
            cx, cy, coronaR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx, cy, coronaR,
                    intArrayOf(0xFFFFFBEB.toInt(), 0xCCF59E0B.toInt(), 0x55EA580C.toInt(), 0x00000000),
                    floatArrayOf(0.45f, 0.55f, 0.72f, 1f), Shader.TileMode.CLAMP
                )
            }
        )
        canvas.drawCircle(cx, cy, discR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF050508.toInt() })

        val footY = h - 38f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w * 0.84f, scale, input,
            0xFFFEF3C7.toInt(), 0xFFF59E0B.toInt(), typeface, textSizeSp = 23f,
            drawSideRules = true, ruleColor = 0xFFF59E0B.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("TOTALITY // CORONA OBSERVATORY", w / 2f, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFCD34D.toInt(); textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(36f * scale, 36f * scale, w - 36f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFFBEB.toInt(),
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFFF59E0B.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA,
            coverTiltXDeg = 8f,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawTwinklingStars(
                    fg, w, h, scale, timeMs, 0xFFFEF3C7.toInt(), count = 24, includeShootingStar = false,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
                val glintA = Math.toRadians(-35.0 + 6.0 * sin(timeMs * 0.001))
                drawFourPointStar(fg, cx + cos(glintA).toFloat() * discR, cy + sin(glintA).toFloat() * discR, (24f + 10f * reactive.treble) * scale, 0xFFFFFBEB.toInt())
            },
        )
    }

    fun drawSynthOscilloscope(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val rack = RectF(w * 0.045f, h * 0.05f, w * 0.955f, h * 0.95f)
        canvas.drawRoundRect(rack, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(rack.left, rack.top, rack.right, rack.bottom, 0xFF1A1D24.toInt(), 0xFF0E1015.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawRoundRect(rack, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF475569.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })

        val boltP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF94A3B8.toInt() }
        listOf(
            rack.left + 18f * scale to rack.top + 18f * scale,
            rack.right - 18f * scale to rack.top + 18f * scale,
            rack.left + 18f * scale to rack.bottom - 18f * scale,
            rack.right - 18f * scale to rack.bottom - 18f * scale,
        ).forEach { (bx, by) -> canvas.drawCircle(bx, by, 6f * scale, boltP) }

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val scope = RectF(rack.left + 26f * scale, rack.top + 32f * scale, rack.right - 26f * scale, rack.top + 110f * scale)
        canvas.drawRoundRect(scope, 8f * scale, 8f * scale, Paint().apply { color = 0xFF06140E.toInt() })
        canvas.drawRoundRect(scope, 8f * scale, 8f * scale, Paint().apply { color = 0xFF10B981.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale })
        val waveA = Path()
        val waveB = Path()
        for (i in 0..48) {
            val t = i / 48f
            val band = reactive.band(i)
            val ampA = (10f + 22f * reactive.bass + 10f * band) * scale
            val ampB = (7f + 16f * reactive.treble + 8f * band) * scale
            val x = scope.left + 10f * scale + (scope.width() - 20f * scale) * t
            val y1 = scope.centerY() + sin(t * 12.0 + timeMs * 0.008).toFloat() * ampA
            val y2 = scope.centerY() + cos(t * 18.0 - timeMs * 0.011).toFloat() * ampB
            if (i == 0) { waveA.moveTo(x, y1); waveB.moveTo(x, y2) } else { waveA.lineTo(x, y1); waveB.lineTo(x, y2) }
        }
        canvas.drawPath(waveB, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x9938BDF8.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * scale })
        ClipDepth3dEffects.drawFastNeonPath(
            canvas, waveA, 0xFF34D399.toInt(),
            coreWidth = (2.8f + 1.0f * reactive.beatPulse) * scale,
            glowIntensity = (0.72f + 0.54f * reactive.energy).coerceIn(0.55f, 1.35f),
        )

        val jackY = rack.bottom - 34f * scale
        canvas.drawCircle(rack.left + 44f * scale, jackY, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEAB308.toInt() })
        canvas.drawCircle(rack.right - 44f * scale, jackY, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEC4899.toInt() })
        val cablePath = Path().apply {
            moveTo(rack.left + 44f * scale, jackY)
            quadTo(rack.centerX(), rack.bottom + 8f * scale, rack.right - 44f * scale, jackY)
        }
        canvas.drawPath(cablePath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x88EC4899.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f * scale; strokeCap = Paint.Cap.ROUND
        })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, rack.centerX(), jackY, rack.width() - 140f * scale, scale, input,
            0xFFE2E8F0.toInt(), 0xFF34D399.toInt(), typeface, textSizeSp = 21f,
            pillBgColor = 0xCC1E293B.toInt(), pillBorderColor = 0xFF34D399.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("VCO-1 // EURORACK SYNTH", rack.centerX(), jackY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF94A3B8.toInt(); textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        val inner = RectF(rack.left + 22f * scale, scope.bottom + 14f * scale, rack.right - 22f * scale, jackY - 26f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFECFDF5.toInt(),
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK,
            coverOnRight = true, lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.CIRCLE, coverBorderColor = 0xFF34D399.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX, coverTiltYDeg = 10f,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, scope, 8f * scale, sweepFrac = 0.28f, alpha = 34)
            },
        )
    }

    fun drawTarotMystic(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val card = RectF(w * 0.065f, h * 0.05f, w * 0.935f, h * 0.95f)
        val gold = 0xFFEAB308.toInt()
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, card, 24f * scale, 6f * scale, 8f * scale, 0x66000000)
        canvas.drawRoundRect(card, 24f * scale, 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E0B22.toInt() })
        canvas.drawRoundRect(card, 24f * scale, 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold; style = Paint.Style.STROKE; strokeWidth = 3.5f * scale
        })
        val innerBorder = RectF(card.left + 12f * scale, card.top + 12f * scale, card.right - 12f * scale, card.bottom - 12f * scale)
        canvas.drawRoundRect(innerBorder, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x88EAB308.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale
        })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val save = canvas.save()
        canvas.rotate((timeMs / 1000f) * 8f, card.centerX(), card.centerY())
        val geoR = min(card.width(), card.height()) * (0.28f + 0.025f * reactive.bass)
        val geoAlpha = (0x24 + (0x2E * reactive.energy).toInt()).coerceIn(0x20, 0x62)
        val geoP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (geoAlpha shl 24) or 0x00EAB308; style = Paint.Style.STROKE; strokeWidth = 1.8f * scale
        }
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas, card.centerX(), card.centerY(), geoR * 1.25f, gold,
            peakAlpha = (22 + 34 * reactive.beatPulse).toInt().coerceIn(18, 72),
        )
        canvas.drawCircle(card.centerX(), card.centerY(), geoR, geoP)
        canvas.drawCircle(card.centerX(), card.centerY(), geoR * 0.72f, geoP)
        drawFourPointStar(canvas, card.centerX(), card.centerY(), geoR * 0.95f, ((geoAlpha / 2) shl 24) or 0x00EAB308)
        canvas.restoreToCount(save)

        canvas.drawText("☾  XXI • THE MELODY  ☽", card.centerX(), innerBorder.top + 32f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold; textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
        })

        val footY = innerBorder.bottom - 26f * scale
        ClipRenderPrimitives.drawSignatureBranding(
            canvas, card.centerX(), footY, innerBorder.width() - 36f * scale, scale, input,
            0xFFFEF3C7.toInt(), gold, typeface, textSizeSp = 22f, drawSideRules = true, ruleColor = gold,
        )

        val inner = RectF(innerBorder.left + 20f * scale, innerBorder.top + 48f * scale, innerBorder.right - 20f * scale, footY - 24f * scale)
        return ClipLayoutTemplates.cinemaLowerSubtitlesLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFEF3C7.toInt(),
            coverShape = ClipCoverShape.ARCH, coverFilter = ClipCoverFilter.SEPIA_WARM,
            coverBorderColor = gold, trackInfoStyle = ClipTrackInfoStyle.NEWS_BYLINE,
            lyricPresentation = ClipLyricPresentation.EDITORIAL_PULL_QUOTE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW,
            foregroundOverlay = { fg ->
                ClipAtmosphericEffects.drawTwinklingStars(
                    fg, w, h, scale, timeMs, 0xFFFEF3C7.toInt(), count = 18, includeShootingStar = false,
                    audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 70)
            },
        )
    }

    private fun drawMatrixRain(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        alphaScale: Float,
        sparseStep: Int = 1,
    ) {
        val chars = listOf("0", "1", "A", "F", "X", "9", "3", "Z", "E", "7", "λ", "Ω")
        val cols = 22
        val colW = w / cols
        val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.MONOSPACE; textSize = 19f * scale
        }
        var c = 0
        while (c < cols) {
            val speed = 0.08f + (c % 5) * 0.032f
            val headY = ((timeMs * speed + c * 137f) % (h + 220f * scale)) - 40f * scale
            for (trail in 0..8) {
                val ty = headY - trail * 22f * scale
                if (ty < 0f || ty > h) continue
                rainPaint.color = if (trail == 0) 0xFFD9FFE2.toInt() else 0xFF00FF66.toInt()
                rainPaint.alpha = ((220 - trail * 24) * alphaScale).toInt().coerceIn(12, 230)
                val glyph = chars[(c * 7 + trail + (timeMs / 140L).toInt()) % chars.size]
                canvas.drawText(glyph, c * colW + 4f * scale, ty, rainPaint)
            }
            c += sparseStep
        }
    }

    private fun drawFourPointStar(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val p = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.22f, cy - r * 0.22f)
            lineTo(cx + r, cy)
            lineTo(cx + r * 0.22f, cy + r * 0.22f)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.22f, cy + r * 0.22f)
            lineTo(cx - r, cy)
            lineTo(cx - r * 0.22f, cy - r * 0.22f)
            close()
        }
        canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }
}
