package com.example.wifiscanner.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.example.wifiscanner.WifiInfoItem
import kotlin.math.max
import kotlin.math.min

@Composable
fun SpectrumChart(items: List<WifiInfoItem>, modifier: Modifier = Modifier) {
    if (items.isEmpty()) return
    val color = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant

    Column(modifier) {
        Text("Спектр (RSSI по каналам)", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                val maxCh = items.maxOf { it.channel }.coerceAtLeast(14).toFloat()
                val minRssi = -100f
                val maxRssi = -20f

                for (ch in 1..maxCh.toInt()) {
                    val x = (ch - 1) / (maxCh - 1) * size.width
                    drawLine(grid, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                }

                items.forEach { it2 ->
                    val ch = max(1, min(it2.channel, maxCh.toInt()))
                    val x = (ch - 1) / (maxCh - 1) * size.width
                    val norm = ((it2.rssi - minRssi) / (maxRssi - minRssi)).coerceIn(0f, 1f)
                    val h = norm * size.height
                    drawLine(
                        color = color,
                        start = Offset(x, size.height - h),
                        end = Offset(x, size.height),
                        strokeWidth = 6f
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("1", style = MaterialTheme.typography.labelSmall)
            Text("канал", style = MaterialTheme.typography.labelSmall)
            Text("${items.maxOf { it.channel }}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
