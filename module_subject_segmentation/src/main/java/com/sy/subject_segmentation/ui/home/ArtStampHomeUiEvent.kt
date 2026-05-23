package com.sy.subject_segmentation.ui.home

/**
 * 工作台首页用户事件。Composable 通过 onEvent 上报，业务在 Activity / ViewModel 层处理。
 */
sealed interface ArtStampHomeUiEvent {
  data object TakePhoto : ArtStampHomeUiEvent
  data object UploadImage : ArtStampHomeUiEvent
  data object Matting : ArtStampHomeUiEvent
  data object Collage : ArtStampHomeUiEvent
  data object Mosaic : ArtStampHomeUiEvent
  data object NineGrid : ArtStampHomeUiEvent
  data object Crop : ArtStampHomeUiEvent
  data object OpenFavorites : ArtStampHomeUiEvent
  data object OpenSettings : ArtStampHomeUiEvent
  /** 打开「工作台-通用功能」并选中底栏 Tab（0 抠图 … 4 裁剪）。 */
  data class OpenWorkbenchGeneralAtTab(val tabIndex: Int) : ArtStampHomeUiEvent
  /** 先选图，再进入工作台并选中对应 Tab（首页五个工具入口）。 */
  data class PickImageThenOpenWorkbenchGeneralAtTab(val tabIndex: Int) : ArtStampHomeUiEvent
}
