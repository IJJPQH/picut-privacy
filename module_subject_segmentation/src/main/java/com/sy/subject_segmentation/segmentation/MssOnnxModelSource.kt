package com.sy.subject_segmentation.segmentation

import java.io.File

/** 内置低精度 ONNX（assets）相对路径 */
internal const val MSS_ONNX_LOW_PRECISION_ASSET = "models/u2netp.onnx"

/** 与u2net */
internal const val MSS_U2NET_HIGH_FULL_URL =
  "https://ss.bscstorage.com/ijj-static/u2net/u2net.onnx"

internal sealed interface MssOnnxModelSource {
  data class FromAssets(val assetPath: String) : MssOnnxModelSource
  data class FromFile(val file: File) : MssOnnxModelSource
}
