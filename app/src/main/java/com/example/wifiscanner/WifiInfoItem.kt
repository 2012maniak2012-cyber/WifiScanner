package com.example.wifiscanner

import android.net.wifi.ScanResult
import android.os.Build

data class WifiInfoItem(
    val ssid: String,
    val bssid: String,
    val rssi: Int,
    val frequency: Int,
    val channel: Int,
    val channelWidthMhz: Int,
    val security: String,
    val standard: String,
    val linkSpeedMbps: Int,
    val isHidden: Boolean,
    val capabilities: String,
    val timestamp: Long
)

fun ScanResult.toItem(): WifiInfoItem {
    val channel = when {
        frequency == 2484 -> 14
        frequency in 2412..2472 -> (frequency - 2407) / 5
        frequency in 5000..5900 -> (frequency - 5000) / 5
        frequency in 5955..7115 -> (frequency - 5950) / 5
        else -> 0
    }

    val sec = when {
        capabilities.contains("SAE") -> "WPA3-SAE"
        capabilities.contains("OWE") -> "OWE"
        capabilities.contains("RSN") && capabilities.contains("PSK") -> "WPA2-PSK"
        capabilities.contains("RSN") && capabilities.contains("EAP") -> "WPA2-Enterprise"
        capabilities.contains("RSN") -> "WPA2"
        capabilities.contains("WPA") -> "WPA"
        capabilities.contains("WEP") -> "WEP"
        else -> "Open"
    }

    val std = when (wifiStandard) {
        ScanResult.WIFI_STANDARD_LEGACY -> "802.11 a/b/g"
        ScanResult.WIFI_STANDARD_11N -> "Wi-Fi 4 (n)"
        ScanResult.WIFI_STANDARD_11AC -> "Wi-Fi 5 (ac)"
        ScanResult.WIFI_STANDARD_11AX -> "Wi-Fi 6/6E (ax)"
        ScanResult.WIFI_STANDARD_11AD -> "WiGig (ad)"
        ScanResult.WIFI_STANDARD_11BE -> "Wi-Fi 7 (be)"
        else -> "?"
    }

    val width = if (Build.VERSION.SDK_INT >= 23) channelWidth else 0

    return WifiInfoItem(
        ssid = SSID?.takeIf { it.isNotBlank() } ?: "<скрытая>",
        bssid = BSSID ?: "?",
        rssi = level,
        frequency = frequency,
        channel = channel,
        channelWidthMhz = width,
        security = sec,
        standard = std,
        linkSpeedMbps = txLinkSpeedMbps,
        isHidden = SSID.isNullOrBlank(),
        capabilities = capabilities,
        timestamp = timestamp
    )
}
