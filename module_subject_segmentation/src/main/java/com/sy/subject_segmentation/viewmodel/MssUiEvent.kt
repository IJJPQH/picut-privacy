package com.sy.subject_segmentation.viewmodel

internal sealed interface MssUiEvent {
  /** 回到首页并关闭识别；清空导航栈。 */
  data object NavigateHome : MssUiEvent
  data object NavigateSettings : MssUiEvent
  data object NavigateEditor : MssUiEvent
  data object NavigateCamera : MssUiEvent
  data object NavigateFavorites : MssUiEvent
  data object NavigateCollage : MssUiEvent
  data object NavigateMosaic : MssUiEvent
  data object NavigateNineGrid : MssUiEvent
  data object NavigateCrop : MssUiEvent
  /** 打开或停留在「工作台-通用功能」，并切换到指定底栏 Tab。 */
  data class NavigateWorkbenchGeneral(val tabIndex: Int) : MssUiEvent
  /** 已在通用功能页时切换底栏 Tab。 */
  data class SelectWorkbenchToolTab(val index: Int) : MssUiEvent
  /** 弹出当前屏，回到栈内上一屏（收藏/设置/关相机等）。栈仅一项时不变。 */
  data object PopBackStack : MssUiEvent
  data class SetRecognizeEnabled(val enabled: Boolean) : MssUiEvent
  data class SetSelectedMould(val mould: String) : MssUiEvent
  data class SetRecognizeBusy(val busy: Boolean) : MssUiEvent
}
