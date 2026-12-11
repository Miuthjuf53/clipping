package com.metrolist.music.clip.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.metrolist.music.clip.model.AspectRatioOption
import com.metrolist.music.clip.model.ClipFrameStyle
import com.metrolist.music.clip.model.ClipLyricsProcessor
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.render.ClipCoverShape
import com.metrolist.music.clip.render.ClipDepth3dEffects
import com.metrolist.music.clip.render.ClipRenderPrimitives
import com.metrolist.music.clip.render.ClipThemeBackdropRenderer
import com.metrolist.music.clip.render.ClipTypefaceCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object ClipThumbnailGenerator {

    const val THUMBNAIL_WIDTH = 1280
    const val THUMBNAIL_HEIGHT = 720

    fun renderThumbnailBitmap(
        input: ClipRenderInput,
        previewTimeMs: Long,
        typefaceCache: ClipTypefaceCache,
        width: Int = THUMBNAIL_WIDTH,
        height: Int = THUMBNAIL_HEIGHT,
    ): Bitmap {
        val safeW = width.coerceAtLeast(320)
        val safeH = height.coerceAtLeast(180)
        val bitmap = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawThumbnailToCanvas(
            canvas = canvas,
            width = safeW,
            height = safeH,
            input = input,
            previewTimeMs = previewTimeMs,
            typefaceCache = typefaceCache,
        )
        return bitmap
    }

    fun drawThumbnailToCanvas(
        canvas: Canvas,
        width: Int,
        height: Int,
        input: ClipRenderInput,
        previewTimeMs: Long,
        typefaceCache: ClipTypefaceCache,
    ) {
        if (width <= 0 || height <= 0) return

        val thumbInput = input.copy(aspectRatio = AspectRatioOption.LANDSCAPE_16_9)
        val w = width.toFloat()
        val h = height.toFloat()
        val scale = min(w, h) / 1080f
        val typeface = typefaceCache.get(thumbInput.effectiveFont)

        // Render the selected theme's authentic backdrop, chrome, and palette
        val region = ClipThemeBackdropRenderer.drawBackdropAndFrame(
            canvas = canvas,
            w = w,
            h = h,
            scale = scale,
            input = thumbInput,
            timeMs = previewTimeMs,
            typeface = typeface,
        )

        val safeRect = RectF(
            region.contentBounds.left.coerceIn(18f * scale, w * 0.25f),
            region.contentBounds.top.coerceIn(18f * scale, h * 0.28f),
            region.contentBounds.right.coerceIn(w * 0.75f, w - 18f * scale),
            region.contentBounds.bottom.coerceIn(h * 0.72f, h - 18f * scale),
        )

        val textIsLight = isColorLight(region.headerTextColor)
        val accent = thumbInput.effectiveAccentColor

        // Subtle contrast scrim over the hero area so title & cover remain bold on busy themes
        val scrimGradient = LinearGradient(
            safeRect.left,
            safeRect.top,
            safeRect.right,
            safeRect.bottom,
            intArrayOf(
                if (textIsLight) 0x55060812 else 0x48FFFFFF,
                if (textIsLight) 0x72060812 else 0x58FFFFFF,
            ),
            null,
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(
            safeRect,
            24f * scale,
            24f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = scrimGradient },
        )

        // Left hero artwork column
        val padX = 28f * scale
        val padY = 24f * scale
        val coverSize = min(
            (safeRect.height() - padY * 2f) * 0.84f,
            safeRect.width() * 0.34f,
        ).coerceAtLeast(150f * scale)
        val coverX = safeRect.left + padX
        val coverY = safeRect.centerY() - coverSize / 2f
        val coverRect = RectF(coverX, coverY, coverX + coverSize, coverY + coverSize)

        // Theme-coherent radial aura behind album cover
        val auraR = coverSize * 0.82f
        canvas.drawCircle(
            coverRect.centerX(),
            coverRect.centerY(),
            auraR,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    coverRect.centerX(),
                    coverRect.centerY(),
                    auraR,
                    intArrayOf((accent and 0x00FFFFFF) or 0x58000000, 0x00000000),
                    floatArrayOf(0.18f, 1f),
                    Shader.TileMode.CLAMP,
                )
            },
        )

        val cornerRadius = when (thumbInput.theme.frameStyle) {
            ClipFrameStyle.NOKIA_LCD, ClipFrameStyle.GAME_BOY, ClipFrameStyle.RETRO_ARCADE,
            ClipFrameStyle.COMIC_POP, ClipFrameStyle.NEWSPAPER -> 8f * scale
            else -> 22f * scale
        }
        val borderColor = region.coverBorderColor ?: accent
        val borderWidth = if (thumbInput.theme.frameStyle == ClipFrameStyle.COMIC_POP) {
            5f * scale
        } else {
            max(region.coverBorderWidthDp, 3.0f) * scale
        }

        if (region.coverShape == ClipCoverShape.ROUNDED_RECT || region.coverShape == ClipCoverShape.STAMP) {
            ClipDepth3dEffects.drawLayeredDropShadow(
                canvas,
                coverRect,
                cornerRadius,
                8f * scale,
                12f * scale,
                if (textIsLight) 0x7A000000 else 0x44000000,
            )
        } else if (region.coverShape == ClipCoverShape.CIRCLE) {
            ClipDepth3dEffects.drawLayeredDropShadow(
                canvas,
                coverRect,
                coverRect.width() * 0.5f,
                7f * scale,
                10f * scale,
                if (textIsLight) 0x7A000000 else 0x44000000,
            )
        }

        ClipRenderPrimitives.drawCoverBitmapStyled(
            canvas = canvas,
            bitmap = thumbInput.coverArt,
            dst = coverRect,
            cornerRadius = cornerRadius,
            filter = region.coverFilter,
            fallbackColor = (accent and 0x00FFFFFF) or 0x66000000,
            borderColor = borderColor,
            borderWidth = borderWidth,
            shape = region.coverShape,
        )

        // Right hero typography column
        val textLeft = coverRect.right + 42f * scale
        val textRight = safeRect.right - padX
        val textWidth = (textRight - textLeft).coerceAtLeast(180f * scale)
        var cursorY = safeRect.top + padY + 8f * scale

        // 1. Top theme/format badge pill
        val hasLyrics = thumbInput.lyrics.isNotEmpty()
        val badgeLabel = if (hasLyrics) "LYRIC VIDEO" else "FULL AUDIO"
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 21f * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val badgeTextW = badgePaint.measureText(badgeLabel)
        val badgeH = 40f * scale
        val badgeW = min(textWidth * 0.68f, badgeTextW + 30f * scale)
        val badgeRect = RectF(textLeft, cursorY, textLeft + badgeW, cursorY + badgeH)
        canvas.drawRoundRect(
            badgeRect,
            badgeH * 0.5f,
            badgeH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (accent and 0x00FFFFFF) or 0x2E000000
            },
        )
        canvas.drawRoundRect(
            badgeRect,
            badgeH * 0.5f,
            badgeH * 0.5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                style = Paint.Style.STROKE
                strokeWidth = 2.2f * scale
            },
        )
        val badgeColor = if (isColorLight(accent) == textIsLight) accent else region.headerTextColor
        badgePaint.color = badgeColor
        val bFm = badgePaint.fontMetrics
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(badgeLabel, badgePaint, badgeW - 20f * scale),
            badgeRect.left + 15f * scale,
            badgeRect.centerY() - (bFm.ascent + bFm.descent) * 0.5f,
            badgePaint,
        )
        cursorY = badgeRect.bottom + 26f * scale

        // 2. Hero Song Title (auto-fit 1..2 lines, bold, high contrast)
        var titleSize = 62f * scale
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = region.headerTextColor
            textSize = titleSize
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            if (textIsLight) {
                setShadowLayer(12f * scale, 0f, 3f * scale, 0xCC000000.toInt())
            }
        }
        var titleLines = wrapTextToMaxLines(thumbInput.title.ifBlank { "Metrolist Clip" }, titlePaint, textWidth, maxLines = 2)
        while ((titleLines.size > 2 || titleLines.any { titlePaint.measureText(it) > textWidth }) && titleSize > 34f * scale) {
            titleSize *= 0.90f
            titlePaint.textSize = titleSize
            titleLines = wrapTextToMaxLines(thumbInput.title.ifBlank { "Metrolist Clip" }, titlePaint, textWidth, maxLines = 2)
        }
        val titleLineH = titleSize * 1.16f
        titleLines.forEachIndexed { idx, line ->
            val y = cursorY + titleSize * 0.85f + idx * titleLineH
            canvas.drawText(ClipRenderPrimitives.ellipsizeText(line, titlePaint, textWidth), textLeft, y, titlePaint)
        }
        cursorY += titleLines.size * titleLineH + 14f * scale

        // 3. Artist Name + accent divider bar
        val artistColor = if (isColorLight(accent) == textIsLight) accent else region.headerTextColor
        val artistPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = artistColor
            alpha = 235
            textSize = 33f * scale
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            if (textIsLight) {
                setShadowLayer(8f * scale, 0f, 2f * scale, 0xAA000000.toInt())
            }
        }
        canvas.drawText(
            ClipRenderPrimitives.ellipsizeText(thumbInput.artist.ifBlank { "Metrolist" }, artistPaint, textWidth),
            textLeft,
            cursorY + 28f * scale,
            artistPaint,
        )
        cursorY += 54f * scale

        canvas.drawRoundRect(
            RectF(textLeft, cursorY, textLeft + min(92f * scale, textWidth * 0.25f), cursorY + 5f * scale),
            3f * scale,
            3f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent },
        )
        cursorY += 24f * scale

        // 4. Featured hook lyric quote OR stylized sound-wave bar
        val brandReservedH = if (thumbInput.branding.hasAnyBranding) 76f * scale else 18f * scale
        val featureBottom = safeRect.bottom - padY - brandReservedH
        val availFeatureH = (featureBottom - cursorY).coerceAtLeast(0f)

        if (availFeatureH >= 52f * scale) {
            val hookText = pickHeroLyricHook(thumbInput, previewTimeMs)
            if (hookText != null) {
                val quoteBox = RectF(textLeft, cursorY, textRight, cursorY + min(availFeatureH, 118f * scale))
                canvas.drawRoundRect(
                    quoteBox,
                    14f * scale,
                    14f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (textIsLight) 0x33000000 else 0x55FFFFFF
                    },
                )
                canvas.drawRoundRect(
                    RectF(quoteBox.left, quoteBox.top, quoteBox.left + 6f * scale, quoteBox.bottom),
                    3f * scale,
                    3f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent },
                )
                val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = thumbInput.effectiveHighlightTextColor
                    if (isColorLight(thumbInput.effectiveHighlightTextColor) != textIsLight) {
                        color = region.headerTextColor
                    }
                    textSize = 27f * scale
                    this.typeface = Typeface.create(typeface, Typeface.ITALIC)
                }
                val qMaxW = (quoteBox.width() - 38f * scale).coerceAtLeast(80f * scale)
                val qLines = wrapTextToMaxLines("“$hookText”", quotePaint, qMaxW, maxLines = 2)
                val qLineH = 33f * scale
                val qStartY = quoteBox.centerY() - ((qLines.size - 1) * qLineH) * 0.5f + 9f * scale
                qLines.forEachIndexed { idx, qLine ->
                    canvas.drawText(
                        ClipRenderPrimitives.ellipsizeText(qLine, quotePaint, qMaxW),
                        quoteBox.left + 20f * scale,
                        qStartY + idx * qLineH,
                        quotePaint,
                    )
                }
            } else {
                // Music-only thumbnail equalizer motif matching the theme accent
                val barCount = 26
                val step = textWidth / barCount
                val barW = max(5f * scale, step * 0.56f)
                val eqMidY = cursorY + min(availFeatureH * 0.48f, 44f * scale)
                val maxBarHalfH = min(availFeatureH * 0.36f, 34f * scale)
                val eqPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                for (i in 0 until barCount) {
                    val norm = 0.25f + 0.75f * abs(sin(i * 0.52 + previewTimeMs * 0.002)).toFloat()
                    val half = maxBarHalfH * norm
                    val bx = textLeft + i * step
                    eqPaint.alpha = (155 + 95 * norm).toInt().coerceIn(120, 250)
                    canvas.drawRoundRect(
                        RectF(bx, eqMidY - half, bx + barW, eqMidY + half),
                        barW * 0.5f,
                        barW * 0.5f,
                        eqPaint,
                    )
                }
            }
        }

        // 5. Larger prominent brand badge in thumbnail footer
        if (thumbInput.branding.hasAnyBranding) {
            val brandCenterY = safeRect.bottom - padY - 30f * scale
            ClipRenderPrimitives.drawInlineBranding(
                canvas = canvas,
                centerX = textLeft,
                centerY = brandCenterY,
                maxWidth = textWidth,
                scale = scale,
                input = thumbInput,
                textColor = region.headerTextColor,
                accentColor = accent,
                typeface = typeface,
                textSizeSp = 24f,
                align = Paint.Align.LEFT,
                pillBgColor = if (textIsLight) 0x55000000 else 0x66FFFFFF,
                pillBorderColor = accent,
                logoFilter = region.coverFilter,
                shadowColor = if (textIsLight) 0x88000000.toInt() else null,
            )
        }

        // Preserve signature theme foreground layer (sparkles, scanlines, corner vignette, specular glass)
        region.foregroundOverlay?.invoke(canvas)
    }

    suspend fun saveThumbnailToPictures(
        context: Context,
        bitmap: Bitmap,
        songTitle: String,
    ): ExportResult = withContext(Dispatchers.IO) {
        val safeTitle = songTitle
            .replace(Regex("[^a-zA-Z0-9._-]+"), "_")
            .trim('_')
            .take(28)
            .ifBlank { "Track" }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "MetrolistThumb_${safeTitle}_$timestamp.png"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/MetrolistClip",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val uri = resolver.insert(collection, values)
                ?: throw ClipExportException("Could not create thumbnail file in Pictures folder.")

            try {
                resolver.openOutputStream(uri)?.use { out ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        throw ClipExportException("Failed encoding thumbnail PNG.")
                    }
                    out.flush()
                } ?: throw ClipExportException("Could not write thumbnail to Pictures folder.")

                resolver.update(
                    uri,
                    ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                    null,
                    null,
                )
                return@withContext ExportResult(
                    uri = uri,
                    displayPath = "Pictures/MetrolistClip/$fileName",
                )
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                if (e is ClipExportException) throw e
                throw ClipExportException("Failed saving thumbnail to Pictures.", e)
            }
        } else {
            val publicPictures = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val publicDir = File(publicPictures, "MetrolistClip")
            val targetDir = if (publicDir.exists() || publicDir.mkdirs()) {
                publicDir
            } else {
                File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "MetrolistClip").apply {
                    mkdirs()
                }
            }
            val destFile = File(targetDir, fileName)
            FileOutputStream(destFile).use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw ClipExportException("Failed encoding thumbnail PNG.")
                }
                out.flush()
            }
            MediaScannerConnection.scanFile(
                context,
                arrayOf(destFile.absolutePath),
                arrayOf("image/png"),
                null,
            )
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.FileProvider",
                destFile,
            )
            return@withContext ExportResult(
                uri = uri,
                displayPath = "Pictures/MetrolistClip/$fileName",
            )
        }
    }

    private fun pickHeroLyricHook(input: ClipRenderInput, previewTimeMs: Long): String? {
        if (input.lyrics.isEmpty()) return null
        val active = ClipLyricsProcessor.findActiveLine(input.lyrics, previewTimeMs)
        val candidate = active?.text?.takeIf { it.isNotBlank() }
            ?: input.lyrics.firstOrNull {
                it.endMs >= input.clipStartMs && it.startMs <= input.clipEndMs && it.text.isNotBlank()
            }?.text
            ?: input.lyrics.firstOrNull { it.text.isNotBlank() }?.text
        return candidate?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun wrapTextToMaxLines(
        text: String,
        paint: Paint,
        maxWidth: Float,
        maxLines: Int,
    ): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (idx in words.indices) {
            val w = words[idx]
            val candidate = if (current.isEmpty()) w else "$current $w"
            if (current.isNotEmpty() && paint.measureText(candidate) > maxWidth) {
                lines.add(current.toString())
                if (lines.size >= maxLines) {
                    val rest = words.subList(idx, words.size).joinToString(" ")
                    val merged = "${lines.removeAt(lines.lastIndex)} $rest"
                    lines.add(ClipRenderPrimitives.ellipsizeText(merged, paint, maxWidth))
                    return lines
                }
                current = StringBuilder(w)
            } else {
                current = StringBuilder(candidate)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines.take(maxLines)
    }

    private fun isColorLight(color: Int): Boolean {
        val r = Color.red(color) / 255f
        val g = Color.green(color) / 255f
        val b = Color.blue(color) / 255f
        val luminance = 0.299f * r + 0.587f * g + 0.114f * b
        return luminance > 0.54f
    }
}
