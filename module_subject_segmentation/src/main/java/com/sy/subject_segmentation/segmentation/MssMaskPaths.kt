package com.sy.subject_segmentation.segmentation

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.RectF
import androidx.core.graphics.PathParser
import com.sy.subject_segmentation.matting.MssViewfinderShape
import com.sy.subject_segmentation.segmentation.mould.MssCircleQjkSvgPathData
import com.sy.subject_segmentation.segmentation.mould.MssCloverQjkSvgPathData
import com.sy.subject_segmentation.segmentation.mould.MssFlowerQjkSvgPathData
import com.sy.subject_segmentation.segmentation.mould.MssHeartQjkSvgPathData
import com.sy.subject_segmentation.segmentation.mould.MssPolygonQjkSvgPathData
import com.sy.subject_segmentation.segmentation.mould.MssStampQjkSvgPathData
import com.sy.subject_segmentation.segmentation.mould.MssStarQjkSvgPathData
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 与 [com.sy.subject_segmentation.widget.ViewfinderView] 取景区域一致的各种形状轮廓（同一取景 [bounds] 内居中绘制）。
 * SVG 形状模具矢量常量集中在 **segmentation.mould** 子包（`Mss*QjkSvgPathData`）；与 [MssViewfinderShape] 模板一一对应。
 */
internal object MssMaskPaths {

  fun pathForShape(shape: MssViewfinderShape, bounds: RectF): Path {
    val p = Path()
    when (shape) {
      MssViewfinderShape.SmartRect -> addRoundedScanRect(p, bounds)
      MssViewfinderShape.Stamp -> addStampFromSvg(p, bounds)
      MssViewfinderShape.Heart -> addHeartFromSvg(p, bounds)
      MssViewfinderShape.Star -> addStarFromSvg(p, bounds)
      MssViewfinderShape.Circle -> addCircleFromSvg(p, bounds)
      MssViewfinderShape.Flower -> addFlowerFromSvg(p, bounds)
      MssViewfinderShape.Clover -> addCloverFromSvg(p, bounds)
      MssViewfinderShape.Polygon -> addPolygonFromSvg(p, bounds)
    }
    return p
  }

  private fun addRoundedScanRect(p: Path, r: RectF) {
    val rad = min(r.width(), r.height()) * 0.1f
    p.addRoundRect(r, rad, rad, Path.Direction.CW)
  }

  private fun addTransformedSvgOrFallback(
    p: Path,
    bounds: RectF,
    pathData: String,
    viewBoxWidth: Float,
    viewBoxHeight: Float,
    fallback: (Path, RectF) -> Unit,
  ) {
    if (viewBoxWidth <= 0f || viewBoxHeight <= 0f) {
      fallback(p, bounds)
      return
    }
    val svgPath =
      try {
        PathParser.createPathFromPathData(pathData)
      } catch (_: RuntimeException) {
        null
      }
    if (svgPath == null) {
      fallback(p, bounds)
      return
    }
    val srcFrame = RectF(0f, 0f, viewBoxWidth, viewBoxHeight)
    val m = Matrix()
    m.setRectToRect(srcFrame, bounds, Matrix.ScaleToFit.CENTER)
    p.addPath(svgPath, m)
  }

  /**
   * 邮票：**整块 SVG viewBox（245×305）** 映射到取景/导出 ROI，留白与齿位由 qjk 源稿单独决定。
   * 不再在应用层叠加 dp inset，避免与设计稿比例叠加后相似度漂移；ROI 外沿用 9:13 矩形即为直角边框。
   */
  private fun addStampFromSvg(p: Path, bounds: RectF) {
    val vbW = MssStampQjkSvgPathData.VIEWBOX_WIDTH
    val vbH = MssStampQjkSvgPathData.VIEWBOX_HEIGHT
    if (vbW <= 0f || vbH <= 0f || bounds.width() <= 0f || bounds.height() <= 0f) {
      addRoundedScanRect(p, bounds)
      return
    }
    val svgPath =
      try {
        PathParser.createPathFromPathData(MssStampQjkSvgPathData.SVG_PATH_D)
      } catch (_: RuntimeException) {
        null
      }
    if (svgPath == null) {
      addRoundedScanRect(p, bounds)
      return
    }
    val srcFrame = RectF(0f, 0f, vbW, vbH)
    val m = Matrix()
    if (!m.setRectToRect(srcFrame, bounds, Matrix.ScaleToFit.CENTER)) {
      addRoundedScanRect(p, bounds)
      return
    }
    p.addPath(svgPath, m)
  }

  /** SVG `qjk_ax.svg` path-1（爱心）；比例随源文件 viewBox。 */
  private fun addHeartFromSvg(p: Path, bounds: RectF) {
    addTransformedSvgOrFallback(
      p,
      bounds,
      MssHeartQjkSvgPathData.SVG_PATH_D,
      MssHeartQjkSvgPathData.VIEWBOX_WIDTH,
      MssHeartQjkSvgPathData.VIEWBOX_HEIGHT,
      ::addHeartBezierFallback,
    )
  }

  /** 解析失败时的简化心形，与原先逻辑一致。 */
  private fun addHeartBezierFallback(p: Path, b: RectF) {
    val w = b.width()
    val h = b.height()
    val x = b.left
    val y = b.top
    val cx = x + w / 2f
    p.moveTo(cx, y + h * 0.35f)
    p.cubicTo(x + w, y + h * 0.05f, x + w, y + h * 0.55f, cx, y + h * 0.92f)
    p.cubicTo(x, y + h * 0.55f, x, y + h * 0.05f, cx, y + h * 0.35f)
    p.close()
  }

  /** SVG `qjk_yx.svg` path-1（圆）；比例随源文件 viewBox。 */
  private fun addCircleFromSvg(p: Path, bounds: RectF) {
    addTransformedSvgOrFallback(
      p,
      bounds,
      MssCircleQjkSvgPathData.SVG_PATH_D,
      MssCircleQjkSvgPathData.VIEWBOX_WIDTH,
      MssCircleQjkSvgPathData.VIEWBOX_HEIGHT,
      ::addCircleOvalFallback,
    )
  }

  /** 解析失败时用取景框椭圆拟合圆。 */
  private fun addCircleOvalFallback(p: Path, b: RectF) {
    p.addOval(b, Path.Direction.CW)
  }

  /** SVG `qk_wjx.svg` polygon path-1（五角星）；比例随源文件 viewBox。 */
  private fun addStarFromSvg(p: Path, bounds: RectF) {
    addTransformedSvgOrFallback(
      p,
      bounds,
      MssStarQjkSvgPathData.SVG_PATH_D,
      MssStarQjkSvgPathData.VIEWBOX_WIDTH,
      MssStarQjkSvgPathData.VIEWBOX_HEIGHT,
      ::addStar5,
    )
  }

  /** 解析失败时的简化正五角星（原先几何）。 */
  private fun addStar5(p: Path, b: RectF) {
    val cx = b.centerX()
    val cy = b.centerY()
    val rOut = min(b.width(), b.height()) * 0.48f
    val rIn = rOut * 0.42f
    for (i in 0 until 10) {
      val angle = -PI / 2 + i * PI / 5
      val rr = if (i % 2 == 0) rOut else rIn
      val x = (cx + cos(angle) * rr).toFloat()
      val y = (cy + sin(angle) * rr).toFloat()
      if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
  }

  /** SVG `qjk_hd.svg` path-1（花朵）；比例随源文件 viewBox。 */
  private fun addFlowerFromSvg(p: Path, bounds: RectF) {
    addTransformedSvgOrFallback(
      p,
      bounds,
      MssFlowerQjkSvgPathData.SVG_PATH_D,
      MssFlowerQjkSvgPathData.VIEWBOX_WIDTH,
      MssFlowerQjkSvgPathData.VIEWBOX_HEIGHT,
      ::addFlowerCirclesFallback,
    )
  }

  /** 解析失败时的六圆瓣简化花型（原先几何）。 */
  private fun addFlowerCirclesFallback(p: Path, b: RectF) {
    val cx = b.centerX()
    val cy = b.centerY()
    val rPet = min(b.width(), b.height()) * 0.22f
    for (k in 0 until 6) {
      val angle = (k * Math.PI / 3).toFloat()
      val ox = (cos(angle.toDouble()) * rPet * 0.9f).toFloat()
      val oy = (sin(angle.toDouble()) * rPet * 0.9f).toFloat()
      p.addCircle(cx + ox, cy + oy, rPet, Path.Direction.CW)
    }
  }

  /** SVG `qjk_syc.svg` path-1（四叶草）；比例随源文件 viewBox。 */
  private fun addCloverFromSvg(p: Path, bounds: RectF) {
    addTransformedSvgOrFallback(
      p,
      bounds,
      MssCloverQjkSvgPathData.SVG_PATH_D,
      MssCloverQjkSvgPathData.VIEWBOX_WIDTH,
      MssCloverQjkSvgPathData.VIEWBOX_HEIGHT,
      ::addCloverCirclesFallback,
    )
  }

  /** 解析失败时的四圆简化四叶草（原先几何）。 */
  private fun addCloverCirclesFallback(p: Path, b: RectF) {
    val cx = b.centerX()
    val cy = b.centerY()
    val r = min(b.width(), b.height()) * 0.28f
    p.addCircle(cx, cy - r * 0.55f, r, Path.Direction.CW)
    p.addCircle(cx - r * 0.55f, cy, r, Path.Direction.CW)
    p.addCircle(cx + r * 0.55f, cy, r, Path.Direction.CW)
    p.addCircle(cx, cy + r * 0.55f, r, Path.Direction.CW)
  }

  /** SVG `qjk_dbx.svg` path-1（多边形）；比例随源文件 viewBox。 */
  private fun addPolygonFromSvg(p: Path, bounds: RectF) {
    addTransformedSvgOrFallback(
      p,
      bounds,
      MssPolygonQjkSvgPathData.SVG_PATH_D,
      MssPolygonQjkSvgPathData.VIEWBOX_WIDTH,
      MssPolygonQjkSvgPathData.VIEWBOX_HEIGHT,
      ::addHexagonFallback,
    )
  }

  /** 解析失败时的正六边形近似（原先几何）。 */
  private fun addHexagonFallback(p: Path, b: RectF) {
    val cx = b.centerX()
    val cy = b.centerY()
    val r = min(b.width(), b.height()) * 0.46f
    for (i in 0 until 6) {
      val angle = -PI / 2 + i * PI / 3
      val x = (cx + cos(angle) * r).toFloat()
      val y = (cy + sin(angle) * r).toFloat()
      if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
  }
}
