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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

private data class SysInfo(
    val cpu: Int? = null,
    val memUsedPct: Int = 0,
    val storageUsedPct: Int = 0,
    val battery: Int = 0,
    val batteryTemp: Float = 0f
)

private data class CpuSample(val total: Long, val idle: Long)

private fun sampleCpu(): CpuSample? {
    return runCatching {
        val line = File("/proc/stat").readLines().firstOrNull { it.startsWith("cpu ") } ?: return null
        val nums = line.split(" ").filter { it.isNotBlank() }.drop(1).mapNotNull { it.toLongOrNull() }
        if (nums.size < 4) return null
        CpuSample(total = nums.sum(), idle = nums[3])
    }.getOrNull()
}

private fun cpuPercent(prev: CpuSample?, cur: CpuSample?): Int? {
    if (prev == null || cur == null) return null
    val dTotal = cur.total - prev.total
    val dIdle = cur.idle - prev.idle
    if (dTotal <= 0) return null
    return (((dTotal - dIdle) * 100) / dTotal).toInt().coerceIn(0, 100)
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
        if (total <= 0f) 0 else (((total - free) / total) * 100f).toInt().coerceIn(0, 100)
    }.getOrDefault(0)
}

@Composable
fun SystemWidget(
    modifier: Modifier = Modifier,
    showCpu: Boolean = true,
    showMem: Boolean = true,
    showDisk: Boolean = true,
    showBat: Boolean = true,
    textColor: Color = Color.White
) {
    val ctx = LocalContext.current
    var info by remember { mutableStateOf(SysInfo()) }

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
        var prev = withContext(Dispatchers.IO) { sampleCpu() }
        while (true) {
            delay(1500)
            val (cur, mem, disk) = withContext(Dispatchers.IO) {
                Triple(sampleCpu(), readMemPct(ctx), readStoragePct())
            }
            val cpu = cpuPercent(prev, cur)
            prev = cur
            info = info.copy(cpu = cpu, memUsedPct = mem, storageUsedPct = disk)
        }
    }

    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showCpu) StatCard("CPU", info.cpu?.let { "$it%" } ?: "--", textColor)
        if (showMem) StatCard("MEM", "${info.memUsedPct}%", textColor)
        if (showDisk) StatCard("DISK", "${info.storageUsedPct}%", textColor)
        if (showBat) StatCard("BAT", "${info.battery}%", textColor, "${"%.1f".format(info.batteryTemp)}°C")
    }
}

@Composable
private fun StatCard(label: String, value: String, textColor: Color, sub: String? = null) {
    Column(
        Modifier
            .background(Color(0x55FFFFFF), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = textColor.copy(alpha = 0.7f), fontSize = 9.sp)
        Text(value, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        if (sub != null) {
            Text(sub, color = textColor.copy(alpha = 0.6f), fontSize = 9.sp)
        }
    }
}
