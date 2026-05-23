package com.ijianji.module_play_video.utils

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import java.io.File

@OptIn(UnstableApi::class)
object CacheHolder {
    private var simpleCache: SimpleCache? = null
    private var mediaSourceFactory: ProgressiveMediaSource.Factory? = null
    fun getInstance(context: Context): SimpleCache {
        if (simpleCache == null) {
            simpleCache = context.createSimpleCache()
        }
        return simpleCache!!
    }

    fun release() {
        simpleCache?.release()
        mediaSourceFactory = null
        simpleCache = null
    }

    @OptIn(UnstableApi::class)
    private fun Context.createSimpleCache(): SimpleCache {
        val cacheSize = 500L * 1024L * 1024L
        val cacheDir = File(filesDir, "videoCache")
        return SimpleCache(cacheDir, LeastRecentlyUsedCacheEvictor(cacheSize), StandaloneDatabaseProvider(this))
    }

    fun SimpleCache.createMediaSourceFactory(context: Context): ProgressiveMediaSource.Factory {
        val cacheDataSourceFactory = CacheDataSource.Factory()
            .setCache(this)
            .setUpstreamDataSourceFactory(DefaultDataSource.Factory(context))
        return ProgressiveMediaSource.Factory(cacheDataSourceFactory)
    }
}