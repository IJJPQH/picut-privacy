package com.sy.lib_location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.GnssStatus
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.util.Log
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocationClient(context: Context) {

    companion object {
        internal const val TAG = "LocationClient"
    }

    /**
     * 是否已经开始定位
     */
    private var isStarted = false
    private val mContext: Context = context.applicationContext
    private val mLocationManager by lazy {
        mContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }
    private val geocoder by lazy {
        Geocoder(mContext)
    }
    private val simpleDateFormat by lazy {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
    }

    private var mLocationRequest = LocationRequest.Builder().build()
    private var mOnLocationListener: OnLocationListener? = null
    private var mErrorCode = LocationErrorCode.UNKNOWN_EXCEPTION
    
    private val mGpsLocationListener by lazy {
        object : LocationListener {
            override fun onLocationChanged(location: Location) {
                handleLocationUpdate(location)
            }

            override fun onProviderEnabled(provider: String) {
                mOnLocationListener?.onProviderEnabled(provider)
            }

            override fun onProviderDisabled(provider: String) {
                mOnLocationListener?.onProviderDisabled(provider)
            }

            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
                mOnLocationListener?.onStatusChanged(provider, status, extras)
            }
        }
    }
    
    private val mNetworkLocationListener by lazy {
        object : LocationListener {
            override fun onLocationChanged(location: Location) {
                handleLocationUpdate(location)
            }

            override fun onProviderEnabled(provider: String) {
                mOnLocationListener?.onProviderEnabled(provider)
            }

            override fun onProviderDisabled(provider: String) {
                mOnLocationListener?.onProviderDisabled(provider)
            }

            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
                mOnLocationListener?.onStatusChanged(provider, status, extras)
            }
        }
    }
    
    private val mPassiveLocationListener by lazy {
        object : LocationListener {
            override fun onLocationChanged(location: Location) {
                handleLocationUpdate(location)
            }

            override fun onProviderEnabled(provider: String) {
                mOnLocationListener?.onProviderEnabled(provider)
            }

            override fun onProviderDisabled(provider: String) {
                mOnLocationListener?.onProviderDisabled(provider)
            }

            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
                mOnLocationListener?.onStatusChanged(provider, status, extras)
            }
        }
    }
    
    private val gnssStatus by lazy {
        object : GnssStatus.Callback() {
            override fun onSatelliteStatusChanged(status: GnssStatus) {
                super.onSatelliteStatusChanged(status)
                var usedInFixCount = 0
                var strongSignalCount = 0

                for (i in 0 until status.satelliteCount) {
                    if (status.usedInFix(i)) {
                        usedInFixCount++
                        val snr = status.getCn0DbHz(i)
                        if (snr > 20.0) strongSignalCount++
                    }
                }

                val gpsSignal = when {
                    usedInFixCount == 0 -> GpsSignal.NONE
                    strongSignalCount < 3 || usedInFixCount < 4 -> GpsSignal.WEEK
                    else -> GpsSignal.STRONG
                }

                mOnLocationListener?.onGpsSignalStatus(gpsSignal)
            }
        }
    }

    fun getLatitudeDirection(latitude: Double): String {
        return if (latitude >= 0) "N" else "S"
    }

    fun getLongitudeDirection(longitude: Double): String {
        return if (longitude >= 0) "E" else "W"
    }

    fun getLatitudeDirectionZh(latitude: Double): String {
        return if (latitude >= 0) "北纬" else "南纬"
    }

    fun getLongitudeDirectionZh(longitude: Double): String {
        return if (longitude >= 0) "东经" else "西经"
    }

    fun setLocationRequest(locationRequest: LocationRequest) {
        this.mLocationRequest = locationRequest
    }

    fun getLocationRequest(): LocationRequest {
        return mLocationRequest
    }

    fun startLocation() {
        try {
            if (isStarted) {
                logD("定位已启动：$isStarted")
                return
            }
            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
            ) {
                mErrorCode = LocationErrorCode.PERMISSION_EXCEPTION
                throw SecurityException("请检查位置信息的权限 Manifest.permission.ACCESS_FINE_LOCATION、Manifest.permission.ACCESS_COARSE_LOCATION")
            }

            // 获取所有可用的定位提供者
            val enabledProviders = mLocationManager.getProviders(true)
            logD("可用的定位提供者: $enabledProviders")

            // 注册所有可用的定位提供者
            for (provider in enabledProviders) {
                when (provider) {
                    LocationManager.GPS_PROVIDER -> {
                        mLocationManager.requestLocationUpdates(
                            provider, 
                            mLocationRequest.minTime, 
                            mLocationRequest.minDistance, 
                            mGpsLocationListener
                        )
                        logD("已注册 GPS 定位提供者")
                    }
                    LocationManager.NETWORK_PROVIDER -> {
                        mLocationManager.requestLocationUpdates(
                            provider, 
                            mLocationRequest.minTime, 
                            mLocationRequest.minDistance, 
                            mNetworkLocationListener
                        )
                        logD("已注册网络定位提供者")
                    }
                    LocationManager.PASSIVE_PROVIDER -> {
                        mLocationManager.requestLocationUpdates(
                            provider, 
                            mLocationRequest.minTime, 
                            mLocationRequest.minDistance, 
                            mPassiveLocationListener
                        )
                        logD("已注册被动定位提供者")
                    }
                    else -> {
                        // 对于其他提供者，使用通用监听器
                        mLocationManager.requestLocationUpdates(
                            provider, 
                            mLocationRequest.minTime, 
                            mLocationRequest.minDistance, 
                            mGpsLocationListener
                        )
                        logD("已注册其他定位提供者: $provider")
                    }
                }
            }

            // 如果有GPS提供者，注册GNSS状态回调
            if (enabledProviders.contains(LocationManager.GPS_PROVIDER)) {
                mLocationManager.registerGnssStatusCallback(gnssStatus, null)
            }
            
            // 获取最后一次已知位置
            if (mLocationRequest.isLastKnownLocation) {
                var bestLastKnownLocation: Location? = null
                var bestAccuracy = Float.MAX_VALUE
                var bestTime = 0L
                
                for (provider in enabledProviders) {
                    val location = mLocationManager.getLastKnownLocation(provider)
                    if (location != null) {
                        // 选择精度最好且时间最新的位置
                        if (location.accuracy < bestAccuracy || 
                            (location.accuracy == bestAccuracy && location.time > bestTime)) {
                            bestLastKnownLocation = location
                            bestAccuracy = location.accuracy
                            bestTime = location.time
                        }
                    }
                }
                
                logD("获取上次定位信息：$bestLastKnownLocation")
                if (bestLastKnownLocation != null) {
                    mOnLocationListener?.onLocationChanged(bestLastKnownLocation)
                    if (mLocationRequest.isOnceLocation) {
                        return
                    }
                }
            }
            
            isStarted = true
            logD("开始定位，位置更新最小时间间隔${mLocationRequest.minTime}毫秒，位置更新最小距离${mLocationRequest.minDistance}米")
        } catch (e: Exception) {
            mOnLocationListener?.onException(mErrorCode, e)
            e.printStackTrace()
        }
    }

    fun stopLocation() {
        try {
            if (!isStarted) {
                return
            }
            mLocationManager.removeUpdates(mGpsLocationListener)
            mLocationManager.removeUpdates(mNetworkLocationListener)
            mLocationManager.removeUpdates(mPassiveLocationListener)
            
            try {
                mLocationManager.unregisterGnssStatusCallback(gnssStatus)
            } catch (e: Exception) {
                // 忽略错误
            }
            
            isStarted = false
            logD("停止定位")
        } catch (e: Exception) {
            mErrorCode = LocationErrorCode.UNKNOWN_EXCEPTION
            mOnLocationListener?.onException(mErrorCode, e)
            e.printStackTrace()
        }
    }

    fun isStarted(): Boolean {
        return isStarted
    }

    fun setOnLocationListener(listener: OnLocationListener?) {
        mOnLocationListener = listener
    }

    fun getLocationManager(): LocationManager {
        return mLocationManager
    }

    private fun handleLocationUpdate(location: Location) {
        mOnLocationListener?.onLocationChanged(location)
        if (mLocationRequest.isOnceLocation) {
            stopLocation()
        }

        try {
            val builder = StringBuilder()
                .append("Longitude：${location.longitude}\n")
                .append("Latitude：${location.latitude}\n")

            val list = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            if (!list.isNullOrEmpty()) {
                val address = list[0]
                mOnLocationListener?.onAddressChanged(list[0])
                builder.append("Address：${address.getAddressLine(0)}\n")
            }

            builder.append("Time：${simpleDateFormat.format(Date(location.time))}\n")
            builder.append("Provider：${location.provider}\n")
            logD("$builder")
        } catch (e: Exception) {
            mErrorCode = LocationErrorCode.UNKNOWN_EXCEPTION
            mOnLocationListener?.onException(mErrorCode, e)
        }
    }

    private fun logD(message: String) {
        if (mLocationRequest.logEnabled) {
            Log.d(TAG, message)
        }
    }
}