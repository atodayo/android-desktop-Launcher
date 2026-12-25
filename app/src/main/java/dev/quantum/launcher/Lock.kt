@file:OptIn(ExperimentalMaterial3Api::class)

package dev.quantum.launcher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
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
    hourColor: Color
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
    onSubmit: () -> Unit,
    accentColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HexAvatar()
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.app_name), color = accentColor, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        TextField(
            value = pw,
            onValueChange = onPw,
            singleLine = true,
            placeholder = { Text(stringResource(if (hasPassword) R.string.pw_enter else R.string.pw_new)) },
            leadingIcon = { QIcon(Icons.Filled.Lock, 16.dp, accentColor) },
            trailingIcon = {
                IconButton(onClick = onSubmit) { QIcon(Icons.Filled.ArrowForward, 18.dp, accentColor) }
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
    sysCpu: Boolean = true,
    sysMem: Boolean = true,
    sysDisk: Boolean = true,
    sysBat: Boolean = true,
    onSysCpu: (Boolean) -> Unit = {},
    onSysMem: (Boolean) -> Unit = {},
    onSysDisk: (Boolean) -> Unit = {},
    onSysBat: (Boolean) -> Unit = {},
    clockColor: Color = Color(0xFFF4A6B8),
    sysColor: Color = Color.White,
    loginColor: Color = Color.White,
    onClockColor: (Color) -> Unit = {},
    onSysColor: (Color) -> Unit = {},
    onLoginColor: (Color) -> Unit = {},
    clockX: Int = 0,
    clockY: Int = -120,
    sysX: Int = 0,
    sysY: Int = 0,
    loginX: Int = 0,
    loginY: Int = 0,
    onClockXY: (Int, Int) -> Unit = { _, _ -> },
    onSysXY: (Int, Int) -> Unit = { _, _ -> },
    onLoginXY: (Int, Int) -> Unit = { _, _ -> },
    clockSize: String = "medium",
    onClockSize: (String) -> Unit = {},
    clockRot: Float = 0f,
    showClock: Boolean = true,
    showWidget: Boolean = true,
    showLogin: Boolean = true
) {
    var pw by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    var editMode by remember { mutableStateOf(false) }
    var editingBlock by remember { mutableStateOf("clock") }
    var panelVisible by remember { mutableStateOf(false) }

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

    LaunchedEffect(editMode) {
        if (editMode) {
            panelVisible = true
        } else {
            delay(220)
            panelVisible = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        LocalBackdrop.current?.let { BackdropLayer(it) }
        Box(Modifier.fillMaxSize().background(Color(0x99000000)))

        if (particlesOn) {
            SeasonalParticles(season, Modifier.fillMaxSize())
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val maxW = maxWidth.value
            val maxH = maxHeight.value

            if (showClock) {
                val cx by rememberUpdatedState(clockX)
                val cy by rememberUpdatedState(clockY)
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            translationX = (cx / 255f * maxW * 0.5f).dp.value * density
                            translationY = (cy / 255f * maxH * 0.5f).dp.value * density
                            rotationZ = clockRot
                        }
                        .then(
                            if (editMode) Modifier.pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val nx = (cx + (dragAmount.x / (maxWidth.toPx() * 0.5f) * 255f)).toInt().coerceIn(-255, 255)
                                    val ny = (cy + (dragAmount.y / (maxHeight.toPx() * 0.5f) * 255f)).toInt().coerceIn(-255, 255)
                                    onClockXY(nx, ny)
                                }
                            } else Modifier
                        )
                ) {
                    ClockBlock(hour, minute, date, hourSp, minSp, clockColor)
                }
            }

            if (showWidget && sysWidgetOn) {
                val sx by rememberUpdatedState(sysX)
                val sy by rememberUpdatedState(sysY)
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            translationX = (sx / 255f * maxW * 0.5f).dp.value * density
                            translationY = (sy / 255f * maxH * 0.5f).dp.value * density
                        }
                        .then(
                            if (editMode) Modifier.pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val nx = (sx + (dragAmount.x / (maxWidth.toPx() * 0.5f) * 255f)).toInt().coerceIn(-255, 255)
                                    val ny = (sy + (dragAmount.y / (maxHeight.toPx() * 0.5f) * 255f)).toInt().coerceIn(-255, 255)
                                    onSysXY(nx, ny)
                                }
                            } else Modifier
                        )
                ) {
                    SystemWidget(
                        showCpu = sysCpu,
                        showMem = sysMem,
                        showDisk = sysDisk,
                        showBat = sysBat,
                        textColor = sysColor
                    )
                }
            }

            if (showLogin) {
                val lx by rememberUpdatedState(loginX)
                val ly by rememberUpdatedState(loginY)
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            translationX = (lx / 255f * maxW * 0.5f).dp.value * density
                            translationY = (ly / 255f * maxH * 0.5f).dp.value * density
                        }
                        .then(
                            if (editMode) Modifier.pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val nx = (lx + (dragAmount.x / (maxWidth.toPx() * 0.5f) * 255f)).toInt().coerceIn(-255, 255)
                                    val ny = (ly + (dragAmount.y / (maxHeight.toPx() * 0.5f) * 255f)).toInt().coerceIn(-255, 255)
                                    onLoginXY(nx, ny)
                                }
                            } else Modifier
                        )
                        .imePadding()
                ) {
                    LoginBlock(hasPassword, pw, { pw = it; err = "" }, err, { submit() }, loginColor)
                }
            }
        }

        if (panelVisible) {
            AnimatedVisibility(
                visible = editMode,
                enter = fadeIn(tween(240)) +
                    scaleIn(tween(280), initialScale = 0.94f, transformOrigin = TransformOrigin(1f, 0.5f)),
                exit = fadeOut(tween(180)) +
                    scaleOut(tween(200), targetScale = 0.94f, transformOrigin = TransformOrigin(1f, 0.5f))
            ) {
                Column(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 16.dp, bottom = 80.dp)
                        .background(Color(0xCC000000), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                        .width(280.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    val tabs = listOf(
                        "clock" to stringResource(R.string.edit_clock),
                        "sys" to stringResource(R.string.edit_sys),
                        "login" to stringResource(R.string.edit_login)
                    )
                    val tabWidths = remember { mutableStateMapOf<String, Dp>() }
                    val tabPositions = remember { mutableStateMapOf<String, Dp>() }
                    val dens = LocalDensity.current

                    Box(Modifier.fillMaxWidth()) {
                        val targetX = tabPositions[editingBlock] ?: 0.dp
                        val targetW = tabWidths[editingBlock] ?: 0.dp
                        val animX by animateDpAsState(targetValue = targetX, animationSpec = tween(220), label = "tabX")
                        val animW by animateDpAsState(targetValue = targetW, animationSpec = tween(220), label = "tabW")
                        if (targetW > 0.dp) {
                            Box(
                                Modifier
                                    .offset(x = animX)
                                    .width(animW)
                                    .height(28.dp)
                                    .background(Color(0x55FFFFFF), RoundedCornerShape(8.dp))
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            tabs.forEach { (k, label) ->
                                Text(
                                    label,
                                    color = if (editingBlock == k) Color.White else Color(0xAAFFFFFF),
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .onGloballyPositioned { coords ->
                                            tabWidths[k] = with(dens) { coords.size.width.toDp() }
                                            tabPositions[k] = with(dens) { coords.positionInParent().x.toDp() }
                                        }
                                        .clickable { editingBlock = k }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    when (editingBlock) {
                        "clock" -> {
                            MiniColorPicker(clockColor, onClockColor)
                            PositionSlider("X", clockX) { onClockXY(it, clockY) }
                            PositionSlider("Y", clockY) { onClockXY(clockX, it) }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.clock_size_title),
                                color = QViolet,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "small" to stringResource(R.string.size_small),
                                    "medium" to stringResource(R.string.size_medium),
                                    "large" to stringResource(R.string.size_large)
                                ).forEach { (key, label) ->
                                    val sel = clockSize == key
                                    val bg by animateColorAsState(
                                        targetValue = if (sel) Color(0x55FFFFFF) else Color(0x22FFFFFF),
                                        animationSpec = tween(200),
                                        label = "sizeBg"
                                    )
                                    Text(
                                        label,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(bg, RoundedCornerShape(8.dp))
                                            .clickable { onClockSize(key) }
                                            .padding(vertical = 6.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        "sys" -> {
                            MiniColorPicker(sysColor, onSysColor)
                            PositionSlider("X", sysX) { onSysXY(it, sysY) }
                            PositionSlider("Y", sysY) { onSysXY(sysX, it) }
                            Spacer(Modifier.height(8.dp))
                            Column(horizontalAlignment = Alignment.Start) {
                                SysCheckRow("CPU", sysCpu) { onSysCpu(!sysCpu) }
                                SysCheckRow("MEM", sysMem) { onSysMem(!sysMem) }
                                SysCheckRow("DISK", sysDisk) { onSysDisk(!sysDisk) }
                                SysCheckRow("BAT", sysBat) { onSysBat(!sysBat) }
                            }
                        }
                        "login" -> {
                            MiniColorPicker(loginColor, onLoginColor)
                            PositionSlider("X", loginX) { onLoginXY(it, loginY) }
                            PositionSlider("Y", loginY) { onLoginXY(loginX, it) }
                        }
                    }
                }
            }
        }

        Pill(
            active = editMode,
            onClick = { editMode = !editMode },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Text(
                stringResource(if (editMode) R.string.lock_edit_done else R.string.lock_edit_btn),
                color = Color.White,
                fontSize = 11.sp
            )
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

@Composable
private fun SysCheckRow(label: String, checked: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(if (checked) "✓" else "", color = QViolet, fontSize = 12.sp)
    }
}
