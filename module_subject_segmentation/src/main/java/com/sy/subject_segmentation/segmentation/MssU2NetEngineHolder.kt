package com.sy.subject_segmentation.segmentation

import android.content.Context
import android.graphics.Bitmap
import com.sy.subject_segmentation.data.MssModelPrecision
import com.sy.subject_segmentation.data.MssModelPrecisionStore
import com.sy.subject_segmentation.data.MssU2NetHighPrecisionModel
import com.sy.subject_segmentation.util.MssLog
import java.util.concurrent.Executors

/**
 * 进程内单例。
 *
 * - 偏好不再被静默改写：选高精度时若文件丢失，仅在本次回退到低精度运行，**用户偏好保持 High**；
 *   下次 [syncEngine] 仍会再次尝试加载高精度。
 * - [actualPrecision] 反映**真实加载**的模型，与偏好可能不一致；用于 UI 真实回显。
 * - [syncEngine] 成功后会在后台做一次预热（dummy 推理），消除首次识别耗时尖峰。
 */
internal object MssU2NetEngineHolder {

  @Volatile
  private var engine: U2NetpOnnxEngine? = null

  @Volatile
  private var loadedToken: String? = null

  @Volatile
  private var actualPrecisionState: MssModelPrecision? = null

  private val warmUpExecutor = Executors.newSingleThreadExecutor { r ->
    Thread(r, "u2net-warmup").apply { isDaemon = true }
  }

  /** 真正加载到内存里的精度；若两者不一致说明发生了回退（如高精度文件缺失/损坏）。 */
  val actualPrecision: MssModelPrecision?
    get() = actualPrecisionState

  private fun sourceFor(precision: MssModelPrecision, context: Context): MssOnnxModelSource {
    return when (precision) {
      MssModelPrecision.Low ->
        MssOnnxModelSource.FromAssets(MSS_ONNX_LOW_PRECISION_ASSET)
      MssModelPrecision.High -> {
        val f = MssU2NetHighPrecisionModel.targetFile(context)
        MssOnnxModelSource.FromFile(f)
      }
    }
  }

  private fun tokenFor(precision: MssModelPrecision, context: Context): String {
    return when (precision) {
      MssModelPrecision.Low -> "low:$MSS_ONNX_LOW_PRECISION_ASSET"
      MssModelPrecision.High -> {
        val f = MssU2NetHighPrecisionModel.targetFile(context)
        "high:${f.absolutePath}:${if (f.isFile) f.length() else -1}"
      }
    }
  }

  fun init(context: Context) {
    syncEngine(context)
  }

  /** 按当前偏好重建会话。返回真实加载的精度（可能因高精度文件缺失而本次回退）。 */
  fun syncEngine(context: Context): MssModelPrecision? {
    val app = context.applicationContext
    synchronized(this) {
      val pref = MssModelPrecisionStore.read(app)
      val highMissing =
        pref == MssModelPrecision.High && !MssU2NetHighPrecisionModel.isDownloaded(app)
      val effective =
        if (highMissing) {
          MssLog.w("U2Net: high model missing/invalid, running with low (pref kept as High)")
          MssModelPrecision.Low
        } else {
          pref
        }
      val token = tokenFor(effective, app)
      if (engine != null && loadedToken == token) {
        return actualPrecisionState
      }
      engine?.close()
      engine = null
      loadedToken = null
      actualPrecisionState = null
      try {
        engine = U2NetpOnnxEngine(app, sourceFor(effective, app))
        loadedToken = token
        actualPrecisionState = effective
        MssLog.i("U2Net engine ready token=$token")
        scheduleWarmUp()
        return effective
      } catch (t: Throwable) {
        MssLog.e("U2Net engine init failed for $effective, fallback to Low", t)
        if (effective != MssModelPrecision.Low) {
          try {
            engine =
              U2NetpOnnxEngine(app, MssOnnxModelSource.FromAssets(MSS_ONNX_LOW_PRECISION_ASSET))
            loadedToken = tokenFor(MssModelPrecision.Low, app)
            actualPrecisionState = MssModelPrecision.Low
            scheduleWarmUp()
            return MssModelPrecision.Low
          } catch (t2: Throwable) {
            MssLog.e("U2Net engine fallback low failed", t2)
          }
        }
        engine = null
        loadedToken = null
        actualPrecisionState = null
        return null
      }
    }
  }

  /**
   * 后台空跑一次，让 ONNX Runtime 完成 graph 优化、内核选择与内存模式缓存，
   * 显著降低用户**首次**点「识别」时的耗时。
   *
   * - 输入尺寸 [WARM_UP_SIZE] 远小于真实推理尺寸（仅用于触发图编译与内存池预热）。
   * - 延迟 [WARM_UP_DELAY_MS] 后再执行，避开 app 启动期 CPU/IO 竞争；
   *   也降低启动一瞬间触发任何潜在原生缺陷（即便发生 SIGABRT 也不会影响冷启动 UI）。
   */
  private fun scheduleWarmUp() {
    val e = engine ?: return
    warmUpExecutor.execute {
      try {
        Thread.sleep(WARM_UP_DELAY_MS)
      } catch (_: InterruptedException) {
        Thread.currentThread().interrupt()
        return@execute
      }
      if (engine !== e) return@execute
      try {
        val dummy = Bitmap.createBitmap(WARM_UP_SIZE, WARM_UP_SIZE, Bitmap.Config.ARGB_8888)
        dummy.eraseColor(0xFF808080.toInt())
        val t0 = System.currentTimeMillis()
        e.runMaskToOriginalSize(dummy)
        MssLog.i("U2Net warm-up done in ${System.currentTimeMillis() - t0} ms")
        dummy.recycle()
      } catch (t: Throwable) {
        MssLog.w("U2Net warm-up skipped: ${t.message}")
      }
    }
  }

  fun getOrNull(): U2NetpOnnxEngine? = engine

  private const val WARM_UP_SIZE = 64
  private const val WARM_UP_DELAY_MS = 800L
}
