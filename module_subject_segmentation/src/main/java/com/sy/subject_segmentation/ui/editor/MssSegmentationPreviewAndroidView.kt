package com.sy.subject_segmentation.ui.editor

import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.matting.mattingIdToViewfinderShape
import com.sy.subject_segmentation.widget.FreePanZoomImageView
import com.sy.subject_segmentation.widget.GraphicOverlay
import com.sy.subject_segmentation.widget.ViewfinderView

/**
 * 可拖拽缩放抠图预览区 + [GraphicOverlay] + [ViewfinderView]（虚线/实线颜色同 [mattingOutlineColorArgb]）。
 * [onViewsRelease]：从组合中移除时必须调用（与 Activity 侧 `preview` 引用清零配对）。
 */
@Composable
internal fun MssSegmentationPreviewAndroidView(
  mattingFrameScale: Float,
  mattingMouldId: String,
  mattingOutlineColorArgb: Int,
  onPreviewAreaPlaced: (widthPx: Int, heightPx: Int) -> Unit,
  onViewsReady: (FreePanZoomImageView, GraphicOverlay, ViewfinderView) -> Unit,
  onViewsRelease: () -> Unit,
  modifier: Modifier = Modifier,
  overlay: @Composable BoxScope.() -> Unit,
) {
  val context = LocalContext.current
  val onPreviewAreaPlacedState = rememberUpdatedState(onPreviewAreaPlaced)

  Box(modifier = modifier) {
    AndroidView(
      factory = { ctx ->
        val density = ctx.resources.displayMetrics.density
        FrameLayout(ctx).apply {
          val preview =
            FreePanZoomImageView(ctx).apply {
              contentDescription = context.getString(R.string.mss_preview_a11y)
            }
          val overlayView =
            GraphicOverlay(ctx, null).apply {
              elevation = 6f * density
            }
          val viewfinder =
            ViewfinderView(ctx).apply {
              isClickable = false
              isFocusable = false
              elevation = 10f * density
              frameScale = mattingFrameScale
              outlineColorArgb = mattingOutlineColorArgb
            }
          val reportSized: () -> Unit = {
            val w = width
            val h = height
            if (w > 0 && h > 0) {
              onPreviewAreaPlacedState.value(w, h)
            }
          }
          post { reportSized() }
          addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            reportSized()
          }
          addView(
            preview,
            FrameLayout.LayoutParams(
              FrameLayout.LayoutParams.MATCH_PARENT,
              FrameLayout.LayoutParams.MATCH_PARENT,
            ),
          )
          addView(
            overlayView,
            FrameLayout.LayoutParams(
              FrameLayout.LayoutParams.MATCH_PARENT,
              FrameLayout.LayoutParams.MATCH_PARENT,
            ),
          )
          addView(
            viewfinder,
            FrameLayout.LayoutParams(
              FrameLayout.LayoutParams.MATCH_PARENT,
              FrameLayout.LayoutParams.MATCH_PARENT,
            ),
          )
          onViewsReady(preview, overlayView, viewfinder)
        }
      },
      update = { fl ->
        if (fl.childCount >= 3) {
          val vf = fl.getChildAt(2) as? ViewfinderView
          vf?.frameScale = mattingFrameScale
          vf?.maskShape = mattingIdToViewfinderShape(mattingMouldId)
          vf?.outlineColorArgb = mattingOutlineColorArgb
        }
      },
      onRelease = { fl ->
        onViewsRelease()
        fl.removeAllViews()
      },
      modifier = Modifier.fillMaxSize(),
    )
    overlay()
  }
}
