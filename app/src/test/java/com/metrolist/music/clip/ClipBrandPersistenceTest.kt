package com.metrolist.music.clip

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.metrolist.music.clip.model.ClipBrandPersistence
import com.metrolist.music.clip.model.ClipBranding
import com.metrolist.music.clip.model.SocialPlatform
import com.metrolist.music.clip.viewmodel.ClipStudioUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class ClipBrandPersistenceTest {

    @Test
    fun `channel name handle platform and logo persist across reload and clear properly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Application>()
        ClipBrandPersistence.clearLogo(context)

        ClipBrandPersistence.saveBrandMetadata(
            context = context,
            channelName = "Velvet Soundwaves",
            handle = "@velvetsoundwaves",
            platform = SocialPlatform.YOUTUBE,
        )

        val logo = Bitmap.createBitmap(84, 84, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.MAGENTA)
        }
        val savedPath = ClipBrandPersistence.saveLogoBitmap(context, logo)
        logo.recycle()

        assertNotNull(savedPath)
        assertTrue(File(savedPath!!).exists())

        val reloaded = ClipBrandPersistence.loadBranding(context)
        assertEquals("Velvet Soundwaves", reloaded.channelName)
        assertEquals("@velvetsoundwaves", reloaded.handle)
        assertEquals(SocialPlatform.YOUTUBE, reloaded.platform)
        assertEquals(savedPath, reloaded.logoUriString)
        val reloadedLogo = reloaded.logoBitmap
        assertNotNull(reloadedLogo)
        assertEquals(84, reloadedLogo!!.width)
        assertEquals(84, reloadedLogo.height)
        reloadedLogo.recycle()

        // Updating metadata later must keep the logo intact
        ClipBrandPersistence.saveBrandMetadata(
            context = context,
            channelName = "Nightwave Studio",
            handle = "@nightwavestudio",
            platform = SocialPlatform.TIKTOK,
        )
        val afterUpdate = ClipBrandPersistence.loadBranding(context)
        assertEquals("Nightwave Studio", afterUpdate.channelName)
        assertEquals("@nightwavestudio", afterUpdate.handle)
        assertEquals(SocialPlatform.TIKTOK, afterUpdate.platform)
        assertNotNull(afterUpdate.logoBitmap)
        afterUpdate.logoBitmap?.recycle()

        // Clearing logo removes the file & path while preserving channel metadata
        ClipBrandPersistence.clearLogo(context)
        val afterClear = ClipBrandPersistence.loadBranding(context)
        assertEquals("Nightwave Studio", afterClear.channelName)
        assertEquals("@nightwavestudio", afterClear.handle)
        assertEquals(SocialPlatform.TIKTOK, afterClear.platform)
        assertNull(afterClear.logoUriString)
        assertNull(afterClear.logoBitmap)
    }

    @Test
    fun `effectiveChannelLabel prioritizes channel name over handle cleanly`() {
        val withChannel = ClipBranding(
            channelName = "Pulse Archive",
            handle = "@pulsearchive",
            platform = SocialPlatform.YOUTUBE,
        )
        assertEquals("Pulse Archive", withChannel.effectiveChannelLabel)

        val handleOnly = ClipBranding(
            channelName = "   ",
            handle = "@pulsearchive",
            platform = SocialPlatform.INSTAGRAM,
        )
        assertEquals("pulsearchive", handleOnly.effectiveChannelLabel)

        val persistedState = ClipStudioUiState(branding = withChannel)
        val nextSongState = persistedState.copy(songId = "song_2", title = "Next Track")
        assertEquals("Pulse Archive", nextSongState.effectiveChannelName)
        assertEquals(SocialPlatform.YOUTUBE, nextSongState.branding.platform)
    }
}
