package com.metrolist.music.clip.export

import android.graphics.Bitmap
import android.graphics.Color
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Adaptive color palette extracted from a track's cover artwork for high-CTR thumbnails and
 * backdrop lighting. Safe for offline rendering and repeated Compose recompositions.
 */
data class CoverPalette(
    val dominant: Int,
    val vibrant: Int,
    val deepShadow: Int,
    val brightHighlight: Int,
    val complementary: Int,
)

object ClipCoverPaletteExtractor {

    private val cache = ConcurrentHashMap<Int, CoverPalette>()

    fun extract(
        bitmap: Bitmap?,
        fallbackAccent: Int = 0xFF38BDF8.toInt(),
        fallbackBgPrimary: Int = 0xFF0F172A.toInt(),
        fallbackBgSecondary: Int = 0xFF1E1B4B.toInt(),
    ): CoverPalette {
        if (bitmap == null || bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) {
            return fallbackPalette(fallbackAccent, fallbackBgPrimary, fallbackBgSecondary)
        }
        val key = System.identityHashCode(bitmap) xor (bitmap.width shl 16) xor bitmap.height
        cache[key]?.let { return it }

        val palette = computePalette(bitmap, fallbackAccent, fallbackBgPrimary, fallbackBgSecondary)
        if (cache.size > 48) {
            cache.clear()
        }
        cache[key] = palette
        return palette
    }

    internal fun computePalette(
        bitmap: Bitmap,
        fallbackAccent: Int,
        fallbackBgPrimary: Int,
        fallbackBgSecondary: Int,
    ): CoverPalette {
        val sampleGrid = 24
        val stepX = max(1, bitmap.width / sampleGrid)
        val stepY = max(1, bitmap.height / sampleGrid)

        // Quantize RGB into 12-bit buckets (4 bits per channel = 4096 buckets)
        val bucketCounts = HashMap<Int, Int>(256)
        val bucketRSum = HashMap<Int, Long>(256)
        val bucketGSum = HashMap<Int, Long>(256)
        val bucketBSum = HashMap<Int, Long>(256)

        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val px = bitmap.getPixel(x, y)
                val alpha = Color.alpha(px)
                if (alpha >= 96) {
                    val r = Color.red(px)
                    val g = Color.green(px)
                    val b = Color.blue(px)
                    val q = ((r ushr 4) shl 8) or ((g ushr 4) shl 4) or (b ushr 4)
                    bucketCounts[q] = (bucketCounts[q] ?: 0) + 1
                    bucketRSum[q] = (bucketRSum[q] ?: 0L) + r
                    bucketGSum[q] = (bucketGSum[q] ?: 0L) + g
                    bucketBSum[q] = (bucketBSum[q] ?: 0L) + b
                }
                x += stepX
            }
            y += stepY
        }

        if (bucketCounts.isEmpty()) {
            return fallbackPalette(fallbackAccent, fallbackBgPrimary, fallbackBgSecondary)
        }

        var dominantColor = fallbackAccent
        var dominantCount = -1
        var bestVibrant = fallbackAccent
        var bestVibrantScore = -1f
        var bestDark = fallbackBgPrimary
        var bestDarkScore = -1f
        var bestBright = 0xFFF8FAFC.toInt()
        var bestBrightScore = -1f

        val hsv = FloatArray(3)
        for ((q, count) in bucketCounts) {
            val r = ((bucketRSum[q] ?: 0L) / count).toInt().coerceIn(0, 255)
            val g = ((bucketGSum[q] ?: 0L) / count).toInt().coerceIn(0, 255)
            val b = ((bucketBSum[q] ?: 0L) / count).toInt().coerceIn(0, 255)
            val color = Color.rgb(r, g, b)
            Color.RGBToHSV(r, g, b, hsv)
            val sat = hsv[1]
            val valLum = hsv[2]
            val weight = count.toFloat()

            if (count > dominantCount) {
                dominantCount = count
                dominantColor = color
            }

            // Prefer vivid mid-bright tones that pop against dark studio canvases
            val midLumFit = 1f - abs(valLum - 0.68f) * 1.15f
            val vibrantScore = (sat * 2.4f + midLumFit.coerceAtLeast(0.1f)) * (0.5f + min(weight, 36f) / 36f)
            if (sat >= 0.18f && valLum >= 0.24f && vibrantScore > bestVibrantScore) {
                bestVibrantScore = vibrantScore
                bestVibrant = color
            }

            // Deep shadow color derived from dark pixels or darkened dominant
            val darkFit = (1f - valLum) * (1f + sat * 0.4f) * (0.4f + min(weight, 48f) / 48f)
            if (valLum <= 0.45f && darkFit > bestDarkScore) {
                bestDarkScore = darkFit
                bestDark = color
            }

            val brightFit = (valLum * 1.4f + sat * 0.4f) * (0.4f + min(weight, 40f) / 40f)
            if (valLum >= 0.58f && brightFit > bestBrightScore) {
                bestBrightScore = brightFit
                bestBright = color
            }
        }

        val finalVibrant = if (bestVibrantScore > 0f) {
            boostSaturationAndBrightness(bestVibrant, minSat = 0.55f, minVal = 0.62f)
        } else {
            boostSaturationAndBrightness(dominantColor, minSat = 0.45f, minVal = 0.58f)
        }

        val finalShadow = if (bestDarkScore > 0f) {
            darkenForStage(bestDark, targetMaxVal = 0.16f)
        } else {
            darkenForStage(dominantColor, targetMaxVal = 0.14f)
        }

        val finalHighlight = if (bestBrightScore > 0f) {
            lightenForHighlight(bestBright, minVal = 0.86f)
        } else {
            0xFFF8FAFC.toInt()
        }

        val complementary = shiftHue(finalVibrant, 165f)

        return CoverPalette(
            dominant = dominantColor,
            vibrant = finalVibrant,
            deepShadow = finalShadow,
            brightHighlight = finalHighlight,
            complementary = complementary,
        )
    }

    fun fallbackPalette(
        accent: Int,
        bgPrimary: Int,
        bgSecondary: Int,
    ): CoverPalette = CoverPalette(
        dominant = bgSecondary,
        vibrant = boostSaturationAndBrightness(accent, minSat = 0.52f, minVal = 0.64f),
        deepShadow = darkenForStage(bgPrimary, targetMaxVal = 0.14f),
        brightHighlight = 0xFFF8FAFC.toInt(),
        complementary = shiftHue(accent, 165f),
    )

    internal fun boostSaturationAndBrightness(color: Int, minSat: Float, minVal: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        if (hsv[1] > 0.08f) {
            hsv[1] = max(hsv[1], minSat).coerceIn(0f, 0.94f)
        }
        hsv[2] = max(hsv[2], minVal).coerceIn(0.32f, 0.98f)
        return Color.HSVToColor(255, hsv)
    }

    internal fun darkenForStage(color: Int, targetMaxVal: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[1] = (hsv[1] * 0.85f).coerceIn(0.10f, 0.72f)
        hsv[2] = min(hsv[2], targetMaxVal).coerceIn(0.05f, 0.22f)
        return Color.HSVToColor(255, hsv)
    }

    internal fun lightenForHighlight(color: Int, minVal: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[1] = min(hsv[1], 0.34f)
        hsv[2] = max(hsv[2], minVal).coerceIn(0.84f, 0.99f)
        return Color.HSVToColor(255, hsv)
    }

    internal fun shiftHue(color: Int, degrees: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[0] = (hsv[0] + degrees + 360f) % 360f
        hsv[1] = max(hsv[1], 0.52f).coerceIn(0f, 0.90f)
        hsv[2] = max(hsv[2], 0.60f).coerceIn(0.45f, 0.95f)
        return Color.HSVToColor(255, hsv)
    }
}
