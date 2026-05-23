package com.sy.subject_segmentation.viewmodel

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface MssModelDownloadUi {
  data object Hidden : MssModelDownloadUi

  /** [progress] in 0..1，或负数表示总大小未知（线性条用不确定样式） */
  data class Visible(val progress: Float, val message: String) : MssModelDownloadUi
}
