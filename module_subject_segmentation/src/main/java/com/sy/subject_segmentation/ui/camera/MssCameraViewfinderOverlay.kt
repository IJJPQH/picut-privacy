package com.sy.subject_segmentation.ui.camera

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.sy.subject_segmentation.segmentation.ViewImageMapper
import kotlin.math.max

/**
 * 与 [com.sy.subject_segmentation.widget.ViewfinderView] 同规则的 9:13 虚线取景框，叠在相机预览上；颜色由 [outlineColor] 与抠图「边框颜色」一致。
 */
@Composable
internal fun MssCameraViewfinderOverlay(
  modifier: Modifier = Modifier,
  viewfinderFrameScale: Float = 1.5f,
  outlineColor: Color = Color(0xFFFFDC3C),
) {
  val density = LocalDensity.current
  val viewfinderWidthPx: Float
  with(density) {
    viewfinderWidthPx = 280.dp.toPx()
  }
  Canvas(modifier) {
    val viewW = size.width.toInt()
    val viewH = size.height.toInt()
    if (viewW <= 0 || viewH <= 0) {
      return@Canvas
    }
    val r =
      ViewImageMapper.viewfinderRect9x13InView(
        viewW,
        viewH,
        viewfinderWidthPx,
        viewfinderFrameScale,
      )
    if (r.width() <= 0f || r.height() <= 0f) {
      return@Canvas
    }
    val stroke = max(3f, minOf(size.width, size.height) * 0.0045f)
    val dash = max(8f, minOf(size.width, size.height) * 0.025f)
    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash * 0.55f), 0f)
    val roundR = max(10f, minOf(r.width(), r.height()) * 0.1f)
    drawRoundRect(
      color = outlineColor,
      topLeft = Offset(r.left, r.top),
      size = Size(r.width(), r.height()),
      cornerRadius = CornerRadius(roundR, roundR),
      style = Stroke(width = stroke, pathEffect = pathEffect),
    )
  }
}
