package com.sy.subject_segmentation.segmentation

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.widget.ImageView
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 将 [ImageView] 内某一 View 坐标的区域映射到**原图/位图**像素下标，用于与屏幕固定的取景框对齐。
 * 要求 [imageView] 已 layout，且 [bitmapW]×[bitmapH] 与当前 [android.graphics.drawable.BitmapDrawable] 一致。
 */
object ViewImageMapper {

  /**
   * 按 [ImageView] 当前 [ImageView.getImageMatrix]，把 [viewRect] 内在屏上见到的画面栅格为位图
   *（缩放/平移与预览一致，双线性滤波），实现裁切结果与预览对齐。
   *
   * drawable 与 [fullBitmap] 宽高不一致或非位图源时返回 null，请回退 [viewRectToBitmapRect] 矩形裁切。
   */
  fun tryRenderViewRectToBitmapLikePreview(
    imageView: ImageView,
    fullBitmap: Bitmap,
    viewRect: RectF,
  ): Bitmap? {
    if (viewRect.width() <= 0f || viewRect.height() <= 0f) {
      return null
    }
    val d = imageView.drawable ?: return null
    val dw = d.intrinsicWidth
    val dh = d.intrinsicHeight
    if (dw <= 0 ||
      dh <= 0 ||
      dw != fullBitmap.width ||
      dh != fullBitmap.height
    ) {
      return null
    }
    val w = viewRect.width().roundToInt().coerceAtLeast(1)
    val h = viewRect.height().roundToInt().coerceAtLeast(1)
    val out =
      try {
        Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
      } catch (_: OutOfMemoryError) {
        return null
      }
    val canvas = Canvas(out)
    val mat = Matrix()
    mat.postTranslate(-viewRect.left, -viewRect.top)
    mat.preConcat(imageView.imageMatrix)
    val paint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isFilterBitmap = true
        isDither = true
      }
    canvas.drawBitmap(fullBitmap, mat, paint)
    return out
  }

  /**
   * @param viewRect 相对 [imageView] 本 View 的坐标 (0,0) 在左上角
   * @return 落在位图内、面积至少 1×1 的 [Rect]；若无法映射则回退为整图
   */
  fun viewRectToBitmapRect(
    imageView: ImageView,
    bitmapW: Int,
    bitmapH: Int,
    viewRect: RectF
  ): Rect {
    if (bitmapW <= 0 || bitmapH <= 0) {
      return Rect(0, 0, max(0, bitmapW - 1), max(0, bitmapH - 1))
    }
    val m = Matrix()
    if (!imageView.imageMatrix.invert(m)) {
      return defaultCenterRect9x13(bitmapW, bitmapH)
    }
    val p =
      floatArrayOf(
        viewRect.left,
        viewRect.top,
        viewRect.right,
        viewRect.top,
        viewRect.right,
        viewRect.bottom,
        viewRect.left,
        viewRect.bottom
      )
    m.mapPoints(p)
    var minX = p[0]
    var maxX = p[0]
    var minY = p[1]
    var maxY = p[1]
    for (i in 0 until 4) {
      val x = p[i * 2]
      val y = p[i * 2 + 1]
      if (x < minX) minX = x
      if (x > maxX) maxX = x
      if (y < minY) minY = y
      if (y > maxY) maxY = y
    }
    var l = floor(minX.toDouble()).toInt().coerceIn(0, bitmapW - 1)
    var t = floor(minY.toDouble()).toInt().coerceIn(0, bitmapH - 1)
    var r = max(l + 1, min((maxX + 0.5f).toInt() + 1, bitmapW))
    var b = max(t + 1, min((maxY + 0.5f).toInt() + 1, bitmapH))
    if (r <= l) r = (l + 1).coerceAtMost(bitmapW)
    if (b <= t) b = (t + 1).coerceAtMost(bitmapH)
    return Rect(l, t, r, b)
  }

  /** 位图内最大、居中的 9:13 矩形（与 [viewfinderRect9x13InView] 在规则上对应）。 */
  fun centerRect9x13InBitmap(bitmapW: Int, bitmapH: Int): Rect {
    if (bitmapW < 1 || bitmapH < 1) {
      return Rect(0, 0, min(1, max(0, bitmapW)), min(1, max(0, bitmapH)))
    }
    val ar = 9.0 / 13.0
    val w: Int
    val h: Int
    if (bitmapW / bitmapH.toDouble() >= ar) {
      h = bitmapH
      w = (h * 9.0 / 13.0).toInt().coerceIn(1, bitmapW)
    } else {
      w = bitmapW
      h = (w * 13.0 / 9.0).toInt().coerceIn(1, bitmapH)
    }
    val l = (bitmapW - w) / 2
    val t = (bitmapH - h) / 2
    return Rect(l, t, l + w, t + h)
  }

  private fun defaultCenterRect9x13(bitmapW: Int, bitmapH: Int): Rect = centerRect9x13InBitmap(bitmapW, bitmapH)

  /**
   * 9:13 竖幅取景框，宽度不超过 [boxWidthMaxPx]（如 280dp 转 px），在 view 内居中；预览区过小时等比缩小以装入 view。
   *
   * @param scaleUi 界面刻度 **0.5～1.5**；**1.5** 对应「原虚线框」基准矩形的物理边长，
   *   **0.5** 约为边长的 1/3（线性映射：实际倍数 = scaleUi / 1.5）。
   */
  fun viewfinderRect9x13InView(
    viewW: Int,
    viewH: Int,
    boxWidthMaxPx: Float,
    scaleUi: Float = 1.5f,
  ): RectF {
    if (viewW <= 0 || viewH <= 0 || boxWidthMaxPx <= 0f) {
      return RectF()
    }
    val maxWAllowed = minOf(boxWidthMaxPx, viewW.toFloat())
    val wMaxByHeight = viewH * 9f / 13f
    val w = minOf(maxWAllowed, wMaxByHeight)
    val h = w * 13f / 9f
    val ui = scaleUi.coerceIn(0.5f, 1.5f)
    val physical = ui / 1.5f
    val nw = w * physical
    val nh = h * physical
    val cx = viewW / 2f
    val cy = viewH / 2f
    val l = cx - nw * 0.5f
    val t = cy - nh * 0.5f
    return RectF(l, t, l + nw, t + nh)
  }

  /**
   * 与 [androidx.camera.view.PreviewView] 等比铺满（居中裁剪）一致：将 [view] 内矩形映射到
   * [bitmapW]×[bitmapH] 的位图子区域。
   */
  fun viewRectToBitmapRectCenterCover(
    viewW: Int,
    viewH: Int,
    bitmapW: Int,
    bitmapH: Int,
    viewRect: RectF
  ): Rect {
    if (bitmapW < 1 || bitmapH < 1) {
      return centerRect9x13InBitmap(max(1, bitmapW), max(1, bitmapH))
    }
    if (viewW < 1 || viewH < 1 || viewRect.width() <= 0f || viewRect.height() <= 0f) {
      return centerRect9x13InBitmap(bitmapW, bitmapH)
    }
    val scale = maxOf(viewW / bitmapW.toFloat(), viewH / bitmapH.toFloat())
    val tx = (viewW - bitmapW * scale) * 0.5f
    val ty = (viewH - bitmapH * scale) * 0.5f
    fun mapToBitmap(vx: Float, vy: Float): Pair<Float, Float> {
      return Pair((vx - tx) / scale, (vy - ty) / scale)
    }
    val corners =
      listOf(
        mapToBitmap(viewRect.left, viewRect.top),
        mapToBitmap(viewRect.right, viewRect.top),
        mapToBitmap(viewRect.right, viewRect.bottom),
        mapToBitmap(viewRect.left, viewRect.bottom)
      )
    var minX = corners.minOf { it.first }
    var maxX = corners.maxOf { it.first }
    var minY = corners.minOf { it.second }
    var maxY = corners.maxOf { it.second }
    var l = floor(minX.toDouble()).toInt().coerceIn(0, bitmapW - 1)
    var t = floor(minY.toDouble()).toInt().coerceIn(0, bitmapH - 1)
    var r = max(l + 1, min((maxX + 0.5f).toInt() + 1, bitmapW))
    var b = max(t + 1, min((maxY + 0.5f).toInt() + 1, bitmapH))
    if (r <= l) r = (l + 1).coerceAtMost(bitmapW)
    if (b <= t) b = (t + 1).coerceAtMost(bitmapH)
    return Rect(l, t, r, b)
  }
}

