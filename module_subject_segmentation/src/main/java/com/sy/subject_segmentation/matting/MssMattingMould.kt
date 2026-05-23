package com.sy.subject_segmentation.matting

/**
 * 抠图模板：界面状态使用短 id（与蓝湖切图后缀一致）；写入收藏的 [模具] 字段为中文业务名。
 * 需求：模型侧识别类型恒为 [MODEL_TAG]（与仓库默认一致）。
 */
internal object MssMattingMould {
  const val MODEL_TAG: String = "SmartCutout"

  const val SMART: String = "zn"
  const val STAMP: String = "yp"
  const val HEART: String = "ax"
  const val STAR: String = "wjx"
  const val CIRCLE: String = "yx"
  const val FLOWER: String = "hd"
  const val CLOVER: String = "syc"
  const val POLYGON: String = "dbx"

  val orderedIds: List<String> =
    listOf(SMART, STAMP, HEART, STAR, CIRCLE, FLOWER, CLOVER, POLYGON)

  fun isSmart(id: String): Boolean = id == SMART

  /** 收藏库展示的模具文案 */
  fun favoritesMouldStoredName(id: String): String =
    when (id) {
      SMART -> "智能"
      STAMP -> "邮票"
      HEART -> "爱心"
      STAR -> "五角星"
      CIRCLE -> "圆形"
      FLOWER -> "花朵"
      CLOVER -> "四叶草"
      POLYGON -> "多边形"
      else -> id.ifBlank { MODEL_TAG }
    }

  /** 通用「保存当前编辑」落到收藏的模具标识 */
  const val EXPORT_EDIT_MOULD: String = "图片编辑"
}
