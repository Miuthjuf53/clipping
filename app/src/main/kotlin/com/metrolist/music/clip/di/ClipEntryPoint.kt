package com.metrolist.music.clip.di

import androidx.media3.datasource.cache.Cache
import com.metrolist.music.db.MusicDatabase
import com.metrolist.music.di.DownloadCache
import com.metrolist.music.di.PlayerCache
import com.metrolist.music.lyrics.LyricsHelper
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ClipEntryPoint {
    fun database(): MusicDatabase

    fun lyricsHelper(): LyricsHelper

    @DownloadCache
    fun downloadCache(): Cache

    @PlayerCache
    fun playerCache(): Cache
}
