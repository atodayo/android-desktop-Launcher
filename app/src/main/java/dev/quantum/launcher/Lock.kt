@file:OptIn(ExperimentalMaterial3Api::class)

package dev.quantum.launcher

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
    clockPos: String = "center"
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

    Box(Modifier.fillMaxSize()) {
        LocalBackdrop.current?.let { BackdropLayer(it) }
        Box(Modifier.fillMaxSize().background(Color(0x99000000)))

        if (particlesOn) {
            SeasonalParticles(season, Modifier.fillMaxSize())
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth > maxHeight
            if (wide) {
                Row(
                    Modifier.align(Alignment.Center).padding(24.dp).imePadding(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(56.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ClockBlock(hour, minute, date, 76.sp, 28.sp, clockColor)
                        if (sysWidgetOn) {
                            Spacer(Modifier.height(16.dp))
                            SystemWidget()
                        }
                    }
                    LoginBlock(hasPassword, pw, { pw = it; err = "" }, err) { submit() }
                }
            } else {
                // 時計ブロックのアニメーション付き縦位置
                val targetOffset = when (clockPos) {
                    "top" -> -maxHeight.value * 0.30f
                    "bottom" -> maxHeight.value * 0.30f
                    else -> 0f
                }
                val offsetY by animateDpAsState(
                    targetValue = targetOffset.dp,
                    animationSpec = tween(450),
                    label = "clockPosAnim"
                )
                Column(
                    Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .imePadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        Modifier
                            .padding(top = if (offsetY < 0.dp) offsetY else 0.dp, bottom = if (offsetY > 0.dp) offsetY else 0.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ClockBlock(hour, minute, date, 88.sp, 30.sp, clockColor)
                        if (sysWidgetOn) {
                            Spacer(Modifier.height(14.dp))
                            SystemWidget()
                        }
                    }
                    if (clockPos == "center") {
                        Spacer(Modifier.height(28.dp))
                        LoginBlock(hasPassword, pw, { pw = it; err = "" }, err) { submit() }
                    }
                }
                if (clockPos != "center") {
                    val loginOffset by animateDpAsState(
                        targetValue = if (clockPos == "top") (maxHeight.value * 0.20f).dp else -(maxHeight.value * 0.20f).dp,
                        animationSpec = tween(450),
                        label = "loginPosAnim"
                    )
                    Box(
                        Modifier
                            .align(Alignment.Center)
                            .padding(top = if (loginOffset > 0.dp) loginOffset else 0.dp, bottom = if (loginOffset < 0.dp) -loginOffset else 0.dp)
                            .imePadding(),
                        contentAlignment = Alignment.Center
                    ) {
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
