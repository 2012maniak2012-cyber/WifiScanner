package com.example.wifiscanner

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import android.net.wifi.WifiManager
import kotlinx.coroutines.delay

class WifiScanner(private val context: Context) {

    private val wm = context.applicationContext
        .getSystemService(Context.WIFI_SERVICE) as WifiManager

    fun isWifiEnabled() = wm.isWifiEnabled

    fun isLocationEnabled(): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return lm.isLocationEnabled
    }

    @SuppressLint("MissingPermission")
    suspend fun scan(): ScanOutcome {
        if (!wm.isWifiEnabled) return ScanOutcome.WifiOff
        if (!isLocationEnabled()) return ScanOutcome.LocationOff

        val triggered = wm.startScan()
        delay(1800)

        val list = wm.scanResults.map { it.toItem() }
            .sortedByDescending { it.rssi }

        return ScanOutcome.Success(list, triggered)
    }
}

sealed class ScanOutcome {
    data class Success(val items: List<WifiInfoItem>, val scanAccepted: Boolean) : ScanOutcome()
    data object WifiOff : ScanOutcome()
    data object LocationOff : ScanOutcome()
}
