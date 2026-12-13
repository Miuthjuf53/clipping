package com.metrolist.music.clip.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.graphics.scale
import com.metrolist.music.constants.ClipBrandChannelNameKey
import com.metrolist.music.constants.ClipBrandHandleKey
import com.metrolist.music.constants.ClipBrandLogoPathKey
import com.metrolist.music.constants.ClipBrandPlatformKey
import com.metrolist.music.utils.dataStore
import com.metrolist.music.utils.safeDataStoreEdit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Persists Clip Studio channel branding (channel name, social handle, social platform,
 * and an app-private PNG copy of the uploaded channel logo) across song switches and restarts.
 */
internal object ClipBrandPersistence {

    private const val BRAND_DIR_NAME = "clip_branding"
    private const val BRAND_LOGO_FILENAME = "channel_logo.png"
    private const val MAX_LOGO_DIM = 420

    fun brandLogoFile(context: Context): File =
        File(File(context.filesDir, BRAND_DIR_NAME), BRAND_LOGO_FILENAME)

    suspend fun loadBranding(context: Context): ClipBranding = withContext(Dispatchers.IO) {
        val prefs = runCatching { context.dataStore.data.first() }.getOrNull()
            ?: return@withContext ClipBranding()

        val channelName = prefs[ClipBrandChannelNameKey].orEmpty()
        val handle = prefs[ClipBrandHandleKey].orEmpty()
        val platformName = prefs[ClipBrandPlatformKey]
        val platform = SocialPlatform.entries.firstOrNull { it.name == platformName }
            ?: SocialPlatform.INSTAGRAM
        val savedLogoPath = prefs[ClipBrandLogoPathKey]?.takeIf { it.isNotBlank() }

        val logoFile = savedLogoPath?.let { File(it) }?.takeIf { it.exists() && it.length() > 0L }
            ?: brandLogoFile(context).takeIf { it.exists() && it.length() > 0L }

        val decodedLogo = logoFile?.let { file ->
            runCatching {
                val opts = BitmapFactory.Options().apply {
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeFile(file.absolutePath, opts)
            }.getOrNull()
        }

        val effectiveLogoPath = if (decodedLogo != null) {
            logoFile.absolutePath
        } else {
            null
        }

        ClipBranding(
            channelName = channelName,
            handle = handle,
            platform = platform,
            logoBitmap = decodedLogo,
            logoUriString = effectiveLogoPath,
        )
    }

    suspend fun saveBrandMetadata(
        context: Context,
        channelName: String,
        handle: String,
        platform: SocialPlatform,
    ) {
        withContext(Dispatchers.IO) {
            context.safeDataStoreEdit { prefs ->
                prefs[ClipBrandChannelNameKey] = channelName
                prefs[ClipBrandHandleKey] = handle
                prefs[ClipBrandPlatformKey] = platform.name
            }
        }
    }

    suspend fun saveLogoFromUri(
        context: Context,
        uri: Uri,
    ): Pair<Bitmap, String>? = withContext(Dispatchers.IO) {
        val decoded = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val opts = BitmapFactory.Options().apply {
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeStream(stream, null, opts)
            }
        }.getOrNull() ?: return@withContext null

        val scaled = if (decoded.width > MAX_LOGO_DIM || decoded.height > MAX_LOGO_DIM) {
            val factor = MAX_LOGO_DIM.toFloat() / max(decoded.width, decoded.height).toFloat()
            val w = max(1, (decoded.width * factor).toInt())
            val h = max(1, (decoded.height * factor).toInt())
            decoded.scale(w, h).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        saveLogoBitmap(context, scaled)?.let { path ->
            scaled to path
        }
    }

    suspend fun saveLogoBitmap(
        context: Context,
        bitmap: Bitmap,
    ): String? = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, BRAND_DIR_NAME).apply { mkdirs() }
        val target = File(dir, BRAND_LOGO_FILENAME)
        val tmp = File(dir, "$BRAND_LOGO_FILENAME.tmp")
        val wrote = runCatching {
            FileOutputStream(tmp).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }
            if (target.exists()) target.delete()
            tmp.renameTo(target)
        }.getOrDefault(false)

        if (!wrote) {
            runCatching { tmp.delete() }
            return@withContext null
        }

        context.safeDataStoreEdit { prefs ->
            prefs[ClipBrandLogoPathKey] = target.absolutePath
        }
        target.absolutePath
    }

    suspend fun clearLogo(context: Context) {
        withContext(Dispatchers.IO) {
            runCatching {
                val target = brandLogoFile(context)
                if (target.exists()) target.delete()
            }
            context.safeDataStoreEdit { prefs ->
                prefs.remove(ClipBrandLogoPathKey)
            }
        }
    }
}
