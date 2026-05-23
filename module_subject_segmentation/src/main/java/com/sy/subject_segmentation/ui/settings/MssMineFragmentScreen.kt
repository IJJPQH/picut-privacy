package com.sy.subject_segmentation.ui.settings

import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentContainerView

/** 在 Compose 导航中承载 [MineFragment]（我的/设置页）。 */
@Composable
internal fun MssMineFragmentScreen(modifier: Modifier = Modifier.fillMaxSize()) {
  val activity = LocalContext.current as FragmentActivity
  val containerId = remember { View.generateViewId() }
  val fragmentTag = remember { "mss_settings_mine" }

  DisposableEffect(fragmentTag) {
    onDispose {
      val fm = activity.supportFragmentManager
      fm.findFragmentByTag(fragmentTag)?.let { f ->
        if (f.isAdded) {
          fm.beginTransaction().remove(f).commitAllowingStateLoss()
        }
      }
    }
  }

  AndroidView(
    modifier = modifier,
    factory = { context ->
      FragmentContainerView(context).apply { id = containerId }
    },
    update = { container ->
      val fm = activity.supportFragmentManager
      if (fm.findFragmentByTag(fragmentTag) == null) {
        fm.beginTransaction()
          .replace(container.id, MineFragment(), fragmentTag)
          .commitAllowingStateLoss()
      }
    },
  )
}
