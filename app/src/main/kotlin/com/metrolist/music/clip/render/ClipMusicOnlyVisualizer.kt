package com.metrolist.music.clip.render

import android.graphics.Canvas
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
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Rich, theme-coherent music-only visual engine rendered when a song has no synced lyrics.
 * Combines a rhythmic beat envelope, cover-art orbital halo, ambient musical particles,
 * dual-layer spectrum + harmonic wave ribbon, and a sleek playback scrubber.
 */
internal object ClipMusicOnlyVisualizer {

    fun beatEnvelope(timeMs: Long, seed: Int): Float {
        val phaseOffset = (abs(seed % 97) * 0.031)
        val beatPhase = (timeMs * 0.00196 + phaseOffset) % 1.0 // ~118 BPM feel
        val pulse = sin(beatPhase * PI).toFloat().coerceIn(0f, 1f).pow(3.2f)
        val groove = (0.5f + 0.5f * sin(timeMs * 0.0014 + phaseOffset * 2.0).toFloat())
        return (0.72f * pulse + 0.28f * groove).coerceIn(0f, 1f)
    }

    fun drawCoverAura(
        canvas: Canvas,
        coverRect: RectF,
        scale: Float,
        input: ClipRenderInput,
        region: ClipContentRegion,
        timeMs: Long,
    ) {
        if (region.suppressDefaultCoverCard) return
        if (coverRect.width() <= 0f || coverRect.height() <= 0f) return

        val cx = coverRect.centerX()
        val cy = coverRect.centerY()
        val baseR = max(coverRect.width(), coverRect.height()) * 0.5f
        val beat = beatEnvelope(timeMs, input.songId.hashCode())
        val accent = region.trackAccentColor ?: input.effectiveAccentColor
        val highlight = input.effectiveHighlightTextColor
        val isPixel = region.lyricSurfaceStyle == ClipLyricSurfaceStyle.MONOCHROME_PIXEL

        if (isPixel) {
            // Crisp stepped pixel brackets pulsing outward around the cover
            val pad = (10f + 7f * beat) * scale
            val arm = 14f * scale
            val box = RectF(coverRect.left - pad, coverRect.top - pad, coverRect.right + pad, coverRect.bottom + pad)
            val pxPaint = Paint().apply {
                color = accent
                alpha = (150 + (85 * beat).toInt()).coerceIn(0, 255)
                style = Paint.Style.STROKE
                strokeWidth = 3f * scale
            }
            canvas.drawLine(box.left, box.top, box.left + arm, box.top, pxPaint)
            canvas.drawLine(box.left, box.top, box.left, box.top + arm, pxPaint)
            canvas.drawLine(box.right, box.top, box.right - arm, box.top, pxPaint)
            canvas.drawLine(box.right, box.top, box.right, box.top + arm, pxPaint)
            canvas.drawLine(box.left, box.bottom, box.left + arm, box.bottom, pxPaint)
            canvas.drawLine(box.left, box.bottom, box.left, box.bottom - arm, pxPaint)
            canvas.drawLine(box.right, box.bottom, box.right - arm, box.bottom, pxPaint)
            canvas.drawLine(box.right, box.bottom, box.right, box.bottom - arm, pxPaint)
            return
        }

        // 1. Soft radial bloom behind cover art
        val glowR = baseR * (1.36f + 0.14f * beat)
        val glowAlpha = (72 + (58 * beat).toInt()).coerceIn(0, 160)
        canvas.drawCircle(
            cx,
            cy,
            glowR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx,
                    cy,
                    glowR,
                    intArrayOf(withAlpha(accent, glowAlpha), withAlpha(highlight, glowAlpha / 3), 0x00000000),
                    floatArrayOf(0.35f, 0.72f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )

        // 2. Two expanding harmonic sonar rings
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        for (ringIdx in 0 until 2) {
            val cycle = ((timeMs / 2400f) + ringIdx * 0.5f) % 1f
            val ringR = baseR * (1.03f + cycle * 0.34f)
            val alpha = ((1f - cycle) * (95f + 50f * beat)).toInt().coerceIn(0, 180)
            ringPaint.color = if (ringIdx == 0) accent else highlight
            ringPaint.alpha = alpha
            ringPaint.strokeWidth = (2.2f - cycle * 1.1f) * scale
            if (region.coverShape == ClipCoverShape.ROUNDED_RECT) {
                val expand = ringR - baseR
                val rr = RectF(
                    coverRect.left - expand,
                    coverRect.top - expand,
                    coverRect.right + expand,
                    coverRect.bottom + expand,
                )
                canvas.drawRoundRect(rr, 22f * scale + expand * 0.4f, 22f * scale + expand * 0.4f, ringPaint)
            } else {
                canvas.drawCircle(cx, cy, ringR, ringPaint)
            }
        }

        // 3. Orbital radial audio tick halo (especially striking on circular vinyl/CD/YouTube covers)
        val tickCount = if (input.aspectRatio.isYouTubeFormat) 32 else 24
        val innerOrbitR = baseR * 1.07f
        val spinOffset = timeMs * 0.00045
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            strokeWidth = (if (input.aspectRatio.isYouTubeFormat) 3.2f else 2.6f) * scale
        }
        for (i in 0 until tickCount) {
            val angle = spinOffset + i * (2.0 * PI / tickCount)
            val energy = (0.35f + 0.65f * abs(sin(timeMs * 0.0048 + i * 0.72)).toFloat()) * (0.65f + 0.35f * beat)
            val len = (5f + 13f * energy) * scale
            val x0 = cx + cos(angle).toFloat() * innerOrbitR
            val y0 = cy + sin(angle).toFloat() * innerOrbitR
            val x1 = cx + cos(angle).toFloat() * (innerOrbitR + len)
            val y1 = cy + sin(angle).toFloat() * (innerOrbitR + len)
            tickPaint.color = if (i % 3 == 0) highlight else accent
            tickPaint.alpha = (110 + (125 * energy).toInt()).coerceIn(0, 235)
            canvas.drawLine(x0, y0, x1, y1, tickPaint)
        }
    }

    fun drawMusicOnlyStage(
        canvas: Canvas,
        region: ClipContentRegion,
        scale: Float,
        input: ClipRenderInput,
        timeMs: Long,
        typeface: Typeface,
    ) {
        val bounds = region.lyricBounds
        if (bounds.width() < 40f || bounds.height() < 40f) return

        val accent = region.trackAccentColor ?: input.effectiveAccentColor
        val highlight = input.effectiveHighlightTextColor
        val primary = region.headerTextColor
        val seed = input.songId.hashCode()
        val beat = beatEnvelope(timeMs, seed)
        val isYouTube = input.aspectRatio.isYouTubeFormat
        val isPixel = region.lyricSurfaceStyle == ClipLyricSurfaceStyle.MONOCHROME_PIXEL
        val isRomantic = region.lyricSurfaceStyle == ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.CHALK_HANDWRITTEN
        val isGlowStyle = region.lyricSurfaceStyle == ClipLyricSurfaceStyle.CRT_GLOW ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.MATRIX_PHOSPHOR ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.VHS_CHROMATIC

        val clipDur = (input.clipEndMs - input.clipStartMs).coerceAtLeast(1L)
        val progress = ((timeMs - input.clipStartMs).toFloat() / clipDur).coerceIn(0f, 1f)

        // 1. Ambient drifting musical notes & harmonic motes
        drawAmbientMusicParticles(
            canvas = canvas,
            bounds = bounds,
            scale = scale,
            timeMs = timeMs,
            seed = seed,
            accent = accent,
            highlight = highlight,
            typeface = typeface,
            isPixel = isPixel,
            isRomantic = isRomantic,
        )

        val sidePad = if (isYouTube) 10f * scale else 14f * scale
        val vizWidth = (bounds.width() - sidePad * 2f).coerceAtLeast(80f * scale)
        val maxVizW = if (isYouTube) min(vizWidth, 860f * scale) else min(vizWidth, 680f * scale)
        val startX = bounds.centerX() - maxVizW / 2f

        // 2. Top status badge ("NOW PLAYING" + mini animated 4-bar equalizer)
        var cursorTop = bounds.top + 4f * scale
        val showStatusPill = bounds.height() >= 140f * scale
        if (showStatusPill) {
            val isFullTrack = (input.clipEndMs - input.clipStartMs) >= (input.songDurationMs - 1_500L)
            val pillLabel = when {
                !input.albumTitle.isNullOrBlank() && isYouTube -> input.albumTitle.uppercase()
                isFullTrack -> "FULL TRACK • NOW PLAYING"
                else -> "INSTRUMENTAL • NOW PLAYING"
            }
            val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primary
                alpha = 215
                textSize = (if (isYouTube) 17f else 15f) * scale
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            val miniEqW = 24f * scale
            val pillPadX = 14f * scale
            val maxLabelW = (maxVizW * 0.78f - miniEqW - pillPadX * 2f).coerceAtLeast(40f * scale)
            val drawnLabel = ClipRenderPrimitives.ellipsizeText(pillLabel, pillTextPaint, maxLabelW)
            val labelW = pillTextPaint.measureText(drawnLabel)
            val pillW = miniEqW + 10f * scale + labelW + pillPadX * 2f
            val pillH = 30f * scale
            val pillLeft = bounds.centerX() - pillW / 2f
            val pillRect = RectF(pillLeft, cursorTop, pillLeft + pillW, cursorTop + pillH)

            canvas.drawRoundRect(
                pillRect,
                pillH / 2f,
                pillH / 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(accent, 38) },
            )
            canvas.drawRoundRect(
                pillRect,
                pillH / 2f,
                pillH / 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    alpha = 145
                    style = Paint.Style.STROKE
                    strokeWidth = 1.4f * scale
                },
            )

            // 4 tiny live equalizer bars inside badge
            val eqStartX = pillRect.left + pillPadX
            val eqBaseY = pillRect.centerY() + 6f * scale
            val eqPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = highlight }
            for (b in 0 until 4) {
                val f = (0.3f + 0.7f * abs(sin(timeMs * 0.008 + b * 1.15)).toFloat())
                val bh = (4f + 10f * f) * scale
                val bx = eqStartX + b * 5.5f * scale
                canvas.drawRoundRect(
                    RectF(bx, eqBaseY - bh, bx + 3.2f * scale, eqBaseY),
                    1.6f * scale,
                    1.6f * scale,
                    eqPaint,
                )
            }

            val fm = pillTextPaint.fontMetrics
            val textBaseline = pillRect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(drawnLabel, eqStartX + miniEqW + 6f * scale, textBaseline, pillTextPaint)
            cursorTop = pillRect.bottom + 14f * scale
        }

        // Reserve bottom space for progress scrubber + timecodes
        val footerReserve = 54f * scale
        val vizBottom = (bounds.bottom - footerReserve).coerceAtLeast(cursorTop + 42f * scale)
        val vizHeight = (vizBottom - cursorTop).coerceAtLeast(42f * scale)
        val centerAxisY = cursorTop + vizHeight * 0.52f
        val maxHalfAmp = (vizHeight * 0.44f).coerceIn(18f * scale, if (isYouTube) 86f * scale else 72f * scale)

        // 3. Flowing cubic-bezier harmonic wave ribbon behind spectrum bars
        if (!isPixel) {
            drawHarmonicWaveRibbon(
                canvas = canvas,
                startX = startX,
                width = maxVizW,
                centerY = centerAxisY,
                maxAmp = maxHalfAmp * 0.74f,
                scale = scale,
                timeMs = timeMs,
                beat = beat,
                seed = seed,
                accent = accent,
                highlight = highlight,
                isRomantic = isRomantic,
            )
        }

        // 4. Mirrored multi-band frequency spectrum + peak-hold caps
        val barCount = if (isYouTube) 42 else 30
        val slotW = maxVizW / barCount
        val barW = (slotW * 0.54f).coerceAtLeast(2.4f * scale)
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val peakPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Subtle center horizon line
        canvas.drawLine(
            startX,
            centerAxisY,
            startX + maxVizW,
            centerAxisY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primary
                alpha = 38
                strokeWidth = 1.4f * scale
            },
        )

        for (i in 0 until barCount) {
            val norm = i.toFloat() / (barCount - 1).coerceAtLeast(1)
            val envelope = sin(norm * PI).toFloat().pow(0.55f) // taper edges gracefully
            val rawWave = (0.45f + 0.55f * abs(sin(timeMs * 0.0052 + i * 0.43 + (seed % 11))).toFloat()) *
                (0.55f + 0.45f * abs(cos(timeMs * 0.0029 + i * 0.87)).toFloat())
            val amplitude = (6f * scale + (maxHalfAmp - 6f * scale) * rawWave * (0.55f + 0.45f * envelope) * (0.78f + 0.28f * beat))

            val bx = startX + i * slotW + (slotW - barW) * 0.5f
            val isPlayed = norm <= progress
            val barColor = if (isPlayed) highlight else accent
            val barAlpha = if (isPlayed) 245 else 135

            if (isPixel) {
                // Segmented chunky LCD LED blocks
                val blockH = 5f * scale
                val gap = 2.5f * scale
                val steps = (amplitude / (blockH + gap)).toInt().coerceAtLeast(1)
                barPaint.color = barColor
                barPaint.alpha = barAlpha
                for (s in 0 until steps) {
                    val offset = s * (blockH + gap)
                    canvas.drawRect(bx, centerAxisY - offset - blockH, bx + barW, centerAxisY - offset, barPaint)
                    canvas.drawRect(bx, centerAxisY + offset, bx + barW, centerAxisY + offset + blockH, barPaint)
                }
            } else {
                if (isGlowStyle && isPlayed) {
                    barPaint.setShadowLayer(10f * scale, 0f, 0f, accent)
                } else {
                    barPaint.clearShadowLayer()
                }
                barPaint.shader = LinearGradient(
                    bx,
                    centerAxisY - amplitude,
                    bx,
                    centerAxisY + amplitude,
                    intArrayOf(
                        withAlpha(highlight, barAlpha),
                        withAlpha(barColor, barAlpha),
                        withAlpha(highlight, barAlpha),
                    ),
                    null,
                    Shader.TileMode.CLAMP,
                )
                val topRect = RectF(bx, centerAxisY - amplitude, bx + barW, centerAxisY + amplitude)
                canvas.drawRoundRect(topRect, barW / 2f, barW / 2f, barPaint)

                // Floating peak hold dot above top bars
                val peakGap = (4f + 5f * beat) * scale
                val peakY = (centerAxisY - amplitude - peakGap).coerceAtLeast(cursorTop + 2f * scale)
                peakPaint.color = highlight
                peakPaint.alpha = if (isPlayed) 235 else 110
                canvas.drawCircle(bx + barW / 2f, peakY, (barW * 0.36f).coerceAtLeast(1.8f * scale), peakPaint)
            }
        }
        barPaint.shader = null
        barPaint.clearShadowLayer()

        // 5. Sleek glowing progress bar + pulsing playhead orb + clean timestamps
        val trackTop = (vizBottom + 10f * scale).coerceAtMost(bounds.bottom - 36f * scale)
        val trackH = (if (isYouTube) 7f else 5.5f) * scale
        val trackRect = RectF(startX, trackTop, startX + maxVizW, trackTop + trackH)

        canvas.drawRoundRect(
            trackRect,
            trackH / 2f,
            trackH / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primary
                alpha = 52
            },
        )

        val fillRight = startX + maxVizW * progress
        if (fillRight > startX + 2f * scale) {
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    startX,
                    trackTop,
                    fillRight,
                    trackTop,
                    accent,
                    highlight,
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRoundRect(
                RectF(startX, trackTop, fillRight, trackTop + trackH),
                trackH / 2f,
                trackH / 2f,
                fillPaint,
            )
        }

        // Playhead orb with soft outer pulse ring
        val orbCy = trackTop + trackH / 2f
        val orbR = (if (isYouTube) 7.5f else 6.2f) * scale
        canvas.drawCircle(
            fillRight,
            orbCy,
            orbR * (1.55f + 0.35f * beat),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                alpha = 78
            },
        )
        canvas.drawCircle(
            fillRight,
            orbCy,
            orbR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = highlight
                if (!isPixel) setShadowLayer(8f * scale, 0f, 0f, accent)
            },
        )

        // Elapsed & End timestamps
        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            alpha = 205
            textSize = (if (isYouTube) 21f else 18f) * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val labelY = trackTop + trackH + 24f * scale
        timePaint.textAlign = Paint.Align.LEFT
        canvas.drawText(formatMmSs(timeMs), startX, labelY, timePaint)

        timePaint.textAlign = Paint.Align.RIGHT
        timePaint.alpha = 165
        canvas.drawText(formatMmSs(input.clipEndMs), startX + maxVizW, labelY, timePaint)
    }

    private fun drawHarmonicWaveRibbon(
        canvas: Canvas,
        startX: Float,
        width: Float,
        centerY: Float,
        maxAmp: Float,
        scale: Float,
        timeMs: Long,
        beat: Float,
        seed: Int,
        accent: Int,
        highlight: Int,
        isRomantic: Boolean,
    ) {
        val steps = 28
        val topPath = Path()
        val mirrorPath = Path()
        val stepX = width / steps

        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = startX + i * stepX
            val edgeEnv = sin(t * PI).toFloat().pow(0.7f)
            val yWave = sin(timeMs * 0.0036 + t * 8.2 + (seed % 7)).toFloat() * 0.62f +
                cos(timeMs * 0.0021 - t * 13.5).toFloat() * 0.38f
            val amp = yWave * maxAmp * edgeEnv * (0.72f + 0.35f * beat)
            val yTop = centerY - abs(amp)
            val yBot = centerY + abs(amp) * 0.72f
            if (i == 0) {
                topPath.moveTo(x, centerY)
                mirrorPath.moveTo(x, centerY)
            } else {
                topPath.lineTo(x, yTop)
                mirrorPath.lineTo(x, yBot)
            }
        }
        topPath.lineTo(startX + width, centerY)
        mirrorPath.lineTo(startX + width, centerY)

        val fillRibbon = Path().apply {
            addPath(topPath)
            lineTo(startX + width, centerY)
            close()
        }
        canvas.drawPath(
            fillRibbon,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    startX,
                    centerY - maxAmp,
                    startX,
                    centerY,
                    withAlpha(highlight, if (isRomantic) 78 else 52),
                    withAlpha(accent, 10),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawPath(
            topPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = highlight
                alpha = if (isRomantic) 165 else 115
                style = Paint.Style.STROKE
                strokeWidth = 2.2f * scale
            },
        )
        canvas.drawPath(
            mirrorPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                alpha = 90
                style = Paint.Style.STROKE
                strokeWidth = 1.6f * scale
            },
        )
    }

    private fun drawAmbientMusicParticles(
        canvas: Canvas,
        bounds: RectF,
        scale: Float,
        timeMs: Long,
        seed: Int,
        accent: Int,
        highlight: Int,
        typeface: Typeface,
        isPixel: Boolean,
        isRomantic: Boolean,
    ) {
        val count = 10
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
        }
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val hSeed = abs((seed * 31 + i * 73) % 1000) / 1000f
            val cycle = ((timeMs * (0.00018f + (i % 3) * 0.00007f)) + hSeed) % 1f
            val px = bounds.left + ((hSeed + 0.07f * sin(cycle * 2.0 * PI + i).toFloat()).coerceIn(0.05f, 0.95f)) * bounds.width()
            val py = bounds.bottom - cycle * bounds.height() * 0.92f
            val alpha = (sin(cycle * PI).toFloat() * (if (i % 3 == 0) 130f else 82f)).toInt().coerceIn(0, 160)

            if (i % 3 == 0 && !isPixel) {
                val glyph = if (i % 2 == 0) "♪" else "♫"
                notePaint.color = if (isRomantic) highlight else accent
                notePaint.alpha = alpha
                notePaint.textSize = (16f + (i % 3) * 4f) * scale
                canvas.drawText(glyph, px, py, notePaint)
            } else {
                dotPaint.color = if (i % 2 == 0) accent else highlight
                dotPaint.alpha = alpha
                val r = (2.5f + (i % 3) * 1.4f) * scale
                if (isPixel) {
                    canvas.drawRect(px - r, py - r, px + r, py + r, dotPaint)
                } else {
                    canvas.drawCircle(px, py, r, dotPaint)
                }
            }
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return (color and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)
    }

    private fun formatMmSs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        return String.format("%d:%02d", totalSec / 60L, totalSec % 60L)
    }
}
