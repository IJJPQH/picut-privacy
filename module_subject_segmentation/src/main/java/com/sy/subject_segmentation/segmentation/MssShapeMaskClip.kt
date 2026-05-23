package com.sy.subject_segmentation.segmentation

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.sy.subject_segmentation.matting.MssViewfinderShape

/**
 * 按比例计算内缩量：预选框缩小时，白边按等比例缩小，保持视觉占比一致。
 */

/**
 * 裁切路径向中心微量收缩，消掉 clip + 底层白填充与位图交界处常见的亚像素白条/半透明晕边。
 */
private fun insetClipPathTowardCenter(src: Path, insetPx: Float): Path {
  if (insetPx <= 0f) {
    return Path(src)
  }
  val b = RectF()
  val p = Path(src)
  p.computeBounds(b, true)
  if (b.width() <= 2f * insetPx || b.height() <= 2f * insetPx || b.width() <= 0f || b.height() <= 0f) {
    return src
  }
  val cx = b.centerX()
  val cy = b.centerY()
  val sx = (b.width() - 2f * insetPx) / b.width()
  val sy = (b.height() - 2f * insetPx) / b.height()
  val m = Matrix()
  m.postTranslate(-cx, -cy)
  m.postScale(sx, sy)
  m.postTranslate(cx, cy)
  p.transform(m)
  return p
}

/** 0：裁切几何与预览一致；正值使裁切轮廓略小于预览，减轻抗锯齿边缘的半透明晕边。 */
private const val SHAPE_CLIP_FRINGE_INSET_PX = 0.5f

/** 与 dimens.xml 中 mss_stamp_content_inset / mss_viewfinder_width 一致（导出 ROI 按比例换算像素边距）。 */
private const val STAMP_WHITE_MARGIN_OVER_VIEWFINDER_WIDTH = 8f / 280f

/**
 * @param whiteMatteOutsideShape 若为 true（如邮票）：整幅 ROI 先铺不透明白底，再在路径内叠原图，**齿孔外侧至 ROI 边**亦为白；
 *   若为 false：仅路径**内部**先有白底，路径外保持透明。
 */
internal fun clipBitmapWithPath(
  source: Bitmap,
  path: Path,
  whiteMatteOutsideShape: Boolean = false,
): Bitmap? {
  if (source.isRecycled) {
    return null
  }
  val w = source.width
  val h = source.height
  if (w < 1 || h < 1) {
    return null
  }
  val clipShape = insetClipPathTowardCenter(path, SHAPE_CLIP_FRINGE_INSET_PX)
  
  val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
  val canvas = Canvas(out)
  if (whiteMatteOutsideShape) {
    // 恢复邮票本来的需求：直角相纸白边 + 内部波浪齿孔照片。
    canvas.drawColor(Color.WHITE)
    
    // 为了防止四边白边由于 ScaleToFit.CENTER 而变得宽窄不均，
    // 我们在这里把 clipShape（齿孔）动态进行完美居中缩放，使它刚好距离画布边缘有相等的物理边距。
    // 计算我们希望保留的边距：
    val edgeWidth = w * STAMP_WHITE_MARGIN_OVER_VIEWFINDER_WIDTH
    val targetInnerRect = RectF(edgeWidth, edgeWidth, w - edgeWidth, h - edgeWidth)
    
    val shapeBounds = RectF()
    clipShape.computeBounds(shapeBounds, true)
    
    if (shapeBounds.width() > 0f && shapeBounds.height() > 0f) {
      val scale = Math.min(
        targetInnerRect.width() / shapeBounds.width(),
        targetInnerRect.height() / shapeBounds.height()
      )
      val dx = targetInnerRect.left + (targetInnerRect.width() - shapeBounds.width() * scale) * 0.5f - shapeBounds.left * scale
      val dy = targetInnerRect.top + (targetInnerRect.height() - shapeBounds.height() * scale) * 0.5f - shapeBounds.top * scale
      val m = Matrix()
      m.postScale(scale, scale)
      m.postTranslate(dx, dy)
      clipShape.transform(m)
    }
    
    // 重新用防漏色的方式准备源图片（垫白底）
    val sourceWithWhiteBg = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val tempCanvas = Canvas(sourceWithWhiteBg)
    tempCanvas.drawColor(Color.WHITE)
    val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true; isDither = true }
    tempCanvas.drawBitmap(source, 0f, 0f, bp)

    val photoShader = BitmapShader(sourceWithWhiteBg, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = photoShader }
    
    // 在重新变换后（居中并且距离四边完美等距）的波浪齿孔内画上照片
    canvas.drawPath(clipShape, photoPaint)
    
    if (!sourceWithWhiteBg.isRecycled) {
      sourceWithWhiteBg.recycle()
    }
  } else {
    // 1. 将原图垫上白底（防止部分图片包含半透明通道时漏色）
    val sourceWithWhiteBg = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val tempCanvas = Canvas(sourceWithWhiteBg)
    tempCanvas.drawColor(Color.WHITE)
    val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      isFilterBitmap = true
      isDither = true
    }
    tempCanvas.drawBitmap(source, 0f, 0f, bitmapPaint)
    
    // 2. 将合成后的图作为抗锯齿绘制的 Shader
    val shader = BitmapShader(sourceWithWhiteBg, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    val shaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      this.shader = shader
    }

    // 3. 普通形状：直接在形状内画满原图（外部保持透明）
    canvas.drawPath(clipShape, shaderPaint)
    
    // 4. 回收临时白底图片
    if (!sourceWithWhiteBg.isRecycled) {
      sourceWithWhiteBg.recycle()
    }
  }
  
  return out
}

internal fun buildPathForBitmapRoi(
  shape: MssViewfinderShape,
  boundsPx: RectF,
): Path {
  val p = MssMaskPaths.pathForShape(shape, boundsPx)
  p.fillType = Path.FillType.WINDING
  return p
}
