package com.metrolist.music.clip.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.metrolist.music.clip.model.AspectRatioOption
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.render.ClipTypefaceCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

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
        val scale = min(w, h) / 720f
        val typeface = typefaceCache.get(thumbInput.effectiveFont)

        ClipThumbnailLayouts.drawThumbnailComposition(
            canvas = canvas,
            w = w,
            h = h,
            scale = scale,
            input = thumbInput,
            typeface = typeface,
            previewTimeMs = previewTimeMs,
        )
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
}
