package com.ijianji.module_play_video.utils

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

object PlayerUtil {
    private var player: ExoPlayer? = null
    var autoPlay = true

    fun getInstance(context: Context): ExoPlayer {
        if (player == null) {
            player = ExoPlayer.Builder(context).build()
            player?.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {
                        if (autoPlay) player?.playWhenReady = true
                    }
                }
            })
        }
        return player!!
    }

    fun release() {
        player?.run {
            stop()
            clearVideoSurface()
            release()
        }
        player = null
    }
}