package com.sy.subject_segmentation.viewmodel

import androidx.compose.runtime.Immutable
import com.sy.subject_segmentation.data.MssMattingSettings
import com.sy.subject_segmentation.matting.MssMattingMould
import com.sy.subject_segmentation.data.MssModelPrecision
import com.sy.subject_segmentation.ui.navigation.MssAppRoute

@Immutable
internal data class MssUiState(
  /**
   * 导航栈，末项为当前屏。支持从编辑/相机/设置等进入收藏后再系统返回回到上一屏。
   */
  val backStack: List<MssAppRoute> = listOf(MssAppRoute.Home),
  val modelPrecision: MssModelPrecision = MssModelPrecision.Low,
  val recognizeEnabled: Boolean = false,
  /** 收藏模具标识，与 [com.sy.subject_segmentation.ui.favorites.mssClipShapeForMould] 等一致 */
  val selectedMould: String = MssMattingMould.SMART,
  /** 识别/保存/飞入动效进行中，置底按钮为「正在生成…」+ 无 Toast */
  val recognizeBusy: Boolean = false,
  val matting: MssMattingSettings = MssMattingSettings(),
  val mattingSheetVisible: Boolean = false,
  /** 「工作台-通用功能」底部 Tab：0 抠图 … 4 裁剪；仅在该路由下展示。 */
  val workbenchToolTabIndex: Int = 0,
) {
  val route: MssAppRoute get() = backStack.last()
}
