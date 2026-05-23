package com.sy.subject_segmentation.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.data.MssMattingSettings
import com.sy.subject_segmentation.matting.MssViewfinderShape
import com.sy.subject_segmentation.segmentation.MssMaskPaths
import com.sy.subject_segmentation.segmentation.ViewImageMapper
import kotlin.math.max
import kotlin.math.min

/**
 * 屏内 **9:13** 区域上的取景轮廓（`mss_viewfinder_width`）；智能与其它模板多为虚线，**邮票为实线**。
 * 形状模板下在轮廓**外侧**叠加半透明压暗，与抠图导出路径同源于 [MssMaskPaths]。
 */
class ViewfinderView @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null
) : View(context, attrs) {
  private val viewfinderWidthPx: Float =
    context.resources.getDimension(R.dimen.mss_viewfinder_width)

  private val stampContentInsetPx: Float =
    context.resources.getDimension(R.dimen.mss_stamp_content_inset)

  /**
   * 界面刻度 0.5～1.5；**1.5** 与 [ViewImageMapper.viewfinderRect9x13InView] 中基准框物理尺寸一致。
   */
  var frameScale: Float = 1.5f
    set(value) {
      val v = value.coerceIn(0.5f, 1.5f)
      if (field == v) return
      field = v
      invalidate()
    }

  /** 当前套用的虚线轮廓（与抠图导出形状一致）。 */
  var maskShape: MssViewfinderShape = MssViewfinderShape.SmartRect
    set(value) {
      if (field == value) return
      field = value
      invalidate()
    }

  private val paint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      color = MssMattingSettings.DEFAULT_OUTLINE_COLOR_ARGB
    }

  /**
   * 与 [MssMattingSettingsSheet] / [MssMattingSettings.outlineColorArgb] 一致；实线（邮票）与虚线模板共用。
   */
  var outlineColorArgb: Int = MssMattingSettings.DEFAULT_OUTLINE_COLOR_ARGB
    set(value) {
      if (field == value) return
      field = value
      paint.color = value
      invalidate()
    }

  var drawOutsideDimming: Boolean = true
    set(value) {
      if (field == value) return
      field = value
      invalidate()
    }

  /**
   * 取景框矩形在视图坐标内的垂直平移（像素，**负值整体上移**）。
   * 编辑页默认 0；相机页与成片映射需与 [MssSegmentationPipeline.segmentCamera9x13ViewfinderToSticker] 使用相同偏移。
   */
  var mappingVerticalOffsetPx: Float = 0f
    set(value) {
      if (field == value) return
      field = value
      invalidate()
    }

  init {
    setWillNotDraw(false)
  }

  /** 形状区外压暗（智能模式不绘）；#000000 65% 不透明度（约 alpha 166/255）。 */
  private val outsideDimPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.argb(166, 0, 0, 0)
    }

  private val clipPathBuffer = Path()
  private val holePathBuffer = Path()
  override fun onDraw(canvas: Canvas) {
    super.onDraw(canvas)
    if (width <= 0 || height <= 0) return
    val r = getViewRectForMapping()
    if (r.width() <= 0 || r.height() <= 0) return
    if (drawOutsideDimming) {
      drawShapeOutsideDimming(canvas, r)
    }
    val stroke = max(3f, min(width, height) * 0.0045f)
    paint.strokeWidth = stroke
    val dash = max(8f, min(width, height) * 0.025f)
    paint.pathEffect =
      if (maskShape == MssViewfinderShape.Stamp) {
        null
      } else {
        DashPathEffect(floatArrayOf(dash, dash * 0.55f), 0f)
      }
    when (maskShape) {
      MssViewfinderShape.SmartRect -> {
        val radius = max(10f, min(r.width(), r.height()) * 0.1f)
        canvas.drawRoundRect(r, radius, radius, paint)
      }
      else -> {
        val path = MssMaskPaths.pathForShape(maskShape, r)
        canvas.drawPath(path, paint)
      }
    }
  }

  /** 仅在非智能形状时压暗取景框外区域，洞与虚线共用 [MssMaskPaths.pathForShape]。 */
  private fun drawShapeOutsideDimming(canvas: Canvas, r: RectF) {
    if (maskShape == MssViewfinderShape.SmartRect) return
    holePathBuffer.reset()
    holePathBuffer.addPath(MssMaskPaths.pathForShape(maskShape, r))
    clipPathBuffer.reset()
    clipPathBuffer.addRect(
      -2f,
      -2f,
      width.toFloat() + 2f,
      height.toFloat() + 2f,
      Path.Direction.CW,
    )
    clipPathBuffer.op(holePathBuffer, Path.Op.DIFFERENCE)
    canvas.drawPath(clipPathBuffer, outsideDimPaint)
  }

  fun getViewRectForMapping(): RectF {
    val baseR = ViewImageMapper.viewfinderRect9x13InView(
      width,
      height,
      viewfinderWidthPx,
      frameScale,
    )
    val r =
      if (maskShape == MssViewfinderShape.Stamp) {
        val cropW = baseR.width()
        val cropH = cropW * (300f / 240f)
        val cx = baseR.centerX()
        val cy = baseR.centerY()
        RectF(cx - cropW / 2f, cy - cropH / 2f, cx + cropW / 2f, cy + cropH / 2f)
      } else {
        baseR
      }
    if (mappingVerticalOffsetPx != 0f) {
      r.offset(0f, mappingVerticalOffsetPx)
    }
    return r
  }

  /**
   * 抠图推理前轻量「呼吸」缩放（约 1.0 → 1.05 → 1.0），缓解模型加载/推理体感延迟。
   */
  fun playBreathPulse() {
    post {
      if (width <= 0 || height <= 0) return@post
      pivotX = width / 2f
      pivotY = height / 2f
      animate().cancel()
      scaleX = 1f
      scaleY = 1f
      animate()
        .scaleX(PULSE_SCALE_END)
        .scaleY(PULSE_SCALE_END)
        .setDuration(120)
        .withEndAction {
          animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(180)
            .start()
        }
        .start()
    }
  }

  private companion object {
    private const val PULSE_SCALE_END = 1.05f
  }
}
