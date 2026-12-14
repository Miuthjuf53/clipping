package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.metrolist.music.clip.model.AudioReactivityMode
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Theme-coherent audio-reactive visualizer engine.
 * Drives cover-art auras/halos (for both lyric and instrumental modes) and the rich
 * multi-band frequency spectrum, harmonic wave ribbon, and particle stage in music-only mode
 * using real decoded frequency bands + beat/onset envelopes via [ClipAudioReactiveEngine].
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
            // Crisp stepped pixel brackets pulsing outward around the cover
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
            // Editorial themes keep crisp subtle corner registration tick resonance without blur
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
        val bloomStrength = if (isLyricsActive) 0.58f else 1.0f
        val glowR = baseR * (1.26f + 0.20f * reactive.accentPulse + 0.18f * reactive.dropIntensity + 0.08f * reactive.subBass)
        val glowAlpha = ((54 + (76 * reactive.accentPulse).toInt() + (48 * reactive.dropIntensity).toInt()) * bloomStrength).toInt().coerceIn(0, 195)
        canvas.drawCircle(
            cx,
            cy,
            glowR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx,
                    cy,
                    glowR,
                    intArrayOf(
                        withAlpha(accent, glowAlpha),
                        withAlpha(highlight, (glowAlpha * (0.32f + 0.25f * reactive.brightness)).toInt().coerceIn(10, 110)),
                        0x00000000,
                    ),
                    floatArrayOf(0.32f, 0.72f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )

        // 2. Expanding harmonic sonar rings (extra chorus/drop ring when sectionEnergy or dropIntensity surges)
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        val ringCount = when {
            isLyricsActive -> if (reactive.dropIntensity > 0.45f) 2 else 1
            reactive.dropIntensity > 0.35f || reactive.sectionEnergy > 0.55f -> 3
            else -> 2
        }
        for (ringIdx in 0 until ringCount) {
            val cycle = ((timeMs / 2200f) + ringIdx * (1f / ringCount)) % 1f
            val ringR = baseR * (1.03f + cycle * (0.28f + 0.14f * intensity + 0.16f * reactive.dropIntensity))
            val alpha = ((1f - cycle) * ((if (isLyricsActive) 65f else 95f) + 65f * beat + 45f * reactive.dropIntensity)).toInt().coerceIn(0, 205)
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
                val maxLen = if (isLyricsActive) 10f else 17f
                val len = (4f + maxLen * energy) * scale
                val x0 = cx + cos(angle).toFloat() * innerOrbitR
                val y0 = cy + sin(angle).toFloat() * innerOrbitR
                val x1 = cx + cos(angle).toFloat() * (innerOrbitR + len)
                val y1 = cy + sin(angle).toFloat() * (innerOrbitR + len)
                tickPaint.color = if (i % 3 == 0) highlight else accent
                tickPaint.alpha = ((if (isLyricsActive) 85 else 118) + (120 * energy).toInt()).coerceIn(0, 240)
                canvas.drawLine(x0, y0, x1, y1, tickPaint)
            }

            if (!isLyricsActive) {
                // Two counter-orbiting groove motes locked to BPM groovePhase
                val motePaint = Paint(Paint.ANTI_ALIAS_FLAG)
                val orbitR = baseR * (1.24f + 0.08f * reactive.sectionEnergy)
                for (m in 0 until 3) {
                    val a = reactive.groovePhase * 2.0 * PI + m * (2.0 * PI / 3.0)
                    val mx = cx + cos(a).toFloat() * orbitR
                    val my = cy + sin(a).toFloat() * orbitR
                    motePaint.color = if (m % 2 == 0) highlight else accent
                    motePaint.alpha = (150 + 90 * reactive.presence).toInt().coerceIn(110, 245)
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
            isPixel = isPixel,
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
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(accent, 34 + (22 * beat).toInt()) },
            )
            canvas.drawRoundRect(
                pillRect,
                pillH / 2f,
                pillH / 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    alpha = (135 + (65 * beat).toInt()).coerceIn(100, 220)
                    style = Paint.Style.STROKE
                    strokeWidth = 1.4f * scale
                },
            )

            // 4 live equalizer bars driven by Bass, Low-Mid, High-Mid, and Treble bands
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
            cursorTop = pillRect.bottom + 14f * scale
        }

        // Reserve bottom space for progress scrubber + timecodes
        val footerReserve = 54f * scale
        val vizBottom = (bounds.bottom - footerReserve).coerceAtLeast(cursorTop + 42f * scale)
        val vizHeight = (vizBottom - cursorTop).coerceAtLeast(42f * scale)
        val centerAxisY = cursorTop + vizHeight * 0.52f
        val maxHalfAmp = (vizHeight * 0.44f).coerceIn(18f * scale, if (isYouTube) 86f * scale else 72f * scale)

        // 3. Flowing harmonic wave ribbon modulated by subBass/mid/presence/dropIntensity
        if (!isPixel) {
            drawHarmonicWaveRibbon(
                canvas = canvas,
                startX = startX,
                width = maxVizW,
                centerY = centerAxisY,
                maxAmp = maxHalfAmp * (0.76f + 0.16f * reactive.dropIntensity),
                scale = scale,
                timeMs = timeMs,
                bass = maxOf(reactive.bass, reactive.subBass),
                mid = maxOf(reactive.mid, reactive.presence * 0.9f),
                treble = reactive.treble,
                beat = beat,
                seed = seed,
                accent = accent,
                highlight = highlight,
                isRomantic = isRomantic,
            )
        }

        // 4. Mirrored multi-band frequency spectrum driven by 8-band frequency curve
        val barCount = if (isYouTube) 42 else 30
        val slotW = maxVizW / barCount
        val barW = (slotW * 0.54f).coerceAtLeast(2.4f * scale)
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val peakPaint = Paint(Paint.ANTI_ALIAS_FLAG)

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

        val barGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val barRect = RectF()
        val glowRect = RectF()

        // Drop-reactive radial pulse behind equalizer centerline
        if (reactive.dropIntensity > 0.25f || reactive.beatPulse > 0.55f) {
            val haloStrength = maxOf(reactive.dropIntensity, (reactive.beatPulse - 0.55f) * 1.4f).coerceIn(0f, 1f)
            val haloR = maxVizW * (0.28f + 0.14f * haloStrength)
            canvas.drawCircle(
                bounds.centerX(),
                centerAxisY,
                haloR,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        bounds.centerX(),
                        centerAxisY,
                        haloR,
                        intArrayOf(withAlpha(accent, (36 * haloStrength).toInt().coerceIn(8, 52)), 0x00000000),
                        null,
                        Shader.TileMode.CLAMP,
                    )
                },
            )
        }

        for (i in 0 until barCount) {
            val norm = i.toFloat() / (barCount - 1).coerceAtLeast(1)
            val bandEnergy = sampleInterpolatedBand(reactive.bands, norm)
            val microRipple = 0.85f + 0.15f * abs(sin(timeMs * 0.004 + i * 0.65)).toFloat()
            val edgeTaper = (0.38f + 0.62f * sin(norm * PI).toFloat().pow(0.45f))
            val energyMix = (bandEnergy * 0.82f + beat * 0.18f) * microRipple * edgeTaper
            val amplitude = (5f * scale + (maxHalfAmp - 5f * scale) * energyMix).coerceIn(5f * scale, maxHalfAmp)

            val bx = startX + i * slotW + (slotW - barW) * 0.5f
            val isPlayed = norm <= progress
            val barColor = if (isPlayed) highlight else accent
            val barAlpha = if (isPlayed) 245 else 135

            if (isPixel) {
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
                    val expand = (2.5f + 2.2f * reactive.accentPulse) * scale
                    glowRect.set(bx - expand, centerAxisY - amplitude - expand, bx + barW + expand, centerAxisY + amplitude + expand)
                    barGlowPaint.color = accent
                    barGlowPaint.alpha = (44 + (38 * reactive.accentPulse).toInt()).coerceIn(24, 96)
                    canvas.drawRoundRect(glowRect, (barW + expand) * 0.5f, (barW + expand) * 0.5f, barGlowPaint)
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
                barRect.set(bx, centerAxisY - amplitude, bx + barW, centerAxisY + amplitude)
                canvas.drawRoundRect(barRect, barW / 2f, barW / 2f, barPaint)

                val peakGap = (4f + 6f * beat) * scale
                val peakY = (centerAxisY - amplitude - peakGap).coerceAtLeast(cursorTop + 2f * scale)
                peakPaint.color = highlight
                peakPaint.alpha = if (isPlayed) 235 else 110
                canvas.drawCircle(bx + barW / 2f, peakY, (barW * 0.36f).coerceAtLeast(1.8f * scale), peakPaint)
            }
        }
        barPaint.shader = null

        // 5. Sleek glowing progress bar + beat-synced playhead orb + clean timestamps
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
        canvas.drawCircle(
            fillRight,
            orbCy,
            orbR * (1.75f + 0.65f * beat),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                alpha = (46 + (48 * beat).toInt()).coerceIn(32, 125)
            },
        )
        canvas.drawCircle(
            fillRight,
            orbCy,
            orbR * (1.28f + 0.30f * beat),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                alpha = (95 + (75 * beat).toInt()).coerceIn(70, 190)
            },
        )
        canvas.drawCircle(
            fillRight,
            orbCy,
            orbR * (1f + 0.14f * beat),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = highlight
            },
        )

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

    private fun sampleInterpolatedBand(bands: FloatArray, position01: Float): Float {
        if (bands.isEmpty()) return 0.25f
        val pos = position01.coerceIn(0f, 1f) * (bands.size - 1)
        val idx0 = pos.toInt().coerceIn(0, bands.lastIndex)
        val idx1 = (idx0 + 1).coerceAtMost(bands.lastIndex)
        val frac = pos - idx0
        return bands[idx0] * (1f - frac) + bands[idx1] * frac
    }

    private fun drawHarmonicWaveRibbon(
        canvas: Canvas,
        startX: Float,
        width: Float,
        centerY: Float,
        maxAmp: Float,
        scale: Float,
        timeMs: Long,
        bass: Float,
        mid: Float,
        treble: Float,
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
            val lowHarm = sin(timeMs * 0.0032 + t * 5.5 + (seed % 7)).toFloat() * (0.35f + 0.65f * bass)
            val midHarm = cos(timeMs * 0.0024 - t * 11.2).toFloat() * (0.35f + 0.65f * mid)
            val highHarm = sin(timeMs * 0.0052 + t * 19.0).toFloat() * (0.25f + 0.55f * treble)
            val yWave = lowHarm * 0.48f + midHarm * 0.34f + highHarm * 0.18f
            val amp = yWave * maxAmp * edgeEnv * (0.58f + 0.48f * maxOf(beat, mid))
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
                    withAlpha(highlight, if (isRomantic) 84 else 58),
                    withAlpha(accent, 10),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawPath(
            topPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = highlight
                alpha = ((if (isRomantic) 155 else 110) + (55 * beat).toInt()).coerceIn(80, 235)
                style = Paint.Style.STROKE
                strokeWidth = (2.1f + 0.8f * beat) * scale
            },
        )
        canvas.drawPath(
            mirrorPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                alpha = (85 + (45 * mid).toInt()).coerceIn(60, 170)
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
