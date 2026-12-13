package com.metrolist.music.clip.model

import kotlin.math.abs

enum class AudioReactivityLevel(
    val label: String,
    val multiplier: Float,
) {
    AUTO("Auto", 1.0f),
    SUBTLE("Subtle", 0.55f),
    DYNAMIC("Dynamic", 1.30f),
    INTENSE("Intense", 1.65f),
    OFF("Off", 0.0f),
}

enum class AudioReactivityMode {
    LUMINOUS_PULSE,
    WARM_BREATHE,
    ATMOSPHERIC_DRIFT,
    ANALOG_MECHANICAL,
    PIXEL_STEPPED,
    EDITORIAL_TACTILE,
}

data class ClipThemeAudioProfile(
    val mode: AudioReactivityMode,
    val bassWeight: Float,
    val midWeight: Float,
    val trebleWeight: Float,
    val beatPunchScale: Float,
    val glowResponsiveness: Float,
    val motionScale: Float,
    val smoothness: Float,
    val steppedLevels: Int = 0,
)

data class ClipAudioSample(
    val timeMs: Long,
    val bass: Float,
    val mid: Float,
    val treble: Float,
    val energy: Float,
    val beatPulse: Float,
    val onsetFlux: Float,
    val bands: FloatArray,
    val subBass: Float = bass,
    val presence: Float = treble,
    val brightness: Float = 0.5f,
    val sectionEnergy: Float = energy,
    val dropIntensity: Float = 0f,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ClipAudioSample) return false
        return timeMs == other.timeMs &&
            bass == other.bass &&
            mid == other.mid &&
            treble == other.treble &&
            energy == other.energy &&
            beatPulse == other.beatPulse &&
            onsetFlux == other.onsetFlux &&
            subBass == other.subBass &&
            presence == other.presence &&
            brightness == other.brightness &&
            sectionEnergy == other.sectionEnergy &&
            dropIntensity == other.dropIntensity &&
            bands.contentEquals(other.bands)
    }

    override fun hashCode(): Int {
        var result = timeMs.hashCode()
        result = 31 * result + bass.hashCode()
        result = 31 * result + mid.hashCode()
        result = 31 * result + treble.hashCode()
        result = 31 * result + energy.hashCode()
        result = 31 * result + beatPulse.hashCode()
        result = 31 * result + onsetFlux.hashCode()
        result = 31 * result + subBass.hashCode()
        result = 31 * result + presence.hashCode()
        result = 31 * result + brightness.hashCode()
        result = 31 * result + sectionEnergy.hashCode()
        result = 31 * result + dropIntensity.hashCode()
        result = 31 * result + bands.contentHashCode()
        return result
    }
}

data class ClipAudioTimeline(
    val startMs: Long,
    val stepMs: Int,
    val estimatedBpm: Float,
    val trackEnergyBias: Float,
    val samples: List<ClipAudioSample>,
) {
    fun sampleAt(timeMs: Long): ClipAudioSample? {
        if (samples.isEmpty() || stepMs <= 0) return null
        if (samples.size == 1 || timeMs <= samples.first().timeMs) return samples.first()
        val last = samples.last()
        if (timeMs >= last.timeMs) return last

        val relMs = (timeMs - startMs).coerceAtLeast(0L)
        val idx0 = (relMs / stepMs).toInt().coerceIn(0, samples.lastIndex - 1)
        val s0 = samples[idx0]
        val s1 = samples[idx0 + 1]
        val span = (s1.timeMs - s0.timeMs).coerceAtLeast(1L)
        val t = ((timeMs - s0.timeMs).toFloat() / span.toFloat()).coerceIn(0f, 1f)

        val bandCount = minOf(s0.bands.size, s1.bands.size)
        val interpBands = FloatArray(bandCount) { i ->
            lerp(s0.bands[i], s1.bands[i], t)
        }
        return ClipAudioSample(
            timeMs = timeMs,
            bass = lerp(s0.bass, s1.bass, t),
            mid = lerp(s0.mid, s1.mid, t),
            treble = lerp(s0.treble, s1.treble, t),
            energy = lerp(s0.energy, s1.energy, t),
            beatPulse = lerp(s0.beatPulse, s1.beatPulse, t),
            onsetFlux = lerp(s0.onsetFlux, s1.onsetFlux, t),
            bands = interpBands,
            subBass = lerp(s0.subBass, s1.subBass, t),
            presence = lerp(s0.presence, s1.presence, t),
            brightness = lerp(s0.brightness, s1.brightness, t),
            sectionEnergy = lerp(s0.sectionEnergy, s1.sectionEnergy, t),
            dropIntensity = lerp(s0.dropIntensity, s1.dropIntensity, t),
        )
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}

data class ClipReactiveFrame(
    val bass: Float,
    val mid: Float,
    val treble: Float,
    val energy: Float,
    val beatPulse: Float,
    val onset: Float,
    val intensity: Float,
    val accentPulse: Float,
    val motionOffset: Float,
    val bands: FloatArray,
    val mode: AudioReactivityMode,
    val isRealAudioSynced: Boolean,
    val estimatedBpm: Float,
    val subBass: Float = bass,
    val presence: Float = treble,
    val brightness: Float = 0.5f,
    val sectionEnergy: Float = energy,
    val dropIntensity: Float = 0f,
    val groovePhase: Float = 0f,
) {
    fun band(index: Int): Float = if (bands.isEmpty()) energy else bands[index.mod(bands.size)]

    fun hasMotion(): Boolean = abs(intensity) > 0.001f || abs(beatPulse) > 0.001f

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ClipReactiveFrame) return false
        return bass == other.bass &&
            mid == other.mid &&
            treble == other.treble &&
            energy == other.energy &&
            beatPulse == other.beatPulse &&
            onset == other.onset &&
            intensity == other.intensity &&
            accentPulse == other.accentPulse &&
            motionOffset == other.motionOffset &&
            subBass == other.subBass &&
            presence == other.presence &&
            brightness == other.brightness &&
            sectionEnergy == other.sectionEnergy &&
            dropIntensity == other.dropIntensity &&
            groovePhase == other.groovePhase &&
            bands.contentEquals(other.bands) &&
            mode == other.mode &&
            isRealAudioSynced == other.isRealAudioSynced &&
            estimatedBpm == other.estimatedBpm
    }

    override fun hashCode(): Int {
        var result = bass.hashCode()
        result = 31 * result + mid.hashCode()
        result = 31 * result + treble.hashCode()
        result = 31 * result + energy.hashCode()
        result = 31 * result + beatPulse.hashCode()
        result = 31 * result + onset.hashCode()
        result = 31 * result + intensity.hashCode()
        result = 31 * result + accentPulse.hashCode()
        result = 31 * result + motionOffset.hashCode()
        result = 31 * result + subBass.hashCode()
        result = 31 * result + presence.hashCode()
        result = 31 * result + brightness.hashCode()
        result = 31 * result + sectionEnergy.hashCode()
        result = 31 * result + dropIntensity.hashCode()
        result = 31 * result + groovePhase.hashCode()
        result = 31 * result + bands.contentHashCode()
        result = 31 * result + mode.hashCode()
        result = 31 * result + isRealAudioSynced.hashCode()
        result = 31 * result + estimatedBpm.hashCode()
        return result
    }
}
