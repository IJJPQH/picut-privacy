package com.sy.subject_segmentation.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MssFavoriteEntity::class], version = 1, exportSchema = false)
abstract class MssFavoritesDatabase : RoomDatabase() {

  abstract fun dao(): MssFavoriteDao

  companion object {
    private var instance: MssFavoritesDatabase? = null

    @Synchronized
    fun getInstance(context: Context): MssFavoritesDatabase {
      if (instance == null) {
        instance = Room.databaseBuilder(
          context.applicationContext,
          MssFavoritesDatabase::class.java,
          "mss_favorites.db",
        )
          .build()
      }
      return instance!!
    }
  }
}
