package com.sy.subject_segmentation.segmentation

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import ai.onnxruntime.NodeInfo
import ai.onnxruntime.OnnxJavaType
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtException
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import ai.onnxruntime.providers.NNAPIFlags
import com.sy.subject_segmentation.util.MssLog
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import java.util.Collections
import java.util.EnumSet
import kotlin.math.max
import kotlin.math.min
import androidx.core.graphics.scale

/**
 * U-2-Netp salient/foreground mask (ONNX, same family as
 * [rembg u2netp](https://github.com/danielgatis/rembg) / [HF U-2-Netp](https://huggingface.co/BritishWerewolf/U-2-Netp)).
 *
 * **预处理（与 rembg / U2Net 一致）**
 * 1. RGB 按通道归一到 [0,1]：`value / max(r,g,b)`。
 * 2. ImageNet：`x' = (x - mean) / std`
 *    - Mean: `[0.485, 0.456, 0.406]`
 *    - Std: `[0.229, 0.224, 0.225]`
 *
 * **加速**：
 * - **CPU EP** 优先；优化级别 EXTENDED→BASIC。
 * - **NNAPI EP** 仅作 assets 低精度的最终兜底；部分机型上 NNAPI 推理反而更慢，故不优先。
 * - **离线优化模型缓存**：高精度大模型 (FP32 全量) 第一次启动 EXTENDED_OPT 编译耗时显著，
 *   会用 [OrtSession.SessionOptions.setOptimizedModelFilePath] 把优化后的图保存到 `<onnx>.opt-<ortVer>.onnx`，
 *   下次直接以 NO_OPT 加载，跳过编译阶段。
 * - **XNNPACK EP** 当前**默认关闭**：在部分设备上对 U2Net 算子组合会触发原生崩溃（SIGABRT
 *   in libonnxruntime.so）；保留 [tryAddXnnpack] 接口供后续按机型/算子白名单灰度启用。
 *
 * **张量**：按 graph 类型建输入；输出经 [OnnxTensor.getFloatBuffer]。未启用 `LAYOUT_OPT`/`ALL_OPT`，规避 CPU NHWC 算子兼容问题。
 */
internal class U2NetpOnnxEngine(
  context: Context,
  private val modelSource: MssOnnxModelSource,
) {

  private val appContext = context.applicationContext
  private var session: OrtSession? = null
  private var inputDesc: InputTensorDesc? = null

  private val inferenceLock = Any()

  /** 320x320 RGB 三通道，复用以避免每次识别都新建 0.4MB FloatArray。 */
  private val inputFloatsCache = FloatArray(3 * INFERENCE_SIZE * INFERENCE_SIZE)

  /** 320x320 像素数组，复用。 */
  private val pixelBufferCache = IntArray(INFERENCE_SIZE * INFERENCE_SIZE)

  /** 320x320 mask 平面，复用；最终输出由 [upsampleBilinear] 另开 dst 数组。 */
  private val maskPlaneCache = FloatArray(INFERENCE_SIZE * INFERENCE_SIZE)

  private data class InputTensorDesc(
    val name: String,
    val elementType: OnnxJavaType,
  )

  private fun session(): OrtSession {
    synchronized(this) {
      if (session != null) return session!!
      val e = OrtEnvironment.getEnvironment()
      val s =
        when (val src = modelSource) {
          is MssOnnxModelSource.FromAssets ->
            createSessionForAsset(e, src.assetPath)
          is MssOnnxModelSource.FromFile ->
            createSessionForFileModel(e, src.file.absolutePath)
        }
      inputDesc = buildInputDesc(s)
      session = s
      MssLog.i(
        "U2Netp ONNX session loaded: ${s.inputNames} -> ${s.outputNames}, " +
          "input=${inputDesc?.elementType}"
      )
      return s
    }
  }

  /** assets 内置 u2netp：CPU(EXTENDED) > CPU(BASIC) > NNAPI 兜底。 */
  private fun createSessionForAsset(e: OrtEnvironment, assetPath: String): OrtSession {
    val bytes = appContext.assets.open(assetPath).use { it.readBytes() }
    tryCreateSessionFromBytes(
      e,
      bytes,
      useNnapi = false,
      optimizationLevel = OrtSession.SessionOptions.OptLevel.EXTENDED_OPT,
    )?.let {
      MssLog.i("U2Net ONNX: CPU + EXTENDED_OPT (asset u2netp)")
      return it
    }
    tryCreateSessionFromBytes(
      e,
      bytes,
      useNnapi = false,
      optimizationLevel = OrtSession.SessionOptions.OptLevel.BASIC_OPT,
    )?.let {
      MssLog.i("U2Net ONNX: CPU + BASIC_OPT (asset u2netp)")
      return it
    }
    tryCreateSessionFromBytes(
      e,
      bytes,
      useNnapi = true,
      optimizationLevel = OrtSession.SessionOptions.OptLevel.BASIC_OPT,
    )?.let {
      MssLog.i("U2Net ONNX: NNAPI + BASIC_OPT fallback (asset)")
      return it
    }
    throw IllegalStateException("U2Net: failed to create session (asset)")
  }

  /**
   * 高精度 onnx 文件（FP32 全量）：mmap 路径加载 + 离线优化缓存。
   *
   * 流程：
   * 1. 若已有 `*.opt-<ortVer>.onnx`，以 [OrtSession.SessionOptions.OptLevel.NO_OPT] 直接加载（最快路径）。
   * 2. 否则用 EXTENDED_OPT 编译并 [OrtSession.SessionOptions.setOptimizedModelFilePath] 保存优化结果，下次启动直接走 1。
   * 3. 编译失败再降级到 EXTENDED→BASIC 不带优化缓存。
   */
  private fun createSessionForFileModel(e: OrtEnvironment, absolutePath: String): OrtSession {
    val f = java.io.File(absolutePath)
    if (!f.isFile) {
      throw IllegalStateException("ONNX file missing: $absolutePath")
    }
    cleanupLegacyOptimizedFiles(f)
    val optPath = optimizedSiblingPath(absolutePath)
    val optFile = java.io.File(optPath)
    if (optFile.isFile && optFile.length() > MIN_OPTIMIZED_FILE_BYTES) {
      tryCreateSessionFromPath(
        e,
        optPath,
        OrtSession.SessionOptions.OptLevel.NO_OPT,
      )?.let {
        MssLog.i("U2Net ONNX: pre-optimized CPU (file mmap path)")
        return it
      }
      MssLog.w("U2Net ONNX: pre-optimized invalid; rebuilding")
      try { optFile.delete() } catch (_: Throwable) { }
    }
    tryCreateSessionFromPath(
      e,
      absolutePath,
      OrtSession.SessionOptions.OptLevel.EXTENDED_OPT,
      optimizedSavePath = optPath,
    )?.let {
      MssLog.i("U2Net ONNX: CPU + EXTENDED_OPT + saved -> $optPath")
      return it
    }
    tryCreateSessionFromPath(
      e,
      absolutePath,
      OrtSession.SessionOptions.OptLevel.EXTENDED_OPT,
    )?.let {
      MssLog.i("U2Net ONNX: CPU + EXTENDED_OPT (file mmap path)")
      return it
    }
    tryCreateSessionFromPath(
      e,
      absolutePath,
      OrtSession.SessionOptions.OptLevel.BASIC_OPT,
    )?.let {
      MssLog.i("U2Net ONNX: CPU + BASIC_OPT (file mmap path)")
      return it
    }
    throw IllegalStateException("U2Net: failed to create session (file)")
  }

  /**
   * 清理与当前 [ORT_RUNTIME_VERSION_TAG] 不匹配的旧 `.opt-*.onnx` 缓存。
   * 旧 tag 的优化结果（例如曾启用过 XNNPACK 的版本）若被加载会触发原生崩溃，必须先删掉。
   */
  private fun cleanupLegacyOptimizedFiles(modelFile: java.io.File) {
    val dir = modelFile.parentFile ?: return
    val name = modelFile.name
    val current = "$name.opt-$ORT_RUNTIME_VERSION_TAG.onnx"
    val children = dir.listFiles() ?: return
    for (child in children) {
      val n = child.name
      if (n != current && n.startsWith("$name.opt-") && n.endsWith(".onnx")) {
        try {
          child.delete()
          MssLog.i("U2Net ONNX: deleted legacy optimized cache $n")
        } catch (_: Throwable) {
        }
      }
    }
  }

  /**
   * 优化模型旁路文件：与原 onnx 同目录，文件名内置 [ORT_RUNTIME_VERSION_TAG]，
   * 升级 onnxruntime-android 后旧缓存自动失效；
   * **升级 onnxruntime-android 版本时，请同步更新 [ORT_RUNTIME_VERSION_TAG]。**
   */
  private fun optimizedSiblingPath(absolutePath: String): String {
    return "$absolutePath.opt-$ORT_RUNTIME_VERSION_TAG.onnx"
  }

  private fun tryCreateSessionFromPath(
    e: OrtEnvironment,
    absolutePath: String,
    optimizationLevel: OrtSession.SessionOptions.OptLevel,
    useXnnpack: Boolean = false,
    optimizedSavePath: String? = null,
  ): OrtSession? {
    return try {
      OrtSession.SessionOptions().use { options ->
        applyThreadOptions(options)
        options.setOptimizationLevel(optimizationLevel)
        if (optimizedSavePath != null) {
          try {
            options.setOptimizedModelFilePath(optimizedSavePath)
          } catch (_: Throwable) {
            // 旧版本 API 不支持；忽略，仍可正常会话创建
          }
        }
        if (useXnnpack) {
          tryAddXnnpack(options)
        }
        e.createSession(absolutePath, options)
      }
    } catch (_: OrtException) {
      null
    } catch (_: IllegalArgumentException) {
      null
    }
  }

  private fun tryCreateSessionFromBytes(
    e: OrtEnvironment,
    bytes: ByteArray,
    useNnapi: Boolean,
    useXnnpack: Boolean = false,
    optimizationLevel: OrtSession.SessionOptions.OptLevel =
      OrtSession.SessionOptions.OptLevel.BASIC_OPT,
  ): OrtSession? {
    return try {
      OrtSession.SessionOptions().use { options ->
        applyThreadOptions(options)
        options.setOptimizationLevel(optimizationLevel)
        if (useXnnpack) {
          tryAddXnnpack(options)
        }
        if (useNnapi && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
          try {
            options.addNnapi(EnumSet.of(NNAPIFlags.USE_FP16))
          } catch (_: OrtException) {
            // 仅 CPU
          }
        }
        e.createSession(bytes, options)
      }
    } catch (_: OrtException) {
      null
    }
  }

  /**
   * onnxruntime-android 标准包通常含 XNNPACK；个别构建未含此 EP，会抛 OrtException。
   * 失败时静默回退，调用方仍按 CPU EP 创建会话。
   */
  private fun tryAddXnnpack(options: OrtSession.SessionOptions) {
    try {
      options.addXnnpack(emptyMap())
    } catch (_: OrtException) {
      // 该构建无 XNNPACK
    } catch (_: UnsupportedOperationException) {
      // 个别旧 API 形式
    } catch (_: NoSuchMethodError) {
      // 极旧客户端
    }
  }

  /**
   * Android 普遍 big.LITTLE：线程数过高反而被小核拖累且容易触发热限频。
   * 对 4 / 6 / 8 核统一夹到 4，作为经验上推理稳定的甜点。
   */
  private fun applyThreadOptions(options: OrtSession.SessionOptions) {
    val cores = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
    options.setIntraOpNumThreads(cores)
    options.setInterOpNumThreads(1)
    try {
      options.setExecutionMode(OrtSession.SessionOptions.ExecutionMode.SEQUENTIAL)
      options.setMemoryPatternOptimization(true)
      options.setCPUArenaAllocator(true)
    } catch (_: Throwable) {
      // 旧版本 API 不支持时静默忽略
    }
  }

  private fun buildInputDesc(s: OrtSession): InputTensorDesc {
    val name = s.inputNames.iterator().next()
    val type = try {
      val info = s.inputInfo[name] ?: return InputTensorDesc(name, OnnxJavaType.FLOAT)
      tensorInfoFromNode(info)?.type ?: OnnxJavaType.FLOAT
    } catch (_: Throwable) {
      OnnxJavaType.FLOAT
    }
    return InputTensorDesc(name, type)
  }

  private fun tensorInfoFromNode(node: NodeInfo): TensorInfo? {
    return when (val vi = node.info) {
      is TensorInfo -> vi
      else -> null
    }
  }

  private fun createInputTensor(
    env: OrtEnvironment,
    inputFloats: FloatArray,
    inputShape: LongArray,
    elementType: OnnxJavaType,
  ): OnnxTensor {
    return when (elementType) {
      OnnxJavaType.FLOAT16 -> {
        val sb = ShortBuffer.allocate(inputFloats.size)
        for (i in inputFloats.indices) {
          sb.put(floatToHalfFloat(inputFloats[i]))
        }
        sb.rewind()
        OnnxTensor.createTensor(env, sb, inputShape, OnnxJavaType.FLOAT16)
      }
      OnnxJavaType.BFLOAT16 -> {
        val sb = ShortBuffer.allocate(inputFloats.size)
        for (i in inputFloats.indices) {
          sb.put(floatToBfloat16Bits(inputFloats[i]))
        }
        sb.rewind()
        OnnxTensor.createTensor(env, sb, inputShape, OnnxJavaType.BFLOAT16)
      }
      else -> {
        val floatBuf = FloatBuffer.wrap(inputFloats)
        OnnxTensor.createTensor(env, floatBuf, inputShape)
      }
    }
  }

  /**
   * 推理串行化：camera 与 editor 路径都可能并发触发；用一把锁保护
   * [inputFloatsCache] / [pixelBufferCache] / [maskPlaneCache] 等可复用缓冲。
   */
  fun runMaskToOriginalSize(bitmap: Bitmap): Result<FloatArray> {
    return synchronized(inferenceLock) {
      try {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) {
          return@synchronized Result.failure(IllegalArgumentException("empty bitmap"))
        }
        val small =
          if (w == INFERENCE_SIZE && h == INFERENCE_SIZE) {
            bitmap
          } else {
              bitmap.scale(INFERENCE_SIZE, INFERENCE_SIZE)
          }
        preProcessRembgStyle(small, pixelBufferCache, inputFloatsCache)
        if (small !== bitmap) {
          small.recycle()
        }
        val sess = session()
        val desc = inputDesc ?: buildInputDesc(sess).also { inputDesc = it }
        val ortEnv = OrtEnvironment.getEnvironment()
        val inputShape = longArrayOf(1, 3, INFERENCE_SIZE.toLong(), INFERENCE_SIZE.toLong())
        createInputTensor(ortEnv, inputFloatsCache, inputShape, desc.elementType)
          .use { inputTensor ->
            val feeds = Collections.singletonMap<String, OnnxTensor>(desc.name, inputTensor)
            sess.run(feeds).use { ortResult ->
              val outTensor = ortResult.get(0) as OnnxTensor
              val outBuf = outTensor.floatBuffer
                ?: return@synchronized Result.failure(
                  IllegalStateException("U2Netp output is not float/fp16/bf16")
                )
              val shape = outTensor.info.shape
              val plane = flatFirstPlane(outBuf, shape, maskPlaneCache)
              rembgMinMax(plane, INFERENCE_SIZE * INFERENCE_SIZE)
              val up = upsampleBilinear(plane, INFERENCE_SIZE, INFERENCE_SIZE, w, h)
              Result.success(up)
            }
          }
      } catch (t: Throwable) {
        MssLog.e("U2Netp inference failed", t)
        Result.failure(t)
      }
    }
  }

  fun close() {
    synchronized(this) {
      try {
        session?.close()
      } catch (_: Throwable) { }
      session = null
      inputDesc = null
    }
  }

  /**
   * 直接拷贝 mask 第一通道到 [arr]：用 [FloatBuffer.get] 批量复制，比单元素循环快若干倍。
   * [arr] 必须由调用方提供，长度 == INFERENCE_SIZE * INFERENCE_SIZE。
   */
  private fun flatFirstPlane(buf: FloatBuffer, shape: LongArray, arr: FloatArray): FloatArray {
    val need = INFERENCE_SIZE * INFERENCE_SIZE
    require(arr.size >= need) { "mask buffer too small: ${arr.size} < $need" }
    buf.rewind()
    val take = min(need, buf.remaining())
    if (take > 0) {
      buf.get(arr, 0, take)
    }
    if (take < need) {
      for (i in take until need) {
        arr[i] = 0f
      }
    }
    // shape.size==4 时无论 NCHW(shape[1]>1) 还是 NHWC(shape[3]==1)，
    // 第一通道在内存里都从 0 开始紧凑排列，无需额外分支处理。
    return arr
  }

  private fun rembgMinMax(data: FloatArray, len: Int) {
    if (len <= 0) return
    var mi = data[0]
    var ma = data[0]
    for (i in 1 until len) {
      val v = data[i]
      if (v < mi) mi = v
      if (v > ma) ma = v
    }
    val denom = max(ma - mi, 1e-6f)
    for (i in 0 until len) {
      data[i] = (data[i] - mi) / denom
    }
  }

  private fun upsampleBilinear(
    src: FloatArray,
    sw: Int,
    sh: Int,
    dw: Int,
    dh: Int
  ): FloatArray {
    val out = FloatArray(dw * dh)
    val xRatio = (sw - 1).toFloat() / max(1, dw - 1).toFloat()
    val yRatio = (sh - 1).toFloat() / max(1, dh - 1).toFloat()
    for (y in 0 until dh) {
      val sy = y * yRatio
      val y0 = sy.toInt().coerceIn(0, sh - 1)
      val y1 = (y0 + 1).coerceAtMost(sh - 1)
      val yL = sy - y0
      for (x in 0 until dw) {
        val sx = x * xRatio
        val x0 = sx.toInt().coerceIn(0, sw - 1)
        val x1 = (x0 + 1).coerceAtMost(sw - 1)
        val xL = sx - x0
        val v00 = src[y0 * sw + x0]
        val v10 = src[y0 * sw + x1]
        val v01 = src[y1 * sw + x0]
        val v11 = src[y1 * sw + x1]
        val a = v00 * (1 - xL) + v10 * xL
        val b = v01 * (1 - xL) + v11 * xL
        out[y * dw + x] = (a * (1 - yL) + b * yL).coerceIn(0f, 1f)
      }
    }
    return out
  }

  companion object {
    private const val INFERENCE_SIZE = 320

    /** 优化后 ONNX 至少应有的字节数：避免读到不完整文件。 */
    private const val MIN_OPTIMIZED_FILE_BYTES = 1L * 1024L * 1024L

    /**
     * 与 module_subject_segmentation `build.gradle` 内 `onnxruntime-android` 依赖版本保持一致。
     * 用作离线优化模型缓存文件名前缀，升级 ORT 或切换执行后端后请同步修改以使旧缓存失效。
     *
     * 后缀 `-cpu` 标记当前优化结果不含 XNNPACK 节点；之前 `1.25.0` (含 XNNPACK) 的旧缓存会被
     * [cleanupLegacyOptimizedFiles] 主动清理，避免触发已知 native 崩溃。
     */
    private const val ORT_RUNTIME_VERSION_TAG = "1.25.0-cpu"

    private val MEAN = floatArrayOf(0.485f, 0.456f, 0.406f)
    private val STD = floatArrayOf(0.229f, 0.224f, 0.225f)

    /**
     * float32 → float16（IEEE 754 half），与常见图形/推理库行为一致。
     */
    private fun floatToHalfFloat(value: Float): Short {
      val f = value.toRawBits()
      val sign = (f ushr 16) and 0x8000
      var exponent = (f ushr 23) and 0xff
      var mantissa = f and 0x7fffff
      if (exponent < 113) {
        if (exponent < 103) {
          return sign.toShort()
        }
        mantissa = mantissa or 0x00800000
        val shift = 125 - exponent
        val m = mantissa ushr shift
        return (sign or ((m + 1) ushr 1)).toShort()
      } else if (exponent < 143) {
        return (sign or ((exponent - 112) shl 10) or (mantissa ushr 13)).toShort()
      } else if (exponent < 255) {
        return (sign or 0x7c00).toShort()
      } else {
        return (sign or 0x7c00 or (mantissa ushr 13)).toShort()
      }
    }

    /** float32 → bfloat16（截断尾数） */
    private fun floatToBfloat16Bits(value: Float): Short {
      return (value.toRawBits() ushr 16).toShort()
    }

    /**
     * 复用调用方传入的 [pixels] / [chw]：
     * - [pixels].size 必须 >= w*h；[chw].size 必须 >= 3*w*h。
     * - 与原版一致：rembg 风格 max-norm + ImageNet 标准化，单遍像素扫描。
     */
    private fun preProcessRembgStyle(
      bitmap320: Bitmap,
      pixels: IntArray,
      chw: FloatArray,
    ): FloatArray {
      val w = bitmap320.width
      val h = bitmap320.height
      val n = w * h
      require(pixels.size >= n) { "pixel buffer too small" }
      require(chw.size >= 3 * n) { "input buffer too small" }
      bitmap320.getPixels(pixels, 0, w, 0, 0, w, h)
      var maxPix = 0
      for (i in 0 until n) {
        val p = pixels[i]
        val r = p shr 16 and 0xff
        val g = p shr 8 and 0xff
        val b = p and 0xff
        if (r > maxPix) maxPix = r
        if (g > maxPix) maxPix = g
        if (b > maxPix) maxPix = b
      }
      val invMax = 1f / max(maxPix.toFloat(), 1e-6f)
      val invSr = 1f / STD[0]
      val invSg = 1f / STD[1]
      val invSb = 1f / STD[2]
      val mr = MEAN[0]
      val mg = MEAN[1]
      val mb = MEAN[2]
      val c1 = n
      val c2 = 2 * n
      for (i in 0 until n) {
        val p = pixels[i]
        val r = (p shr 16 and 0xff) * invMax
        val g = (p shr 8 and 0xff) * invMax
        val b = (p and 0xff) * invMax
        chw[i] = (r - mr) * invSr
        chw[c1 + i] = (g - mg) * invSg
        chw[c2 + i] = (b - mb) * invSb
      }
      return chw
    }
  }
}
