package dev.quantum.launcher

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.StatFs
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.io.File

private data class SysInfo(
    val cpu: Int,
    val memUsedPct: Int,
    val storageUsedPct: Int,
    val battery: Int,
    val batteryTemp: Float
)

private fun readCpuUsage(): Int {
    return runCatching {
        val lines1 = File("/proc/stat").readLines()
        val cpu1 = lines1.firstOrNull { it.startsWith("cpu ") }?.split(" ")?.filter { it.isNotBlank() }?.drop(1)?.mapNotNull { it.toLongOrNull() } ?: return 0
        Thread.sleep(120)
        val lines2 = File("/proc/stat").readLines()
        val cpu2 = lines2.firstOrNull { it.startsWith("cpu ") }?.split(" ")?.filter { it.isNotBlank() }?.drop(1)?.mapNotNull { it.toLongOrNull() } ?: return 0
        val idle1 = cpu1.getOrNull(3) ?: 0
        val idle2 = cpu2.getOrNull(3) ?: 0
        val total1 = cpu1.sum()
        val total2 = cpu2.sum()
        val dTotal = (total2 - total1).coerceAtLeast(1)
        val dIdle = idle2 - idle1
        ((dTotal - dIdle) * 100 / dTotal).toInt().coerceIn(0, 100)
    }.getOrDefault(0)
}

private fun readMemPct(ctx: Context): Int {
    return runCatching {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        ((1f - mi.availMem.toFloat() / mi.totalMem.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }.getOrDefault(0)
}

private fun readStoragePct(): Int {
    return runCatching {
        val sf = StatFs(File("/data").absolutePath)
        val total = sf.totalBytes.toFloat()
        val free = sf.availableBytes.toFloat()
        (((total - free) / total) * 100f).toInt().coerceIn(0, 100)
    }.getOrDefault(0)
}

@Composable
fun SystemWidget(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    var info by remember { mutableStateOf(SysInfo(0, 0, 0, 0, 0f)) }

    // バッテリー
    DisposableEffect(Unit) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                val l = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val s = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                val t = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f
                val pct = if (l >= 0 && s > 0) l * 100 / s else info.battery
                info = info.copy(battery = pct, batteryTemp = t)
            }
        }
        val sticky = ctx.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        sticky?.let { receiver.onReceive(ctx, it) }
        onDispose { runCatching { ctx.unregisterReceiver(receiver) } }
    }

    LaunchedEffect(Unit) {
        while (true) {
            info = info.copy(
                cpu = readCpuUsage(),
                memUsedPct = readMemPct(ctx),
                storageUsedPct = readStoragePct()
            )
            delay(2000)
        }
    }

    Row(
        modifier
            .background(Color(0x55FFFFFF), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatItem("CPU", "${info.cpu}%")
        StatItem("MEM", "${info.memUsedPct}%")
        StatItem("DISK", "${info.storageUsedPct}%")
        StatItem("BAT", "${info.battery}%", "${"%.1f".format(info.batteryTemp)}°C")
    }
}

@Composable
private fun StatItem(label: String, value: String, sub: String? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xAAFFFFFF), fontSize = 9.sp)
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        if (sub != null) {
            Text(sub, color = Color(0x88FFFFFF), fontSize = 9.sp)
        }
    }
}
