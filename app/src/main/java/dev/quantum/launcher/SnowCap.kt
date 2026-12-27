package dev.quantum.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

@Composable
fun SnowCap(modifier: Modifier = Modifier, amount: Float) {
    val snowTop = Color(0xFFE3E9F2)
    val snowBottom = Color(0xFFC8D2E0)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val a = amount.coerceIn(0f, 1f)

        val leftInset = w * 0.04f * (1f - a)
        val rightInset = w * 0.04f * (1f - a)
        val left = leftInset
        val right = w - rightInset
        val span = right - left

        val baseH = h * (0.12f + 0.35f * a)

        val path = Path()
        path.moveTo(left, h)

        path.cubicTo(
            left + span * 0.005f, baseH + h * 0.18f * a,
            left + span * 0.02f, baseH + h * 0.08f * a,
            left + span * 0.05f, baseH
        )
        path.quadraticBezierTo(left + span * 0.15f, baseH - h * 0.04f * a, left + span * 0.28f, baseH + h * 0.02f * a)
        path.quadraticBezierTo(left + span * 0.42f, baseH + h * 0.06f * a, left + span * 0.58f, baseH)
        path.quadraticBezierTo(left + span * 0.72f, baseH - h * 0.05f * a, left + span * 0.85f, baseH - h * 0.02f * a)
        path.quadraticBezierTo(left + span * 0.92f, baseH - h * 0.18f * a, left + span * 0.96f, baseH - h * 0.06f * a)
        path.cubicTo(
            left + span * 0.985f, baseH + h * 0.08f * a,
            left + span * 0.995f, baseH + h * 0.18f * a,
            right, h
        )
        path.close()
        drawPath(
            path,
            Brush.verticalGradient(
                colors = listOf(snowTop, snowBottom),
                startY = 0f,
                endY = h
            )
        )
    }
}
