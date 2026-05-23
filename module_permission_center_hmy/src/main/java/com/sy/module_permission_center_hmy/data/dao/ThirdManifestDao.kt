package com.sy.module_permission_center_hmy.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.sy.module_permission_center_hmy.data.entity.ThirdManifestData
import kotlinx.coroutines.flow.Flow

/**
 * @Author: sz_ijj
 * @Date: 2023-12-29 15:46
 **/

@Dao
interface ThirdManifestDao {
    @Query("select * from thirdmanifestdata")
    fun queryThirdManifest(): Flow<List<ThirdManifestData>>
}