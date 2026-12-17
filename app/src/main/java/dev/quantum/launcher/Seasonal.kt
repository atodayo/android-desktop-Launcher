package dev.quantum.launcher

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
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
    // 夏はパーティクル無し
    if (season == Season.SUMMER) return

    val particles = remember(season) {
        val r = Random(season.ordinal * 97 + 13)
        val count = if (season == Season.WINTER) 52 else 36
        List(count) {
            SeasonalParticle(
                x = r.nextFloat(),
                phase = r.nextFloat(),
                speed = 0.55f + r.nextFloat() * 0.75f,
                drift = 0.03f + r.nextFloat() * 0.10f,
                size = 0.6f + r.nextFloat() * 1.2f,
                spin = -1f + r.nextFloat() * 2f,
                shade = r.nextFloat()
            )
        }
    }

    val t = rememberInfiniteTransition(label = "seasonal")
    val progress by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "fall"
    )

    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        particles.forEach { p ->
            val yNorm = (p.phase + progress * p.speed) % 1f
            val y = yNorm * (h + 60.dp.toPx()) - 30.dp.toPx()
            val sway = sin(progress * 2f * PI.toFloat() * (1.2f + p.speed) + p.phase * 6.28f)
            val x = (p.x + sway * p.drift) * w

            when (season) {
                Season.WINTER -> {
                    val radius = (1.2f + p.size * 1.8f).dp.toPx()
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f + 0.55f * p.shade),
                        radius = radius,
                        center = Offset(x, y)
                    )
                }

                Season.AUTUMN -> {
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
                        degrees = p.spin * 360f * progress + p.phase * 180f,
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
                    val petal = (4f + p.size * 3f).dp.toPx()
                    val colors = listOf(
                        Color(0xFFFFC1D9),
                        Color(0xFFFF9EC4),
                        Color(0xFFF7B7D2),
                        Color(0xFFFFD6E7)
                    )
                    val color = colors[(p.shade * colors.size.toFloat()).toInt().coerceIn(0, colors.lastIndex)]
                    rotate(
                        degrees = p.spin * 240f * progress + p.phase * 360f,
                        pivot = Offset(x, y)
                    ) {
                        drawOval(
                            color = color.copy(alpha = 0.8f),
                            topLeft = Offset(x - petal / 2f, y - petal * 0.35f),
                            size = Size(petal, petal * 0.7f)
                        )
                    }
                }

                else -> Unit
            }
        }
    }
}