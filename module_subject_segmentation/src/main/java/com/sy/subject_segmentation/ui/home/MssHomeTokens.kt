package com.sy.subject_segmentation.ui.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 工作台首页 / 占位页共用的视觉常量。集中管理，避免硬编码颜色/尺寸散落到各 Composable。
 *
 * 注意：mipmap 切图在 `Image` 上禁止写死 `34.dp`、`128×62.dp` 等显示尺寸，应使用 `Modifier.wrapContentSize()` 等依赖 intrinsic 的修饰符。
 */
internal object MssHomeTokens {
  val BackgroundColor: Color = Color(0xFFFAFAF9)
  val TextPrimary: Color = Color(0xFF333333)
  val TextSecondary: Color = Color(0xFF888888)

  val ScreenPaddingTop = 46.dp
  val ScreenPaddingBottom = 45.dp
  val ScreenPaddingHorizontal = 23.dp

  val MinTouchTarget = 28.dp

  val ShowcaseTopSpacing = 35.dp
  val ActionRowTopSpacing = 39.dp
  val ToolsRowTopSpacing = 26.dp

  val ActionGapHalf = 8.dp

  val ToolLabelTopSpacing = 9.dp
  val ToolLabelFontSize = 13.sp

  val SectionBodyFontSize = 14.sp
  val PrimaryButtonContainer: Color = Color(0xFF333333)
  val PrimaryButtonContent: Color = Color.White

  /** 通用功能页：顶栏/中部圆钮浅灰描边（对齐蓝湖）。 */
  val GeneralCircleOutline: Color = Color(0xFFD0D0CB)
}
