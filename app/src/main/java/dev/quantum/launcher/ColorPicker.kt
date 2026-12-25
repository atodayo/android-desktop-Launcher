package dev.quantum.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val PRESET_COLORS = listOf(
    Color(0xFFF4A6B8), // pink (default)
    Color(0xFFFFFFFF), // white
    Color(0xFF4FC3F7), // blue
    Color(0xFFB388FF), // violet
    Color(0xFF80CBC4), // teal
    Color(0xFFFFB74D), // orange
    Color(0xFFAED581), // green
    Color(0xFFE57373), // red
)

/** HSV→Color */
private fun hsvToColor(h: Float, s: Float, v: Float): Color {
    val c = v * s
    val x = c * (1 - kotlin.math.abs((h / 60f) % 2f - 1f))
    val m = v - c
    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r1 + m, g1 + m, b1 + m, 1f)
}

/** Color→HSV */
private fun colorToHsv(color: Color): Triple<Float, Float, Float> {
    val r = color.red
    val g = color.green
    val b = color.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val d = max - min
    val h = when {
        d == 0f -> 0f
        max == r -> 60f * (((g - b) / d) % 6f)
        max == g -> 60f * (((b - r) / d) + 2f)
        else -> 60f * (((r - g) / d) + 4f)
    }.let { if (it < 0) it + 360f else it }
    val s = if (max == 0f) 0f else d / max
    return Triple(h, s, max)
}

@Composable
fun MiniColorPicker(
    initial: Color,
    onPick: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    val initHsv = remember(initial) { colorToHsv(initial) }
    var hue by remember { mutableFloatStateOf(initHsv.first) }
    var sat by remember { mutableFloatStateOf(initHsv.second) }
    var val_ by remember { mutableFloatStateOf(initHsv.third) }

    fun emit() {
        onPick(hsvToColor(hue, sat, val_))
    }

    Column(modifier) {
        // カラーホイール
        Box(
            Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            val dens = LocalDensity.current
            Canvas(
                Modifier
                    .size(160.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val dx = pos.x - c.x
                            val dy = pos.y - c.y
                            val r = hypot(dx, dy)
                            val maxR = size.width / 2f
                            hue = ((atan2(dy, dx) * 180f / Math.PI.toFloat()) + 360f) % 360f
                            sat = (r / maxR).coerceIn(0f, 1f)
                            emit()
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val pos = change.position
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val dx = pos.x - c.x
                            val dy = pos.y - c.y
                            val r = hypot(dx, dy)
                            val maxR = size.width / 2f
                            hue = ((atan2(dy, dx) * 180f / Math.PI.toFloat()) + 360f) % 360f
                            sat = (r / maxR).coerceIn(0f, 1f)
                            emit()
                        }
                    }
            ) {
                val radius = size.minDimension / 2f
                // 色相リング
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Red, Color.Yellow, Color.Green,
                            Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                        ),
                        center = center
                    ),
                    radius = radius,
                    center = center
                )
                // 彩度・明度の内側（白→色→黒っぽく）
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White, hsvToColor(hue, 1f, 1f), Color.Black),
                        center = center,
                        radius = radius * 0.78f
                    ),
                    radius = radius * 0.78f,
                    center = center
                )
                // 選択カーソル
                val ang = Math.toRadians(hue.toDouble())
                val cur = Offset(
                    center.x + (radius * 0.85f) * cos(ang).toFloat() * sat + (radius * 0.15f) * cos(ang).toFloat(),
                    center.y + (radius * 0.85f) * sin(ang).toFloat() * sat + (radius * 0.15f) * sin(ang).toFloat()
                )
                drawCircle(Color.White, radius = 6.dp.toPx(), center = cur)
                drawCircle(Color.Black.copy(alpha = 0.5f), radius = 6.dp.toPx(), center = cur, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
            }
        }

        // 明度スライダー
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("明度", color = Color(0xCCFFFFFF), fontSize = 11.sp)
            Spacer(Modifier.size(8.dp))
            Slider(
                value = val_,
                onValueChange = {
                    val_ = it
                    emit()
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = hsvToColor(hue, sat, 1f),
                    inactiveTrackColor = Color(0x33FFFFFF)
                ),
                modifier = Modifier.weight(1f)
            )
            Text("${(val_ * 100).toInt()}%", color = Color.White, fontSize = 11.sp)
        }

        // プリセット
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PRESET_COLORS.forEach { c ->
                Box(
                    Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(1.dp, Color(0x55FFFFFF), CircleShape)
                        .clickable {
                            val hsv = colorToHsv(c)
                            hue = hsv.first
                            sat = hsv.second
                            val_ = hsv.third
                            emit()
                        }
                )
            }
        }
    }
}
