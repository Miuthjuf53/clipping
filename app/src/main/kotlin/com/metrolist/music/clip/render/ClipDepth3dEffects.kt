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
