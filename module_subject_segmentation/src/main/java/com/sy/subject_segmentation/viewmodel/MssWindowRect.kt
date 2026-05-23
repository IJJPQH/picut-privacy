package com.sy.subject_segmentation.viewmodel

import androidx.compose.ui.geometry.Rect

/** 与 [Rect] 一致的屏幕坐标，用于飞入收藏动画的目标区域。 */
internal data class MssWindowRect(
  val left: Float,
  val top: Float,
  val right: Float,
  val bottom: Float
) {
  val centerX: Float
    get() = (left + right) * 0.5f
  val centerY: Float
    get() = (top + bottom) * 0.5f

  companion object {
    fun fromBoundsInWindow(r: Rect) =
      MssWindowRect(
        r.left,
        r.top,
        r.right,
        r.bottom
      )
  }
}
