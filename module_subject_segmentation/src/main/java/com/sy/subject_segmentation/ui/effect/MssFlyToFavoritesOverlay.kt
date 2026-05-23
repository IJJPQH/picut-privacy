package com.sy.subject_segmentation.ui.effect

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.sy.subject_segmentation.viewmodel.MssWindowRect
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 提取态：整屏暗色蒙层 + 中央抠图；弹性放大回弹后沿**直线**飞向收藏图标；滑动中缩小，终点吸入。
 *
 * [target] 为 `boundsInWindow` 的窗口坐标；本层在父 [Box] 内用本地 offset 绘制，
 * 需用 [anchorInWindow]（同一父 [Box] 的窗口矩形）做差，否则落点与右上角 icon 对不齐。
 */
@Composable
internal fun MssFlyToFavoritesOverlay(
  sticker: Bitmap,
  target: MssWindowRect?,
  /** 与飞入层、导航共用的根 [Box] 在窗口中的位置 */
  anchorInWindow: MssWindowRect?,
  onAnimationComplete: () -> Unit
) {
  if (sticker.isRecycled) {
    onAnimationComplete()
    return
  }
  val density = LocalDensity.current
  val scrimA = remember { Animatable(0f) }
  val popScale = remember { Animatable(1f) }
  val popOffsetX = remember { Animatable(0f) }
  val popOffsetY = remember { Animatable(0f) }
  val flightT = remember { Animatable(0f) }
  val sizeF = remember { Animatable(1f) }
  val absorb = remember { Animatable(1f) }

  BoxWithConstraints(Modifier.fillMaxSize().zIndex(1000f)) {
    val wPx = constraints.maxWidth.toFloat()
    val hPx = constraints.maxHeight.toFloat()
    val endC =
      if (target != null) {
        if (anchorInWindow != null) {
          Offset(
            target.centerX - anchorInWindow.left,
            target.centerY - anchorInWindow.top
          )
        } else {
          Offset(target.centerX, target.centerY)
        }
      } else {
        Offset(wPx * 0.88f, hPx * 0.1f)
      }
    val startC = Offset(wPx * 0.5f, hPx * 0.5f)
    val ar = sticker.width.toFloat() / max(1, sticker.height).toFloat()
    val baseWpx = min(wPx, hPx) * 0.4f
    val baseHpx = baseWpx / ar
    val baseW = with(density) { baseWpx.toDp() }
    val baseH = with(density) { baseHpx.toDp() }

    LaunchedEffect(sticker) {
      // 1. 蒙层渐深
      launch { scrimA.animateTo(0.55f, tween(120)) }
      
      // 2. 跃出纸面：放大并伴随轻微向上的 Z 轴错觉悬浮
      val floatUpOff = with(density) { -8.dp.toPx() }
      val popSpring = spring<Float>(dampingRatio = 0.55f, stiffness = 400f)
      launch { popOffsetY.animateTo(floatUpOff, popSpring) }
      launch { popScale.animateTo(1.3f, popSpring) }
      
      // 等待跃出动作张开
      delay(180)
      
      // 3. 激活脉冲：快速地“砰”一下缩放，代替生硬的左右抽搐
      popScale.animateTo(1.36f, tween(80, easing = FastOutLinearInEasing))
      popScale.animateTo(1.3f, tween(80, easing = FastOutLinearInEasing))
      
      // 4. 激活完毕，立刻开始飞行
      coroutineScope {
        launch { flightT.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
        launch { sizeF.animateTo(0.14f, tween(600, easing = FastOutSlowInEasing)) }
        launch { popOffsetX.animateTo(0f, tween(600, easing = FastOutSlowInEasing)) }
        launch { popOffsetY.animateTo(0f, tween(600, easing = FastOutSlowInEasing)) }
      }
      
      // 5. 飞行到达目的地后吸入
      absorb.animateTo(0.02f, tween(140, easing = FastOutLinearInEasing))
      onAnimationComplete()
    }

    val st = scrimA.value
    val t = flightT.value
    val u = 1f - t
    val c = Offset(
      u * startC.x + t * endC.x,
      u * startC.y + t * endC.y
    )
    val vScale = popScale.value * (sizeF.value * absorb.value)
    val left = c.x - baseWpx * 0.5f + popOffsetX.value
    val top = c.y - baseHpx * 0.5f + popOffsetY.value

    Box(Modifier.fillMaxSize()) {
      Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = st * 0.9f)))
      Image(
        bitmap = sticker.asImageBitmap(),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier =
          Modifier
            .offset { IntOffset(left.toInt(), top.toInt()) }
            .size(baseW, baseH)
            .graphicsLayer {
              transformOrigin = TransformOrigin(0.5f, 0.5f)
              scaleX = vScale
              scaleY = vScale
              alpha = 1f
            }
      )
    }
  }
}
