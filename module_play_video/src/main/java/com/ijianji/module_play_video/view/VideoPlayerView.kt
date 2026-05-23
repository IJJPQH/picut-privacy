package com.ijianji.module_play_video.view

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.View
import android.view.Window
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerControlView
import androidx.media3.ui.PlayerView
import com.ijianji.module_play_video.R
import com.ijianji.module_play_video.utils.CacheHolder
import com.ijianji.module_play_video.utils.CacheHolder.createMediaSourceFactory
import com.ijianji.module_play_video.utils.PlayerUtil
import com.ijianji.module_play_video.utils.hideSystemBar
import com.ijianji.module_play_video.utils.showSystemBar
import java.lang.reflect.Method

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerView(
    title: String,
    videoUrl: String,
    modifier: Modifier = Modifier,
    fullScreen: Boolean = false,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val player = remember { PlayerUtil.getInstance(context) }
    val mediaSourceFactory = remember { CacheHolder.getInstance(context).createMediaSourceFactory(context) }
    var isFullScreen by remember { mutableStateOf(fullScreen) }
    var controlView by remember { mutableStateOf<PlayerControlView?>(null) }
    var showControlView by remember { mutableStateOf(false) }
    var isPlayingWhenPause by remember { mutableStateOf(true) }

    BackHandler {
        if (isFullScreen) {
            controlView?.callOnFullScreenButtonClicked()
        } else {
            onBack()
        }
    }

    LaunchedEffect(key1 = fullScreen) {
        if (fullScreen) {
            controlView?.callOnFullScreenButtonClicked()
        }
    }

    LaunchedEffect(key1 = videoUrl) {
        player.setMediaSource(mediaSourceFactory.createMediaSource(MediaItem.fromUri(videoUrl)))
        player.prepare()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    isPlayingWhenPause = PlayerUtil.getInstance(context).isPlaying
                    player.playWhenReady = false
                }

                Lifecycle.Event.ON_RESUME -> {
                    if (isPlayingWhenPause && !player.playWhenReady) {
                        player.playWhenReady = true
                    }
                }

                Lifecycle.Event.ON_DESTROY -> {
                    PlayerUtil.release()
                    CacheHolder.release()
                }

                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    StatusBarColor(color = Color.Black, darkIcon = false)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(if (isFullScreen) WindowInsets(0) else WindowInsets.systemBars)
            .background(Color.Black)
    ) {
        Column {
            AndroidView(
                modifier = if (isFullScreen) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                },
                factory = { context ->
                    PlayerView(context).apply {
                        controlView = findViewById(androidx.media3.ui.R.id.exo_controller)
                        setFullscreenButtonClickListener {
                            isFullScreen = it
                            if (it) {
                                (context as Activity).fullScreen()
                            } else {
                                (context as Activity).exitFullScreen()
                            }
                        }
                        setControllerVisibilityListener(PlayerView.ControllerVisibilityListener {
                            showControlView = it == View.VISIBLE
                            if (!showControlView && Build.VERSION.SDK_INT < Build.VERSION_CODES.R && isFullScreen) {
                                (context as Activity).fullScreen()
                            }
                        })
                        this.player = player
                        useController = true
                    }
                }
            )
        }
        if (showControlView) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(horizontal = 20.dp, vertical = if (isFullScreen) 20.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(modifier = Modifier.clickable {
                    if (isFullScreen) {
                        controlView?.callOnFullScreenButtonClicked()
                    } else {
                        onBack()
                    }
                }, painter = painterResource(id = R.drawable.video_icon_back), contentDescription = "")
                if (isFullScreen) {
                    Text(text = title, color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
private fun PlayerControlView.callOnFullScreenButtonClicked() {
    try {
        val controlViewClass: Class<*> = this.javaClass
        val method: Method = controlViewClass.getDeclaredMethod("onFullScreenButtonClicked", View::class.java)
        method.isAccessible = true
        method.invoke(this, this)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun Activity.fullScreen() {
    hideSystemBar()
    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
}

private fun Activity.exitFullScreen() {
    showSystemBar()
    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
}

@Composable
private fun StatusBarColor(color: Color = Color.Transparent, darkIcon: Boolean = true, fitsSystemWindows: Boolean = true) {
    findWindow()?.apply {
        statusBarColor = color.toArgb()
        WindowCompat.setDecorFitsSystemWindows(this, fitsSystemWindows)
        WindowCompat.getInsetsController(this, LocalView.current).isAppearanceLightStatusBars = darkIcon
    }
}

@Composable
private fun findWindow(): Window? =
    (LocalView.current.parent as? DialogWindowProvider)?.window
        ?: LocalView.current.context.findWindow()

private tailrec fun Context.findWindow(): Window? =
    when (this) {
        is Activity -> window
        is ContextWrapper -> baseContext.findWindow()
        else -> null
    }


internal val String.normalizeUrl
    get() = run {
        val domain = "http://bsy-ijj-video.ijianji.cn/"
        if (this.startsWith(domain)) {
            val pattern = Regex("(${Regex.escape(domain)})+")
            pattern.replace(this, domain)
        } else {
            this
        }
    }