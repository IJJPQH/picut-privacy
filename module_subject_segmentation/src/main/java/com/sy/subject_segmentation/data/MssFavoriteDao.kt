package com.sy.subject_segmentation.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MssFavoriteDao {

  @Insert
  suspend fun insert(entity: MssFavoriteEntity): Long

  @Query("SELECT * FROM mss_favorite ORDER BY timestamp DESC")
  suspend fun getAllOrderByNewest(): List<MssFavoriteEntity>

  @Query("DELETE FROM mss_favorite WHERE id = :id")
  suspend fun deleteById(id: Long): Int

  @Query("SELECT * FROM mss_favorite WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): MssFavoriteEntity?
}
