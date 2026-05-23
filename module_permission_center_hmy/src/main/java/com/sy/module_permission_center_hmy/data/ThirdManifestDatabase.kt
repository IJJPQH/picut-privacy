package com.sy.module_permission_center_hmy.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fenghuajueli.libbasecoreui.BaseApplication
import com.sy.module_permission_center_hmy.data.dao.ThirdManifestDao
import com.sy.module_permission_center_hmy.data.entity.ThirdManifestData

/**
 * @Author: sz_ijj
 * @Date: 2023-12-29 15:49
 **/
@Database(entities = [ThirdManifestData::class], exportSchema = false, version = 1)
abstract class ThirdManifestDatabase : RoomDatabase() {
    abstract fun dao(): ThirdManifestDao

    companion object {
        @JvmStatic
        val instance by lazy {
            Room.databaseBuilder(
                BaseApplication.getApplication(),
                ThirdManifestDatabase::class.java,
                "thirdmanifest.db"
            )
                .createFromAsset("thirdmanifest.db")
                .build()
        }
    }
}