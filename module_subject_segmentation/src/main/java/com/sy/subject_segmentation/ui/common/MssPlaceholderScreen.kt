package com.sy.subject_segmentation.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sy.subject_segmentation.R

private val PlaceholderBackground = Color(0xFFFAFAF9)
private val PlaceholderTitleColor = Color(0xFF333333)
private val PlaceholderHintColor = Color(0xFF666666)

/**
 * 未实现 / 开发中的功能占位页面。提供：
 * - 顶部返回按钮（满足 48dp 最小触控目标，含 [Role.Button] 语义）
 * - 居中文案，提示用户该功能开发中
 *
 * 用于 拼图 / 马赛克 / 九宫格 / 裁剪 等暂未实现的入口，统一占位样式。
 */
@Composable
fun MssPlaceholderScreen(
  title: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PlaceholderBackground)
      .padding(WindowInsets.statusBars.asPaddingValues()),
  ) {
    PlaceholderTopBar(title = title, onBack = onBack)
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = stringResource(id = R.string.mss_placeholder_coming_soon_fmt, title),
        color = PlaceholderHintColor,
        fontSize = 15.sp,
      )
    }
  }
}

@Composable
private fun PlaceholderTopBar(
  title: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(56.dp)
      .padding(horizontal = 4.dp),
  ) {
    Box(
      modifier = Modifier
        .align(Alignment.CenterStart)
        .defaultMinSize(48.dp, 48.dp)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          role = Role.Button,
          onClick = onBack,
        ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = stringResource(id = R.string.mss_placeholder_back),
        tint = PlaceholderTitleColor,
        modifier = Modifier.size(24.dp),
      )
    }
    Text(
      text = title,
      color = PlaceholderTitleColor,
      fontSize = 17.sp,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.align(Alignment.Center),
    )
  }
}
