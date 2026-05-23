package com.sy.subject_segmentation.data

import androidx.compose.runtime.Immutable

/** 抠图取景框与贴纸描边参数（相机 / 编辑共用，可持久化）。 */
@Immutable
data class MssMattingSettings(
  /** 取景框界面刻度 0.5～1.5；1.5 对应「原虚线框」基准尺寸（见 [ViewImageMapper.viewfinderRect9x13InView]）。 */
  val frameScale: Float = 1.5f,
  /** 识别后描边颜色，ARGB，含不透明 Alpha。 */
  val outlineColorArgb: Int = DEFAULT_OUTLINE_COLOR_ARGB,
  /** 设置界面滑块 0～40；实际贴图描边见 [Companion.effectiveOutlineWidthRenderPx]。 */
  val outlineWidthPx: Int = DEFAULT_OUTLINE_WIDTH_PX,
) {
  companion object {
    const val FRAME_SCALE_MIN = 0.5f
    const val FRAME_SCALE_MAX = 1.5f
    const val OUTLINE_WIDTH_MAX = 40
    const val DEFAULT_OUTLINE_COLOR_ARGB = 0xFFFFFFFF.toInt()
    const val DEFAULT_OUTLINE_WIDTH_PX = 4

    fun clamped(
      frameScale: Float = 1.5f,
      outlineColorArgb: Int = DEFAULT_OUTLINE_COLOR_ARGB,
      outlineWidthPx: Int = DEFAULT_OUTLINE_WIDTH_PX,
    ): MssMattingSettings =
      MssMattingSettings(
        frameScale = frameScale.coerceIn(FRAME_SCALE_MIN, FRAME_SCALE_MAX),
        outlineColorArgb = outlineColorArgb or 0xFF000000.toInt(),
        outlineWidthPx = outlineWidthPx.coerceIn(0, OUTLINE_WIDTH_MAX),
      )

    /** 贴图描边生效宽度（像素）；与设置中的 [outlineWidthPx]（0～40）对应关系为 ÷2，可为半像素步进。 */
    fun effectiveOutlineWidthRenderPx(outlineWidthPx: Int): Float =
      outlineWidthPx.coerceIn(0, OUTLINE_WIDTH_MAX) / 2f
  }
}
