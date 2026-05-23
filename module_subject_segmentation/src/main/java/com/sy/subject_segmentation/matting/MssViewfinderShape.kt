package com.sy.subject_segmentation.matting

/** 取景框轮廓样式（与 [MssMattingMould] id 对应；智能仍为圆角矩形；邮票在 [ViewfinderView] 中绘实线）。 */
enum class MssViewfinderShape {
  SmartRect,
  Stamp,
  Heart,
  Star,
  Circle,
  Flower,
  Clover,
  Polygon,
}

internal fun mattingIdToViewfinderShape(id: String): MssViewfinderShape =
  when (id) {
    MssMattingMould.STAMP -> MssViewfinderShape.Stamp
    MssMattingMould.HEART -> MssViewfinderShape.Heart
    MssMattingMould.STAR -> MssViewfinderShape.Star
    MssMattingMould.CIRCLE -> MssViewfinderShape.Circle
    MssMattingMould.FLOWER -> MssViewfinderShape.Flower
    MssMattingMould.CLOVER -> MssViewfinderShape.Clover
    MssMattingMould.POLYGON -> MssViewfinderShape.Polygon
    else -> MssViewfinderShape.SmartRect
  }
