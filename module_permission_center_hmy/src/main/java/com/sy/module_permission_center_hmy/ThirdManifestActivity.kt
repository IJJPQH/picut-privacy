package com.sy.module_permission_center_hmy

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.fenghuajueli.libbasecoreui.constants.AppConfigInfo
import com.fenghuajueli.libbasecoreui.recycler.bindAdapter
import com.fenghuajueli.libbasecoreui.utils.MyStatusBarUtils
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModelActivity2
import com.sy.module_permission_center_hmy.databinding.ModulePermissionActivityThirdManifestBinding
import com.sy.module_permission_center_hmy.databinding.ModulePermissionItemThirdManifestBinding
import com.sy.module_permission_center_hmy.model.ThirdManifestModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * @Author: sz_ijj
 * @Date: 2023-12-29 14:47
 **/
class ThirdManifestActivity :
    BaseViewModelActivity2<ThirdManifestModel, ModulePermissionActivityThirdManifestBinding>() {
    companion object {
        @JvmStatic
        fun start(context: Context) {
            val starter = Intent(context, ThirdManifestActivity::class.java)
            context.startActivity(starter)
        }
    }

    override fun createViewModel(): ThirdManifestModel {
        return ViewModelProvider(this)[ThirdManifestModel::class.java]
    }

    override fun createViewBinding(): ModulePermissionActivityThirdManifestBinding {
        return ModulePermissionActivityThirdManifestBinding.inflate(layoutInflater)
    }

    @SuppressLint("SetTextI18n")
    override fun initView() {
        MyStatusBarUtils.setStatusBar(this, "#FFFFFF")

        model.initData()

        binding.tvTitle.text = "${AppConfigInfo.APP_NAME}接入第三方SDK清单"

        val adapter =
            binding.rvThirdManifest.bindAdapter<String, ModulePermissionItemThirdManifestBinding> {
                layoutManger = GridLayoutManager(this@ThirdManifestActivity, 6)
                onBindView2 { _, itemView, itemData ->
                    itemView.tvName.text = itemData
                }
            }

        lifecycleScope.launch {
            model.data
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collectLatest {
                    adapter.submitList(it)
                }
        }
    }

}