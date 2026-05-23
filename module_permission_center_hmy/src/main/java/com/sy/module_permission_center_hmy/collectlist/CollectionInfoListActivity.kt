package com.sy.module_permission_center_hmy.collectlist

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.blankj.utilcode.util.BarUtils
import com.blankj.utilcode.util.ColorUtils
import com.blankj.utilcode.util.DeviceUtils
import com.fenghuajueli.libbasecoreui.BaseApplication
import com.fenghuajueli.libbasecoreui.R
import com.fenghuajueli.libbasecoreui.recycler.ViewBindAdapter
import com.fenghuajueli.libbasecoreui.recycler.bindAdapter
import com.fenghuajueli.libbasecoreui.user.UserInfoUtils
import com.ll.permission.data.TimeDataSource
import com.sy.module_permission_center_hmy.databinding.ModulePermissionActivityCollectionInfoListBinding
import com.sy.module_permission_center_hmy.databinding.ModulePermissionItemThirdManifestBinding
import com.sy.module_permission_center_hmy.model.PrivacyViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class CollectionInfoListActivity : AppCompatActivity() {
    companion object {
        private const val COLLECTION_TYPE = "collection_type"

        @JvmStatic
        fun start(context: Context, collectionType: CollectionType) {
            val starter = Intent(context, CollectionInfoListActivity::class.java)
            starter.putExtra(COLLECTION_TYPE, collectionType)
            context.startActivity(starter)
        }
    }

    private var binding: ModulePermissionActivityCollectionInfoListBinding? = null
    private lateinit var infoListAdapter: ViewBindAdapter<String, ModulePermissionItemThirdManifestBinding>

    private val dataList = mutableListOf<CollectionInfo>()
    private val model by lazy { ViewModelProvider(this).get(PrivacyViewModel::class.java) }
    private val timeFormat = SimpleDateFormat("yyyy.MM.dd hh:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initStatusBarColor()
        binding = ModulePermissionActivityCollectionInfoListBinding.inflate(layoutInflater)
        binding?.apply {
            setContentView(root)
            val collectionType = intent?.getParcelableExtra<CollectionType>(COLLECTION_TYPE)
                ?: CollectionType.UserInfo
            myActionBar.setTitle(
                when (collectionType) {
                    CollectionType.DeviceInfo -> "当前设备信息"
                    CollectionType.UsedPermissionInfo -> "个人信息权限清单"
                    CollectionType.UserInfo -> "用户基本信息"
                }
            )

            infoListAdapter =
                rclInfoList.bindAdapter<String, ModulePermissionItemThirdManifestBinding> {
                    layoutManger = GridLayoutManager(this@CollectionInfoListActivity, 6)
                    onBindView2 { holder, itemView, itemData ->
                        val color =
                            Color.parseColor(if (holder.layoutPosition < 6) "#333333" else "#858585")
                        itemView.tvName.text = itemData
                        itemView.tvName.setTextColor(color)
                    }
                }

            initData(collectionType)
        }
    }

    private fun initData(collectionType: CollectionType) {
        lifecycleScope.launch {
            dataList.add(
                CollectionInfo(
                    "信息名称",
                    "使用目的",
                    "使用场景",
                    "收集主体",
                    "收集情况",
                    if (collectionType == CollectionType.UsedPermissionInfo) "授权时间" else "信息内容",
                )
            )

            when (collectionType) {
                CollectionType.DeviceInfo -> {
                    var mac = "/"
                    var locationInfo = "/"
                    val wifiManager =
                        BaseApplication.getApplication().applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                    if (wifiManager != null && wifiManager.isWifiEnabled) {
                        mac = intToIp(wifiManager.getConnectionInfo().ipAddress)
                    }

                    //"当前设备信息"
                    dataList.add(
                        CollectionInfo(
                            "硬件型号",
                            "安全风控、用户分析",
                            "应用首次启动时获取",
                            "本APP",
                            "1次",
                            DeviceUtils.getModel(),
                        )
                    )
                    dataList.add(
                        CollectionInfo(
                            "操作系统版本",
                            "用户个人IP显示",
                            "用户使用本APP时",
                            "本APP",
                            "1次",
                            "Android${DeviceUtils.getSDKVersionName()}",
                        )
                    )
                    dataList.add(
                        CollectionInfo(
                            "网络设备硬件地址",
                            "保障您正常使用本产品/或服务以及保障您的账号安全",
                            "用户使用本APP时",
                            "本APP",
                            "1次",
                            mac,
                        )
                    )
                    dataList.add(
                        CollectionInfo(
                            "设备硬件序列号",
                            "保障您正常使用本产品/或服务以及保障您的账号安全",
                            "用户使用本APP时",
                            "本APP",
                            "1次",
                            Build.SERIAL,
                        )
                    )
                    dataList.add(
                        CollectionInfo(
                            "Android ID",
                            "保障您正常使用本产品/或服务以及保障您的账号安全",
                            "用户使用本APP时",
                            "本APP",
                            "1次",
                            DeviceUtils.getAndroidID(),
                        )
                    )
                    if (
                        ActivityCompat.checkSelfPermission(
                            this@CollectionInfoListActivity,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                            this@CollectionInfoListActivity,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        val locationManager =
                            getSystemService(Context.LOCATION_SERVICE) as LocationManager
                        // 获取设备的最后已知位置
                        locationManager.requestLocationUpdates(
                            LocationManager.NETWORK_PROVIDER,
                            0,
                            1000f,
                            object : LocationListener {
                                override fun onLocationChanged(location: Location) {
                                    val latitude = location.latitude
                                    val longitude = location.longitude
                                    locationInfo = "当前位置: 纬度 $latitude, 经度 $longitude"
                                    dataList.add(
                                        CollectionInfo(
                                            "定位信息",
                                            "保障您正常使用本产品/或服务以及保障您的账号安全",
                                            "用户使用本APP时",
                                            "本APP",
                                            "1次",
                                            locationInfo,
                                        )
                                    )
                                    infoListAdapter.submitList(dataList.flatMap { it.toListItem() })
                                    // 停止监听位置变化
                                    locationManager.removeUpdates(this)
                                }

                                override fun onStatusChanged(
                                    provider: String?,
                                    status: Int,
                                    extras: Bundle?
                                ) {
                                }
                            }
                        )
                    } else {
                        dataList.add(
                            CollectionInfo(
                                "定位信息",
                                "保障您正常使用本产品/或服务以及保障您的账号安全",
                                "用户使用本APP时",
                                "本APP",
                                "0次",
                                "/",
                            )
                        )
                    }
                    infoListAdapter.submitList(dataList.flatMap { it.toListItem() })
                }

                CollectionType.UsedPermissionInfo -> {
                    //"个人信息权限清单"
                    model.getPermissionInfo(this@CollectionInfoListActivity, true)
                        .observe(this@CollectionInfoListActivity) {
                            lifecycleScope.launch {
                                it.forEach { permissionData ->
                                    val timeStream = TimeDataSource.getTimeStream(
                                        this@CollectionInfoListActivity,
                                        permissionData.permission
                                    )
                                    var time = "未知"
                                    if (timeStream > 0) {
                                        time = timeFormat.format(Date(timeStream))
                                    }
                                    dataList.add(
                                        CollectionInfo(
                                            permissionData.name,
                                            permissionData.describe,
                                            permissionData.useScenario,
                                            "本APP",
                                            if (permissionData.switch) "已收集" else "未收集",
                                            if (permissionData.switch) time else "/",
                                        )
                                    )
                                }
                                infoListAdapter.submitList(dataList.flatMap { it.toListItem() })
                            }
                        }
                }

                CollectionType.UserInfo -> {
                    //"用户基本信息"
                    val phoneNum = UserInfoUtils.getInstance().isPhoneNum
                    val login = UserInfoUtils.getInstance().isLogin
                    dataList.add(
                        CollectionInfo(
                            "手机号",
                            "用户登录或注册APP的标识",
                            "登录、注册",
                            "本APP",
                            if (phoneNum) "已收集" else "未收集",
                            if (phoneNum) UserInfoUtils.getInstance().userInfoEntity.userInfo.phone.hideMiddleDigits else "/",
                        )
                    )
                    dataList.add(
                        CollectionInfo(
                            "昵称",
                            "创建账号",
                            "首次注册、创建账号",
                            "本APP",
                            if (login) "已收集" else "未收集",
                            if (login) UserInfoUtils.getInstance().userInfoEntity.userInfo.share_id.hideMiddleDigits else "/",
                        )
                    )
                    infoListAdapter.submitList(dataList.flatMap { it.toListItem() })
                }
            }
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initStatusBarColor() {
        if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_NO) {
            //白天
            BarUtils.setStatusBarColor(this, ColorUtils.getColor(R.color.white))
            BarUtils.setStatusBarLightMode(this, true)
        } else {
            //黑天
            BarUtils.setStatusBarColor(this, ColorUtils.getColor(R.color.black))
            BarUtils.setStatusBarLightMode(this, false)
        }
    }
}

private fun intToIp(ipAddress: Int): String {
    return "${(ipAddress and 0xFF)}." +
            "${(ipAddress shr 8 and 0xFF)}." +
            "${(ipAddress shr 16 and 0xFF)}." +
            "${(ipAddress shr 24 and 0xFF)}"
}

internal val String.hideMiddleDigits: String
    get() = replace(Regex("(.{3}).*(.{4})"), "$1****$2")