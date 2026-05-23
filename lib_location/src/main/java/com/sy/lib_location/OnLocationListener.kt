package com.sy.lib_location

import android.location.Address
import android.location.Location
import android.location.LocationListener
import android.os.Bundle
import com.sy.lib_location.LocationErrorCode

abstract class OnLocationListener : LocationListener {
    override fun onLocationChanged(location: Location) {
    }

    override fun onProviderEnabled(provider: String) {
    }

    override fun onProviderDisabled(provider: String) {
    }

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
    }

    open fun onException(@LocationErrorCode errorCode: Int, e: Exception) {
    }

    open fun onAddressChanged(address: Address) {
    }
    open fun onGpsSignalStatus(gpsSignal: GpsSignal) {
    }
}