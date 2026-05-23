package com.sy.subject_segmentation.widget

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.widget.AppCompatImageView
import kotlin.math.min

/**
 * 无 PhotoView 的边界约束：可任意平移、双指在焦点处缩放，缩放范围大（可缩到很小）。
 * 双指缩放失败（超出范围）时保持上一有效矩阵；单指拖动不限于「贴边」。
 */
class FreePanZoomImageView @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {

  private val base = Matrix()
  private val user = Matrix()
  private val displayM = Matrix()
  private var onMatrixChange: (() -> Unit)? = null

  /** 下一次 [updateBaseMatrix] 成功计算 base 后立刻套用的 [user]，避免先 fit 再 post 恢复造成闪烁。 */
  private var pendingUserTransform: FloatArray? = null

  private val scaleDetector: ScaleGestureDetector
  private val panDetector: GestureDetector

  init {
    super.setScaleType(ScaleType.MATRIX)
    scaleDetector =
      ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
          override fun onScale(detector: ScaleGestureDetector): Boolean {
            val backup = Matrix(user)
            user.postScale(detector.scaleFactor, detector.scaleFactor, detector.focusX, detector.focusY)
            if (!isUserMatrixValid()) {
              user.set(backup)
            }
            applyMatrix()
            return true
          }
        }
      )
    panDetector =
      GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
          override fun onScroll(
            e1: MotionEvent?,
            e2: MotionEvent,
            distanceX: Float,
            distanceY: Float
          ): Boolean {
            if (e2.pointerCount > 1) {
              return false
            }
            user.postTranslate(-distanceX, -distanceY)
            applyMatrix()
            return true
          }

          override fun onDoubleTap(e: MotionEvent): Boolean {
            user.reset()
            applyMatrix()
            return true
          }
        }
      )
  }

  fun setOnMatrixChangeListener(l: (() -> Unit)?) {
    onMatrixChange = l
  }

  /** 重新居中 fit，并清掉手势变换（新图时由 [setImageDrawable] 自动调用） */
  fun resetTransform() {
    pendingUserTransform = null
    user.reset()
    updateBaseMatrix()
  }

  @SuppressLint("ClickableViewAccessibility")
  override fun onTouchEvent(event: MotionEvent): Boolean {
    // 两者都喂全量事件：双指缩放 + 单指拖动/双击；onScroll 内会拒绝多指
    panDetector.onTouchEvent(event)
    scaleDetector.onTouchEvent(event)
    when (event.actionMasked) {
      MotionEvent.ACTION_DOWN -> parent?.requestDisallowInterceptTouchEvent(true)
      MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
        parent?.requestDisallowInterceptTouchEvent(false)
    }
    return true
  }

  override fun setImageDrawable(drawable: Drawable?) {
    super.setImageDrawable(drawable)
    if (drawable == null) {
      pendingUserTransform = null
    }
    user.reset()
    post {
      if (width > 0 && height > 0) {
        updateBaseMatrix()
      }
    }
  }

  override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
    super.onSizeChanged(w, h, oldw, oldh)
    if (w > 0 && h > 0 && drawable != null) {
      val hadRealSize = oldw > 0 && oldh > 0
      if (hadRealSize && (w != oldw || h != oldh)) {
        user.reset()
      }
      updateBaseMatrix()
    }
  }

  private fun updateBaseMatrix() {
    val d = drawable ?: return
    val iw = d.intrinsicWidth
    val ih = d.intrinsicHeight
    if (iw <= 0 || ih <= 0) {
      return
    }
    val w = (width - paddingLeft - paddingRight).toFloat()
    val h = (height - paddingTop - paddingBottom).toFloat()
    if (w <= 0f || h <= 0f) {
      return
    }
    val s = min(w / iw, h / ih)
    base.reset()
    base.postScale(s, s)
    val left = (w - iw * s) / 2f
    val top = (h - ih * s) / 2f
    base.postTranslate(paddingLeft + left, paddingTop + top)

    val pending = pendingUserTransform
    if (pending != null) {
      pendingUserTransform = null
      if (pending.size == 9) {
        user.reset()
        user.setValues(pending)
        if (!isUserMatrixValid()) {
          user.reset()
        }
      }
    }

    applyMatrix()
  }

  private fun getCombinedMatrix(): Matrix {
    val c = Matrix(base)
    c.postConcat(user)
    return c
  }

  private fun isUserMatrixValid(): Boolean {
    val d = drawable ?: return true
    val iw = d.intrinsicWidth
    val ih = d.intrinsicHeight
    if (iw <= 0 || ih <= 0 || width <= 0) {
      return true
    }
    val c = getCombinedMatrix()
    val r = RectF(0f, 0f, iw.toFloat(), ih.toFloat())
    c.mapRect(r)
    val vw = width.toFloat()
    val w = r.width()
    if (w.isNaN() || w <= 0f) {
      return false
    }
    // 可缩到约 2% 视宽；最大约 50 倍视宽
    return w in (vw * 0.02f)..(vw * 50f)
  }

  private fun applyMatrix() {
    displayM.set(base)
    displayM.postConcat(user)
    setImageMatrix(displayM)
    onMatrixChange?.invoke()
    invalidate()
  }

  /** 拷贝当前手势矩阵（[user]），用于离开页面时暂存。 */
  fun getUserTransformSnapshot(): FloatArray {
    val v = FloatArray(9)
    user.getValues(v)
    return v
  }

  /**
   * 在随后 [setImageBitmap]/[setImageDrawable] 触发 [updateBaseMatrix] 时同步套用，避免一帧 fit 再跳变。
   * 传 null 可取消尚未消费的待应用矩阵。
   */
  fun setPendingUserTransformAfterNextBase(values: FloatArray?) {
    pendingUserTransform = values?.copyOf()
  }

  /**
   * 在 [updateBaseMatrix] 已生效后调用（视图已 layout、宽高有效）。
   * 若超出合法缩放范围则回退为 identity。
   */
  fun applyPersistedUserMatrix(values: FloatArray) {
    pendingUserTransform = null
    if (values.size != 9) {
      return
    }
    user.setValues(values)
    if (!isUserMatrixValid()) {
      user.reset()
    }
    applyMatrix()
  }
}
