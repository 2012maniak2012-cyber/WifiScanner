package com.example.wifiscanner.ui

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wifiscanner.ScanOutcome
import com.example.wifiscanner.WifiInfoItem
import com.example.wifiscanner.WifiScanner
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen() {
    val ctx = LocalContext.current
    val scanner = remember { WifiScanner(ctx) }
    val scope = rememberCoroutineScope()

    var items by remember { mutableStateOf<List<WifiInfoItem>>(emptyList()) }
    var status by remember { mutableStateOf("Нажмите «Сканировать»") }
    var loading by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf<String?>(null) }
    var sortBySignal by remember { mutableStateOf(true) }

    val perms = remember {
        arrayOf(
            Manifest.permission.NEARBY_WIFI_DEVICES,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }
    var granted by remember {
        mutableStateOf(
            perms.all {
                ctx.checkSelfPermission(it) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        granted = res.values.all { it }
    }

    fun doScan() {
        if (!granted) { launcher.launch(perms); return }
        loading = true
        scope.launch {
            when (val r = scanner.scan()) {
                is ScanOutcome.Success -> {
                    items = if (sortBySignal) r.items.sortedByDescending { it.rssi }
                            else r.items.sortedBy { it.ssid.lowercase() }
                    status = if (r.scanAccepted) "Найдено: ${r.items.size}"
                             else "Троттлинг (показан кэш): ${r.items.size}"
                }
                ScanOutcome.WifiOff -> status = "Wi-Fi выключен"
                ScanOutcome.LocationOff -> status = "Включите геолокацию"
            }
            loading = false
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Wi-Fi Scanner") }) }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Text(status, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { doScan() }, enabled = !loading) {
                    Icon(Icons.Default.Refresh, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (loading) "Сканирую..." else "Сканировать")
                }
                OutlinedButton(onClick = {
                    sortBySignal = !sortBySignal
                    items = if (sortBySignal) items.sortedByDescending { it.rssi }
                            else items.sortedBy { it.ssid.lowercase() }
                }) {
                    Text(if (sortBySignal) "По сигналу" else "По имени")
                }
            }
            if (!scanner.isLocationEnabled()) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = {
                    ctx.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                }) { Text("Открыть настройки геолокации") }
            }

            Spacer(Modifier.height(12.dp))
            SpectrumChart(items, Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(items, key = { it.bssid + it.ssid }) { w ->
                    Card(Modifier.fillMaxWidth().clickable {
                        expanded = if (expanded == w.bssid) null else w.bssid
                    }) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Wifi, null)
                                Spacer(Modifier.width(8.dp))
                                Text(w.ssid, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("${w.rssi} dBm")
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${w.standard} · ${w.security} · канал ${w.channel} · ${w.frequency} МГц",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (expanded == w.bssid) {
                                Spacer(Modifier.height(6.dp))
                                Text("BSSID: ${w.bssid}", style = MaterialTheme.typography.bodySmall)
                                Text("Ширина: ${w.channelWidthMhz} МГц", style = MaterialTheme.typography.bodySmall)
                                Text("Link speed: ${w.linkSpeedMbps} Mbps", style = MaterialTheme.typography.bodySmall)
                                Text("Capabilities: ${w.capabilities}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
