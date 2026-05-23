package com.sy.subject_segmentation.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mss_favorite")
data class MssFavoriteEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0L,
  val filePath: String,
  val timestamp: Long,
  /** 识别/模具标识，如模型名或业务类型 */
  val mould: String,
)
