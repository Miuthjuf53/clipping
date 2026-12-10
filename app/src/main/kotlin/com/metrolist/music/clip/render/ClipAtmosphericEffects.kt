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
    ) {
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val seed = (i * 73 + 19) % 100
            val speed = (0.045f + (seed % 7) * 0.008f) * speedMultiplier
            val yFrac = ((timeMs * speed * 0.001f + i * 0.137f) % 1.18f) - 0.09f
            val baseX = ((i * 0.193f + 0.07f) % 1.0f) * w
            val sway = sin(timeMs * 0.0018 + i * 1.4).toFloat() * 34f * scale
            val cx = baseX + sway
            val cy = yFrac * h
            val size = (11f + (seed % 5) * 4.5f) * scale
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
            fillPaint.alpha = (135 + (seed % 90)).coerceAtMost(235)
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
    ) {
        val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = streakColor
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0 until count) {
            val seed = (i * 41 + 11) % 97
            val t = ((timeMs * (0.55f + (seed % 5) * 0.09f) * 0.001f + i * 0.19f) % 1.15f) - 0.08f
            val x = ((i * 0.173f + 0.04f) % 1.0f) * w
            val y = t * h
            val len = (32f + (seed % 6) * 14f) * scale
            rainPaint.alpha = 55 + (seed % 85)
            rainPaint.strokeWidth = (1.3f + (seed % 3) * 0.6f) * scale
            canvas.drawLine(x, y, x - len * 0.16f, y + len, rainPaint)
        }

        if (drawGlassBeads) {
            val beadPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                alpha = 115
            }
            for (i in 0 until 16) {
                val seed = (i * 89 + 23) % 100
                val x = ((i * 0.217f + 0.06f) % 0.92f + 0.04f) * w
                val slide = ((timeMs * 0.012f + i * 29f) % (h * 0.25f))
                val y = ((seed * 0.0085f + 0.08f) * h + slide) % h
                val r = (3.5f + (seed % 5) * 1.8f) * scale
                beadPaint.color = streakColor
                beadPaint.alpha = 70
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
    ) {
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = starColor }
        for (i in 0 until count) {
            val x = ((i * 0.197f + 0.03f) % 0.96f + 0.02f) * w
            val y = ((i * 0.313f + 0.05f) % 0.88f + 0.03f) * h
            val twinkle = (sin(timeMs * 0.003 + i * 1.9) * 0.5 + 0.5).toFloat()
            val radius = (1.2f + (i % 4) * 0.9f + twinkle * 1.5f) * scale
            starPaint.alpha = (80 + twinkle * 175).toInt().coerceIn(50, 255)
            canvas.drawCircle(x, y, radius, starPaint)

            if (i % 7 == 0 && twinkle > 0.6f) {
                val arm = radius * 3.4f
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
                val tail = 95f * scale * (1f - p * 0.4f)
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
    ) {
        val flicker = (sin(timeMs * 0.009) * 0.04 + cos(timeMs * 0.015) * 0.03 + 1.0).toFloat()
        val glowCenterY = h * 0.82f
        val glowRadius = maxOf(w, h) * 0.62f * flicker
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, glowCenterY, glowRadius,
                intArrayOf(
                    (warmColor and 0x00FFFFFF) or 0x55000000,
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
            val p = ((timeMs * (0.04f + (seed % 5) * 0.009f) * 0.001f + i * 0.14f) % 1f)
            val x = ((i * 0.181f + 0.09f) % 0.86f + 0.07f) * w + sin(timeMs * 0.002 + i).toFloat() * 18f * scale
            val y = h * (0.96f - p * 0.88f)
            val alpha = (sin(p * PI) * 210).toInt().coerceIn(0, 220)
            emberPaint.color = warmColor
            emberPaint.alpha = alpha
            canvas.drawCircle(x, y, (2.2f + (seed % 4) * 1.3f) * scale, emberPaint)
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
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val seed = (i * 67 + 29) % 100
            val p = ((timeMs * (0.032f + (seed % 4) * 0.008f) * 0.001f + i * 0.16f) % 1f)
            val x = ((i * 0.211f + 0.06f) % 0.88f + 0.06f) * w + sin(timeMs * 0.0015 + i * 2.1).toFloat() * 20f * scale
            val y = h * (1.05f - p * 1.15f)
            val s = (16f + (seed % 5) * 7f) * scale
            val alpha = (sin(p * PI) * 95).toInt().coerceIn(0, 110)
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
    ) {
        val phase = timeMs * 0.0012f
        val ribbons = 3
        for (r in 0 until ribbons) {
            val baseY = h * (0.20f + r * 0.11f)
            val amp = (36f + r * 14f) * scale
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
            path.lineTo(w, baseY + 135f * scale)
            path.lineTo(0f, baseY + 135f * scale)
            path.close()

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (r % 2 == 0) colorA else colorB
                alpha = 52 - r * 10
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
    ) {
        val originX = w * 0.5f
        val originY = h * 0.10f
        val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rotOffset = sin(timeMs * 0.0014).toFloat() * 0.22f
        for (i in 0 until 7) {
            val angle = -1.1f + i * 0.36f + rotOffset
            val len = maxOf(w, h) * 1.15f
            val spread = 0.085f
            val path = Path().apply {
                moveTo(originX, originY)
                lineTo(originX + sin(angle - spread) * len, originY + cos(angle - spread) * len)
                lineTo(originX + sin(angle + spread) * len, originY + cos(angle + spread) * len)
                close()
            }
            beamPaint.color = if (i % 2 == 0) primaryColor else accentColor
            beamPaint.alpha = 26 + ((i * 7) % 18)
            canvas.drawPath(path, beamPaint)
        }

        drawTwinklingStars(canvas, w, h, scale, timeMs, Color.WHITE, count = 26, includeShootingStar = false)
    }

    fun drawSunflareAndDust(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        sunColor: Int,
    ) {
        val sx = w * 0.80f
        val sy = h * 0.16f
        val r = maxOf(w, h) * 0.52f
        canvas.drawCircle(
            sx, sy, r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    sx, sy, r,
                    intArrayOf((sunColor and 0x00FFFFFF) or 0x77000000, (sunColor and 0x00FFFFFF) or 0x22000000, 0x00000000),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
        )
        val dustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = sunColor }
        for (i in 0 until 20) {
            val x = ((i * 0.191f + 0.08f) % 0.90f + 0.05f) * w + sin(timeMs * 0.001 + i).toFloat() * 14f * scale
            val y = ((i * 0.273f + 0.07f) % 0.90f + 0.05f) * h + cos(timeMs * 0.0012 + i).toFloat() * 12f * scale
            dustPaint.alpha = (60 + ((sin(timeMs * 0.003 + i) * 0.5 + 0.5) * 110)).toInt()
            canvas.drawCircle(x, y, (2.2f + (i % 4) * 1.4f) * scale, dustPaint)
        }
    }

    fun drawSmokeWisps(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        timeMs: Long,
        color: Int,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        val drift = (timeMs * 0.0015f)
        for (i in 0 until 4) {
            val path = Path()
            val startX = w * (0.14f + i * 0.24f)
            path.moveTo(startX, h)
            for (step in 1..14) {
                val frac = step / 14f
                val wy = h * (1f - frac * 0.95f)
                val wx = startX + sin(frac * 5.4f - drift + i * 1.5f) * (32f + frac * 28f) * scale
                path.lineTo(wx, wy)
            }
            paint.strokeWidth = (18f + i * 6f) * scale
            paint.alpha = 20 + i * 4
            canvas.drawPath(path, paint)
        }
    }
}
