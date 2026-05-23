package com.sy.subject_segmentation.ui.home

import androidx.compose.runtime.Immutable

/**
 * 工作台首页 UI 状态。
 *
 * 工作台首页本身没有动态数据加载，只有从 ViewModel 注入的「收藏未读数」需要展示。
 * 单独定义状态类型，便于后续扩展（如运营 Banner、入口红点等）而不破坏 Composable 签名。
 */
@Immutable
data class ArtStampHomeUiState(
  val favoritesUnreadCount: Int = 0,
)
