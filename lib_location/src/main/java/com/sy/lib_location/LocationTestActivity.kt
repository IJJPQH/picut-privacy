package com.sy.lib_location

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Criteria
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import com.sy.lib_location.databinding.ActivityLocationBinding
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocationTestActivity : ComponentActivity() {
    companion object {
        const val TAG = "MainActivity"
        const val REQ_LOCATION_PERMISSION = 0x01

        @JvmStatic
        fun start(context: Context) {
            val starter = Intent(context, LocationTestActivity::class.java)
            context.startActivity(starter)
        }
    }

    private val binding by lazy {
        ActivityLocationBinding.inflate(layoutInflater)
    }

    private val locationClient by lazy {
        LocationClient(this)
    }

    private val geocoder by lazy {
        Geocoder(this)
    }
    private val df by lazy {
        DecimalFormat("#.######")
    }

    private val simpleDateFormat by lazy {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
    }
    private var isPermissionGranted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        binding.btnStartLocation.setOnClickListener {
            isPermissionGranted = checkLocationPermission()
            if (isPermissionGranted) {
                startLocation()
            } else {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), REQ_LOCATION_PERMISSION)
            }
        }

        binding.btnStopLocation.setOnClickListener {
            locationClient.stopLocation()
            binding.tvLocation.text = ""
            binding.tvTip.text = "停止定位"
        }

        binding.cbOnceLocation.setOnCheckedChangeListener { buttonView, isChecked ->
            locationClient.getLocationRequest().setOnceLocation(isChecked)
        }

        binding.cbLastKnownLocation.setOnCheckedChangeListener { buttonView, isChecked ->
            locationClient.getLocationRequest().setLastKnownLocation(isChecked)
        }
        //可根据具体需求设置定位配置参数（这里只列出一些主要的参数）
        //设置定位配置参数
        locationClient.setLocationRequest(
            LocationRequest.Builder()
                .setLogEnabled(true)//设置是否允许输出日志
                .setCostAllowed(true)//设置是否允许产生费用（使用手机网络来定位，势必会产生流量费用）
                .setAccuracy(Criteria.ACCURACY_FINE)//设置位置精度：高精度
                .setPowerRequirement(Criteria.POWER_HIGH) //设置电量消耗：低电耗
                .setMinTime(100)//设置位置更新最小时间间隔（单位：毫秒）； 默认间隔：10000毫秒，最小间隔：1000毫秒
                .setMinDistance(0)//设置位置更新最小距离（单位：米）；默认距离：0米
                .setOnceLocation(false)//设置是否只定位一次，默认为 false，当设置为 true 时，则只定位一次后，会自动停止定位
                .setLastKnownLocation(true)//设置是否获取最后一次缓存的已知位置，默认为 true
                .build()
        )

        //设置定位监听
        locationClient.setOnLocationListener(object : OnLocationListener() {
            override fun onLocationChanged(location: Location) {
                //位置信息
                Log.d(TAG, "onLocationChanged(location = ${location})")
                val builder = StringBuilder()
                    .append("经度: \t${df.format(location.longitude)}\t${locationClient.getLongitudeDirectionZh(location.longitude)}（${locationClient.getLongitudeDirection(location.longitude)}）\n")
                    .append("纬度: \t${df.format(location.latitude)}\t${locationClient.getLatitudeDirectionZh(location.latitude)}（${locationClient.getLatitudeDirection(location.latitude)}）\n")
                //根据坐标经纬度获取位置地址信息（WGS-84坐标系）
                val list = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                if (!list.isNullOrEmpty()) {
                    builder.append("地址: \t${list[0].getAddressLine(0)}\n")
                }

                builder.append("定位更新时间: \t${simpleDateFormat.format(Date(location.time))}\n")
                    .append("定位提供来源: \t${location.provider}\n")

                binding.tvLocation.text = builder.toString()

                if (binding.cbOnceLocation.isChecked) binding.tvTip.text = "停止定位"
            }

            override fun onProviderEnabled(provider: String) {
                super.onProviderEnabled(provider)
                Log.d(TAG, "onProviderEnabled(provider = ${provider})")
            }

            override fun onProviderDisabled(provider: String) {
                super.onProviderDisabled(provider)
                Log.d(TAG, "onProviderDisabled(provider = ${provider})")
            }

            override fun onException(@LocationErrorCode errorCode: Int, e: Exception) {
                //定位出现异常
                Log.w(TAG, "onException(errorCode = ${errorCode}, e = ${e})")
                binding.tvLocation.text = "$errorCode  ${e.message}"
                locationClient.stopLocation()
                binding.tvTip.text = "停止定位"
            }

            override fun onAddressChanged(address: Address) {
                Log.d(TAG, "onAddressChanged: $address")
                if (!locationClient.isStarted()) binding.tvTip.text = "停止定位"
            }

            override fun onGpsSignalStatus(gpsSignal: GpsSignal) {
                super.onGpsSignalStatus(gpsSignal)
                Log.d(TAG, "onGpsSignalStatus: $gpsSignal")
            }
        })

    }

    override fun onResume() {
        super.onResume()
        if (!isPermissionGranted) {
            if (checkLocationPermission()) {
                isPermissionGranted = true
                binding.tvLocation.text = ""
            }
        }
    }

    override fun onDestroy() {
        locationClient.stopLocation()
        super.onDestroy()
    }

    private fun startLocation() {
        if (locationClient.isStarted()) {
            locationClient.stopLocation()
        }
        binding.tvTip.text = "开始定位..."
        locationClient.startLocation()

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_LOCATION_PERMISSION) {
            isPermissionGranted = verifyPermissions(grantResults)
            if (isPermissionGranted) {//已授权
                startLocation()
            } else {//未授权
                binding.tvLocation.text = "Location permission has not been granted."
                showMissingPermissionDialog()
            }
        }
    }


    private fun checkLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }


    private fun verifyPermissions(grantResults: IntArray): Boolean {
        for (result in grantResults) {
            if (result != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return true
    }


    private fun showMissingPermissionDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setMessage("Location permission has not been granted.")
            .setNegativeButton(
                "Cancel"
            ) { dialog, which ->

            }
            .setPositiveButton(
                "Setting"
            ) { dialog, which ->
                startAppSettings()
            }
        builder.show()
    }


    private fun startAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.parse("package:${packageName}")
        startActivity(intent)
    }


}