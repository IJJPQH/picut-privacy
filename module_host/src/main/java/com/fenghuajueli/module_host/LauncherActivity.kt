package com.fenghuajueli.module_host

import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.fenghuajueli.libbasecoreui.utils.MyStatusBarUtils
import com.fenghuajueli.module_host.databinding.ActivityLauncherBinding
import com.sy.subject_segmentation.SubjectSegmentationActivity
import com.fenghuajueli.module_route.CommonRoute

@Route(path = CommonRoute.COMMON_LAUNCHER)
class LauncherActivity : AppCompatActivity() {

    private var binding: ActivityLauncherBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLauncherBinding.inflate(layoutInflater)
        setContentView(binding!!.root)
        MyStatusBarUtils.setStatusBar(this, "#00FFFFFF")
        SubjectSegmentationActivity.start(this)
        finish()
    }

    override fun onBackPressed() {
        // No back press during launch
    }
}
