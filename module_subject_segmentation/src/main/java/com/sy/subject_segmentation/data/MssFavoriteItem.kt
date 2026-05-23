package com.sy.subject_segmentation.data

import java.io.File

internal data class MssFavoriteItem(
  val id: Long,
  val file: File,
  val createdAtMillis: Long,
  val mould: String,
)
