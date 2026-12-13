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

internal object ClipNeonWorldRenderers {

    fun drawNeonSynthwave(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val horizonY = h * 0.62f
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            ClipAtmosphericEffects.drawTwinklingStars(
                canvas, w, horizonY * 0.85f, scale, timeMs, 0xFFE2E8F0.toInt(),
                count = 28, includeShootingStar = false,
                audioEnergy = reactive.energy, audioBeat = reactive.beatPulse, audioTreble = reactive.treble,
            )
            val sunR = min(w, h) * 0.24f * (1f + 0.08f * reactive.bass + 0.04f * reactive.beatPulse)
            val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    w / 2f, horizonY - sunR, w / 2f, horizonY + sunR * 0.2f,
                    0xFFFFE600.toInt(), 0xFFFF2A9D.toInt(), Shader.TileMode.CLAMP,
                )
            }
            canvas.save()
            canvas.clipRect(0f, 0f, w, horizonY)
            canvas.drawCircle(w / 2f, horizonY - sunR * 0.16f, sunR, sunPaint)
            val cutPaint = Paint().apply { color = input.effectiveBgPrimary }
            for (i in 1..6) {
                val cy = horizonY - sunR * (0.10f * i)
                canvas.drawRect(w / 2f - sunR, cy, w / 2f + sunR, cy + (3.2f * i) * scale, cutPaint)
            }
            canvas.restore()

            val mtnPath = Path().apply {
                moveTo(0f, horizonY)
                lineTo(w * 0.14f, horizonY - 64f * scale)
                lineTo(w * 0.28f, horizonY - 22f * scale)
                lineTo(w * 0.44f, horizonY - 52f * scale)
                lineTo(w * 0.56f, horizonY)
                lineTo(w * 0.72f, horizonY - 76f * scale)
                lineTo(w * 0.88f, horizonY - 30f * scale)
                lineTo(w, horizonY)
                close()
            }
            canvas.drawPath(mtnPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC0D0522.toInt() })
            canvas.drawPath(mtnPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF00F5FF.toInt(); style = Paint.Style.STROKE; strokeWidth = (2f + 1.2f * reactive.treble) * scale
            })

            val gridAlpha = (0xA4 + (0x50 * reactive.energy).toInt()).coerceIn(0x88, 0xFF)
            val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (gridAlpha shl 24) or 0x00FF2A9D; strokeWidth = (2.4f + 1.1f * reactive.bass) * scale
            }
            canvas.drawLine(0f, horizonY, w, horizonY, gridPaint)
            val scroll = ((timeMs % 1200L) / 1200f)
            for (i in 0..8) {
                val t = ((i + scroll) / 9f)
                val y = horizonY + (h - horizonY) * (t * t)
                canvas.drawLine(0f, y, w, y, gridPaint)
            }
            for (i in -6..6) {
                canvas.drawLine(w / 2f + i * (w * 0.06f), horizonY, w / 2f + i * (w * 0.28f), h, gridPaint)
            }
        }

        val pad = 34f * scale
        val neonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00F5FF.toInt(); strokeWidth = (2.5f + 1.2f * reactive.beatPulse) * scale
            setShadowLayer((12f + 10f * reactive.beatPulse) * scale, 0f, 0f, 0xFF00F5FF.toInt())
        }
        canvas.drawLine(pad, pad, w - pad, pad, neonPaint)

        val footY = h - pad - 14f * scale
        val drewBrand = ClipRenderPrimitives.drawSignatureBranding(
            canvas, w / 2f, footY, w - pad * 2f, scale, input,
            Color.WHITE, 0xFFFF2A9D.toInt(), typeface, textSizeSp = 24f, drawSideRules = true,
            ruleColor = 0xFF00F5FF.toInt(), shadowColor = 0xDD000000.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText(input.theme.headerBadgeText, w / 2f, footY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF00F5FF.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
                setShadowLayer(10f * scale, 0f, 0f, 0xFF00F5FF.toInt())
            })
        }

        val inner = RectF(pad + 10f * scale, pad + 22f * scale, w - pad - 10f * scale, footY - 28f * scale)
        return ClipLayoutTemplates.topRightFloatingCoverLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.PERSPECTIVE_HORIZON_SCROLL,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.DIAMOND,
            coverBorderColor = 0xFF00F5FF.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
            coverRotationDeg = 0f,
            coverTiltYDeg = -14f,
            lyricAlign = Paint.Align.CENTER,
            lyricTextShadowColor = 0xCC060214.toInt(),
            foregroundOverlay = { fg ->
                val laserSweep = (sin(timeMs * 0.0018) * 0.5 + 0.5).toFloat()
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * 0.5f, horizonY, w * (0.25f + laserSweep * 0.5f), 0f,
                    w * (0.24f + 0.08f * reactive.bass), 0x00F5FF,
                    peakAlpha = (24 + 44 * reactive.beatPulse + 24 * reactive.energy).toInt().coerceIn(20, 96),
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 75)
            },
        )
    }

    fun drawVaporwave(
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
            val horizonY = h * 0.68f
            val gridA = (0x78 + (0x54 * reactive.energy).toInt()).coerceIn(0x60, 0xD8)
            val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = (gridA shl 24) or 0x00FFFFFF; strokeWidth = (2.2f + 0.8f * reactive.bass) * scale }
            canvas.drawRect(0f, horizonY, w, h, Paint().apply { color = 0x66190934 })
            val scroll = ((timeMs % 1600L) / 1600f)
            for (i in 0..7) {
                val t = (i + scroll) / 8f
                val y = horizonY + (h - horizonY) * (t * t)
                canvas.drawLine(0f, y, w, y, gridPaint)
            }
            for (i in -6..6) {
                canvas.drawLine(w / 2f + i * w * 0.05f, horizonY, w / 2f + i * w * 0.25f, h, gridPaint)
            }
            val orbR = 54f * scale * (1f + 0.14f * reactive.bass + 0.06f * reactive.beatPulse)
            val orbY = h * 0.14f + sin(timeMs * 0.002).toFloat() * 10f * scale - reactive.energy * 6f * scale
            canvas.drawCircle(w * 0.84f, orbY, orbR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(w * 0.8f, orbY - orbR, w * 0.9f, orbY + orbR, 0xFF00F5D4.toInt(), 0xFFFF6EC7.toInt(), Shader.TileMode.CLAMP)
            })
        }

        val win = RectF(w * 0.055f, h * 0.065f, w * 0.945f, h * 0.935f)
        ClipDepth3dEffects.drawLayeredDropShadow(canvas, win, 4f * scale, 8f * scale, 10f * scale, 0x66000000)
        canvas.drawRect(win, Paint().apply { color = 0xE6D8D0E4.toInt() })
        canvas.drawRect(win, Paint().apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 3f * scale })

        val barH = 48f * scale
        canvas.drawRect(win.left + 4f * scale, win.top + 4f * scale, win.right - 4f * scale, win.top + barH, Paint().apply {
            shader = LinearGradient(win.left, win.top, win.right, win.top, 0xFF7B2CBF.toInt(), 0xFF00BBF9.toInt(), Shader.TileMode.CLAMP)
        })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, win.left + 16f * scale, win.top + barH / 2f + 2f * scale, win.width() - 72f * scale,
            scale, input, Color.WHITE, 0xFFFFE600.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("DREAMWARE_95.EXE", win.left + 16f * scale, win.top + barH / 2f + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = 19f * scale; this.typeface = typeface
            })
        }
        // Classic retro OS minimize/maximize/close squares on right
        for (b in 0..2) {
            val bx = win.right - (3 - b) * 26f * scale - 10f * scale
            val bRect = RectF(bx, win.top + 12f * scale, bx + 20f * scale, win.top + 34f * scale)
            canvas.drawRect(bRect, Paint().apply { color = 0xFFE2E8F0.toInt() })
            canvas.drawRect(bRect, Paint().apply { color = 0xFF1F1235.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.6f * scale })
        }

        val inner = RectF(win.left + 20f * scale, win.top + barH + 16f * scale, win.right - 20f * scale, win.bottom - 18f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF1F1235.toInt(),
            lyricPresentation = ClipLyricPresentation.DIAGONAL_KINETIC_RIBBON,
            coverOnRight = true,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.VHS_CHROMATIC,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = 0xFF00BBF9.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            coverTiltYDeg = 16f,
            coverRotationDeg = 3f,
            foregroundOverlay = { fg ->
                val sweep = ((timeMs % 4800L) / 4800f)
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, win, 4f * scale, sweepFrac = sweep, alpha = 34)
            },
        )
    }

    fun drawNeonBarSign(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val mortar = Paint().apply { color = 0x2A000000; strokeWidth = 2f * scale }
            val brickH = 44f * scale
            val brickW = 92f * scale
            var by = 0f
            var row = 0
            while (by < h) {
                canvas.drawLine(0f, by, w, by, mortar)
                var bx = if (row % 2 == 0) 0f else brickW / 2f
                while (bx < w) {
                    canvas.drawLine(bx, by, bx, by + brickH, mortar)
                    bx += brickW
                }
                by += brickH
                row++
            }
        }

        val chainP = Paint().apply { color = 0xFF52525B.toInt(); strokeWidth = 4f * scale }
        val sign = RectF(w * 0.06f, h * 0.085f, w * 0.94f, h * 0.92f)
        canvas.drawLine(sign.left + 80f * scale, 0f, sign.left + 80f * scale, sign.top, chainP)
        canvas.drawLine(sign.right - 80f * scale, 0f, sign.right - 80f * scale, sign.top, chainP)

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val pulse = (0.80f + 0.08f * sin(timeMs * 0.005).toFloat() + 0.22f * reactive.beatPulse + 0.10f * reactive.energy).coerceIn(0.65f, 1.15f)
        canvas.drawRoundRect(sign, 30f * scale, 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFF2E93.toInt(); alpha = (210 * pulse).toInt().coerceIn(135, 255); style = Paint.Style.STROKE; strokeWidth = (5f + 1.6f * reactive.beatPulse) * scale
            setShadowLayer((18f + 12f * reactive.energy) * scale, 0f, 0f, 0xFFFF2E93.toInt())
        })
        val innerTube = RectF(sign.left + 12f * scale, sign.top + 12f * scale, sign.right - 12f * scale, sign.bottom - 12f * scale)
        canvas.drawRoundRect(innerTube, 22f * scale, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF38BDF8.toInt(); alpha = (180 + 75 * reactive.treble).toInt().coerceIn(150, 255)
            style = Paint.Style.STROKE; strokeWidth = (2.5f + reactive.treble) * scale
            setShadowLayer((10f + 8f * reactive.treble) * scale, 0f, 0f, 0xFF38BDF8.toInt())
        })

        val marqY = innerTube.top + 34f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, innerTube.centerX(), marqY, innerTube.width() - 48f * scale, scale, input,
            0xFFFDF2F8.toInt(), 0xFFFF2E93.toInt(), typeface, textSizeSp = 24f,
            shadowColor = 0xFFFF2E93.toInt(),
        )
        if (!drewBrand) {
            canvas.drawText("★ OPEN LATE ★", innerTube.centerX(), marqY + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFF2E93.toInt(); textSize = 24f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
                setShadowLayer(14f * scale, 0f, 0f, 0xFFFF2E93.toInt())
            })
        }

        val inner = RectF(innerTube.left + 22f * scale, marqY + 24f * scale, innerTube.right - 22f * scale, innerTube.bottom - 20f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFF8FAFC.toInt(),
            lyricPresentation = ClipLyricPresentation.VERTICAL_TOKYO_NEON,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFF38BDF8.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricTextShadowColor = 0xCC0A0310.toInt(),
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, innerTube.centerX(), innerTube.top, innerTube.centerX(), innerTube.bottom,
                    innerTube.width() * 0.45f, 0xFF2E93, peakAlpha = (24 * pulse + 34 * reactive.beatPulse).toInt().coerceIn(18, 86),
                )
                ClipDepth3dEffects.drawCornerVignette(fg, w, h, strengthAlpha = 85)
            },
        )
    }

    fun drawKaraokeBar(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val sweep = sin(timeMs * 0.0025).toFloat()
        val stage = RectF(w * 0.05f, h * 0.055f, w * 0.95f, h * 0.945f)
        val bar = RectF(stage.left, stage.top, stage.right, stage.top + 56f * scale)
        canvas.drawRoundRect(bar, 28f * scale, 28f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC1B0A38.toInt() })
        canvas.drawRoundRect(bar, 28f * scale, 28f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00F5FF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })

        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, bar.left + 20f * scale, bar.centerY(), bar.width() * 0.64f, scale, input,
            Color.WHITE, 0xFFFFE600.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
        )
        if (!drewBrand) {
            canvas.drawText("★ KTV VIP LOUNGE", bar.left + 22f * scale, bar.centerY() + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFE600.toInt(); textSize = 20f * scale; this.typeface = typeface
            })
        }
        canvas.drawText("SCORE 99", bar.right - 22f * scale, bar.centerY() + 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00F5FF.toInt(); textSize = 18f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        // Animated mini equalizer floor strip just above bottom dock
        val eqY = stage.bottom - 134f * scale
        val eqP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x5500F5FF }
        val cols = 20
        val slot = stage.width() / cols
        for (i in 0 until cols) {
            val band = reactive.band(i)
            val bh = (10f + 40f * band + 14f * reactive.beatPulse) * scale
            eqP.alpha = (60 + 135 * band).toInt().coerceIn(50, 210)
            canvas.drawRect(stage.left + i * slot + 3f * scale, eqY - bh, stage.left + (i + 1) * slot - 3f * scale, eqY, eqP)
        }

        val inner = RectF(stage.left + 18f * scale, bar.bottom + 14f * scale, stage.right - 18f * scale, stage.bottom - 14f * scale)
        return ClipLayoutTemplates.bottomBarPlayerLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = Color.WHITE,
            lyricPresentation = ClipLyricPresentation.KARAOKE_BOUNCING_STAGE,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA,
            coverShape = ClipCoverShape.CIRCLE,
            coverBorderColor = 0xFFFFE600.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
            lyricTextShadowColor = 0xCC0D041E.toInt(),
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * 0.18f, 0f, w * (0.42f + sweep * 0.22f), h,
                    w * 0.22f, 0xFF2A9D, peakAlpha = (36 + 44 * reactive.beatPulse + 22 * reactive.energy).toInt().coerceIn(28, 108),
                )
                ClipDepth3dEffects.drawLightBeamCone(
                    fg, w * 0.82f, 0f, w * (0.58f - sweep * 0.22f), h,
                    w * 0.22f, 0x00F5FF, peakAlpha = (34 + 40 * reactive.treble + 20 * reactive.beatPulse).toInt().coerceIn(26, 100),
                )
            },
        )
    }

    fun drawMissionControl(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val hud = RectF(w * 0.045f, h * 0.05f, w * 0.955f, h * 0.95f)
        canvas.drawRoundRect(hud, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xA8040B16.toInt() })
        canvas.drawRoundRect(hud, 16f * scale, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF38BDF8.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val radR = min(hud.width(), hud.height()) * (0.28f + 0.04f * reactive.bass)
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF38BDF8.toInt()
            alpha = (38 + 48 * reactive.energy).toInt().coerceIn(28, 110)
            style = Paint.Style.STROKE
            strokeWidth = (1.8f + 1.0f * reactive.beatPulse) * scale
        }
        canvas.drawCircle(hud.centerX(), hud.centerY(), radR, ringP)
        canvas.drawCircle(hud.centerX(), hud.centerY(), radR * 0.65f, ringP)
        val sweepRad = Math.toRadians(((timeMs / 16f) % 360f).toDouble())
        val tipX = hud.centerX() + cos(sweepRad).toFloat() * radR
        val tipY = hud.centerY() + sin(sweepRad).toFloat() * radR
        canvas.drawLine(
            hud.centerX(), hud.centerY(),
            tipX, tipY,
            Paint().apply { color = 0xFF38BDF8.toInt(); alpha = (85 + 90 * reactive.beatPulse).toInt().coerceIn(70, 210); strokeWidth = 2.5f * scale }
        )
        canvas.drawCircle(tipX, tipY, (4f + 4f * reactive.beatPulse) * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF22C55E.toInt(); alpha = (130 + 110 * reactive.energy).toInt().coerceIn(100, 245)
        })

        val topBar = RectF(hud.left + 16f * scale, hud.top + 14f * scale, hud.right - 16f * scale, hud.top + 58f * scale)
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, topBar.left + 8f * scale, topBar.centerY(), topBar.width() * 0.66f, scale, input,
            0xFFBAE6FD.toInt(), 0xFF38BDF8.toInt(), typeface, textSizeSp = 21f, align = Paint.Align.LEFT,
        )
        if (!drewBrand) {
            canvas.drawText("ORBITAL // STS-2026", topBar.left + 10f * scale, topBar.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF38BDF8.toInt(); textSize = 18f * scale; this.typeface = typeface
            })
        }
        canvas.drawText("ALT 418 KM", topBar.right - 10f * scale, topBar.centerY() + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF22C55E.toInt(); textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.RIGHT
        })

        val inner = RectF(hud.left + 18f * scale, topBar.bottom + 14f * scale, hud.right - 18f * scale, hud.bottom - 18f * scale)
        return ClipLayoutTemplates.splitSideColumnLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFFE0F2FE.toInt(),
            lyricPresentation = ClipLyricPresentation.HUD_TELEMETRY_LOCK,
            coverOnRight = false,
            coverFilter = ClipCoverFilter.CYAN_BLUEPRINT,
            coverShape = ClipCoverShape.HEXAGON,
            coverBorderColor = 0xFF38BDF8.toInt(),
            trackInfoStyle = ClipTrackInfoStyle.HUD_READOUT_BOX,
            coverTiltYDeg = 10f,
            foregroundOverlay = { fg ->
                ClipDepth3dEffects.drawGlassSpecularOverlay(fg, hud, 16f * scale, sweepFrac = 0.25f, alpha = 28)
            },
        )
    }

    private fun absSin(v: Double): Float {
        val s = sin(v).toFloat()
        return if (s < 0f) -s else s
    }
}
