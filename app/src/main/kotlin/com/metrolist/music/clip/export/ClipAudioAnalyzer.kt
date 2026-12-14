package com.metrolist.music.clip.export

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import com.metrolist.music.clip.model.ClipAudioSample
import com.metrolist.music.clip.model.ClipAudioTimeline
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure-Kotlin DSP audio analyzer paired with hardware MediaExtractor + MediaCodec PCM decoding.
 * Computes 50 Hz (20 ms step) 3-band energy (bass/mid/treble), 8-band Goertzel spectrum,
 * adaptive onset/beat transient detection, and track BPM across the trimmed clip range.
 */
object ClipAudioAnalyzer {

    const val DEFAULT_STEP_MS = 20
    private val BAND_FREQS_HZ = floatArrayOf(65f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f)

    suspend fun analyzeAudioFile(
        sourceAudioFile: File,
        clipStartMs: Long,
        clipEndMs: Long,
    ): ClipAudioTimeline? {
        if (!sourceAudioFile.exists() || sourceAudioFile.length() < 512L) return null
        val seekPass = decodeTimelinePass(
            sourceAudioFile = sourceAudioFile,
            clipStartMs = clipStartMs,
            clipEndMs = clipEndMs,
            useSeek = true,
        )
        if (seekPass != null && seekPass.samples.isNotEmpty()) return seekPass
        // Fallback: sparse sync tables (Opus/WebM/VBR M4A) can cause seekTo() to overshoot; decode linearly from 0
        return if (clipStartMs > 450L) {
            decodeTimelinePass(
                sourceAudioFile = sourceAudioFile,
                clipStartMs = clipStartMs,
                clipEndMs = clipEndMs,
                useSeek = false,
            )
        } else {
            seekPass
        }
    }

    private suspend fun decodeTimelinePass(
        sourceAudioFile: File,
        clipStartMs: Long,
        clipEndMs: Long,
        useSeek: Boolean,
    ): ClipAudioTimeline? {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        return try {
            extractor.setDataSource(sourceAudioFile.absolutePath)
            var audioTrackIndex = -1
            var inputFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    inputFormat = fmt
                    break
                }
            }
            if (audioTrackIndex < 0 || inputFormat == null) return null

            extractor.selectTrack(audioTrackIndex)
            val containerDurMs = if (inputFormat.containsKey(MediaFormat.KEY_DURATION)) {
                (inputFormat.getLong(MediaFormat.KEY_DURATION) / 1000L).coerceAtLeast(1_000L)
            } else {
                Long.MAX_VALUE
            }
            val safeStartMs = clipStartMs.coerceIn(0L, max(0L, containerDurMs - 1_000L))
            val safeEndMs = clipEndMs.coerceAtLeast(safeStartMs + 1_000L).coerceAtMost(containerDurMs)
            val clipStartUs = safeStartMs * 1000L
            val clipEndUs = safeEndMs * 1000L
            if (useSeek) {
                val seekUs = max(0L, clipStartUs - 450_000L)
                extractor.seekTo(seekUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            } else {
                extractor.seekTo(0L, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            }

            val mime = inputFormat.getString(MediaFormat.KEY_MIME) ?: return null
            var sampleRate = if (inputFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
            } else {
                44100
            }
            var channelCount = if (inputFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 8)
            } else {
                2
            }

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(inputFormat, null, null, 0)
            decoder.start()

            var accumulator = StreamingPcmAccumulator(sampleRate = sampleRate, startMs = safeStartMs)
            val decInfo = MediaCodec.BufferInfo()
            var inputEos = false
            var decodeEos = false
            var seenTrimmedSamples = false

            while (!decodeEos) {
                currentCoroutineContext().ensureActive()

                if (!inputEos) {
                    val inIdx = decoder.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val inBuf = decoder.getInputBuffer(inIdx)!!
                        val read = extractor.readSampleData(inBuf, 0)
                        if (read < 0) {
                            decoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputEos = true
                        } else {
                            val sampleTimeUs = extractor.sampleTime
                            decoder.queueInputBuffer(inIdx, 0, read, sampleTimeUs, 0)
                            extractor.advance()
                            if (sampleTimeUs > clipEndUs + 250_000L) {
                                inputEos = true
                                val eosIdx = decoder.dequeueInputBuffer(5_000L)
                                if (eosIdx >= 0) {
                                    decoder.queueInputBuffer(
                                        eosIdx,
                                        0,
                                        0,
                                        0L,
                                        MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                                    )
                                }
                            }
                        }
                    }
                }

                val outIdx = decoder.dequeueOutputBuffer(decInfo, 5_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = decoder.outputFormat
                        val newSr = if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
                        } else {
                            sampleRate
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channelCount = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 8)
                        }
                        if (newSr != sampleRate && !seenTrimmedSamples) {
                            sampleRate = newSr
                            accumulator = StreamingPcmAccumulator(sampleRate = sampleRate, startMs = safeStartMs)
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = decoder.getOutputBuffer(outIdx)
                        if (outBuf != null && decInfo.size > 0) {
                            outBuf.position(decInfo.offset)
                            outBuf.limit(decInfo.offset + decInfo.size)

                            val bytesPerFrame = max(2, channelCount * 2)
                            val chunkFrames = decInfo.size / bytesPerFrame
                            val chunkStartUs = decInfo.presentationTimeUs
                            val chunkDurationUs = (chunkFrames.toLong() * 1_000_000L) / sampleRate
                            val chunkEndUs = chunkStartUs + chunkDurationUs

                            if (chunkEndUs > clipStartUs && chunkStartUs < clipEndUs) {
                                seenTrimmedSamples = true
                                val skipStartUs = max(0L, clipStartUs - chunkStartUs)
                                val keepEndUs = min(chunkDurationUs, clipEndUs - chunkStartUs)
                                val startFrame = ((skipStartUs * sampleRate) / 1_000_000L).toInt()
                                    .coerceIn(0, chunkFrames)
                                val endFrame = ((keepEndUs * sampleRate) / 1_000_000L).toInt()
                                    .coerceIn(startFrame, chunkFrames)

                                if (endFrame > startFrame) {
                                    outBuf.order(ByteOrder.LITTLE_ENDIAN)
                                    val shortBuf = outBuf.asShortBuffer()
                                    val baseShortIdx = startFrame * channelCount
                                    val framesToKeep = endFrame - startFrame
                                    for (f in 0 until framesToKeep) {
                                        var monoSum = 0f
                                        val row = baseShortIdx + f * channelCount
                                        for (c in 0 until channelCount) {
                                            monoSum += shortBuf.get(row + c) / 32768f
                                        }
                                        accumulator.pushSample(monoSum / channelCount)
                                    }
                                }
                            }
                        }
                        decoder.releaseOutputBuffer(outIdx, false)
                        if ((decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            decodeEos = true
                        }
                    }
                }
            }

            val timeline = accumulator.finish(flushTrailingPartial = true)
            if (timeline.samples.isEmpty()) null else timeline
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        } finally {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            runCatching { extractor.release() }
        }
    }

    /**
     * Pure-Kotlin PCM analyzer entry point suitable for direct unit testing with synthetic signals.
     */
    fun analyzePcmSamples(
        monoSamples: FloatArray,
        sampleRate: Int,
        startMs: Long = 0L,
    ): ClipAudioTimeline {
        if (monoSamples.isEmpty() || sampleRate <= 0) {
            return ClipAudioTimeline(
                startMs = startMs,
                stepMs = DEFAULT_STEP_MS,
                estimatedBpm = 112f,
                trackEnergyBias = 0f,
                samples = emptyList(),
            )
        }
        val accumulator = StreamingPcmAccumulator(sampleRate = sampleRate, startMs = startMs)
        for (i in monoSamples.indices) {
            accumulator.pushSample(monoSamples[i])
        }
        return accumulator.finish(flushTrailingPartial = true)
    }

    private class RawWindowMetrics(
        val timeMs: Long,
        val bassRms: Float,
        val midRms: Float,
        val trebleRms: Float,
        val totalRms: Float,
        val bands: FloatArray,
    )

    private class StreamingPcmAccumulator(
        private val sampleRate: Int,
        private val startMs: Long,
        private val stepMs: Int = DEFAULT_STEP_MS,
    ) {
        private val hopSize = ((sampleRate.toLong() * stepMs) / 1000L).toInt().coerceAtLeast(64)
        private val hopBuffer = FloatArray(hopSize)
        private var hopPos = 0
        private var frameIndex = 0

        // 3-band biquad crossovers
        private val bassLpf = BiquadFilter.lowPass(sampleRate.toFloat(), 165f, 0.707f)
        private val midBpf = BiquadFilter.bandPass(sampleRate.toFloat(), 750f, 0.68f)
        private val trebleHpf = BiquadFilter.highPass(sampleRate.toFloat(), 2700f, 0.707f)

        // Precomputed Goertzel coefficients for 8 bands
        private val goertzelCoeffs = FloatArray(BAND_FREQS_HZ.size) { idx ->
            val targetHz = BAND_FREQS_HZ[idx].coerceAtMost(sampleRate * 0.46f)
            val omega = (2.0 * PI * targetHz) / sampleRate
            (2.0 * cos(omega)).toFloat()
        }
        private val hannWindow = FloatArray(hopSize) { n ->
            if (hopSize <= 1) 1f else (0.5 * (1.0 - cos((2.0 * PI * n) / (hopSize - 1)))).toFloat()
        }

        private val rawWindows = mutableListOf<RawWindowMetrics>()
        private val bandCount = BAND_FREQS_HZ.size
        private val sPrev1 = FloatArray(bandCount)
        private val sPrev2 = FloatArray(bandCount)

        fun pushSample(sample: Float) {
            hopBuffer[hopPos++] = sample.coerceIn(-1.5f, 1.5f)
            if (hopPos >= hopSize) {
                processHop(hopSize)
                hopPos = 0
            }
        }

        fun finish(flushTrailingPartial: Boolean = false): ClipAudioTimeline {
            if (flushTrailingPartial && hopPos >= hopSize / 3) {
                processHop(hopPos)
                hopPos = 0
            }
            if (rawWindows.isEmpty()) {
                return ClipAudioTimeline(
                    startMs = startMs,
                    stepMs = stepMs,
                    estimatedBpm = 112f,
                    trackEnergyBias = 0f,
                    samples = emptyList(),
                )
            }
            return buildNormalizedTimeline(rawWindows, startMs, stepMs)
        }

        private fun processHop(len: Int) {
            var sumBassSq = 0.0
            var sumMidSq = 0.0
            var sumTrebleSq = 0.0
            var sumTotalSq = 0.0

            sPrev1.fill(0f)
            sPrev2.fill(0f)

            for (n in 0 until len) {
                val x = hopBuffer[n]
                val b = bassLpf.process(x)
                val m = midBpf.process(x)
                val h = trebleHpf.process(x)

                sumBassSq += (b * b).toDouble()
                sumMidSq += (m * m).toDouble()
                sumTrebleSq += (h * h).toDouble()
                sumTotalSq += (x * x).toDouble()

                val windowed = x * hannWindow[n]
                for (bandIdx in 0 until bandCount) {
                    val s0 = windowed + goertzelCoeffs[bandIdx] * sPrev1[bandIdx] - sPrev2[bandIdx]
                    sPrev2[bandIdx] = sPrev1[bandIdx]
                    sPrev1[bandIdx] = s0
                }
            }

            val invLen = 1.0 / len.toDouble()
            val bandAmps = FloatArray(bandCount) { bandIdx ->
                val p1 = sPrev1[bandIdx]
                val p2 = sPrev2[bandIdx]
                val power = (p1 * p1 + p2 * p2 - goertzelCoeffs[bandIdx] * p1 * p2).coerceAtLeast(0f)
                sqrt(power) / len.toFloat()
            }

            rawWindows.add(
                RawWindowMetrics(
                    timeMs = startMs + frameIndex.toLong() * stepMs,
                    bassRms = sqrt(sumBassSq * invLen).toFloat(),
                    midRms = sqrt(sumMidSq * invLen).toFloat(),
                    trebleRms = sqrt(sumTrebleSq * invLen).toFloat(),
                    totalRms = sqrt(sumTotalSq * invLen).toFloat(),
                    bands = bandAmps,
                ),
            )
            frameIndex++
        }
    }

    private fun buildNormalizedTimeline(
        raw: List<RawWindowMetrics>,
        startMs: Long,
        stepMs: Int,
    ): ClipAudioTimeline {
        val count = raw.size
        val bassVals = FloatArray(count) { raw[it].bassRms }
        val midVals = FloatArray(count) { raw[it].midRms }
        val trebleVals = FloatArray(count) { raw[it].trebleRms }
        val energyVals = FloatArray(count) { raw[it].totalRms }

        // 94th-percentile scaling preserves real dynamic range (verse quiet vs chorus drop)
        // while keeping track silence close to 0.
        val bassRef = max(0.012f, percentile94(bassVals))
        val midRef = max(0.010f, percentile94(midVals))
        val trebleRef = max(0.008f, percentile94(trebleVals))
        val energyRef = max(0.014f, percentile94(energyVals))

        val bandRefs = FloatArray(BAND_FREQS_HZ.size) { bandIdx ->
            val arr = FloatArray(count) { raw[it].bands[bandIdx] }
            max(0.004f, percentile94(arr))
        }

        val normBass = FloatArray(count) { softNormalize(bassVals[it], bassRef) }
        val normMid = FloatArray(count) { softNormalize(midVals[it], midRef) }
        val normTreble = FloatArray(count) { softNormalize(trebleVals[it], trebleRef) }
        val normEnergy = FloatArray(count) { softNormalize(energyVals[it], energyRef) }

        // Onset spectral flux weighted toward kick/snare transients
        val flux = FloatArray(count)
        for (i in 1 until count) {
            val dBass = max(0f, normBass[i] - normBass[i - 1])
            val dMid = max(0f, normMid[i] - normMid[i - 1])
            val dEnergy = max(0f, normEnergy[i] - normEnergy[i - 1])
            flux[i] = (dBass * 1.45f + dMid * 0.75f + dEnergy * 0.65f).coerceIn(0f, 1.5f)
        }

        // Local adaptive threshold for clean beat detection
        val beatPulse = FloatArray(count)
        var decayEnvelope = 0f
        var framesSinceLastHit = 10
        val minBeatGapFrames = (170 / stepMs).coerceAtLeast(4) // max ~350 subdivisions/min (prevents double trigger)

        for (i in 0 until count) {
            val winStart = max(0, i - 10)
            val winEnd = min(count - 1, i + 4)
            var sum = 0f
            for (k in winStart..winEnd) sum += flux[k]
            val localMean = sum / (winEnd - winStart + 1).coerceAtLeast(1)
            val threshold = localMean * 1.42f + 0.085f

            decayEnvelope *= 0.80f // smooth ~160ms decay at 50 Hz
            framesSinceLastHit++

            val isPeak = flux[i] > threshold &&
                (i == 0 || flux[i] >= flux[i - 1]) &&
                (i == count - 1 || flux[i] >= flux[i + 1])

            if (isPeak && framesSinceLastHit >= minBeatGapFrames && normEnergy[i] > 0.09f) {
                val hitStrength = ((flux[i] - localMean) * 2.2f + normBass[i] * 0.35f).coerceIn(0.45f, 1f)
                decayEnvelope = max(decayEnvelope, hitStrength)
                framesSinceLastHit = 0
            } else if (normBass[i] > 0.72f && flux[i] > 0.14f) {
                decayEnvelope = max(decayEnvelope, normBass[i] * 0.68f)
            }

            beatPulse[i] = decayEnvelope.coerceIn(0f, 1f)
        }

        // First compute smoothed 8-band curves, bass/mid/treble, and track sectionEnergy + drop surges
        val sBassArr = FloatArray(count)
        val sMidArr = FloatArray(count)
        val sTrebleArr = FloatArray(count)
        val sEnergyArr = FloatArray(count)
        val frameBandsList = Array(count) { FloatArray(BAND_FREQS_HZ.size) }

        var sBass = normBass[0]
        var sMid = normMid[0]
        var sTreble = normTreble[0]
        var sEnergy = normEnergy[0]
        val sBands = FloatArray(BAND_FREQS_HZ.size) { b ->
            softNormalize(raw[0].bands[b], bandRefs[b])
        }

        var energySum = 0.0
        for (i in 0 until count) {
            sBass = followEnvelope(sBass, normBass[i], attack = 0.72f, release = 0.34f)
            sMid = followEnvelope(sMid, normMid[i], attack = 0.68f, release = 0.36f)
            sTreble = followEnvelope(sTreble, normTreble[i], attack = 0.75f, release = 0.42f)
            sEnergy = followEnvelope(sEnergy, normEnergy[i], attack = 0.60f, release = 0.28f)
            sBassArr[i] = sBass.coerceIn(0f, 1f)
            sMidArr[i] = sMid.coerceIn(0f, 1f)
            sTrebleArr[i] = sTreble.coerceIn(0f, 1f)
            sEnergyArr[i] = sEnergy.coerceIn(0f, 1f)
            energySum += sEnergy

            val frameBands = FloatArray(BAND_FREQS_HZ.size) { b ->
                val rawNorm = softNormalize(raw[i].bands[b], bandRefs[b])
                val updated = followEnvelope(sBands[b], rawNorm, attack = 0.75f, release = 0.40f)
                sBands[b] = updated
                updated
            }
            frameBandsList[i] = frameBands
        }

        // Prefix sum on smoothed energy for O(1) sectionEnergy (~1.6s window) and dropIntensity detection
        val prefix = FloatArray(count + 1)
        for (i in 0 until count) prefix[i + 1] = prefix[i] + sEnergyArr[i]

        val sectionHalfWin = (800 / stepMs).coerceAtLeast(10)
        val shortDropWin = (240 / stepMs).coerceAtLeast(4)
        val longBaseWin = (2400 / stepMs).coerceAtLeast(24)

        val samples = ArrayList<ClipAudioSample>(count)
        var dropEnvelope = 0f
        for (i in 0 until count) {
            val bands = frameBandsList[i]
            val subBass = (bands[0] * 0.68f + sBassArr[i] * 0.32f).coerceIn(0f, 1f)
            val presence = (bands[5] * 0.56f + bands[6] * 0.44f).coerceIn(0f, 1f)

            var weightedIdxSum = 0f
            var bandSum = 0f
            val lastIdx = (bands.size - 1).coerceAtLeast(1)
            for (b in bands.indices) {
                weightedIdxSum += b * bands[b]
                bandSum += bands[b]
            }
            val brightness = if (bandSum > 0.02f) {
                (weightedIdxSum / (lastIdx * bandSum)).coerceIn(0f, 1f)
            } else {
                0.25f
            }

            val secStart = max(0, i - sectionHalfWin)
            val secEnd = min(count - 1, i + sectionHalfWin)
            val sectionEnergy = ((prefix[secEnd + 1] - prefix[secStart]) /
                (secEnd - secStart + 1).coerceAtLeast(1)).coerceIn(0f, 1f)

            val shortStart = max(0, i - shortDropWin)
            val shortMean = (prefix[i + 1] - prefix[shortStart]) /
                (i - shortStart + 1).coerceAtLeast(1)
            val baseEnd = max(0, i - shortDropWin)
            val baseStart = max(0, baseEnd - longBaseWin)
            val baseMean = if (baseEnd > baseStart) {
                (prefix[baseEnd] - prefix[baseStart]) / (baseEnd - baseStart)
            } else {
                shortMean
            }
            val surge = ((shortMean - baseMean) * 2.4f + max(0f, subBass - baseMean) * 0.45f)
                .coerceIn(0f, 1f)
            dropEnvelope = max(dropEnvelope * 0.92f, surge).coerceIn(0f, 1f)

            samples.add(
                ClipAudioSample(
                    timeMs = raw[i].timeMs,
                    bass = sBassArr[i],
                    mid = sMidArr[i],
                    treble = sTrebleArr[i],
                    energy = sEnergyArr[i],
                    beatPulse = beatPulse[i],
                    onsetFlux = flux[i].coerceIn(0f, 1f),
                    bands = bands,
                    subBass = subBass,
                    presence = presence,
                    brightness = brightness,
                    sectionEnergy = sectionEnergy,
                    dropIntensity = dropEnvelope,
                ),
            )
        }

        val estimatedBpm = estimateBpm(flux, stepMs)
        val avgEnergy = (energySum / count.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)

        return ClipAudioTimeline(
            startMs = startMs,
            stepMs = stepMs,
            estimatedBpm = estimatedBpm,
            trackEnergyBias = avgEnergy,
            samples = samples,
        )
    }

    private fun softNormalize(value: Float, reference: Float): Float {
        if (value <= 0.002f || reference <= 0f) return 0f
        val ratio = (value / reference).coerceAtLeast(0f)
        // Smooth saturation so quiet details stay visible and loud peaks approach 1.0 cleanly
        return (ratio / (ratio + 0.32f) * 1.32f).coerceIn(0f, 1f)
    }

    private fun followEnvelope(current: Float, target: Float, attack: Float, release: Float): Float {
        val rate = if (target > current) attack else release
        return current + (target - current) * rate
    }

    private fun percentile94(values: FloatArray): Float {
        if (values.isEmpty()) return 0f
        val sorted = values.copyOf()
        sorted.sort()
        val idx = ((sorted.size - 1) * 0.94f).toInt().coerceIn(0, sorted.lastIndex)
        return sorted[idx]
    }

    private fun estimateBpm(flux: FloatArray, stepMs: Int): Float {
        if (flux.size < 40) return 112f
        val minLag = (60_000f / (176f * stepMs)).toInt().coerceAtLeast(8)
        val maxLag = (60_000f / (64f * stepMs)).toInt().coerceAtMost(flux.size / 2)
        if (maxLag <= minLag) return 112f

        var bestLag = (60_000f / (112f * stepMs)).toInt()
        var bestCorr = -1.0
        for (lag in minLag..maxLag) {
            var corr = 0.0
            val limit = flux.size - lag
            for (i in 0 until limit) {
                corr += (flux[i] * flux[i + lag]).toDouble()
            }
            val normCorr = corr / limit.coerceAtLeast(1)
            if (normCorr > bestCorr) {
                bestCorr = normCorr
                bestLag = lag
            }
        }
        return if (bestCorr > 0.002) {
            (60_000f / (bestLag * stepMs).toFloat()).coerceIn(64f, 176f)
        } else {
            112f
        }
    }

    private class BiquadFilter(
        private val b0: Float,
        private val b1: Float,
        private val b2: Float,
        private val a1: Float,
        private val a2: Float,
    ) {
        private var z1 = 0f
        private var z2 = 0f

        fun process(input: Float): Float {
            val out = b0 * input + z1
            z1 = b1 * input - a1 * out + z2
            z2 = b2 * input - a2 * out
            return out
        }

        companion object {
            fun lowPass(sampleRate: Float, cutoffHz: Float, q: Float): BiquadFilter {
                val safeFc = cutoffHz.coerceIn(20f, sampleRate * 0.45f)
                val w0 = (2.0 * PI * safeFc / sampleRate)
                val cosW = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val a0 = 1.0 + alpha
                return BiquadFilter(
                    b0 = ((1.0 - cosW) * 0.5 / a0).toFloat(),
                    b1 = ((1.0 - cosW) / a0).toFloat(),
                    b2 = ((1.0 - cosW) * 0.5 / a0).toFloat(),
                    a1 = (-2.0 * cosW / a0).toFloat(),
                    a2 = ((1.0 - alpha) / a0).toFloat(),
                )
            }

            fun bandPass(sampleRate: Float, centerHz: Float, q: Float): BiquadFilter {
                val safeFc = centerHz.coerceIn(40f, sampleRate * 0.45f)
                val w0 = (2.0 * PI * safeFc / sampleRate)
                val cosW = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val a0 = 1.0 + alpha
                return BiquadFilter(
                    b0 = (alpha / a0).toFloat(),
                    b1 = 0f,
                    b2 = (-alpha / a0).toFloat(),
                    a1 = (-2.0 * cosW / a0).toFloat(),
                    a2 = ((1.0 - alpha) / a0).toFloat(),
                )
            }

            fun highPass(sampleRate: Float, cutoffHz: Float, q: Float): BiquadFilter {
                val safeFc = cutoffHz.coerceIn(40f, sampleRate * 0.45f)
                val w0 = (2.0 * PI * safeFc / sampleRate)
                val cosW = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val a0 = 1.0 + alpha
                return BiquadFilter(
                    b0 = ((1.0 + cosW) * 0.5 / a0).toFloat(),
                    b1 = (-(1.0 + cosW) / a0).toFloat(),
                    b2 = ((1.0 + cosW) * 0.5 / a0).toFloat(),
                    a1 = (-2.0 * cosW / a0).toFloat(),
                    a2 = ((1.0 - alpha) / a0).toFloat(),
                )
            }
        }
    }
}
