package com.sy.subject_segmentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** 我的收藏入口：有未读时显示红点（进入收藏页清零）。 */
@Composable
internal fun MssFavoritesUnreadBadge(
  count: Int,
  modifier: Modifier = Modifier,
) {
  if (count <= 0) {
    return
  }
  Box(
    modifier
      .offset(x = 2.dp, y = (-2).dp)
      .size(8.dp)
      .background(Color(0xFFE53935), CircleShape)
  )
}
