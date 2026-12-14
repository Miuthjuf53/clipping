package com.metrolist.music.clip.render

import com.metrolist.music.clip.model.AudioReactivityLevel
import com.metrolist.music.clip.model.ClipLyricLine
import com.metrolist.music.clip.model.ClipLyricsProcessor
import com.metrolist.music.clip.model.ClipReactiveFrame
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Resolves frame-accurate, theme-native audio reactivity for both live preview and MP4 export.
 * When real decoded audio telemetry (`input.audioTimeline`) is attached (always during MP4 export and
 * for cached/downloaded tracks during preview), visuals respond to real frequency bands and beat onsets.
 * Otherwise, combines musical groove physics with active lyric/word phrasing cadence as a fallback.
 */
internal object ClipAudioReactiveEngine {

    fun sampleForTheme(
        input: ClipRenderInput,
        timeMs: Long,
    ): ClipReactiveFrame {
        val profile = ClipThemeAudioProfileRegistry.profileFor(input.theme.frameStyle)
        val level = input.customization.audioReactivity
        if (level == AudioReactivityLevel.OFF) {
            return ClipReactiveFrame(
                bass = 0f,
                mid = 0f,
                treble = 0f,
                energy = 0f,
                beatPulse = 0f,
                onset = 0f,
                intensity = 0f,
                accentPulse = 0f,
                motionOffset = 0f,
                bands = FloatArray(8),
                mode = profile.mode,
                isRealAudioSynced = false,
                estimatedBpm = input.audioTimeline?.estimatedBpm ?: 114f,
            )
        }

        val mult = level.multiplier
        val timeline = input.audioTimeline
        val realSample = timeline?.sampleAt(timeMs)

        val rawBass: Float
        val rawMid: Float
        val rawTreble: Float
        val rawEnergy: Float
        val rawBeat: Float
        val rawOnset: Float
        val rawBands: FloatArray
        val rawSubBass: Float
        val rawPresence: Float
        val rawBrightness: Float
        val rawSectionEnergy: Float
        val rawDropIntensity: Float
        val isRealSynced: Boolean
        val bpm: Float

        if (realSample != null) {
            rawBass = realSample.bass
            rawMid = realSample.mid
            rawTreble = realSample.treble
            rawEnergy = realSample.energy
            rawBeat = realSample.beatPulse
            rawOnset = realSample.onsetFlux
            rawBands = realSample.bands
            rawSubBass = realSample.subBass
            rawPresence = realSample.presence
            rawBrightness = realSample.brightness
            rawSectionEnergy = realSample.sectionEnergy
            rawDropIntensity = realSample.dropIntensity
            isRealSynced = true
            bpm = timeline.estimatedBpm
        } else {
            val fallback = synthesizeMusicalCadenceFallback(input, timeMs)
            rawBass = fallback.bass
            rawMid = fallback.mid
            rawTreble = fallback.treble
            rawEnergy = fallback.energy
            rawBeat = fallback.beat
            rawOnset = fallback.onset
            rawBands = fallback.bands
            rawSubBass = fallback.subBass
            rawPresence = fallback.presence
            rawBrightness = fallback.brightness
            rawSectionEnergy = fallback.sectionEnergy
            rawDropIntensity = fallback.dropIntensity
            isRealSynced = false
            bpm = fallback.bpm
        }

        val steps = profile.steppedLevels
        val bass = shapeValue(rawBass * profile.bassWeight * mult, steps)
        val mid = shapeValue(rawMid * profile.midWeight * mult, steps)
        val treble = shapeValue(rawTreble * profile.trebleWeight * mult, steps)
        val energy = shapeValue(rawEnergy * ((profile.bassWeight + profile.midWeight) * 0.5f) * mult, steps)
        val beatPulse = shapeValue(rawBeat * profile.beatPunchScale * mult, steps)
        val onset = shapeValue(rawOnset * mult, steps)
        val subBass = shapeValue(rawSubBass * profile.bassWeight * mult, steps)
        val presence = shapeValue(rawPresence * ((profile.midWeight + profile.trebleWeight) * 0.5f) * mult, steps)
        val brightness = rawBrightness.coerceIn(0f, 1f)
        val sectionEnergy = shapeValue(rawSectionEnergy * mult, steps)
        val dropIntensity = shapeValue(rawDropIntensity * profile.beatPunchScale * mult, steps)

        val rawIntensity = (bass * 0.36f + mid * 0.34f + treble * 0.22f + dropIntensity * 0.16f)
        val intensity = shapeValue(rawIntensity, steps)
        val accentPulse = shapeValue(
            beatPulse * profile.glowResponsiveness * 0.68f + intensity * 0.24f + dropIntensity * 0.20f,
            steps,
        )
        val motionOffset = shapeValue((intensity * 0.52f + beatPulse * 0.38f + dropIntensity * 0.22f) * profile.motionScale, steps)

        val safeBpm = bpm.coerceIn(58f, 190f)
        val beatDurationMs = 60_000.0 / safeBpm
        val groovePhase = ((timeMs / beatDurationMs) % 1.0).toFloat().coerceIn(0f, 1f)

        val bands = FloatArray(8) { i ->
            val bandRaw = if (i < rawBands.size) rawBands[i] else rawEnergy
            val bandWeight = when {
                i <= 1 -> profile.bassWeight
                i <= 4 -> profile.midWeight
                else -> profile.trebleWeight
            }
            shapeValue(bandRaw * bandWeight * mult, steps)
        }

        return ClipReactiveFrame(
            bass = bass,
            mid = mid,
            treble = treble,
            energy = energy,
            beatPulse = beatPulse,
            onset = onset,
            intensity = intensity,
            accentPulse = accentPulse,
            motionOffset = motionOffset,
            bands = bands,
            mode = profile.mode,
            isRealAudioSynced = isRealSynced,
            estimatedBpm = bpm,
            subBass = subBass,
            presence = presence,
            brightness = brightness,
            sectionEnergy = sectionEnergy,
            dropIntensity = dropIntensity,
            groovePhase = groovePhase,
        )
    }

    private fun shapeValue(v: Float, steppedLevels: Int): Float {
        val clamped = v.coerceIn(0f, 1f)
        if (steppedLevels > 1) {
            return ((clamped * steppedLevels).roundToInt().toFloat() / steppedLevels.toFloat()).coerceIn(0f, 1f)
        }
        // Subtle noise-gate floor (< 0.04) and gentle S-curve boost so quiet verses breathe cleanly
        // while choruses and drops pop with crisp contrast.
        if (clamped < 0.03f) return clamped * 0.5f
        val curved = clamped.pow(0.92f)
        return curved.coerceIn(0f, 1f)
    }

    private data class FallbackCadence(
        val bass: Float,
        val mid: Float,
        val treble: Float,
        val energy: Float,
        val beat: Float,
        val onset: Float,
        val bands: FloatArray,
        val bpm: Float,
        val subBass: Float,
        val presence: Float,
        val brightness: Float,
        val sectionEnergy: Float,
        val dropIntensity: Float,
    )

    private fun synthesizeMusicalCadenceFallback(
        input: ClipRenderInput,
        timeMs: Long,
    ): FallbackCadence {
        val seed = abs(input.songId.hashCode())
        val bpm = 104f + (seed % 28) // 104..131 BPM deterministic per track
        val beatMs = 60_000.0 / bpm
        val phaseOffset = (seed % 97) * 0.017
        val beatFrac = ((timeMs / beatMs + phaseOffset) % 1.0).toFloat()
        val barFrac = ((timeMs / (beatMs * 4.0) + phaseOffset * 0.25) % 1.0).toFloat()

        // Punchy kick attack + natural exponential decay feel
        val beatEnv = (1f - beatFrac).coerceIn(0f, 1f).pow(2.4f)
        val offBeatFrac = ((timeMs / (beatMs * 0.5) + 0.5 + phaseOffset) % 1.0).toFloat()
        val hihatEnv = (1f - offBeatFrac).coerceIn(0f, 1f).pow(3.2f)
        val downbeatFlare = (1f - barFrac).coerceIn(0f, 1f).pow(2.6f)

        // Check active lyric & word timing so vocal phrasing boosts mid-band presence
        var vocalBoost = 0f
        var wordAttack = 0f
        if (input.lyrics.isNotEmpty()) {
            val activeLine: ClipLyricLine? = ClipLyricsProcessor.findActiveLine(input.lyrics, timeMs)
            if (activeLine != null) {
                val lineProg = ((timeMs - activeLine.startMs).toFloat() /
                    (activeLine.endMs - activeLine.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
                val lineArch = sin(lineProg * PI).toFloat().coerceIn(0f, 1f)
                vocalBoost = 0.28f + 0.34f * lineArch

                val activeWord = activeLine.words.firstOrNull { timeMs in it.startMs..it.endMs }
                if (activeWord != null) {
                    val wp = ((timeMs - activeWord.startMs).toFloat() /
                        (activeWord.endMs - activeWord.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
                    wordAttack = (1f - wp).coerceIn(0f, 1f).pow(1.8f) * 0.32f
                    vocalBoost += 0.16f
                }
            }
        }

        val macroWave = (0.5f + 0.5f * sin(timeMs * 0.00085 + phaseOffset).toFloat())
        val bass = (0.28f + 0.52f * beatEnv + 0.16f * macroWave).coerceIn(0f, 1f)
        val subBass = (0.26f + 0.56f * beatEnv + 0.14f * downbeatFlare).coerceIn(0f, 1f)
        val mid = (0.22f + vocalBoost * 0.65f + 0.22f * macroWave + wordAttack * 0.4f).coerceIn(0f, 1f)
        val treble = (0.20f + 0.45f * hihatEnv + 0.22f * abs(cos(timeMs * 0.0041 + phaseOffset).toFloat())).coerceIn(0f, 1f)
        val presence = (0.24f + vocalBoost * 0.48f + 0.28f * hihatEnv + wordAttack * 0.32f).coerceIn(0f, 1f)
        val energy = (bass * 0.38f + mid * 0.38f + treble * 0.24f).coerceIn(0f, 1f)
        val sectionEnergy = (0.34f + 0.48f * macroWave + vocalBoost * 0.18f).coerceIn(0f, 1f)
        val dropIntensity = (downbeatFlare * 0.55f * macroWave + maxOf(0f, beatEnv - 0.55f) * 0.45f).coerceIn(0f, 1f)
        val brightness = (0.32f + 0.35f * treble + 0.20f * presence - 0.10f * subBass).coerceIn(0f, 1f)
        val beat = (beatEnv * 0.78f + wordAttack * 0.35f).coerceIn(0f, 1f)
        val onset = maxOf(beatEnv * 0.65f, wordAttack).coerceIn(0f, 1f)

        val bands = FloatArray(8) { idx ->
            val carrier = abs(sin(timeMs * (0.0032 + idx * 0.0011) + idx * 0.75 + phaseOffset)).toFloat()
            val bandAnchor = when {
                idx == 0 -> subBass
                idx <= 1 -> bass
                idx <= 4 -> mid
                idx <= 6 -> presence
                else -> treble
            }
            (0.58f * bandAnchor + 0.42f * carrier * energy).coerceIn(0f, 1f)
        }

        return FallbackCadence(
            bass = bass,
            mid = mid,
            treble = treble,
            energy = energy,
            beat = beat,
            onset = onset,
            bands = bands,
            bpm = bpm,
            subBass = subBass,
            presence = presence,
            brightness = brightness,
            sectionEnergy = sectionEnergy,
            dropIntensity = dropIntensity,
        )
    }
}
