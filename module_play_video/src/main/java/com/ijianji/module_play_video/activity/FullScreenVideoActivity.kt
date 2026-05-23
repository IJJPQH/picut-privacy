package com.ijianji.module_play_video.activity

import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.fenghuajueli.module_route.PlayVideoModuleRoute
import com.ijianji.module_play_video.view.VideoPlayerView

/**
 * 全屏播放
 */
@Route(path = PlayVideoModuleRoute.ACTIVITY_VIDEO_URL_PLAY)
class FullScreenVideoActivity : AppCompatActivity() {
    companion object {
        @JvmStatic
        fun start(title: String, url: String) {
            ARouter.getInstance().build(PlayVideoModuleRoute.ACTIVITY_VIDEO_URL_PLAY)
                .withString("title", title)
                .withString("url", url)
                .navigation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = intent.getStringExtra("url") ?: ""
        val title = intent.getStringExtra("title") ?: ""
        setContent {
            VideoPlayerView(
                title = title,
                videoUrl = url,
                fullScreen = true,
                onBack = {
                    finish()
                }
            )
        }
    }
}