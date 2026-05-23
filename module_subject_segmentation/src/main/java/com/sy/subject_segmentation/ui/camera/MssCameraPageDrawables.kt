package com.sy.subject_segmentation.ui.camera

import androidx.annotation.DrawableRes
import com.sy.subject_segmentation.R

/**
 * 相机功能页资源：与首页类似，设计指定图在 [Specified]，可替换项在 [Placeholder]。
 */
internal object MssCameraPageDrawables {
  object Specified {
    @DrawableRes val settings: Int = R.drawable.module_subject_segmentation_setting
    @DrawableRes val gallery: Int = R.drawable.module_subject_segmentation_zpj
    @DrawableRes val shutter: Int = R.drawable.module_subject_segmentation_pz
  }

  object Placeholder {
    @DrawableRes val close: Int = R.drawable.mss_ui_ic_close
    @DrawableRes val toolWand: Int = R.drawable.mss_cam_tool_wand
    @DrawableRes val toolDashRect: Int = R.drawable.mss_cam_tool_dash_rect
    @DrawableRes val toolDashSquare: Int = R.drawable.mss_cam_tool_dash_square
    @DrawableRes val toolHeart: Int = R.drawable.mss_cam_tool_heart
    @DrawableRes val toolStar: Int = R.drawable.mss_cam_tool_star
    @DrawableRes val punchButtonIcon: Int = R.drawable.mss_ui_ic_scissors
  }
}
