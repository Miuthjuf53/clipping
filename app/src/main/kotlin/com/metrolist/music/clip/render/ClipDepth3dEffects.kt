package com.metrolist.music.clip.render

import android.graphics.Camera
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader

/**
 * Reusable 3D perspective projection, layered depth shadows, glass reflections,
 * and volumetric light beams for immersive Clip theme environments.
 */
internal object ClipDepth3dEffects {

    fun with3dTransform(
        canvas: Canvas,
        pivotX: Float,
        pivotY: Float,
        rotXDeg: Float = 0f,
        rotYDeg: Float = 0f,
        rotZDeg: Float = 0f,
        cameraZ: Float = -24f,
        block: (Canvas) -> Unit,
    ) {
        if (rotXDeg == 0f && rotYDeg == 0f && rotZDeg == 0f) {
            block(canvas)
            return
        }
        val camera = Camera()
        val matrix = Matrix()
        val save = canvas.save()
        camera.save()
        camera.setLocation(0f, 0f, cameraZ)
        if (rotXDeg != 0f) camera.rotateX(rotXDeg)
        if (rotYDeg != 0f) camera.rotateY(rotYDeg)
        if (rotZDeg != 0f) camera.rotateZ(rotZDeg)
        camera.getMatrix(matrix)
        camera.restore()
        matrix.preTranslate(-pivotX, -pivotY)
        matrix.postTranslate(pivotX, pivotY)
        canvas.concat(matrix)
        block(canvas)
        canvas.restoreToCount(save)
    }

    fun drawLayeredDropShadow(
        canvas: Canvas,
        rect: RectF,
        cornerRadius: Float,
        dx: Float,
        dy: Float,
        color: Int = 0x55000000,
    ) {
        val alphaBase = Color.alpha(color).coerceIn(20, 220)
        val rgb = color and 0x00FFFFFF
        for (layer in 0..2) {
            val spread = layer * 4.5f
            val r = RectF(
                rect.left + dx - spread,
                rect.top + dy - spread * 0.5f,
                rect.right + dx + spread,
                rect.bottom + dy + spread,
            )
            val a = (alphaBase / (layer + 1.4f)).toInt().coerceIn(8, 220)
            canvas.drawRoundRect(
                r,
                cornerRadius + spread * 0.5f,
                cornerRadius + spread * 0.5f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = (a shl 24) or rgb },
            )
        }
    }

    fun drawGlassSpecularOverlay(
        canvas: Canvas,
        rect: RectF,
        cornerRadius: Float,
        sweepFrac: Float = 0.35f,
        alpha: Int = 46,
    ) {
        val save = canvas.save()
        val clip = Path().apply {
            addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.clipPath(clip)
        val bandW = rect.width() * 0.28f
        val center = rect.left - bandW + (rect.width() + bandW * 2f) * sweepFrac.coerceIn(0f, 1f)
        val sheen = Path().apply {
            moveTo(center - bandW * 0.5f, rect.top)
            lineTo(center + bandW * 0.5f, rect.top)
            lineTo(center - bandW * 0.1f, rect.bottom)
            lineTo(center - bandW * 1.1f, rect.bottom)
            close()
        }
        canvas.drawPath(
            sheen,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    center - bandW,
                    rect.top,
                    center + bandW * 0.5f,
                    rect.bottom,
                    intArrayOf(0x00FFFFFF, (alpha shl 24) or 0xFFFFFF, 0x00FFFFFF),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )
        // Crisp top-edge rim reflection
        canvas.drawLine(
            rect.left + cornerRadius * 0.5f,
            rect.top + 1.5f,
            rect.right - cornerRadius * 0.5f,
            rect.top + 1.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ((alpha * 1.4f).toInt().coerceIn(10, 140) shl 24) or 0xFFFFFF
                strokeWidth = 2f
            },
        )
        canvas.restoreToCount(save)
    }

    fun drawCornerVignette(
        canvas: Canvas,
        w: Float,
        h: Float,
        strengthAlpha: Int = 110,
    ) {
        val r = maxOf(w, h) * 0.78f
        canvas.drawRect(
            0f,
            0f,
            w,
            h,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.5f,
                    h * 0.5f,
                    r,
                    intArrayOf(0x00000000, ((strengthAlpha / 3) shl 24), (strengthAlpha shl 24)),
                    floatArrayOf(0.45f, 0.78f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
    }

    fun parallaxOffset(
        timeMs: Long,
        energy: Float,
        beatPulse: Float,
        depthFactor: Float,
        scale: Float,
        ampPx: Float = 14f,
    ): Pair<Float, Float> {
        val t = timeMs * 0.00075
        val boost = 1f + energy * 0.45f + beatPulse * 0.35f
        val dx = kotlin.math.sin(t * 1.15).toFloat() * ampPx * depthFactor * boost * scale
        val dy = kotlin.math.cos(t * 0.85).toFloat() * (ampPx * 0.65f) * depthFactor * boost * scale
        return dx to dy
    }

    fun drawFastGlowOrb(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        colorRgb: Int,
        peakAlpha: Int = 110,
    ) {
        if (radius <= 1f || peakAlpha <= 0) return
        val rgb = colorRgb and 0x00FFFFFF
        val a0 = peakAlpha.coerceIn(1, 255)
        val a1 = (a0 * 0.42f).toInt().coerceIn(0, 255)
        val a2 = (a0 * 0.12f).toInt().coerceIn(0, 255)
        canvas.drawCircle(
            cx,
            cy,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx,
                    cy,
                    radius,
                    intArrayOf((a0 shl 24) or rgb, (a1 shl 24) or rgb, (a2 shl 24) or rgb, 0x00000000),
                    floatArrayOf(0f, 0.34f, 0.72f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
    }

    fun drawFastNeonLine(
        canvas: Canvas,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        color: Int,
        coreWidth: Float,
        glowIntensity: Float = 1f,
    ) {
        val rgb = color and 0x00FFFFFF
        val outerAlpha = (42f * glowIntensity).toInt().coerceIn(14, 110)
        val midAlpha = (105f * glowIntensity).toInt().coerceIn(28, 175)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
        }
        p.color = (outerAlpha shl 24) or rgb
        p.strokeWidth = coreWidth * (3.8f + glowIntensity * 1.4f)
        canvas.drawLine(x1, y1, x2, y2, p)

        p.color = (midAlpha shl 24) or rgb
        p.strokeWidth = coreWidth * (2.0f + glowIntensity * 0.45f)
        canvas.drawLine(x1, y1, x2, y2, p)

        p.color = color
        p.strokeWidth = coreWidth
        canvas.drawLine(x1, y1, x2, y2, p)
    }

    fun drawFastNeonPath(
        canvas: Canvas,
        path: Path,
        color: Int,
        coreWidth: Float,
        glowIntensity: Float = 1f,
    ) {
        val rgb = color and 0x00FFFFFF
        val outerAlpha = (40f * glowIntensity).toInt().coerceIn(12, 105)
        val midAlpha = (98f * glowIntensity).toInt().coerceIn(24, 170)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            style = Paint.Style.STROKE
        }
        p.color = (outerAlpha shl 24) or rgb
        p.strokeWidth = coreWidth * (3.6f + glowIntensity * 1.2f)
        canvas.drawPath(path, p)

        p.color = (midAlpha shl 24) or rgb
        p.strokeWidth = coreWidth * (1.9f + glowIntensity * 0.4f)
        canvas.drawPath(path, p)

        p.color = color
        p.strokeWidth = coreWidth
        canvas.drawPath(path, p)
    }

    fun drawPerspectiveHorizonGrid(
        canvas: Canvas,
        w: Float,
        h: Float,
        horizonY: Float,
        bottomY: Float = h,
        phase: Float,
        lineColor: Int,
        accentColor: Int,
        columns: Int = 14,
        rows: Int = 9,
        audioEnergy: Float = 0f,
        audioBeat: Float = 0f,
    ) {
        val vanishX = w * 0.5f
        val rgb = lineColor and 0x00FFFFFF
        val accRgb = accentColor and 0x00FFFFFF
        val gridHeight = (bottomY - horizonY).coerceAtLeast(12f)
        val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        // Subtle horizon glow strip
        canvas.drawRect(
            0f,
            horizonY - gridHeight * 0.08f,
            w,
            bottomY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f,
                    horizonY,
                    0f,
                    bottomY,
                    intArrayOf(
                        ((52 + (audioBeat * 55).toInt()).coerceIn(30, 140) shl 24) or accRgb,
                        ((18 + (audioEnergy * 24).toInt()).coerceIn(10, 60) shl 24) or rgb,
                        0x00000000,
                    ),
                    floatArrayOf(0f, 0.35f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        // Perspective radial rays
        for (i in -columns / 2..columns / 2) {
            val frac = i.toFloat() / (columns / 2f)
            val topX = vanishX + frac * w * 0.11f
            val botX = vanishX + frac * w * 1.35f
            val alpha = ((1f - kotlin.math.abs(frac) * 0.38f) * (95f + audioEnergy * 65f + audioBeat * 45f)).toInt().coerceIn(22, 220)
            strokeP.color = (alpha shl 24) or rgb
            strokeP.strokeWidth = (1.1f + (1f - kotlin.math.abs(frac) * 0.4f) * 1.1f + audioBeat * 0.7f)
            canvas.drawLine(topX, horizonY, botX, bottomY, strokeP)
        }
        // Depth-foreshortened horizontal scanlines scrolling forward
        val scroll = (phase % 1f + 1f) % 1f
        for (r in 0 until rows) {
            val linear = (r + scroll) / rows.toFloat()
            val eased = linear * linear * (0.65f + 0.35f * linear)
            val y = horizonY + eased * gridHeight
            val alpha = (28f + eased * (115f + audioEnergy * 75f + audioBeat * 45f)).toInt().coerceIn(18, 235)
            strokeP.color = (alpha shl 24) or (if (r % 3 == 0) accRgb else rgb)
            strokeP.strokeWidth = 1f + eased * (1.8f + audioBeat * 0.9f)
            canvas.drawLine(0f, y, w, y, strokeP)
        }
        // Crisp horizon spine
        drawFastNeonLine(
            canvas = canvas,
            x1 = 0f,
            y1 = horizonY,
            x2 = w,
            y2 = horizonY,
            color = (0xE0 shl 24) or accRgb,
            coreWidth = 2.1f + audioBeat * 1.4f,
            glowIntensity = 0.85f + audioBeat * 0.55f,
        )
    }

    fun drawBeveledMetallicFrame(
        canvas: Canvas,
        rect: RectF,
        cornerRadius: Float,
        scale: Float,
        primaryRgb: Int,
        accentRgb: Int,
        sweepFrac: Float = 0.35f,
        alphaScale: Float = 1f,
    ) {
        val pri = primaryRgb and 0x00FFFFFF
        val acc = accentRgb and 0x00FFFFFF
        val outerA = (165f * alphaScale).toInt().coerceIn(30, 235)
        val innerA = (95f * alphaScale).toInt().coerceIn(20, 175)
        val strokeW = 2.4f * scale
        canvas.drawRoundRect(
            rect,
            cornerRadius,
            cornerRadius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokeW
                shader = LinearGradient(
                    rect.left,
                    rect.top,
                    rect.right,
                    rect.bottom,
                    intArrayOf(
                        (outerA shl 24) or 0xFFFFFF,
                        (outerA shl 24) or acc,
                        (innerA shl 24) or pri,
                        (outerA shl 24) or 0xFFFFFF,
                    ),
                    floatArrayOf(0f, sweepFrac.coerceIn(0.15f, 0.65f), 0.78f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        val inset = 4.5f * scale
        val innerRect = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
        canvas.drawRoundRect(
            innerRect,
            (cornerRadius - inset * 0.5f).coerceAtLeast(2f),
            (cornerRadius - inset * 0.5f).coerceAtLeast(2f),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.05f * scale
                color = (innerA shl 24) or acc
            },
        )
    }

    fun drawAnamorphicLensFlare(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        spanW: Float,
        colorRgb: Int,
        intensity: Float = 0.75f,
        scale: Float = 1f,
    ) {
        val rgb = colorRgb and 0x00FFFFFF
        val peakA = (145f * intensity).toInt().coerceIn(20, 220)
        val streakH = (5.5f + 4.5f * intensity) * scale
        canvas.drawOval(
            RectF(cx - spanW * 0.5f, cy - streakH, cx + spanW * 0.5f, cy + streakH),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cx - spanW * 0.5f,
                    cy,
                    cx + spanW * 0.5f,
                    cy,
                    intArrayOf(0x00000000, ((peakA / 2) shl 24) or rgb, (peakA shl 24) or 0xFFFFFF, ((peakA / 2) shl 24) or rgb, 0x00000000),
                    floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        drawFastGlowOrb(canvas, cx, cy, spanW * 0.14f, rgb, (peakA * 0.85f).toInt())
    }

    fun drawLightBeamCone(
        canvas: Canvas,
        originX: Float,
        originY: Float,
        targetX: Float,
        targetY: Float,
        halfSpreadPx: Float,
        colorRgb: Int,
        peakAlpha: Int = 65,
    ) {
        val beam = Path().apply {
            moveTo(originX, originY)
            lineTo(targetX - halfSpreadPx, targetY)
            lineTo(targetX + halfSpreadPx, targetY)
            close()
        }
        val rgb = colorRgb and 0x00FFFFFF
        canvas.drawPath(
            beam,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    originX,
                    originY,
                    targetX,
                    targetY,
                    intArrayOf((peakAlpha shl 24) or rgb, ((peakAlpha / 3) shl 24) or rgb, 0x00000000),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )
    }
}
