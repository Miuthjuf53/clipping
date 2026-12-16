package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.AudioReactivityMode
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipVisualizerPattern
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Theme-coherent audio-reactive visualizer engine.
 * Drives cover-art auras/halos (for both lyric and instrumental modes) and delegates the
 * selectable instrumental visualizer stage across 8 distinct multi-band patterns in
 * [ClipVisualizerPatterns].
 */
internal object ClipMusicOnlyVisualizer {

    fun drawCoverAura(
        canvas: Canvas,
        coverRect: RectF,
        scale: Float,
        input: ClipRenderInput,
        region: ClipContentRegion,
        timeMs: Long,
        isLyricsActive: Boolean = false,
    ) {
        if (region.suppressDefaultCoverCard) return
        if (coverRect.width() <= 0f || coverRect.height() <= 0f) return

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        if (!reactive.hasMotion()) return

        val cx = coverRect.centerX()
        val cy = coverRect.centerY()
        val baseR = max(coverRect.width(), coverRect.height()) * 0.5f
        val beat = reactive.beatPulse
        val intensity = reactive.intensity
        val accent = region.trackAccentColor ?: input.effectiveAccentColor
        val highlight = input.effectiveHighlightTextColor
        val isPixel = reactive.mode == AudioReactivityMode.PIXEL_STEPPED ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.MONOCHROME_PIXEL
        val isEditorial = reactive.mode == AudioReactivityMode.EDITORIAL_TACTILE

        if (isPixel) {
            val pad = ((if (isLyricsActive) 6f else 10f) + 8f * beat) * scale
            val arm = 14f * scale
            val box = RectF(coverRect.left - pad, coverRect.top - pad, coverRect.right + pad, coverRect.bottom + pad)
            val pxPaint = Paint().apply {
                color = accent
                alpha = ((if (isLyricsActive) 115 else 155) + (95 * beat).toInt()).coerceIn(0, 255)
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

        if (isEditorial && isLyricsActive) {
            val pad = (6f + 5f * beat) * scale
            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                alpha = (85 + (115 * beat).toInt()).coerceIn(50, 210)
                style = Paint.Style.STROKE
                strokeWidth = 2f * scale
            }
            canvas.drawRoundRect(
                RectF(coverRect.left - pad, coverRect.top - pad, coverRect.right + pad, coverRect.bottom + pad),
                18f * scale,
                18f * scale,
                tickPaint,
            )
            return
        }

        // 1. Soft radial bloom behind cover art driven by subBass + dropIntensity
        val bloomStrength = if (isLyricsActive) 0.62f else 1.0f
        val glowR = baseR * (1.28f + 0.22f * reactive.accentPulse + 0.18f * reactive.dropIntensity + 0.08f * reactive.subBass)
        val glowAlpha = ((58 + (78 * reactive.accentPulse).toInt() + (48 * reactive.dropIntensity).toInt()) * bloomStrength).toInt().coerceIn(0, 200)
        ClipDepth3dEffects.drawFastGlowOrb(canvas, cx, cy, glowR, accent, glowAlpha)
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas,
            cx,
            cy,
            glowR * 0.72f,
            highlight,
            (glowAlpha * 0.45f).toInt().coerceIn(10, 120),
        )

        // 2. Expanding harmonic sonar rings
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val ringCount = when {
            isLyricsActive -> if (reactive.dropIntensity > 0.45f) 2 else 1
            reactive.dropIntensity > 0.35f || reactive.sectionEnergy > 0.55f -> 3
            else -> 2
        }
        for (ringIdx in 0 until ringCount) {
            val cycle = ((timeMs / 2200f) + ringIdx * (1f / ringCount)) % 1f
            val ringR = baseR * (1.03f + cycle * (0.28f + 0.14f * intensity + 0.16f * reactive.dropIntensity))
            val alpha = ((1f - cycle) * ((if (isLyricsActive) 68f else 98f) + 65f * beat + 45f * reactive.dropIntensity)).toInt().coerceIn(0, 210)
            ringPaint.color = if (ringIdx == 0) accent else highlight
            ringPaint.alpha = alpha
            ringPaint.strokeWidth = (2.3f + 0.9f * reactive.subBass - cycle * 1.1f).coerceAtLeast(0.8f) * scale
            if (region.coverShape == ClipCoverShape.ROUNDED_RECT || region.coverShape == ClipCoverShape.STAMP) {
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

        // 3. Orbital radial spectrum ticks + BPM-locked orbiting light motes around cover
        if (!isLyricsActive || region.coverShape == ClipCoverShape.CIRCLE) {
            val tickCount = if (input.aspectRatio.isYouTubeFormat) 36 else 26
            val innerOrbitR = baseR * (1.06f + 0.03f * reactive.subBass)
            val spinOffset = timeMs * (0.00042 + 0.00022 * reactive.motionOffset) + reactive.groovePhase * (2.0 * PI / tickCount)
            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeCap = Paint.Cap.ROUND
                strokeWidth = (if (input.aspectRatio.isYouTubeFormat) 3.1f else 2.5f) * scale
            }
            for (i in 0 until tickCount) {
                val angle = spinOffset + i * (2.0 * PI / tickCount)
                val bandVal = sampleInterpolatedBand(reactive.bands, i.toFloat() / tickCount)
                val energy = (0.22f + 0.78f * bandVal) * (0.70f + 0.30f * beat + 0.18f * reactive.dropIntensity)
                val maxLen = if (isLyricsActive) 10f else 18f
                val len = (4f + maxLen * energy) * scale
                val x0 = cx + cos(angle).toFloat() * innerOrbitR
                val y0 = cy + sin(angle).toFloat() * innerOrbitR
                val x1 = cx + cos(angle).toFloat() * (innerOrbitR + len)
                val y1 = cy + sin(angle).toFloat() * (innerOrbitR + len)
                tickPaint.color = if (i % 3 == 0) highlight else accent
                tickPaint.alpha = ((if (isLyricsActive) 85 else 122) + (120 * energy).toInt()).coerceIn(0, 240)
                canvas.drawLine(x0, y0, x1, y1, tickPaint)
            }

            if (!isLyricsActive) {
                val motePaint = Paint(Paint.ANTI_ALIAS_FLAG)
                val orbitR = baseR * (1.24f + 0.08f * reactive.sectionEnergy)
                for (m in 0 until 3) {
                    val a = reactive.groovePhase * 2.0 * PI + m * (2.0 * PI / 3.0)
                    val mx = cx + cos(a).toFloat() * orbitR
                    val my = cy + sin(a).toFloat() * orbitR
                    ClipDepth3dEffects.drawFastGlowOrb(canvas, mx, my, (8f + 4f * beat) * scale, accent, 120)
                    motePaint.color = if (m % 2 == 0) highlight else accent
                    motePaint.alpha = (155 + 90 * reactive.presence).toInt().coerceIn(115, 245)
                    canvas.drawCircle(mx, my, (3.2f + 2.4f * beat) * scale, motePaint)
                }
            }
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

        val reactive = ClipAudioReactiveEngine.sampleForTheme(input, timeMs)
        val accent = region.trackAccentColor ?: input.effectiveAccentColor
        val highlight = input.effectiveHighlightTextColor
        val primary = region.headerTextColor
        val seed = input.songId.hashCode()
        val beat = reactive.beatPulse
        val isYouTube = input.aspectRatio.isYouTubeFormat
        val isPixel = reactive.mode == AudioReactivityMode.PIXEL_STEPPED ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.MONOCHROME_PIXEL
        val isRomantic = reactive.mode == AudioReactivityMode.WARM_BREATHE ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.ROMANTIC_SERIF_GLOW ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.CHALK_HANDWRITTEN
        val isGlowStyle = reactive.mode == AudioReactivityMode.LUMINOUS_PULSE ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.CRT_GLOW ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.MATRIX_PHOSPHOR ||
            region.lyricSurfaceStyle == ClipLyricSurfaceStyle.VHS_CHROMATIC

        val resolvedPattern = ClipVisualizerPatterns.resolvePattern(
            requested = input.customization.visualizerPattern,
            frameStyle = input.theme.frameStyle,
        )

        val clipDur = (input.clipEndMs - input.clipStartMs).coerceAtLeast(1L)
        val progress = ((timeMs - input.clipStartMs).toFloat() / clipDur).coerceIn(0f, 1f)

        // 1. Ambient drifting musical notes & harmonic motes modulated by treble & beat
        drawAmbientMusicParticles(
            canvas = canvas,
            bounds = bounds,
            scale = scale,
            timeMs = timeMs,
            seed = seed,
            accent = accent,
            highlight = highlight,
            typeface = typeface,
            isPixel = isPixel || resolvedPattern == ClipVisualizerPattern.PIXEL_MATRIX,
            isRomantic = isRomantic,
            treble = reactive.treble,
            beat = beat,
        )

        val sidePad = if (isYouTube) 10f * scale else 14f * scale
        val vizWidth = (bounds.width() - sidePad * 2f).coerceAtLeast(80f * scale)
        val maxVizW = if (isYouTube) min(vizWidth, 860f * scale) else min(vizWidth, 680f * scale)
        val startX = bounds.centerX() - maxVizW / 2f

        // 2. Top status badge + live 4-band EQ bars driven by real audio bands
        var cursorTop = bounds.top + 4f * scale
        val showStatusPill = bounds.height() >= 140f * scale
        if (showStatusPill) {
            val isFullTrack = (input.clipEndMs - input.clipStartMs) >= (input.songDurationMs - 1_500L)
            val pillLabel = when {
                !input.albumTitle.isNullOrBlank() && isYouTube -> input.albumTitle.uppercase()
                isFullTrack -> "FULL TRACK • NOW PLAYING"
                else -> "INSTRUMENTAL • ${resolvedPattern.label.uppercase()}"
            }
            val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primary
                alpha = 220
                textSize = (if (isYouTube) 16.5f else 14.5f) * scale
                this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            val miniEqW = 24f * scale
            val pillPadX = 14f * scale
            val maxLabelW = (maxVizW * 0.80f - miniEqW - pillPadX * 2f).coerceAtLeast(40f * scale)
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
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(accent, 36 + (26 * beat).toInt()) },
            )
            canvas.drawRoundRect(
                pillRect,
                pillH / 2f,
                pillH / 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    alpha = (140 + (68 * beat).toInt()).coerceIn(105, 225)
                    style = Paint.Style.STROKE
                    strokeWidth = 1.4f * scale
                },
            )

            val eqStartX = pillRect.left + pillPadX
            val eqBaseY = pillRect.centerY() + 6f * scale
            val eqPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = highlight }
            val miniIndices = intArrayOf(0, 2, 4, 6)
            for (b in 0 until 4) {
                val bandEnergy = reactive.bands.getOrElse(miniIndices[b]) { reactive.energy }
                val f = (0.18f + 0.82f * bandEnergy).coerceIn(0.15f, 1f)
                val bh = (3.5f + 11.5f * f) * scale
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
            cursorTop = pillRect.bottom + 12f * scale
        }

        // Reserve bottom space for progress scrubber + timecodes
        val footerReserve = 54f * scale
        val vizBottom = (bounds.bottom - footerReserve).coerceAtLeast(cursorTop + 44f * scale)
        val stageRect = RectF(startX, cursorTop, startX + maxVizW, vizBottom)

        // 3. Draw selected or theme-matched audio visualizer pattern
        ClipVisualizerPatterns.drawPattern(
            pattern = resolvedPattern,
            canvas = canvas,
            stageRect = stageRect,
            scale = scale,
            timeMs = timeMs,
            progress = progress,
            reactive = reactive,
            seed = seed,
            primary = primary,
            accent = accent,
            highlight = highlight,
            typeface = typeface,
            isYouTube = isYouTube,
            isGlowStyle = isGlowStyle,
            isRomantic = isRomantic,
        )

        // 4. Sleek glowing progress bar + beat-synced playhead orb + clean timestamps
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

        val orbCy = trackTop + trackH / 2f
        val orbR = (if (isYouTube) 7.5f else 6.2f) * scale
        ClipDepth3dEffects.drawFastGlowOrb(
            canvas,
            fillRight,
            orbCy,
            orbR * (2.6f + 0.8f * beat),
            accent,
            (80 + (70 * beat).toInt()).coerceIn(50, 175),
        )
        canvas.drawCircle(
            fillRight,
            orbCy,
            orbR * (1f + 0.14f * beat),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = highlight },
        )

        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            alpha = 208
            textSize = (if (isYouTube) 21f else 18f) * scale
            this.typeface = ClipTypefaceCache.resolveStyled(typeface, Typeface.BOLD)
        }
        val labelY = trackTop + trackH + 24f * scale
        timePaint.textAlign = Paint.Align.LEFT
        canvas.drawText(formatMmSs(timeMs), startX, labelY, timePaint)

        timePaint.textAlign = Paint.Align.RIGHT
        timePaint.alpha = 170
        canvas.drawText(formatMmSs(input.clipEndMs), startX + maxVizW, labelY, timePaint)
    }

    private fun sampleInterpolatedBand(bands: FloatArray, position01: Float): Float {
        if (bands.isEmpty()) return 0.25f
        val pos = position01.coerceIn(0f, 1f) * (bands.size - 1)
        val idx0 = pos.toInt().coerceIn(0, bands.lastIndex)
        val idx1 = (idx0 + 1).coerceAtMost(bands.lastIndex)
        val frac = pos - idx0
        return bands[idx0] * (1f - frac) + bands[idx1] * frac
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
        treble: Float,
        beat: Float,
    ) {
        val count = 10
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
        }
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val hSeed = abs((seed * 31 + i * 73) % 1000) / 1000f
            val cycle = ((timeMs * (0.00018f + (i % 3) * 0.00007f + treble * 0.00005f)) + hSeed) % 1f
            val px = bounds.left + ((hSeed + 0.07f * sin(cycle * 2.0 * PI + i).toFloat()).coerceIn(0.05f, 0.95f)) * bounds.width()
            val py = bounds.bottom - cycle * bounds.height() * 0.92f
            val alpha = (sin(cycle * PI).toFloat() * ((if (i % 3 == 0) 125f else 80f) + 50f * beat)).toInt().coerceIn(0, 195)

            if (i % 3 == 0 && !isPixel) {
                val glyph = if (i % 2 == 0) "♪" else "♫"
                notePaint.color = if (isRomantic) highlight else accent
                notePaint.alpha = alpha
                notePaint.textSize = (16f + (i % 3) * 4f) * (1f + 0.14f * beat) * scale
                canvas.drawText(glyph, px, py, notePaint)
            } else {
                dotPaint.color = if (i % 2 == 0) accent else highlight
                dotPaint.alpha = alpha
                val r = (2.5f + (i % 3) * 1.4f) * (1f + 0.25f * treble) * scale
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
