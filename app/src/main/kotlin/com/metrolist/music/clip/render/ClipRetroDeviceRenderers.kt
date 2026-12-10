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
import com.metrolist.music.clip.model.SocialPlatform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object ClipRetroDeviceRenderers {

    fun drawNokiaLcd(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        val bodyRect = if (isLand) {
            RectF(w * 0.04f, h * 0.045f, w * 0.96f, h * 0.955f)
        } else {
            RectF(w * 0.065f, h * 0.045f, w * 0.935f, h * 0.955f)
        }

        // Sculpted navy-slate polycarbonate faceplate + outer highlight bevel
        canvas.drawRoundRect(
            bodyRect, 58f * scale, 58f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    bodyRect.left, bodyRect.top, bodyRect.right, bodyRect.bottom,
                    0xFF3E4758.toInt(), 0xFF212733.toInt(), Shader.TileMode.CLAMP
                )
            }
        )
        canvas.drawRoundRect(
            bodyRect, 58f * scale, 58f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF8893A6.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 5f * scale
            }
        )

        // Top speaker earpiece grille slots (sculpted 5-dot oval)
        val earY = bodyRect.top + 26f * scale
        for (i in -2..2) {
            canvas.drawCircle(w / 2f + i * 14f * scale, earY, 3.4f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF10141C.toInt()
            })
        }

        // Iconic silver sculpted Xpress-on screen bezel
        val silverFrame = RectF(
            bodyRect.left + 26f * scale,
            bodyRect.top + 48f * scale,
            bodyRect.right - 26f * scale,
            bodyRect.bottom - (if (isLand) 50f else 128f) * scale,
        )
        canvas.drawRoundRect(
            silverFrame, 32f * scale, 32f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    silverFrame.left, silverFrame.top, silverFrame.left, silverFrame.bottom,
                    0xFFE4E9F2.toInt(), 0xFF98A1B0.toInt(), Shader.TileMode.CLAMP
                )
            }
        )
        canvas.drawText(
            "CELL 3310",
            silverFrame.centerX(),
            silverFrame.top + 23f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF1E2430.toInt()
                textSize = 16f * scale
                this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.16f
            }
        )

        // Classic backlit olive-green LCD recess
        val lcdRect = RectF(
            silverFrame.left + 16f * scale,
            silverFrame.top + 32f * scale,
            silverFrame.right - 16f * scale,
            silverFrame.bottom - 18f * scale,
        )
        canvas.drawRoundRect(lcdRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.theme.surfaceColor
        })
        // Faint LCD dot-matrix pixel grid
        val pixelPaint = Paint().apply { color = 0x180F2A14; strokeWidth = 1f }
        val step = 10f * scale
        var px = lcdRect.left + step
        while (px < lcdRect.right) {
            canvas.drawLine(px, lcdRect.top, px, lcdRect.bottom, pixelPaint)
            px += step
        }
        var py = lcdRect.top + step
        while (py < lcdRect.bottom) {
            canvas.drawLine(lcdRect.left, py, lcdRect.right, py, pixelPaint)
            py += step
        }

        // Left signal bars + right battery gauge
        val inkColor = 0xFF132A12.toInt()
        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 21f * scale
            this.typeface = typeface
        }
        val activeBars = 3 + ((timeMs / 900L) % 2).toInt()
        for (b in 0..3) {
            val bx = lcdRect.left + 12f * scale + b * 7f * scale
            val bh = (6f + b * 4f) * scale
            val by = lcdRect.top + 32f * scale - bh
            canvas.drawRect(bx, by, bx + 4.5f * scale, lcdRect.top + 32f * scale, Paint().apply {
                color = inkColor
                alpha = if (b <= activeBars) 255 else 70
            })
        }
        val batRect = RectF(lcdRect.right - 36f * scale, lcdRect.top + 14f * scale, lcdRect.right - 12f * scale, lcdRect.top + 30f * scale)
        canvas.drawRect(batRect, Paint().apply { color = inkColor; style = Paint.Style.STROKE; strokeWidth = 2.2f * scale })
        canvas.drawRect(batRect.left + 3f * scale, batRect.top + 3f * scale, batRect.right - 6f * scale, batRect.bottom - 3f * scale, Paint().apply { color = inkColor })

        // Operator/Contact lockup in LCD header (native logo + @handle)
        val hasBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = lcdRect.centerX(),
            centerY = lcdRect.top + 24f * scale,
            maxWidth = lcdRect.width() - 104f * scale,
            scale = scale,
            input = input,
            textColor = inkColor,
            accentColor = inkColor,
            typeface = typeface,
            textSizeSp = 22f,
            logoFilter = ClipCoverFilter.MONOCHROME_GREEN,
            circularLogo = false,
        )
        if (!hasBrand) {
            canvas.drawText(
                input.theme.headerBadgeText,
                lcdRect.centerX(),
                lcdRect.top + 30f * scale,
                Paint(inkPaint).apply { textAlign = Paint.Align.CENTER },
            )
        }
        canvas.drawLine(lcdRect.left + 8f * scale, lcdRect.top + 42f * scale, lcdRect.right - 8f * scale, lcdRect.top + 42f * scale, Paint().apply {
            color = 0x55142A12; strokeWidth = 1.8f * scale
        })

        // Animated pixel snake / equalizer bar above softkeys
        val eqBaseY = lcdRect.bottom - 34f * scale
        for (i in 0..7) {
            val pulse = ((timeMs / 180L + i * 3) % 4).toInt() + 1
            val bx = lcdRect.left + 14f * scale + i * 10f * scale
            canvas.drawRect(bx, eqBaseY - pulse * 3f * scale, bx + 6f * scale, eqBaseY, Paint().apply { color = 0x99132A12.toInt() })
        }

        // Softkeys at bottom of LCD screen
        val softY = lcdRect.bottom - 10f * scale
        canvas.drawText("Menu", lcdRect.centerX(), softY, Paint(inkPaint).apply { textAlign = Paint.Align.CENTER })
        canvas.drawText("Names", lcdRect.right - 12f * scale, softY, Paint(inkPaint).apply { textAlign = Paint.Align.RIGHT })

        // Sculpted chrome Navi-key & top keypad row below bezel
        if (!isLand) {
            val navW = 148f * scale
            val navH = 38f * scale
            val navY = silverFrame.bottom + 24f * scale
            val navRect = RectF(w / 2f - navW / 2f, navY, w / 2f + navW / 2f, navY + navH)
            canvas.drawRoundRect(navRect, 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(navRect.left, navRect.top, navRect.left, navRect.bottom, 0xFFE5ECF5.toInt(), 0xFF7D8BA2.toInt(), Shader.TileMode.CLAMP)
            })
            canvas.drawRoundRect(RectF(navRect.left - 84f * scale, navY + 6f * scale, navRect.left - 24f * scale, navY + navH - 4f * scale), 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B778D.toInt() })
            canvas.drawRoundRect(RectF(navRect.right + 24f * scale, navY + 6f * scale, navRect.right + 84f * scale, navY + navH - 4f * scale), 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B778D.toInt() })

            // Hint of top numeric row 1-2-3 keys along very bottom edge of shell
            val keyY = navRect.bottom + 18f * scale
            val keyW = 74f * scale
            val keyH = 22f * scale
            for (k in -1..1) {
                val kx = w / 2f + k * 96f * scale - keyW / 2f
                canvas.drawRoundRect(RectF(kx, keyY, kx + keyW, keyY + keyH), 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF566175.toInt()
                })
            }
        }

        val inner = RectF(
            lcdRect.left + 14f * scale,
            lcdRect.top + 48f * scale,
            lcdRect.right - 14f * scale,
            lcdRect.bottom - 42f * scale,
        )
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = inkColor,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.MONOCHROME_PIXEL,
            coverFilter = ClipCoverFilter.MONOCHROME_GREEN,
            forceLandscapeSideBySide = isLand,
        )
    }

    fun drawWindowsXp(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        if (input.customization.backgroundStyle == ClipBackgroundStyle.THEME_DEFAULT) {
            val skyH = h * 0.62f
            canvas.drawRect(0f, 0f, w, skyH, Paint().apply {
                shader = LinearGradient(0f, 0f, 0f, skyH, 0xFF1A65DC.toInt(), 0xFF89CAFC.toInt(), Shader.TileMode.CLAMP)
            })
            val cloudDrift = sin(timeMs * 0.0005).toFloat() * 18f * scale
            val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x60FFFFFF }
            canvas.drawOval(RectF(w * 0.10f + cloudDrift, h * 0.07f, w * 0.42f + cloudDrift, h * 0.17f), cloudPaint)
            canvas.drawOval(RectF(w * 0.60f - cloudDrift, h * 0.13f, w * 0.92f - cloudDrift, h * 0.24f), cloudPaint)
            val hillBack = Path().apply {
                moveTo(0f, h * 0.58f)
                quadTo(w * 0.55f, h * 0.44f, w, h * 0.56f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            canvas.drawPath(hillBack, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF499E2B.toInt() })
            val hillFront = Path().apply {
                moveTo(0f, h * 0.66f)
                quadTo(w * 0.34f, h * 0.54f, w, h * 0.68f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            canvas.drawPath(hillFront, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, h * 0.55f, 0f, h, 0xFF69C539.toInt(), 0xFF3A7B1B.toInt(), Shader.TileMode.CLAMP)
            })
        }

        val taskbarH = (58f * scale).coerceAtLeast(38f * scale)
        val winRect = RectF(w * 0.05f, h * 0.05f, w * 0.95f, h - taskbarH - h * 0.032f)
        val radius = 14f * scale
        val titleBarH = 54f * scale

        canvas.drawRoundRect(
            RectF(winRect.left + 8f * scale, winRect.top + 10f * scale, winRect.right + 8f * scale, winRect.bottom + 10f * scale),
            radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x48000000 }
        )
        canvas.drawRoundRect(winRect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF3EFE4.toInt() })

        val titleSave = canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(winRect, radius, radius, Path.Direction.CW) })
        val titleRect = RectF(winRect.left, winRect.top, winRect.right, winRect.top + titleBarH)
        canvas.drawRect(titleRect, Paint().apply {
            shader = LinearGradient(
                titleRect.left, titleRect.top, titleRect.left, titleRect.bottom,
                intArrayOf(0xFF3E92FF.toInt(), 0xFF0055EA.toInt(), 0xFF003DB8.toInt()),
                floatArrayOf(0f, 0.25f, 1f), Shader.TileMode.CLAMP,
            )
        })

        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        val iconSize = 30f * scale
        val iconX = winRect.left + 14f * scale
        val iconY = titleRect.centerY() - iconSize / 2f
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(
                canvas, logo, RectF(iconX, iconY, iconX + iconSize, iconY + iconSize),
                circular = false, cornerRadius = 5f * scale, borderColor = Color.WHITE, borderStrokeWidth = 1.5f * scale
            )
        } else {
            val q = iconSize / 2f - 1.5f * scale
            canvas.drawRect(iconX, iconY, iconX + q, iconY + q, Paint().apply { color = 0xFFFF5E3A.toInt() })
            canvas.drawRect(iconX + q + 3f * scale, iconY, iconX + iconSize, iconY + q, Paint().apply { color = 0xFF66CC33.toInt() })
            canvas.drawRect(iconX, iconY + q + 3f * scale, iconX + q, iconY + iconSize, Paint().apply { color = 0xFF33B5FF.toInt() })
            canvas.drawRect(iconX + q + 3f * scale, iconY + q + 3f * scale, iconX + iconSize, iconY + iconSize, Paint().apply { color = 0xFFFFCC00.toInt() })
        }

        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle)
        val winTitle = if (handle.isNotEmpty()) "$handle — Lyric Player" else input.theme.headerBadgeText
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f * scale
            this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(2f * scale, 1f * scale, 1f * scale, 0xAA001850.toInt())
        }
        val btnW = 30f * scale
        val buttonsRight = winRect.right - 12f * scale
        val maxTitleW = (buttonsRight - 3 * (btnW + 5f * scale) - (iconX + iconSize + 18f * scale)).coerceAtLeast(40f * scale)
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(winTitle, titlePaint, maxTitleW),
            iconX + iconSize + 12f * scale,
            titleRect.centerY() + 8f * scale,
            titlePaint,
        )

        val btnTop = titleRect.centerY() - btnW / 2f
        val closeX = buttonsRight - btnW
        val maxX = closeX - btnW - 5f * scale
        val minX = maxX - btnW - 5f * scale
        val btnBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 1.6f * scale }
        val symPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; strokeWidth = 2.6f * scale; strokeCap = Paint.Cap.ROUND }

        canvas.drawRoundRect(RectF(minX, btnTop, minX + btnW, btnTop + btnW), 5f * scale, 5f * scale, Paint().apply { color = 0xFF2874F0.toInt() })
        canvas.drawRoundRect(RectF(minX, btnTop, minX + btnW, btnTop + btnW), 5f * scale, 5f * scale, btnBorder)
        canvas.drawLine(minX + 8f * scale, btnTop + btnW - 8f * scale, minX + btnW - 8f * scale, btnTop + btnW - 8f * scale, symPaint)
        canvas.drawRoundRect(RectF(maxX, btnTop, maxX + btnW, btnTop + btnW), 5f * scale, 5f * scale, Paint().apply { color = 0xFF2874F0.toInt() })
        canvas.drawRoundRect(RectF(maxX, btnTop, maxX + btnW, btnTop + btnW), 5f * scale, 5f * scale, btnBorder)
        canvas.drawRect(RectF(maxX + 8f * scale, btnTop + 8f * scale, maxX + btnW - 8f * scale, btnTop + btnW - 8f * scale), Paint(symPaint).apply { style = Paint.Style.STROKE })
        canvas.drawRoundRect(RectF(closeX, btnTop, closeX + btnW, btnTop + btnW), 5f * scale, 5f * scale, Paint().apply { color = 0xFFE34B2D.toInt() })
        canvas.drawRoundRect(RectF(closeX, btnTop, closeX + btnW, btnTop + btnW), 5f * scale, 5f * scale, btnBorder)
        canvas.drawLine(closeX + 9f * scale, btnTop + 9f * scale, closeX + btnW - 9f * scale, btnTop + btnW - 9f * scale, symPaint)
        canvas.drawLine(closeX + btnW - 9f * scale, btnTop + 9f * scale, closeX + 9f * scale, btnTop + btnW - 9f * scale, symPaint)

        val menuRect = RectF(winRect.left, titleRect.bottom, winRect.right, titleRect.bottom + 32f * scale)
        canvas.drawRect(menuRect, Paint().apply { color = 0xFFECE9D8.toInt() })
        canvas.drawLine(menuRect.left, menuRect.bottom, menuRect.right, menuRect.bottom, Paint().apply { color = 0xFFC5C0AE.toInt(); strokeWidth = 1.5f * scale })
        canvas.drawText(
            "File   View   Play   Lyrics   Help",
            menuRect.left + 16f * scale, menuRect.centerY() + 6f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1F2328.toInt(); textSize = 17f * scale; this.typeface = Typeface.SANS_SERIF }
        )
        canvas.restoreToCount(titleSave)

        canvas.drawRoundRect(winRect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF0055EA.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f * scale
        })

        // Taskbar
        val tbTop = h - taskbarH
        canvas.drawRect(0f, tbTop, w, h, Paint().apply {
            shader = LinearGradient(0f, tbTop, 0f, h, intArrayOf(0xFF3E8CF5.toInt(), 0xFF215ED9.toInt(), 0xFF1941A5.toInt()), null, Shader.TileMode.CLAMP)
        })
        val startW = 118f * scale
        val startRect = RectF(0f, tbTop, startW, h)
        val startPath = Path().apply {
            moveTo(0f, tbTop)
            lineTo(startW - 14f * scale, tbTop)
            quadTo(startW + 10f * scale, tbTop + taskbarH / 2f, startW - 14f * scale, h)
            lineTo(0f, h); close()
        }
        canvas.drawPath(startPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, tbTop, 0f, h, 0xFF69C645.toInt(), 0xFF2E851A.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawText("start", startW * 0.48f, startRect.centerY() + 8f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 23f * scale; this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC); textAlign = Paint.Align.CENTER
        })

        val hasSocial = input.branding.platform != SocialPlatform.NONE
        val trayW = if (hasSocial) 144f * scale else 100f * scale
        val trayRect = RectF(w - trayW, tbTop, w, h)
        canvas.drawRect(trayRect, Paint().apply {
            shader = LinearGradient(trayRect.left, tbTop, trayRect.left, h, 0xFF1A96EE.toInt(), 0xFF0E6FD0.toInt(), Shader.TileMode.CLAMP)
        })
        if (hasSocial) {
            ClipRenderPrimitives.drawSocialVectorIcon(
                canvas, input.branding.platform, trayRect.left + 28f * scale, trayRect.centerY(), 24f * scale, Color.WHITE
            )
        }
        canvas.drawText(
            formatClock(timeMs), trayRect.right - 14f * scale, trayRect.centerY() + 7f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 18f * scale; this.typeface = Typeface.SANS_SERIF; textAlign = Paint.Align.RIGHT }
        )

        val taskLeft = startW + 14f * scale
        val taskRight = (trayRect.left - 14f * scale).coerceAtLeast(taskLeft + 60f * scale)
        if (taskRight - taskLeft > 80f * scale) {
            val taskRect = RectF(taskLeft, tbTop + 7f * scale, min(taskLeft + 290f * scale, taskRight), h - 7f * scale)
            canvas.drawRoundRect(taskRect, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1B4BB7.toInt() })
            if (logo != null) {
                ClipRenderPrimitives.drawBrandLogoBitmap(
                    canvas, logo, RectF(taskRect.left + 8f * scale, taskRect.centerY() - 12f * scale, taskRect.left + 32f * scale, taskRect.centerY() + 12f * scale),
                    circular = false, cornerRadius = 3f * scale
                )
            }
            val labelText = if (handle.isNotEmpty()) handle else "Metrolist Player"
            val tbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 18f * scale; this.typeface = Typeface.SANS_SERIF }
            val textX = taskRect.left + (if (logo != null) 40f else 14f) * scale
            canvas.drawText(
                ClipRenderPrimitives.ellipsizeText(labelText, tbPaint, (taskRect.right - textX - 10f * scale).coerceAtLeast(20f * scale)),
                textX, taskRect.centerY() + 6f * scale, tbPaint
            )
        }

        val inner = RectF(winRect.left + 24f * scale, menuRect.bottom + 14f * scale, winRect.right - 24f * scale, winRect.bottom - 18f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF111827.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawRetroArcade(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        // Multi-speed parallax pixel starfield
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 28) {
            val sx = ((i * 193 + (timeMs / 35L).toInt() * ((i % 3) + 1)) % 1000) / 1000f * w
            val sy = ((i * 317) % 1000) / 1000f * h
            starPaint.color = if (i % 4 == 0) input.effectiveAccentColor else 0x88FFFFFF.toInt()
            canvas.drawRect(sx, sy, sx + 4f * scale, sy + 4f * scale, starPaint)
        }

        // Open arcade cabinet marquee bar top & coin-op bottom footer (no heavy central dark box)
        val inset = 22f * scale
        val topHud = RectF(inset, inset, w - inset, inset + 58f * scale)
        canvas.drawRoundRect(topHud, 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC0D0A24.toInt() })
        canvas.drawRoundRect(topHud, 12f * scale, 12f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveAccentColor; style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })

        val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFE600.toInt(); textSize = 22f * scale; this.typeface = typeface
        }
        val handle = ClipRenderPrimitives.formatHandle(input.branding.handle)
        val p1Label = if (handle.isNotEmpty()) "1UP $handle" else "1UP PLAYER"
        val logo = input.branding.logoBitmap?.takeIf { !it.isRecycled }
        var leftCursor = topHud.left + 16f * scale
        if (logo != null) {
            ClipRenderPrimitives.drawBrandLogoBitmap(
                canvas, logo, RectF(leftCursor, topHud.centerY() - 16f * scale, leftCursor + 32f * scale, topHud.centerY() + 16f * scale),
                circular = false, cornerRadius = 4f * scale, borderColor = 0xFFFFE600.toInt(), borderStrokeWidth = 1.6f * scale
            )
            leftCursor += 40f * scale
        }
        canvas.drawText(ClipRenderPrimitives.ellipsizeText(p1Label, hudPaint, topHud.width() * 0.56f), leftCursor, topHud.centerY() + 8f * scale, hudPaint)

        val score = 10000 + ((timeMs / 80L) % 89000L)
        canvas.drawText("HI $score", topHud.right - 16f * scale, topHud.centerY() + 8f * scale, Paint(hudPaint).apply {
            color = 0xFF00F5FF.toInt(); textAlign = Paint.Align.RIGHT
        })

        // Chiptune EQ bars along bottom edge + "INSERT COIN" blink
        val barCount = 18
        val eqW = w - inset * 2f
        val eqSlot = eqW / barCount
        for (i in 0 until barCount) {
            val wave = (sin(timeMs * 0.009 + i * 0.7) * 0.5 + 0.5).toFloat()
            val bh = (10f + 32f * wave) * scale
            val bx = inset + i * eqSlot
            canvas.drawRect(bx, h - inset - bh, bx + eqSlot * 0.65f, h - inset, Paint().apply {
                color = if (i % 2 == 0) 0xFF00F5FF.toInt() else 0xFFFF2A9D.toInt()
            })
        }
        if ((timeMs / 500L) % 2L == 0L) {
            canvas.drawText("CREDIT 02", w / 2f, h - inset - 40f * scale, Paint(hudPaint).apply {
                color = 0xFFFFE600.toInt(); textSize = 15f * scale; textAlign = Paint.Align.CENTER
            })
        }

        // Faint CRT scanlines
        val scan = Paint().apply { color = 0x16000000; strokeWidth = 1.5f }
        var sy = 0f
        while (sy < h) {
            canvas.drawLine(0f, sy, w, sy, scan)
            sy += 7f * scale
        }

        val inner = RectF(inset + 18f * scale, topHud.bottom + 18f * scale, w - inset - 18f * scale, h - inset - 60f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = 0xFF00F5FF.toInt(),
            lyricSurfaceStyle = ClipLyricSurfaceStyle.COMIC_OUTLINE,
            coverShape = ClipCoverShape.ROUNDED_RECT,
            coverBorderColor = 0xFFFFE600.toInt(),
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawCrtCabinet(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val outer = RectF(w * 0.045f, h * 0.05f, w * 0.955f, h * 0.95f)
        canvas.drawRoundRect(outer, 30f * scale, 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF21242B.toInt() })
        canvas.drawRoundRect(outer, 30f * scale, 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF525866.toInt(); style = Paint.Style.STROKE; strokeWidth = 4f * scale
        })

        // Amber CRT curved monitor screen
        val crt = RectF(outer.left + 26f * scale, outer.top + 26f * scale, outer.right - 26f * scale, outer.bottom - 58f * scale)
        canvas.drawRoundRect(crt, 28f * scale, 28f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                crt.centerX(), crt.centerY(), crt.width() * 0.72f,
                0xFF2B1804.toInt(), 0xFF090401.toInt(), Shader.TileMode.CLAMP
            )
        })

        // Oscilloscope live dual waveform inside top of CRT
        val scopeTop = crt.top + 18f * scale
        val scopeBot = scopeTop + 44f * scale
        val wavePath = Path()
        val steps = 42
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = crt.left + 20f * scale + (crt.width() - 40f * scale) * t
            val y = (scopeTop + scopeBot) / 2f + sin(t * 14.0 + timeMs * 0.009).toFloat() *
                cos(t * 5.0 - timeMs * 0.004).toFloat() * 16f * scale
            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        canvas.drawPath(wavePath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveHighlightTextColor; style = Paint.Style.STROKE; strokeWidth = 2.8f * scale
            setShadowLayer(8f * scale, 0f, 0f, input.effectiveAccentColor)
        })

        // Bezel lower-strip power LED + etched terminal ID (@handle + logo)
        val ledOn = ((timeMs / 450L) % 2L) == 0L
        canvas.drawCircle(outer.right - 38f * scale, outer.bottom - 28f * scale, 6.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (ledOn) 0xFFFF9F1C.toInt() else 0xFF6E3B00.toInt()
        })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, outer.left + 32f * scale, outer.bottom - 28f * scale, outer.width() * 0.72f,
            scale, input, 0xFFE5A94C.toInt(), 0xFFFFB000.toInt(), typeface, textSizeSp = 22f, align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.AMBER_PHOSPHOR, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText("PHOSPHOR CRT-84", outer.left + 32f * scale, outer.bottom - 20f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFCC8B38.toInt(); textSize = 20f * scale; this.typeface = typeface
            })
        }

        val scan = Paint().apply { color = 0x24000000; strokeWidth = 1.6f }
        var sy = crt.top + 8f * scale
        while (sy < crt.bottom - 8f * scale) {
            canvas.drawLine(crt.left + 6f * scale, sy, crt.right - 6f * scale, sy, scan)
            sy += 6f * scale
        }
        canvas.drawRoundRect(crt, 28f * scale, 28f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xAAFF9F1C.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })

        val inner = RectF(crt.left + 22f * scale, scopeBot + 10f * scale, crt.right - 22f * scale, crt.bottom - 18f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = input.effectiveHighlightTextColor,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.CRT_GLOW,
            coverFilter = ClipCoverFilter.AMBER_PHOSPHOR,
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawGameBoy(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        val shell = RectF(w * 0.055f, h * 0.05f, w * 0.945f, h * 0.95f)
        canvas.drawRoundRect(shell, 26f * scale, 52f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD9D4C5.toInt() })
        canvas.drawRoundRect(shell, 26f * scale, 52f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA29B8A.toInt(); style = Paint.Style.STROKE; strokeWidth = 4f * scale
        })

        val lensBot = if (isLand) shell.bottom - 30f * scale else shell.bottom - 125f * scale
        val lens = RectF(shell.left + 28f * scale, shell.top + 28f * scale, shell.right - 28f * scale, lensBot)
        canvas.drawRoundRect(lens, 16f * scale, 36f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF5D616B.toInt() })

        val stripeY = lens.top + 22f * scale
        canvas.drawLine(lens.left + 20f * scale, stripeY, lens.right - 20f * scale, stripeY, Paint().apply { color = 0xFF7B2145.toInt(); strokeWidth = 3f * scale })
        canvas.drawLine(lens.left + 20f * scale, stripeY + 7f * scale, lens.right - 20f * scale, stripeY + 7f * scale, Paint().apply { color = 0xFF283566.toInt(); strokeWidth = 3f * scale })
        canvas.drawText("DOT MATRIX WITH STEREO SOUND", lens.centerX(), stripeY + 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE5E7EB.toInt(); textSize = 12f * scale; this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER
        })

        val ledCx = lens.left + 22f * scale
        val ledCy = lens.centerY() - 30f * scale
        canvas.drawCircle(ledCx, ledCy, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF2E43.toInt() })

        val lcd = RectF(lens.left + 44f * scale, stripeY + 34f * scale, lens.right - 26f * scale, lens.bottom - 24f * scale)
        canvas.drawRect(lcd, Paint().apply { color = input.theme.surfaceColor })

        val darkInk = 0xFF0F380F.toInt()
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, lcd.centerX(), lcd.top + 24f * scale, lcd.width() - 24f * scale,
            scale, input, darkInk, darkInk, typeface, textSizeSp = 19f,
            logoFilter = ClipCoverFilter.MONOCHROME_OLIVE, circularLogo = false,
        )
        if (!drewBrand) {
            canvas.drawText(input.theme.headerBadgeText, lcd.centerX(), lcd.top + 28f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = darkInk; textSize = 17f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }
        canvas.drawLine(lcd.left + 10f * scale, lcd.top + 42f * scale, lcd.right - 10f * scale, lcd.top + 42f * scale, Paint().apply {
            color = darkInk; strokeWidth = 2f * scale
        })

        if (!isLand) {
            val ctrlCy = (lens.bottom + shell.bottom) / 2f
            val dCx = shell.left + 94f * scale
            canvas.drawRect(dCx - 30f * scale, ctrlCy - 10f * scale, dCx + 30f * scale, ctrlCy + 10f * scale, Paint().apply { color = 0xFF2B2D32.toInt() })
            canvas.drawRect(dCx - 10f * scale, ctrlCy - 30f * scale, dCx + 10f * scale, ctrlCy + 30f * scale, Paint().apply { color = 0xFF2B2D32.toInt() })

            val abPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF8C1D40.toInt() }
            canvas.drawCircle(shell.right - 110f * scale, ctrlCy + 10f * scale, 18f * scale, abPaint)
            canvas.drawCircle(shell.right - 64f * scale, ctrlCy - 12f * scale, 18f * scale, abPaint)
        }

        val inner = RectF(lcd.left + 14f * scale, lcd.top + 48f * scale, lcd.right - 14f * scale, lcd.bottom - 14f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = darkInk,
            lyricSurfaceStyle = ClipLyricSurfaceStyle.MONOCHROME_PIXEL,
            coverFilter = ClipCoverFilter.MONOCHROME_OLIVE,
            forceLandscapeSideBySide = isLand,
        )
    }

    fun drawMp3ClickWheel(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        val body = RectF(w * 0.06f, h * 0.045f, w * 0.94f, h * 0.955f)
        canvas.drawRoundRect(body, 40f * scale, 40f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(body.left, body.top, body.right, body.bottom, 0xFFF3F6FA.toInt(), 0xFFCBD2DC.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawRoundRect(body, 40f * scale, 40f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF8F98A6.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale
        })

        val screenRect: RectF
        val wheelCx: Float
        val wheelCy: Float
        val wheelR: Float
        if (isLand) {
            screenRect = RectF(body.left + 26f * scale, body.top + 26f * scale, body.left + body.width() * 0.60f, body.bottom - 26f * scale)
            wheelCx = (screenRect.right + body.right) / 2f
            wheelCy = body.centerY()
            wheelR = min((body.right - screenRect.right) * 0.40f, body.height() * 0.36f)
        } else {
            val wheelAreaH = min(body.height() * 0.34f, 290f * scale)
            screenRect = RectF(body.left + 28f * scale, body.top + 26f * scale, body.right - 28f * scale, body.bottom - wheelAreaH - 22f * scale)
            wheelCx = body.centerX()
            wheelCy = (screenRect.bottom + body.bottom) / 2f
            wheelR = min(wheelAreaH * 0.44f, body.width() * 0.24f)
        }

        canvas.drawRoundRect(screenRect, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF181D26.toInt() })
        val lcd = RectF(screenRect.left + 8f * scale, screenRect.top + 8f * scale, screenRect.right - 8f * scale, screenRect.bottom - 8f * scale)
        canvas.drawRoundRect(lcd, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })

        val barH = 38f * scale
        canvas.drawRect(lcd.left, lcd.top, lcd.right, lcd.top + barH, Paint().apply {
            shader = LinearGradient(lcd.left, lcd.top, lcd.left, lcd.top + barH, 0xFFEDF2F8.toInt(), 0xFFD2DBE6.toInt(), Shader.TileMode.CLAMP)
        })
        ClipRenderPrimitives.drawInlineBranding(
            canvas, lcd.left + 12f * scale, lcd.top + barH / 2f, lcd.width() - 60f * scale, scale, input,
            0xFF111827.toInt(), 0xFF2563EB.toInt(), typeface, textSizeSp = 20f, align = Paint.Align.LEFT,
        )
        if (!input.branding.hasAnyBranding) {
            canvas.drawText("▶ Now Playing", lcd.left + 14f * scale, lcd.top + 25f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF111827.toInt(); textSize = 18f * scale; this.typeface = Typeface.create(typeface, Typeface.BOLD)
            })
        }
        val bat = RectF(lcd.right - 34f * scale, lcd.top + 11f * scale, lcd.right - 10f * scale, lcd.top + 26f * scale)
        canvas.drawRect(bat, Paint().apply { color = 0xFF22C55E.toInt() })
        canvas.drawRect(bat, Paint().apply { color = 0xFF4B5563.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.5f * scale })

        val dur = (input.clipEndMs - input.clipStartMs).coerceAtLeast(1L)
        val prog = ((timeMs - input.clipStartMs).toFloat() / dur).coerceIn(0f, 1f)
        val scrubY = lcd.bottom - 18f * scale
        canvas.drawRoundRect(RectF(lcd.left + 18f * scale, scrubY, lcd.right - 18f * scale, scrubY + 7f * scale), 4f * scale, 4f * scale, Paint().apply { color = 0xFFE2E8F0.toInt() })
        canvas.drawRoundRect(RectF(lcd.left + 18f * scale, scrubY, lcd.left + 18f * scale + (lcd.width() - 36f * scale) * prog, scrubY + 7f * scale), 4f * scale, 4f * scale, Paint().apply { color = input.effectiveAccentColor })

        canvas.drawCircle(wheelCx, wheelCy, wheelR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE2E6ED.toInt() })
        canvas.drawCircle(wheelCx, wheelCy, wheelR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB0B8C5.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })
        canvas.drawCircle(wheelCx, wheelCy, wheelR * 0.35f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFDFEFF.toInt() })
        canvas.drawCircle(wheelCx, wheelCy, wheelR * 0.35f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFBCC4D0.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.8f * scale
        })
        val wheelLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF64748B.toInt(); textSize = (wheelR * 0.14f).coerceAtLeast(11f * scale)
            this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("MENU", wheelCx, wheelCy - wheelR * 0.62f, wheelLabelPaint)
        canvas.drawText("►❚❚", wheelCx, wheelCy + wheelR * 0.72f, wheelLabelPaint)
        canvas.drawText("◄◄", wheelCx - wheelR * 0.66f, wheelCy + 4f * scale, wheelLabelPaint)
        canvas.drawText("►►", wheelCx + wheelR * 0.66f, wheelCy + 4f * scale, wheelLabelPaint)

        val inner = RectF(lcd.left + 16f * scale, lcd.top + barH + 10f * scale, lcd.right - 16f * scale, scrubY - 12f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF111827.toInt(),
            forceLandscapeSideBySide = isLand,
        )
    }

    fun drawCassetteTape(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val shell = RectF(w * 0.055f, h * 0.06f, w * 0.945f, h * 0.94f)
        canvas.drawRoundRect(shell, 26f * scale, 26f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF23252C.toInt() })
        canvas.drawRoundRect(shell, 26f * scale, 26f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF545966.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.5f * scale
        })

        val screwP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF8B93A3.toInt() }
        listOf(
            shell.left + 20f * scale to shell.top + 20f * scale,
            shell.right - 20f * scale to shell.top + 20f * scale,
            shell.left + 20f * scale to shell.bottom - 20f * scale,
            shell.right - 20f * scale to shell.bottom - 20f * scale,
        ).forEach { (sx, sy) -> canvas.drawCircle(sx, sy, 6.5f * scale, screwP) }

        val label = RectF(shell.left + 26f * scale, shell.top + 30f * scale, shell.right - 26f * scale, shell.bottom - 48f * scale)
        canvas.drawRoundRect(label, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF3E4C8.toInt() })

        val stripeH = 58f * scale
        canvas.drawRoundRect(RectF(label.left, label.top, label.right, label.top + stripeH), 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = input.effectiveAccentColor
        })
        canvas.drawRect(label.left, label.top + stripeH - 14f * scale, label.right, label.top + stripeH, Paint().apply { color = 0xFF1F1D1B.toInt() })

        val drawnBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas = canvas,
            centerX = label.left + 16f * scale,
            centerY = label.top + stripeH * 0.38f,
            maxWidth = label.width() * 0.68f,
            scale = scale,
            input = input,
            textColor = 0xFF1B1917.toInt(),
            accentColor = 0xFF1B1917.toInt(),
            typeface = typeface,
            textSizeSp = 23f,
            align = Paint.Align.LEFT,
            logoFilter = ClipCoverFilter.SEPIA_WARM,
            circularLogo = false,
        )
        if (!drawnBrand) {
            canvas.drawText("SIDE A // C-90", label.left + 18f * scale, label.top + 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF1B1917.toInt(); textSize = 21f * scale; this.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            })
        }
        canvas.drawText("HI-FI CrO2", label.right - 16f * scale, label.top + 30f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1B1917.toInt(); textSize = 16f * scale; this.typeface = Typeface.MONOSPACE; textAlign = Paint.Align.RIGHT
        })

        val rulePaint = Paint().apply { color = 0x44574F45; strokeWidth = 1.5f * scale }
        var ry = label.top + stripeH + 26f * scale
        while (ry < label.bottom - 20f * scale) {
            canvas.drawLine(label.left + 18f * scale, ry, label.right - 18f * scale, ry, rulePaint)
            ry += 38f * scale
        }

        // Translucent tape window with magnetic tape pancake scaling with progress + guide rollers
        val winW = min(label.width() * 0.60f, 360f * scale)
        val winH = 64f * scale
        val winRect = RectF(label.centerX() - winW / 2f, label.bottom - winH - 12f * scale, label.centerX() + winW / 2f, label.bottom - 12f * scale)
        canvas.drawRoundRect(winRect, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1D1F26.toInt() })
        val clipDur = (input.clipEndMs - input.clipStartMs).coerceAtLeast(1L)
        val prog = ((timeMs - input.clipStartMs).toFloat() / clipDur).coerceIn(0f, 1f)
        val angle = (timeMs / 1000f) * 140f
        val leftX = winRect.left + winW * 0.25f
        val rightX = winRect.right - winW * 0.25f
        listOf(leftX to (1f - prog * 0.35f), rightX to (0.65f + prog * 0.35f)).forEach { (rx, tapeFactor) ->
            val rcy = winRect.centerY()
            val tapeR = 26f * scale * tapeFactor
            canvas.drawCircle(rx, rcy, tapeR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF3E2723.toInt() })
            val rr = 20f * scale
            canvas.drawCircle(rx, rcy, rr, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFECECEC.toInt() })
            for (s in 0..5) {
                val a = Math.toRadians((angle + s * 60f).toDouble())
                canvas.drawLine(rx, rcy, rx + cos(a).toFloat() * rr, rcy + sin(a).toFloat() * rr, Paint().apply {
                    color = 0xFF23252C.toInt(); strokeWidth = 3f * scale
                })
            }
            canvas.drawCircle(rx, rcy, 7f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1D1F26.toInt() })
        }

        // Bottom trapezoid cassette bridge lip
        val bridgePath = Path().apply {
            moveTo(shell.left + shell.width() * 0.16f, shell.bottom)
            lineTo(shell.left + shell.width() * 0.22f, shell.bottom - 34f * scale)
            lineTo(shell.right - shell.width() * 0.22f, shell.bottom - 34f * scale)
            lineTo(shell.right - shell.width() * 0.16f, shell.bottom)
            close()
        }
        canvas.drawPath(bridgePath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF191B21.toInt() })

        val inner = RectF(label.left + 20f * scale, label.top + stripeH + 14f * scale, label.right - 20f * scale, winRect.top - 12f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFF1E1B18.toInt(),
            coverFilter = ClipCoverFilter.SEPIA_WARM, forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawVinylTurntable(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        val plinth = RectF(w * 0.04f, h * 0.045f, w * 0.96f, h * 0.955f)
        canvas.drawRoundRect(plinth, 24f * scale, 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(plinth.left, plinth.top, plinth.right, plinth.bottom, 0xFF533422.toInt(), 0xFF24140B.toInt(), Shader.TileMode.CLAMP)
        })
        val grainPaint = Paint().apply { color = 0x22150A04; strokeWidth = 2f * scale }
        var gy = plinth.top + 18f * scale
        while (gy < plinth.bottom - 14f * scale) {
            canvas.drawLine(plinth.left + 8f * scale, gy, plinth.right - 8f * scale, gy + 5f * scale, grainPaint)
            gy += 22f * scale
        }
        canvas.drawRoundRect(plinth, 24f * scale, 24f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD4A359.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })

        val platterR = if (isLand) min(plinth.width() * 0.24f, plinth.height() * 0.40f) else min(plinth.width() * 0.30f, plinth.height() * 0.23f)
        val discCx = if (isLand) plinth.left + plinth.width() * 0.27f else plinth.centerX() - 22f * scale
        val discCy = if (isLand) plinth.centerY() - 12f * scale else plinth.top + platterR + 34f * scale

        canvas.drawCircle(discCx, discCy, platterR + 11f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF9EA5B0.toInt() })
        // Animated platter strobe dots along aluminum rim
        val strobeDot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF5E00.toInt() }
        for (d in 0 until 24) {
            val a = Math.toRadians((d * 15f + (timeMs / 40f)).toDouble())
            canvas.drawCircle(discCx + cos(a).toFloat() * (platterR + 5.5f * scale), discCy + sin(a).toFloat() * (platterR + 5.5f * scale), 2f * scale, strobeDot)
        }
        canvas.drawCircle(discCx, discCy, platterR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E0F12.toInt() })

        // Rotating vinyl groove sheen + rotating center album art label
        val spinDeg = (timeMs / 1000f) * 32f
        val save = canvas.save()
        canvas.rotate(spinDeg, discCx, discCy)
        val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x26FFFFFF; style = Paint.Style.STROKE; strokeWidth = 1.6f * scale }
        for (r in 1..6) {
            canvas.drawCircle(discCx, discCy, platterR * (0.42f + r * 0.085f), groovePaint)
        }
        val labelR = platterR * 0.36f
        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas, input.coverArt, RectF(discCx - labelR, discCy - labelR, discCx + labelR, discCy + labelR),
            cornerRadius = labelR, borderColor = 0xFFD4A359.toInt(), borderWidth = 2.5f * scale,
            fallbackColor = input.effectiveAccentColor, shape = ClipCoverShape.CIRCLE,
        )
        canvas.drawCircle(discCx, discCy, 6.5f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE5E7EB.toInt() })
        canvas.restoreToCount(save)

        // Diagonal glossy vinyl light specular wedge
        canvas.drawArc(
            RectF(discCx - platterR, discCy - platterR, discCx + platterR, discCy + platterR),
            -42f, 22f, true, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x16FFFFFF }
        )

        // Brushed metallic tonearm anchored top-right of platter
        val pivotX = discCx + platterR + 24f * scale
        val pivotY = discCy - platterR * 0.72f
        canvas.drawCircle(pivotX, pivotY, 16f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFC5CCD6.toInt() })
        val armTipX = discCx + platterR * 0.54f
        val armTipY = discCy + platterR * 0.25f
        canvas.drawLine(pivotX, pivotY, armTipX, armTipY, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD1D7E0.toInt(); strokeWidth = 7f * scale; strokeCap = Paint.Cap.ROUND
        })
        canvas.drawRoundRect(RectF(armTipX - 10f * scale, armTipY - 5f * scale, armTipX + 8f * scale, armTipY + 12f * scale), 3f * scale, 3f * scale, Paint().apply { color = 0xFF1F2329.toInt() })

        // Engraved brushed brass plaque at bottom (riveted nameplate instead of dark pill)
        val plateY = plinth.bottom - 30f * scale
        if (input.branding.hasAnyBranding) {
            val plaqueW = min(plinth.width() * 0.76f, 540f * scale)
            val plaqueRect = RectF(plinth.centerX() - plaqueW / 2f, plateY - 22f * scale, plinth.centerX() + plaqueW / 2f, plateY + 22f * scale)
            canvas.drawRoundRect(plaqueRect, 6f * scale, 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(plaqueRect.left, plaqueRect.top, plaqueRect.right, plaqueRect.bottom, 0xFFDFB573.toInt(), 0xFFA67832.toInt(), Shader.TileMode.CLAMP)
            })
            canvas.drawCircle(plaqueRect.left + 12f * scale, plateY, 3f * scale, Paint().apply { color = 0xFF3E2712.toInt() })
            canvas.drawCircle(plaqueRect.right - 12f * scale, plateY, 3f * scale, Paint().apply { color = 0xFF3E2712.toInt() })
            ClipRenderPrimitives.drawInlineBranding(
                canvas, plinth.centerX(), plateY, plaqueW - 44f * scale, scale, input,
                0xFF231409.toInt(), 0xFF231409.toInt(), typeface, textSizeSp = 22f,
            )
        } else {
            canvas.drawText(input.theme.headerBadgeText, plinth.centerX(), plateY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFD4A359.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        return if (isLand) {
            val rightLeft = discCx + platterR + 48f * scale
            val lyricRect = RectF(rightLeft, plinth.top + 88f * scale, plinth.right - 26f * scale, plateY - 30f * scale)
            ClipContentRegion(
                contentBounds = RectF(rightLeft, plinth.top + 22f * scale, plinth.right - 26f * scale, plateY - 28f * scale),
                coverRect = RectF(discCx - labelR, discCy - labelR, discCx + labelR, discCy + labelR),
                lyricBounds = lyricRect,
                titleY = plinth.top + 48f * scale,
                artistY = plinth.top + 76f * scale,
                headerTextColor = 0xFFF3E7D3.toInt(),
                suppressDefaultCoverCard = true,
                forceCenterHeaderText = true,
            )
        } else {
            val topArea = discCy + platterR + 18f * scale
            val inner = RectF(plinth.left + 26f * scale, topArea, plinth.right - 26f * scale, plateY - 28f * scale)
            ClipRenderPrimitives.computeAdaptiveLayout(
                inner = inner, scale = scale, input = input, headerColor = 0xFFF3E7D3.toInt(),
                suppressDefaultCoverCard = true,
            )
        }
    }

    fun drawRetroRadio(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val cabinet = RectF(w * 0.045f, h * 0.055f, w * 0.955f, h * 0.945f)
        canvas.drawRoundRect(cabinet, 22f * scale, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF3E2216.toInt() })
        val face = RectF(cabinet.left + 16f * scale, cabinet.top + 16f * scale, cabinet.right - 16f * scale, cabinet.bottom - 16f * scale)
        canvas.drawRoundRect(face, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(face.left, face.top, face.left, face.bottom, 0xFF1F2329.toInt(), 0xFF121519.toInt(), Shader.TileMode.CLAMP)
        })

        // Glowing warm amber FM tuner scale window
        val dialRect = RectF(face.left + 18f * scale, face.top + 18f * scale, face.right - 18f * scale, face.top + 96f * scale)
        canvas.drawRoundRect(dialRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(dialRect.left, dialRect.top, dialRect.right, dialRect.bottom, 0xFF3D270C.toInt(), 0xFF5F3E12.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawRoundRect(dialRect, 10f * scale, 10f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD99B4E.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })

        val freqPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFDDA1.toInt(); textSize = 16f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
        }
        val ticks = listOf("88", "92", "96", "100", "104", "108")
        ticks.forEachIndexed { idx, freq ->
            val fx = dialRect.left + 38f * scale + (dialRect.width() - 76f * scale) * (idx / 5f)
            canvas.drawText(freq, fx, dialRect.top + 32f * scale, freqPaint)
            canvas.drawLine(fx, dialRect.top + 40f * scale, fx, dialRect.top + 56f * scale, Paint().apply { color = 0xAAFFDDA1.toInt(); strokeWidth = 2f * scale })
        }
        val needlePos = 0.5f + 0.34f * sin(timeMs * 0.0012).toFloat()
        val nx = dialRect.left + 32f * scale + (dialRect.width() - 64f * scale) * needlePos
        canvas.drawLine(nx, dialRect.top + 10f * scale, nx, dialRect.bottom - 10f * scale, Paint().apply { color = 0xFFFF3B30.toInt(); strokeWidth = 3.5f * scale })

        val ctrlY = face.bottom - 44f * scale
        canvas.drawCircle(face.left + 44f * scale, ctrlY, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD1D5DB.toInt() })
        canvas.drawCircle(face.right - 44f * scale, ctrlY, 22f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD1D5DB.toInt() })
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, face.centerX(), ctrlY, face.width() - 140f * scale, scale, input,
            0xFFFFDDA1.toInt(), 0xFFFF7A2F.toInt(), typeface, textSizeSp = 22f,
        )
        if (!drewBrand) {
            canvas.drawText(input.theme.footerBadgeText, face.centerX(), ctrlY + 6f * scale, Paint(freqPaint).apply { textSize = 19f * scale })
        }

        val inner = RectF(face.left + 20f * scale, dialRect.bottom + 16f * scale, face.right - 20f * scale, ctrlY - 30f * scale)
        return ClipRenderPrimitives.computeAdaptiveLayout(
            inner = inner, scale = scale, input = input, headerColor = 0xFFFFDDA1.toInt(),
            coverFilter = ClipCoverFilter.SEPIA_WARM, coverShape = ClipCoverShape.CIRCLE,
            forceLandscapeSideBySide = w > h * 1.18f,
        )
    }

    fun drawHolographicCd(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ): ClipContentRegion {
        val isLand = w > h * 1.18f
        val jewel = RectF(w * 0.055f, h * 0.055f, w * 0.945f, h * 0.945f)
        canvas.drawRoundRect(jewel, 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC121728.toInt() })
        val spineW = 46f * scale
        val spine = RectF(jewel.left, jewel.top, jewel.left + spineW, jewel.bottom)
        canvas.drawRoundRect(spine, 14f * scale, 14f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33FFFFFF })
        val ribPaint = Paint().apply { color = 0x36FFFFFF; strokeWidth = 2f * scale }
        var ry = jewel.top + 14f * scale
        while (ry < jewel.bottom - 14f * scale) {
            canvas.drawLine(spine.left + 6f * scale, ry, spine.right - 6f * scale, ry, ribPaint)
            ry += 12f * scale
        }

        val cdR = if (isLand) min(jewel.width() * 0.22f, jewel.height() * 0.39f) else min(jewel.width() * 0.28f, jewel.height() * 0.22f)
        val cdCx = if (isLand) spine.right + jewel.width() * 0.25f else (spine.right + jewel.right) / 2f
        val cdCy = if (isLand) jewel.centerY() - 10f * scale else jewel.top + cdR + 30f * scale

        val rotDeg = (timeMs / 1000f) * 45f
        val save = canvas.save()
        canvas.rotate(rotDeg, cdCx, cdCy)
        val sweep = SweepGradient(
            cdCx, cdCy,
            intArrayOf(
                0xFFE2E8F0.toInt(), 0xFF7DD3FC.toInt(), 0xFFF472B6.toInt(),
                0xFFFDE047.toInt(), 0xFF67E8F9.toInt(), 0xFFE2E8F0.toInt()
            ),
            null,
        )
        canvas.drawCircle(cdCx, cdCy, cdR, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = sweep })
        val artR = cdR * 0.44f
        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas, input.coverArt, RectF(cdCx - artR, cdCy - artR, cdCx + artR, cdCy + artR),
            cornerRadius = artR, borderColor = 0xAAFFFFFF.toInt(), borderWidth = 2f * scale, shape = ClipCoverShape.CIRCLE,
        )
        canvas.drawCircle(cdCx, cdCy, cdR * 0.14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0F172A.toInt() })
        canvas.drawCircle(cdCx, cdCy, cdR * 0.16f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x99FFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f * scale
        })
        canvas.restoreToCount(save)

        canvas.drawRoundRect(jewel, 18f * scale, 18f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x66FFFFFF; style = Paint.Style.STROKE; strokeWidth = 3f * scale
        })

        // OBI vertical foil sticker strip at bottom
        val hypeY = jewel.bottom - 28f * scale
        val drewBrand = ClipRenderPrimitives.drawInlineBranding(
            canvas, (spine.right + jewel.right) / 2f, hypeY, jewel.width() - spineW - 40f * scale,
            scale, input, 0xFF0F172A.toInt(), 0xFF0F172A.toInt(), typeface, textSizeSp = 21f,
            pillBgColor = 0xEE7DD3FC.toInt(), pillBorderColor = Color.WHITE,
        )
        if (!drewBrand) {
            canvas.drawText(input.theme.headerBadgeText, (spine.right + jewel.right) / 2f, hypeY + 6f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF7DD3FC.toInt(); textSize = 19f * scale; this.typeface = typeface; textAlign = Paint.Align.CENTER
            })
        }

        return if (isLand) {
            val rightLeft = cdCx + cdR + 34f * scale
            ClipContentRegion(
                contentBounds = RectF(rightLeft, jewel.top + 22f * scale, jewel.right - 22f * scale, hypeY - 26f * scale),
                coverRect = RectF(cdCx - artR, cdCy - artR, cdCx + artR, cdCy + artR),
                lyricBounds = RectF(rightLeft, jewel.top + 86f * scale, jewel.right - 22f * scale, hypeY - 26f * scale),
                titleY = jewel.top + 48f * scale,
                artistY = jewel.top + 74f * scale,
                headerTextColor = 0xFFF8FAFC.toInt(),
                suppressDefaultCoverCard = true,
                forceCenterHeaderText = true,
            )
        } else {
            val inner = RectF(spine.right + 20f * scale, cdCy + cdR + 18f * scale, jewel.right - 20f * scale, hypeY - 24f * scale)
            ClipRenderPrimitives.computeAdaptiveLayout(
                inner = inner, scale = scale, input = input, headerColor = 0xFFF8FAFC.toInt(),
                suppressDefaultCoverCard = true,
            )
        }
    }

    private fun formatClock(timeMs: Long): String {
        val totalMin = (12 * 60 + (timeMs / 1000L / 60L).toInt()) % (24 * 60)
        val hh = ((totalMin / 60) % 12).let { if (it == 0) 12 else it }
        val mm = totalMin % 60
        val amPm = if (totalMin < 12 * 60) "AM" else "PM"
        return String.format("%d:%02d %s", hh, mm, amPm)
    }
}
