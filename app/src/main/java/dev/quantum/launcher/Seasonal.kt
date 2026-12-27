package dev.quantum.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.random.Random

private data class SeasonalParticle(
    val x: Float,
    val phase: Float,
    val speed: Float,
    val drift: Float,
    val size: Float,
    val spin: Float,
    val shade: Float
)

@Composable
fun SeasonalParticles(season: Season, modifier: Modifier = Modifier) {
    val particles = remember(season) {
        val r = Random(season.ordinal * 97 + 13)
        val count = when (season) {
            Season.WINTER -> 70
            Season.AUTUMN -> 42
            Season.SPRING -> 42
            Season.SUMMER -> 16
            else -> 0
        }
        List(count) {
            SeasonalParticle(
                x = r.nextFloat(),
                phase = r.nextFloat(),
                speed = when (season) {
                    Season.SUMMER -> 0.18f + r.nextFloat() * 0.22f
                    else -> 0.45f + r.nextFloat() * 0.65f
                },
                drift = 0.03f + r.nextFloat() * 0.09f,
                size = 0.5f + r.nextFloat() * 1.3f,
                spin = -1f + r.nextFloat() * 2f,
                shade = r.nextFloat()
            )
        }
    }

    // 経過時間を無限に積算（リセットしないのでワープ切れが起きない）
    var seconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { frame ->
                if (last != 0L) {
                    seconds += (frame - last) / 1_000_000_000f
                }
                last = frame
            }
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        particles.forEach { p ->
            when (season) {
                Season.WINTER -> {
                    // ゆっくり落ちて、ほんの少し左右にふわふわ揺れる雪（小さめ・発光控えめ）
                    val travel = seconds * p.speed * 0.055f
                    val yNorm = (p.phase + travel) % 1f
                    val y = yNorm * (h + 80.dp.toPx()) - 40.dp.toPx()

                    val sway = sin(seconds * 0.65f * (0.5f + p.speed) + p.phase * 6.28f)
                    val x = (p.x + sway * 0.022f) * w

                    val radius = (1.4f + p.size * 2.0f).dp.toPx()
                    val alpha = 0.35f + 0.45f * p.shade

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFE3E9F2).copy(alpha = alpha),
                                Color(0xFFDCE3EC).copy(alpha = alpha * 0.25f),
                                Color.Transparent
                            ),
                            center = Offset(x, y),
                            radius = radius * 1.5f
                        ),
                        radius = radius * 1.5f,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = Color(0xFFF2F4F8).copy(alpha = alpha),
                        radius = radius * 0.48f,
                        center = Offset(x, y)
                    )
                }

                Season.AUTUMN -> {
                    val travel = seconds * p.speed * 0.09f
                    val yNorm = (p.phase + travel) % 1f
                    val y = yNorm * (h + 80.dp.toPx()) - 40.dp.toPx()
                    val sway = sin(seconds * 1.1f * (0.6f + p.speed) + p.phase * 6.28f)
                    val x = (p.x + sway * p.drift) * w

                    val leafW = (5f + p.size * 4f).dp.toPx()
                    val leafH = leafW * 0.55f
                    val colors = listOf(
                        Color(0xFFFF8A3D),
                        Color(0xFFE25822),
                        Color(0xFFC9A227),
                        Color(0xFFD9772B)
                    )
                    val color = colors[(p.shade * colors.size.toFloat()).toInt().coerceIn(0, colors.lastIndex)]
                    rotate(
                        degrees = p.spin * seconds * 90f + p.phase * 180f,
                        pivot = Offset(x, y)
                    ) {
                        drawOval(
                            color = color.copy(alpha = 0.75f),
                            topLeft = Offset(x - leafW / 2f, y - leafH / 2f),
                            size = Size(leafW, leafH)
                        )
                    }
                }

                Season.SPRING -> {
                    val travel = seconds * p.speed * 0.09f
                    val yNorm = (p.phase + travel) % 1f
                    val y = yNorm * (h + 80.dp.toPx()) - 40.dp.toPx()
                    val sway = sin(seconds * 1.0f * (0.6f + p.speed) + p.phase * 6.28f)
                    val x = (p.x + sway * p.drift) * w

                    val petal = (4f + p.size * 3f).dp.toPx()
                    val colors = listOf(
                        Color(0xFFFFC1D9),
                        Color(0xFFFF9EC4),
                        Color(0xFFF7B7D2),
                        Color(0xFFFFD6E7)
                    )
                    val color = colors[(p.shade * colors.size.toFloat()).toInt().coerceIn(0, colors.lastIndex)]
                    rotate(
                        degrees = p.spin * seconds * 60f + p.phase * 360f,
                        pivot = Offset(x, y)
                    ) {
                        drawOval(
                            color = color.copy(alpha = 0.8f),
                            topLeft = Offset(x - petal / 2f, y - petal * 0.35f),
                            size = Size(petal, petal * 0.7f)
                        )
                    }
                }

                Season.SUMMER -> {
                    // 蛍：画面内をゆっくり漂い、明滅する
                    val cx = (p.x + sin(seconds * 0.35f * (0.5f + p.speed) + p.phase * 6.28f) * 0.08f)
                    val cy = (p.phase + sin(seconds * 0.25f * (0.5f + p.speed) + p.x * 6.28f) * 0.10f)
                    val x = cx * w
                    val y = ((cy % 1f + 1f) % 1f) * h

                    val glow = 0.35f + 0.65f * ((sin(seconds * 1.2f + p.shade * 6.28f) + 1f) / 2f)
                    val radius = (1.6f + p.size * 2.2f).dp.toPx()

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFEAFF9C).copy(alpha = 0.9f * glow),
                                Color(0xFFB6FF5C).copy(alpha = 0.35f * glow),
                                Color.Transparent
                            ),
                            center = Offset(x, y),
                            radius = radius * 2.2f
                        ),
                        radius = radius * 2.2f,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = Color(0xFFF6FFD0).copy(alpha = glow),
                        radius = radius * 0.45f,
                        center = Offset(x, y)
                    )
                }

                else -> Unit
            }
        }
    }
}
