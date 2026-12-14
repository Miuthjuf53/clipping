package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object ClipAtmosphericEffects {

    fun drawFallingPetals(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        petalColor: Int,
        highlightColor: Int,
        count: Int = 18,
        speedMultiplier: Float = 1f,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
        audioTreble: Float = 0f,
    ) {
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val effectiveSpeed = speedMultiplier * (1f + 0.22f * audioEnergy + 0.08f * audioTreble)
        val swayBoost = 1f + 0.28f * audioEnergy
        for (i in 0 until count) {
            val seed = (i * 73 + 19) % 100
            val speed = (0.045f + (seed % 7) * 0.008f) * effectiveSpeed
            val yFrac = ((timeMs * speed * 0.001f + i * 0.137f) % 1.18f) - 0.09f
            val baseX = ((i * 0.193f + 0.07f) % 1.0f) * w
            val sway = sin(timeMs * 0.0018 + i * 1.4).toFloat() * 34f * scale * swayBoost
            val cx = baseX + sway
            val cy = yFrac * h
            val size = (11f + (seed % 5) * 4.5f) * (1f + 0.12f * audioBeat) * scale
            val angle = (timeMs * 0.04f + i * 37f) % 360f

            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(angle)
            val path = Path().apply {
                moveTo(0f, -size)
                cubicTo(size * 0.85f, -size * 0.55f, size * 0.9f, size * 0.55f, 0f, size * 0.95f)
                cubicTo(-size * 0.65f, size * 0.45f, -size * 0.7f, -size * 0.55f, 0f, -size)
                close()
            }
            fillPaint.color = if (i % 3 == 0) highlightColor else petalColor
            fillPaint.alpha = (135 + (seed % 90) + (audioBeat * 30).toInt()).coerceAtMost(245)
            canvas.drawPath(path, fillPaint)
            canvas.restore()
        }
    }

    fun drawRainStreaksAndDroplets(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        streakColor: Int,
        count: Int = 34,
        drawGlassBeads: Boolean = true,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
        audioTreble: Float = 0f,
    ) {
        val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = streakColor
            strokeCap = Paint.Cap.ROUND
        }
        val speedScale = 1f + 0.35f * audioEnergy + 0.12f * audioBeat
        for (i in 0 until count) {
            val seed = (i * 41 + 11) % 97
            val t = ((timeMs * (0.55f + (seed % 5) * 0.09f) * speedScale * 0.001f + i * 0.19f) % 1.15f) - 0.08f
            val x = ((i * 0.173f + 0.04f) % 1.0f) * w
            val y = t * h
            val len = (32f + (seed % 6) * 14f) * (1f + 0.25f * audioTreble) * scale
            rainPaint.alpha = (55 + (seed % 85) + (audioTreble * 48).toInt()).coerceIn(40, 220)
            rainPaint.strokeWidth = (1.3f + (seed % 3) * 0.6f) * scale
            canvas.drawLine(x, y, x - len * 0.16f, y + len, rainPaint)
        }

        if (drawGlassBeads) {
            val beadPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                alpha = (115 + (audioTreble * 55).toInt()).coerceIn(80, 210)
            }
            for (i in 0 until 16) {
                val seed = (i * 89 + 23) % 100
                val x = ((i * 0.217f + 0.06f) % 0.92f + 0.04f) * w
                val slide = ((timeMs * (0.012f + 0.006f * audioEnergy) + i * 29f) % (h * 0.25f))
                val y = ((seed * 0.0085f + 0.08f) * h + slide) % h
                val r = (3.5f + (seed % 5) * 1.8f) * (1f + 0.14f * audioTreble) * scale
                beadPaint.color = streakColor
                beadPaint.alpha = (70 + (audioEnergy * 35).toInt()).coerceIn(50, 145)
                canvas.drawOval(RectF(x - r, y - r * 1.15f, x + r, y + r * 1.15f), beadPaint)
                canvas.drawCircle(x - r * 0.32f, y - r * 0.42f, r * 0.28f, highlightPaint)
            }
        }
    }

    fun drawTwinklingStars(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        starColor: Int,
        count: Int = 46,
        includeShootingStar: Boolean = true,
        audioEnergy: Float = 0f,
        audioTreble: Float = 0f,
        audioBeat: Float = 0f,
    ) {
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = starColor }
        for (i in 0 until count) {
            val x = ((i * 0.197f + 0.03f) % 0.96f + 0.02f) * w
            val y = ((i * 0.313f + 0.05f) % 0.88f + 0.03f) * h
            val twinkle = (sin(timeMs * 0.003 + i * 1.9) * 0.5 + 0.5).toFloat()
            val reactiveTwinkle = (twinkle * (0.72f + 0.28f * audioTreble + 0.12f * audioEnergy) + audioBeat * 0.28f).coerceIn(0f, 1.25f)
            val radius = (1.2f + (i % 4) * 0.9f + reactiveTwinkle * 1.6f) * scale
            starPaint.alpha = (80 + reactiveTwinkle * 165).toInt().coerceIn(50, 255)
            canvas.drawCircle(x, y, radius, starPaint)

            if (i % 7 == 0 && reactiveTwinkle > 0.55f) {
                val arm = radius * (3.4f + 1.2f * audioBeat)
                starPaint.strokeWidth = 1.4f * scale
                canvas.drawLine(x - arm, y, x + arm, y, starPaint)
                canvas.drawLine(x, y - arm, x, y + arm, starPaint)
            }
        }

        if (includeShootingStar) {
            val cycle = (timeMs % 4200L) / 4200f
            if (cycle < 0.28f) {
                val p = cycle / 0.28f
                val sx = w * (0.15f + p * 0.62f)
                val sy = h * (0.10f + p * 0.22f)
                val tail = 95f * scale * (1f - p * 0.4f) * (1f + 0.25f * audioTreble)
                val shootPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = starColor
                    alpha = ((1f - p) * 230).toInt()
                    strokeWidth = 2.6f * scale
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawLine(sx, sy, sx - tail, sy - tail * 0.36f, shootPaint)
                canvas.drawCircle(sx, sy, 3.2f * scale, shootPaint)
            }
        }
    }

    fun drawCandleGlowAndEmbers(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        warmColor: Int,
        emberCount: Int = 18,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
        audioTreble: Float = 0f,
    ) {
        val flicker = (sin(timeMs * 0.009) * 0.04 + cos(timeMs * 0.015) * 0.03 + 1.0 + audioBeat * 0.09 + audioTreble * 0.03).toFloat()
        val glowCenterY = h * 0.82f
        val glowRadius = maxOf(w, h) * 0.62f * flicker
        val coreAlpha = (0x55 + (audioEnergy * 0x2A).toInt()).coerceIn(0x45, 0x99)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, glowCenterY, glowRadius,
                intArrayOf(
                    (warmColor and 0x00FFFFFF) or (coreAlpha shl 24),
                    (warmColor and 0x00FFFFFF) or 0x1A000000,
                    0x00000000,
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(w * 0.5f, glowCenterY, glowRadius, glowPaint)

        val emberPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until emberCount) {
            val seed = (i * 59 + 13) % 100
            val p = ((timeMs * (0.04f + (seed % 5) * 0.009f + audioEnergy * 0.014f) * 0.001f + i * 0.14f) % 1f)
            val x = ((i * 0.181f + 0.09f) % 0.86f + 0.07f) * w + sin(timeMs * 0.002 + i).toFloat() * 18f * scale
            val y = h * (0.96f - p * 0.88f)
            val alpha = (sin(p * PI) * (205 + audioBeat * 45)).toInt().coerceIn(0, 245)
            emberPaint.color = warmColor
            emberPaint.alpha = alpha
            canvas.drawCircle(x, y, (2.2f + (seed % 4) * 1.3f) * (1f + 0.22f * audioBeat) * scale, emberPaint)
        }
    }

    fun drawBokehHearts(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        color: Int,
        count: Int = 12,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
        audioTreble: Float = 0f,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val seed = (i * 67 + 29) % 100
            val p = ((timeMs * (0.032f + (seed % 4) * 0.008f + audioEnergy * 0.006f) * 0.001f + i * 0.16f) % 1f)
            val x = ((i * 0.211f + 0.06f) % 0.88f + 0.06f) * w + sin(timeMs * 0.0015 + i * 2.1).toFloat() * 20f * scale
            val y = h * (1.05f - p * 1.15f)
            val s = (16f + (seed % 5) * 7f) * (1f + 0.18f * audioBeat + 0.06f * audioTreble) * scale
            val alpha = (sin(p * PI) * (95 + audioBeat * 45 + audioEnergy * 20)).toInt().coerceIn(0, 165)
            paint.color = color
            paint.alpha = alpha

            val path = Path().apply {
                moveTo(x, y + s * 0.35f)
                cubicTo(x - s * 0.85f, y - s * 0.15f, x - s * 0.45f, y - s * 0.85f, x, y - s * 0.32f)
                cubicTo(x + s * 0.45f, y - s * 0.85f, x + s * 0.85f, y - s * 0.15f, x, y + s * 0.35f)
                close()
            }
            canvas.drawPath(path, paint)
        }
    }

    fun drawAuroraWaves(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        colorA: Int,
        colorB: Int,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
    ) {
        val phase = timeMs * 0.0012f
        val ribbons = 3
        for (r in 0 until ribbons) {
            val baseY = h * (0.20f + r * 0.11f)
            val amp = (36f + r * 14f) * (1f + 0.38f * audioEnergy) * scale
            val path = Path()
            path.moveTo(0f, baseY)
            val steps = 24
            for (s in 0..steps) {
                val frac = s.toFloat() / steps
                val x = frac * w
                val y = baseY +
                    sin(frac * 5.2f + phase * (1f + r * 0.25f) + r * 1.4f) * amp +
                    cos(frac * 2.8f - phase * 0.8f) * amp * 0.45f
                path.lineTo(x, y)
            }
            path.lineTo(w, baseY + (135f + 26f * audioEnergy) * scale)
            path.lineTo(0f, baseY + (135f + 26f * audioEnergy) * scale)
            path.close()

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (r % 2 == 0) colorA else colorB
                alpha = (52 - r * 10 + (audioBeat * 24).toInt()).coerceIn(24, 110)
            }
            canvas.drawPath(path, paint)
        }
    }

    fun drawDiscoRaysAndSparkles(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        primaryColor: Int,
        accentColor: Int,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
        audioTreble: Float = 0f,
    ) {
        val originX = w * 0.5f
        val originY = h * 0.10f
        val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rotOffset = sin(timeMs * 0.0014).toFloat() * (0.22f + 0.10f * audioBeat + 0.05f * audioEnergy)
        for (i in 0 until 7) {
            val angle = -1.1f + i * 0.36f + rotOffset
            val len = maxOf(w, h) * 1.15f
            val spread = 0.085f + 0.025f * audioBeat + 0.015f * audioEnergy
            val path = Path().apply {
                moveTo(originX, originY)
                lineTo(originX + sin(angle - spread) * len, originY + cos(angle - spread) * len)
                lineTo(originX + sin(angle + spread) * len, originY + cos(angle + spread) * len)
                close()
            }
            beamPaint.color = if (i % 2 == 0) primaryColor else accentColor
            beamPaint.alpha = (26 + ((i * 7) % 18) + (audioBeat * 34 + audioEnergy * 12).toInt()).coerceIn(20, 96)
            canvas.drawPath(path, beamPaint)
        }

        drawTwinklingStars(
            canvas = canvas,
            w = w,
            h = h,
            scale = scale,
            timeMs = timeMs,
            starColor = Color.WHITE,
            count = 26,
            includeShootingStar = false,
            audioEnergy = audioEnergy,
            audioTreble = audioTreble,
            audioBeat = audioBeat,
        )
    }

    fun drawSunflareAndDust(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        sunColor: Int,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
        audioTreble: Float = 0f,
    ) {
        val sx = w * 0.80f
        val sy = h * 0.16f
        val r = maxOf(w, h) * (0.52f + 0.08f * audioBeat + 0.03f * audioTreble)
        val coreAlpha = (0x77 + (audioBeat * 0x28).toInt()).coerceIn(0x60, 0xB8)
        canvas.drawCircle(
            sx, sy, r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    sx, sy, r,
                    intArrayOf((sunColor and 0x00FFFFFF) or (coreAlpha shl 24), (sunColor and 0x00FFFFFF) or 0x22000000, 0x00000000),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
        )
        val dustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = sunColor }
        for (i in 0 until 20) {
            val x = ((i * 0.191f + 0.08f) % 0.90f + 0.05f) * w + sin(timeMs * 0.001 + i).toFloat() * 14f * scale
            val y = ((i * 0.273f + 0.07f) % 0.90f + 0.05f) * h + cos(timeMs * 0.0012 + i).toFloat() * 12f * scale
            dustPaint.alpha = (60 + ((sin(timeMs * 0.003 + i) * 0.5 + 0.5) * (110 + audioEnergy * 45))).toInt().coerceIn(40, 225)
            canvas.drawCircle(x, y, (2.2f + (i % 4) * 1.4f) * (1f + 0.18f * audioBeat) * scale, dustPaint)
        }
    }

    fun drawSmokeWisps(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        color: Int,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        val drift = (timeMs * (0.0015f + 0.0005f * audioEnergy + 0.0002f * audioBeat))
        for (i in 0 until 4) {
            val path = Path()
            val startX = w * (0.14f + i * 0.24f)
            path.moveTo(startX, h)
            for (step in 1..14) {
                val frac = step / 14f
                val wy = h * (1f - frac * 0.95f)
                val wx = startX + sin(frac * 5.4f - drift + i * 1.5f) * (32f + frac * 28f) * (1f + 0.22f * audioEnergy) * scale
                path.lineTo(wx, wy)
            }
            paint.strokeWidth = (18f + i * 6f) * scale
            paint.alpha = (20 + i * 4 + (audioEnergy * 12).toInt()).coerceIn(14, 52)
            canvas.drawPath(path, paint)
        }
    }

    fun drawVolumetricDustMotes(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        colorRgb: Int,
        count: Int = 28,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
    ) {
        val rgb = colorRgb and 0x00FFFFFF
        for (i in 0 until count) {
            val depth = if (i % 3 == 0) 1.25f else if (i % 3 == 1) 0.72f else 0.42f
            val baseX = ((i * 0.179f + 0.05f) % 0.94f + 0.03f) * w
            val baseY = ((i * 0.271f + 0.06f) % 0.92f + 0.04f) * h
            val driftX = sin(timeMs * 0.0008 * depth + i * 1.7).toFloat() * 22f * depth * scale
            val driftY = -((timeMs * (0.008f + 0.01f * audioEnergy) * depth + i * 31f) % (h * 0.28f)) +
                cos(timeMs * 0.0011 + i).toFloat() * 10f * scale
            val cx = (baseX + driftX + w) % w
            val cy = (baseY + driftY + h) % h
            val r = (2.6f + (i % 4) * 1.9f) * depth * (1f + 0.18f * audioBeat) * scale
            val peakAlpha = ((48 + (i % 5) * 18) * (0.55f + 0.45f * depth) + audioEnergy * 42f).toInt().coerceIn(24, 185)
            ClipDepth3dEffects.drawFastGlowOrb(canvas, cx, cy, r * 2.2f, rgb, peakAlpha)
        }
    }

    fun drawSnowOrAshFlakes(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        color: Int,
        count: Int = 30,
        windStrength: Float = 1f,
        audioEnergy: Float = 0f,
        audioTreble: Float = 0f,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        for (i in 0 until count) {
            val depth = 0.45f + (i % 4) * 0.24f
            val speed = (0.038f + (i % 5) * 0.011f) * depth * (1f + 0.25f * audioEnergy)
            val yFrac = ((timeMs * speed * 0.001f + i * 0.143f) % 1.12f) - 0.06f
            val sway = sin(timeMs * 0.0015 * depth + i * 2.1).toFloat() * 28f * windStrength * scale
            val x = (((i * 0.197f + 0.04f) % 1.0f) * w + sway + timeMs * 0.012f * windStrength * depth) % w
            val y = yFrac * h
            val r = (1.6f + (i % 4) * 1.1f) * depth * (1f + 0.15f * audioTreble) * scale
            paint.alpha = ((75 + (i % 4) * 34) * depth + audioTreble * 35).toInt().coerceIn(38, 225)
            canvas.drawCircle(x, y, r, paint)
        }
    }

    fun drawWaterRippleRings(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        maxRadius: Float,
        scale: Float,
        timeMs: Long,
        colorRgb: Int,
        ringCount: Int = 5,
        squishY: Float = 0.36f,
        audioBass: Float = 0f,
        audioBeat: Float = 0f,
    ) {
        val rgb = colorRgb and 0x00FFFFFF
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (i in 0 until ringCount) {
            val phase = ((timeMs * (0.00028f + audioBass * 0.00012f) + i.toFloat() / ringCount) % 1f)
            val rx = maxRadius * (0.14f + phase * 0.86f) * (1f + audioBeat * 0.06f)
            val ry = rx * squishY
            val alpha = ((1f - phase) * (120f + audioBeat * 85f)).toInt().coerceIn(10, 220)
            paint.color = (alpha shl 24) or rgb
            paint.strokeWidth = (2.6f * (1f - phase * 0.55f) + audioBeat * 1.4f) * scale
            canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), paint)
        }
    }
}
