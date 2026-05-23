package com.sy.subject_segmentation.ui.favorites

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.sy.subject_segmentation.matting.MssMattingMould
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** 与业务 [mould] 字段对应的展示名与裁切形状。 */
internal fun mssMouldDisplayName(mould: String): String {
  return when {
    mould == MssMattingMould.MODEL_TAG -> MssMattingMould.MODEL_TAG
    mould == "u2netp" -> "智能"
    mould == MssMattingMould.SMART ||
      mould == "智能" -> "智能"
    mould == MssMattingMould.STAMP || mould == "邮票" -> "邮票"
    mould == MssMattingMould.HEART || mould == "爱心" -> "爱心"
    mould == MssMattingMould.STAR || mould == "五角星" -> "五角星"
    mould == MssMattingMould.CIRCLE || mould == "圆形" -> "圆形"
    mould == MssMattingMould.FLOWER || mould == "花朵" -> "花朵"
    mould == MssMattingMould.CLOVER || mould == "四叶草" -> "四叶草"
    mould == MssMattingMould.POLYGON || mould == "多边形" -> "多边形"
    mould == MssMattingMould.EXPORT_EDIT_MOULD || mould == "图片编辑" -> "图片编辑"
    mould.contains("八角", ignoreCase = true) || mould.equals("octagon", ignoreCase = true) ->
      "八角"
    else -> mould.ifBlank { "—" }
  }
}

internal fun mssClipShapeForMould(mould: String): Shape {
  return when {
    mould == "圆形" || mould == MssMattingMould.CIRCLE ->
      CircleShape
    mould.contains("八角", ignoreCase = true) || mould.equals("octagon", ignoreCase = true) ->
      MssRegularOctagonShape
    mould == "邮票" || mould == MssMattingMould.STAMP ->
      androidx.compose.ui.graphics.RectangleShape
    else ->
      RoundedCornerShape(12.dp)
  }
}

/**
 * 正八边形（平边朝上），与常见「八角章」裁切类似。
 */
private object MssRegularOctagonShape : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density
  ): Outline {
    val path = mssBuildOctagonPath(size)
    return Outline.Generic(path)
  }
}

internal fun mssBuildOctagonPath(size: Size): Path {
  val w = size.width
  val h = size.height
  val cx = w / 2f
  val cy = h / 2f
  val r = min(w, h) / 2f * 0.96f
  val path = Path()
  for (i in 0 until 8) {
    val angle = Math.PI / 8.0 + i * Math.PI / 4.0
    val x = (cx + r * cos(angle)).toFloat()
    val y = (cy + r * sin(angle)).toFloat()
    if (i == 0) {
      path.moveTo(x, y)
    } else {
      path.lineTo(x, y)
    }
  }
  path.close()
  return path
}
