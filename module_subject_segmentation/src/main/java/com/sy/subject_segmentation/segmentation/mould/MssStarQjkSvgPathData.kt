package com.sy.subject_segmentation.segmentation.mould

/**
 * qk_wjx.svg polygon#path-1 转为 path `d`。
 * **viewBox 宽须 ≥ 路径最大 x**：`d` 中右尖为 `292.658477`，原先写 `289` 会在 [MssMaskPaths] 的 `setRectToRect` 下把右尖画到取景框外被裁缺。
 */
internal object MssStarQjkSvgPathData {
  const val VIEWBOX_WIDTH: Float = 292.658477f
  const val VIEWBOX_HEIGHT: Float = 278f
  const val SVG_PATH_D: String = """M150.0,225.0L61.8322122,271.352549L78.6707613,173.176275L7.34152256,103.647451L105.916106,89.3237254L150.0,0.0L194.083894,89.3237254L292.658477,103.647451L221.329239,173.176275L238.167788,271.352549Z"""
}
