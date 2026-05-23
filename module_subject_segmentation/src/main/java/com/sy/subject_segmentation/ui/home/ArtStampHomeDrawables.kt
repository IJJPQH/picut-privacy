package com.sy.subject_segmentation.ui.home

import androidx.annotation.DrawableRes
import com.sy.subject_segmentation.R

/**
 * 首页图标入口：设计稿已指定的资源在 [Specified]；可替换的占位图在 [Placeholder]。
 * 后续只改 [Placeholder] 中 id 或替换同名 xml 即可换图，无需全文件搜索。
 */
object ArtStampHomeDrawables {
  object Specified {
    @DrawableRes val settings: Int = R.drawable.module_subject_segmentation_setting
    @DrawableRes val projectsOrGallery: Int = R.drawable.module_subject_segmentation_zpj
    @DrawableRes val camera: Int = R.drawable.module_subject_segmentation_pz
  }

  object Placeholder {
    @DrawableRes val centerAddImage: Int = R.drawable.mss_ui_placeholder_add_image
    @DrawableRes val tutorialPlay: Int = R.drawable.mss_ui_placeholder_play_tutorial
    @DrawableRes val bottomFramingTool: Int = R.drawable.mss_ui_placeholder_dashed_frame
    @DrawableRes val selectPhotoLeadingIcon: Int = R.drawable.mss_ui_placeholder_photo_stack
    @DrawableRes val editorBack: Int = R.drawable.mss_ui_ic_back
  }
}
