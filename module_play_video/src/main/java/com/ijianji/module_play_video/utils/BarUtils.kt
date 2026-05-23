package com.ijianji.module_play_video.utils

import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.annotation.ColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Immerse 沉浸。设置沉浸的方式
 *
 * @param type Type.systemBars(),Type.statusBars(),Type.navigationBars()
 * @param statusIsBlack 专栏文字 true 黑色,false 白色
 * @param navigationIsBlack 导航栏按钮 true 黑色,false 白色
 * @param color 状态和导航栏的背景颜色
 */
fun Activity.immerseBars(
    @WindowInsetsCompat.Type.InsetsType type: Int = WindowInsetsCompat.Type.systemBars(),
    statusIsBlack: Boolean = true,
    navigationIsBlack: Boolean = true,
    @ColorInt statusColor: Int = 0X01000000,
    @ColorInt navigationColor: Int = 0X01000000,
) {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    when (type) {
        WindowInsetsCompat.Type.systemBars() -> {
            //沉浸入导航栏和状态栏
            window.statusBarColor = statusColor
            window.navigationBarColor = navigationColor

            ViewCompat.getWindowInsetsController(window.decorView)?.let { controller ->
                controller.isAppearanceLightStatusBars = statusIsBlack
                controller.isAppearanceLightNavigationBars = navigationIsBlack
            }

            findViewById<FrameLayout>(android.R.id.content).apply {
                setPadding(0, 0, 0, 0)
            }
        }

        WindowInsetsCompat.Type.statusBars() -> {
            //只沉浸入状态栏
            window.statusBarColor = statusColor

            ViewCompat.getWindowInsetsController(window.decorView)?.let { controller ->
                controller.isAppearanceLightStatusBars = statusIsBlack
            }

            findViewById<FrameLayout>(android.R.id.content).apply {
                post {
                    setPadding(0, 0, 0, getNavigationBarsHeight())
                }
            }
        }

        WindowInsetsCompat.Type.navigationBars() -> {//只沉浸入导航栏
            window.navigationBarColor = navigationColor

            ViewCompat.getWindowInsetsController(window.decorView)?.let { controller ->
                controller.isAppearanceLightNavigationBars = navigationIsBlack
            }

            findViewById<FrameLayout>(android.R.id.content).apply {
                post {
                    setPadding(0, getStatusBarsHeight(), 0, 0)
                }
            }
        }
    }
}

/**
 * 全屏
 *
 */
fun Activity.hideSystemBar() {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
    } else {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val lp: WindowManager.LayoutParams = window.attributes
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            window.attributes = lp
        }
        ViewCompat.getWindowInsetsController(window.decorView)?.let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

/**
 * 退出全屏
 *
 */
fun Activity.showSystemBar() {
    WindowCompat.setDecorFitsSystemWindows(window, true)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        window.decorView.systemUiVisibility = 0
    } else {
        ViewCompat.getWindowInsetsController(findViewById<FrameLayout>(android.R.id.content))?.show(WindowInsetsCompat.Type.systemBars())
    }
}

fun Activity.showStatusBars() {
    ViewCompat.getWindowInsetsController(findViewById<FrameLayout>(android.R.id.content))?.let { controller ->
        controller.show(WindowInsetsCompat.Type.statusBars())
        controller.isAppearanceLightStatusBars = true
        window.statusBarColor = Color.TRANSPARENT
    }
}

fun Activity.hideStatusBars() {
    ViewCompat.getWindowInsetsController(findViewById<FrameLayout>(android.R.id.content))?.let { controller ->
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }
}

fun Activity.showNavigationBars() {
    ViewCompat.getWindowInsetsController(findViewById<FrameLayout>(android.R.id.content))?.let { controller ->
        controller.show(WindowInsetsCompat.Type.navigationBars())
        controller.isAppearanceLightNavigationBars = true
    }
}

fun Activity.hideNavigationBars() {
    ViewCompat.getWindowInsetsController(findViewById<FrameLayout>(android.R.id.content))?.let { controller ->
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

fun Activity.getStatusBarsHeight(): Int {
    val windowInsetsCompat = ViewCompat.getRootWindowInsets(findViewById(android.R.id.content)) ?: return 0
    return windowInsetsCompat.getInsets(WindowInsetsCompat.Type.statusBars()).top
}

fun Activity.getNavigationBarsHeight(): Int {
    val windowInsetsCompat = ViewCompat.getRootWindowInsets(findViewById(android.R.id.content)) ?: return 0
    return windowInsetsCompat.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
}

fun Activity.hasNavigationBars(): Boolean {
    val windowInsetsCompat = ViewCompat.getRootWindowInsets(findViewById(android.R.id.content)) ?: return false
    return windowInsetsCompat.isVisible(WindowInsetsCompat.Type.navigationBars())
            && windowInsetsCompat.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom > 0
}