package com.sy.subject_segmentation.ui.workbench

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sy.subject_segmentation.R
import kotlin.math.max
import kotlin.math.roundToInt

private val SheetTopRadius = 20.dp

/**
 * 工作台抠图底部浮层：全宽贴底，下滑收起。[peekHeight]=0 时完全滑出屏幕；吸附收起后触发 [onFullyCollapsed]，
 * 由父级移除；再通过底栏抠图 Tab（index 0）重新进入。
 * 置于 [androidx.compose.foundation.layout.BoxScope] 时：`align(BottomCenter)` + `fillMaxWidth()`。
 */
@Composable
internal fun WorkbenchMattingBottomSheet(
  modifier: Modifier = Modifier,
  peekHeight: Dp = 0.dp,
  /** 底部额外留白（如曾用于底栏占位）；当前为 0。 */
  bottomContentReserve: Dp = 0.dp,
  /** 完全收起时回调（父级可置为不可见，点击抠图 Tab 再展示） */
  onFullyCollapsed: () -> Unit = {},
  content: @Composable ColumnScope.() -> Unit,
) {
  val density = LocalDensity.current
  val peekPx = remember(peekHeight, density) { with(density) { peekHeight.toPx() } }
  var fullHeightPx by remember { mutableFloatStateOf(0f) }
  var offsetY by remember { mutableFloatStateOf(0f) }
  val maxOffsetPx by remember {
    derivedStateOf { max(0f, fullHeightPx - peekPx) }
  }
  val collapsedCallback = rememberUpdatedState(onFullyCollapsed)

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .onSizeChanged { fullHeightPx = it.height.toFloat() }
        .offset {
          IntOffset(0, offsetY.roundToInt())
        },
    shape = RoundedCornerShape(topStart = SheetTopRadius, topEnd = SheetTopRadius),
    color = colorResource(R.color.mss_favorites_card),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(bottom = bottomContentReserve),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .heightIn(min = 18.dp)
            .pointerInput(maxOffsetPx) {
              detectVerticalDragGestures(
                onVerticalDrag = { _, dragAmount ->
                  val maxO = maxOffsetPx
                  offsetY = (offsetY + dragAmount).coerceIn(0f, maxO)
                },
                onDragEnd = {
                  val maxO = maxOffsetPx
                  if (maxO <= 0f) return@detectVerticalDragGestures
                  val mid = maxO / 2f
                  val target =
                    when {
                      offsetY > mid -> maxO
                      else -> 0f
                    }
                  offsetY = target
                  if (target >= maxO - 0.5f) {
                    collapsedCallback.value()
                  }
                },
              )
            }
            .padding(top = 2.dp, bottom = 2.dp),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier
              .width(36.dp)
              .height(4.dp)
              .background(
                colorResource(R.color.mss_editor_subtitle).copy(alpha = 0.38f),
                RoundedCornerShape(2.dp),
              ),
        )
      }
      content()
    }
  }
}
