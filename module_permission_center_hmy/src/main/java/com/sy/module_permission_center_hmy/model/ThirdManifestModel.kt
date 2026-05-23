package com.sy.module_permission_center_hmy.model

import androidx.lifecycle.viewModelScope
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModel2
import com.sy.module_permission_center_hmy.data.ThirdManifestDatabase
import com.sy.module_permission_center_hmy.data.entity.ThirdManifestData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

/**
 * @Author: sz_ijj
 * @Date: 2023-12-29 15:51
 **/
class ThirdManifestModel : BaseViewModel2() {
    private val dao = ThirdManifestDatabase.instance.dao()
    private val _data = MutableStateFlow<List<String>>(emptyList())
    val data = _data.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun initData() = viewModelScope.launch(Dispatchers.IO) {
        dao.queryThirdManifest()
            .flatMapMerge { manifestDataList ->
                manifestDataList.mapper()
            }
            .collectLatest {
                _data.emit(it)
            }
    }

    private fun List<ThirdManifestData>.mapper(): Flow<List<String>> = flowOf(
        flatMap {
            listOf(it.subject, it.sdk, it.objective, it.authority, it.information, it.link)
        }
    )
}