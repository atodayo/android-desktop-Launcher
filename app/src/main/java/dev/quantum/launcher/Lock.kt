@file:OptIn(ExperimentalMaterial3Api::class)

package dev.quantum.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HexAvatar() {
    Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f * 0.95f
            val path = Path()
            for (i in 0..5) {
                val a = Math.toRadians(60.0 * i - 90.0).toFloat()
                val p = Offset(center.x + r * cos(a), center.y + r * sin(a))
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            drawPath(path, Color(0xFF1B1A24))
            drawPath(path, Brush.linearGradient(listOf(QBlue, QViolet)), style = Stroke(2.dp.toPx()))
        }
        AtomLogo(Modifier.size(46.dp), spin = true)
    }
}

@Composable
private fun ClockBlock(
    hour: String, minute: String, date: String,
    hourSize: TextUnit, minuteSize: TextUnit,
    hourColor: Color = Color(0xFFF4A6B8)
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.Top) {
            Text(hour, color = hourColor, fontSize = hourSize, fontWeight = FontWeight.Black)
            Text(
                minute, color = Color.White, fontSize = minuteSize, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 14.dp)
            )
        }
        Text(date, color = Color(0xAAFFFFFF), fontSize = 12.sp)
    }
}

@Composable
private fun LoginBlock(
    hasPassword: Boolean,
    pw: String,
    onPw: (String) -> Unit,
    err: String,
    onSubmit: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HexAvatar()
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.app_name), color = Color.White, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        TextField(
            value = pw,
            onValueChange = onPw,
            singleLine = true,
            placeholder = { Text(stringResource(if (hasPassword) R.string.pw_enter else R.string.pw_new)) },
            leadingIcon = { QIcon(Icons.Filled.Lock, 16.dp) },
            trailingIcon = {
                IconButton(onClick = onSubmit) { QIcon(Icons.Filled.ArrowForward, 18.dp) }
            },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            shape = RoundedCornerShape(50),
            colors = fieldColors(),
            modifier = Modifier.width(280.dp)
        )
        if (err.isNotEmpty()) {
            Text(err, color = Color(0xFFFF8A9B), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun LockScreen(
    hasPassword: Boolean,
    hour: String,
    minute: String,
    date: String,
    onSetPassword: (String) -> Unit,
    onCheck: (String) -> Boolean,
    onUnlock: () -> Unit,
    lang: String,
    onLang: (String) -> Unit,
    particlesOn: Boolean = false,
    season: Season = Season.SPRING,
    sysWidgetOn: Boolean = false,
    clockColor: Color = Color(0xFFF4A6B8),
    clockPos: String = "center",
    clockX: Float = 0.5f,
    clockY: Float = 0.35f,
    clockSize: String = "medium",
    clockRot: Float = 0f,
    showClock: Boolean = true,
    showWidget: Boolean = true,
    showLogin: Boolean = true,
    onClockXY: (Float, Float) -> Unit = { _, _ -> }
) {
    var pw by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    val tooShort = stringResource(R.string.pw_too_short)
    val wrongPw = stringResource(R.string.pw_wrong)

    fun submit() {
        if (!hasPassword) {
            if (pw.length >= 4) {
                onSetPassword(pw)
                onUnlock()
            } else {
                err = tooShort
            }
        } else if (onCheck(pw)) {
            onUnlock()
        } else {
            err = wrongPw
            pw = ""
        }
    }

    val hourSp: TextUnit = when (clockSize) {
        "small" -> 64.sp
        "large" -> 112.sp
        else -> 88.sp
    }
    val minSp: TextUnit = when (clockSize) {
        "small" -> 22.sp
        "large" -> 38.sp
        else -> 30.sp
    }

    Box(Modifier.fillMaxSize()) {
        LocalBackdrop.current?.let { BackdropLayer(it) }
        Box(Modifier.fillMaxSize().background(Color(0x99000000)))

        if (particlesOn) {
            SeasonalParticles(season, Modifier.fillMaxSize())
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth > maxHeight

            // 時計＋ウィジェットブロック（自由配置）
            if (showClock || (showWidget && sysWidgetOn)) {
                val xCur by rememberUpdatedState(clockX)
                val yCur by rememberUpdatedState(clockY)
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .graphicsLayer {
                            translationX = (xCur * maxWidth.value - 60f).dp.value * density
                            translationY = (yCur * maxHeight.value - 40f).dp.value * density
                            rotationZ = clockRot
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val nx = (xCur + dragAmount.x / maxWidth.toPx()).coerceIn(0.05f, 0.95f)
                                val ny = (yCur + dragAmount.y / maxHeight.toPx()).coerceIn(0.05f, 0.95f)
                                onClockXY(nx, ny)
                            }
                        }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (showClock) {
                            ClockBlock(hour, minute, date, hourSp, minSp, clockColor)
                        }
                        if (showWidget && sysWidgetOn) {
                            if (showClock) Spacer(Modifier.height(14.dp))
                            SystemWidget()
                        }
                    }
                }
            }

            // ログイン
            if (showLogin) {
                if (wide) {
                    Row(
                        Modifier.align(Alignment.CenterEnd).padding(24.dp).imePadding(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LoginBlock(hasPassword, pw, { pw = it; err = "" }, err) { submit() }
                    }
                } else {
                    Column(
                        Modifier.align(Alignment.Center).padding(24.dp).imePadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!showClock && !(showWidget && sysWidgetOn)) {
                            // 時計なしならログインだけ中央
                        }
                        LoginBlock(hasPassword, pw, { pw = it; err = "" }, err) { submit() }
                    }
                }
            }
        }

        LanguagePill(
            current = lang,
            onSelect = onLang,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(16.dp)
        )
    }
}
