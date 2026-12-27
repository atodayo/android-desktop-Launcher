@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)

package dev.quantum.launcher

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings as SettingsIcon
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// ---------- 共通パーツ ----------

@Composable
fun QIcon(v: ImageVector, size: Dp = 14.dp, tint: Color = Color.White) {
    Icon(v, contentDescription = null, modifier = Modifier.size(size), tint = tint)
}

@Composable
fun Pill(
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val m = if (onClick != null) modifier.bounceClickable(onClick) else modifier
    GlassBox(m, RoundedCornerShape(50)) {
        Row(
            Modifier
                .background(if (active) Color(0x778B7CFF) else Color.Transparent)
                .padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            content = content
        )
    }
}

@Composable
fun AppIcon(pkg: String, size: Dp, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val bmp = remember(pkg) {
        runCatching {
            ctx.packageManager.getApplicationIcon(pkg).toBitmap(120, 120).asImageBitmap()
        }.getOrNull()
    }
    if (bmp != null) {
        Image(bmp, contentDescription = null, modifier = modifier.size(size))
    } else {
        Box(modifier.size(size).background(Color.Gray, CircleShape))
    }
}

@Composable
fun fieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color(0x33FFFFFF),
    unfocusedContainerColor = Color(0x26FFFFFF),
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = Color.White,
    focusedPlaceholderColor = Color(0x99FFFFFF),
    unfocusedPlaceholderColor = Color(0x99FFFFFF),
    focusedLeadingIconColor = Color.White,
    unfocusedLeadingIconColor = Color.White,
    focusedTrailingIconColor = Color.White,
    unfocusedTrailingIconColor = Color.White
)

fun openSettings(ctx: Context, action: String) {
    runCatching {
        ctx.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

// ---------- 上バー ----------

@Composable
fun TopBar(
    date: String,
    time: String,
    battery: Int,
    dnd: Boolean,
    onGroup: () -> Unit,
    onBell: () -> Unit,
    onPower: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .displayCutoutPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Pill {
            AtomLogo(Modifier.size(14.dp))
            Text(stringResource(R.string.app_short), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Pill(onClick = onGroup) {
                QIcon(Icons.Filled.Wifi, 13.dp)
                QIcon(Icons.Filled.Bluetooth, 13.dp)
                QIcon(Icons.Filled.VolumeUp, 13.dp)
            }
            Pill {
                QIcon(Icons.Filled.BatteryFull, 13.dp)
                Text("$battery%", color = Color.White, fontSize = 10.sp, maxLines = 1)
                Text(time, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(date, color = Color(0xAAFFFFFF), fontSize = 10.sp, maxLines = 1)
            }
            Pill(active = dnd, onClick = onBell) {
                QIcon(if (dnd) Icons.Filled.NotificationsOff else Icons.Filled.Notifications, 14.dp)
            }
            Pill(onClick = onPower) {
                QIcon(Icons.Filled.PowerSettingsNew, 14.dp)
            }
        }
    }
}

// ---------- タスクバー ----------

private val DOCK_PITCH = 44.dp

/** タスクバーの上に積もる雪（amount で積もり具合 0..1 を制御） */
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

@Composable
fun DockApp(
    pkg: String,
    liftTarget: Float,
    dragging: Boolean,
    dragOffset: Float,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onRemove: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val slop = LocalViewConfiguration.current.touchSlop
    var menu by remember { mutableStateOf(false) }
    var moved by remember { mutableStateOf(false) }
    var suppress by remember { mutableStateOf(false) }

    var entered by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val appear by animateFloatAsState(
        targetValue = if (entered && !removing) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 380f),
        label = "dockAppear"
    )

    val lift by animateFloatAsState(
        targetValue = if (dragging) 10f else liftTarget,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
        label = "dockLift"
    )
    val scale by animateFloatAsState(
        targetValue = if (dragging) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "dockScale"
    )

    Box(
        Modifier
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer {
                val ap = 0.4f + 0.6f * appear
                translationY = -lift * density
                translationX = if (dragging) dragOffset else 0f
                scaleX = scale * ap
                scaleY = scale * ap
                alpha = appear.coerceIn(0f, 1f)
            }
    ) {
        AppIcon(
            pkg, 34.dp,
            Modifier
                .padding(5.dp)
                .clip(RoundedCornerShape(9.dp))
                .clickable { if (!suppress) launchApp(ctx, pkg) }
                .pointerInput(pkg) {
                    var total = 0f
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            total = 0f
                            moved = false
                            suppress = true
                            onDragStart()
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            total += amount.x
                            if (kotlin.math.abs(total) > slop) moved = true
                            onDrag(amount.x)
                        },
                        onDragEnd = {
                            if (!moved) menu = true
                            onDragEnd()
                            scope.launch {
                                delay(300)
                                suppress = false
                            }
                        },
                        onDragCancel = {
                            onDragEnd()
                            scope.launch {
                                delay(300)
                                suppress = false
                            }
                        }
                    )
                }
        )
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.remove_from_dock)) },
                onClick = {
                    menu = false
                    removing = true
                    scope.launch {
                        delay(200)
                        onRemove()
                    }
                }
            )
        }
    }
}

@Composable
fun Taskbar(
    dock: List<String>,
    maxW: Dp,
    onSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onRemove: (String) -> Unit,
    onMove: (String, String) -> Unit,
    onCommit: () -> Unit,
    snow: Boolean = false
) {
    val dens = LocalDensity.current
    val pitch = with(dens) { DOCK_PITCH.toPx() }
    val pad = with(dens) { 5.dp.toPx() }
    val sepW = with(dens) { 9.dp.toPx() }

    var pointerX by remember { mutableStateOf<Float?>(null) }
    var draggingPkg by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val currentDock by rememberUpdatedState(dock)

    var barWidthPx by remember { mutableStateOf(0) }

    fun liftFor(centerX: Float): Float {
        val p = pointerX ?: return 0f
        val d = kotlin.math.abs(p - centerX) / pitch
        return if (d > 2.6f) 0f else 7f * kotlin.math.exp(-(d / 1.4f) * (d / 1.4f))
    }

    val snowAmount = remember { Animatable(0.2f) }

    LaunchedEffect(snow, dock.size) {
        if (!snow) {
            snowAmount.snapTo(0f)
            return@LaunchedEffect
        }
        snowAmount.snapTo(0.1f)
        snowAmount.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 4000, easing = LinearEasing)
        )
        while (isActive) {
            snowAmount.animateTo(0.4f, tween(8000, easing = LinearEasing))
            snowAmount.animateTo(1f, tween(8000, easing = LinearEasing))
        }
    }

    Box(
        Modifier.wrapContentSize(Alignment.BottomCenter),
        contentAlignment = Alignment.BottomCenter
    ) {
        GlassBox(
            Modifier.widthIn(max = maxW).animateContentSize(),
            RoundedCornerShape(22.dp),
            offFill = Color(0xAA16151F)
        ) {
            Box {
                Row(
                    Modifier
                        .wrapContentWidth()
                        .onSizeChanged { barWidthPx = it.width }
                        .horizontalScroll(rememberScrollState())
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                                    val c = ev.changes.firstOrNull()
                                    pointerX = when {
                                        c == null || ev.type == PointerEventType.Exit -> null
                                        c.type == PointerType.Touch -> if (c.pressed) c.position.x else null
                                        else -> c.position.x
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 5.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val settingsLift by animateFloatAsState(
                        targetValue = liftFor(pad + pitch / 2f),
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
                        label = "settingsLift"
                    )
                    Box(
                        Modifier
                            .bounceClickable(onOpenSettings)
                            .size(44.dp)
                            .graphicsLayer { translationY = -settingsLift * density }
                            .clip(RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        AppLogo(Modifier.size(24.dp))
                    }

                    val searchLift by animateFloatAsState(
                        targetValue = liftFor(pad + pitch + pitch / 2f),
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
                        label = "searchLift"
                    )
                    Box(
                        Modifier
                            .bounceClickable(onSearch)
                            .size(44.dp)
                            .graphicsLayer { translationY = -searchLift * density }
                            .clip(RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        QIcon(Icons.Filled.Search, 22.dp)
                    }
                    if (dock.isNotEmpty()) {
                        Box(
                            Modifier
                                .padding(horizontal = 4.dp)
                                .width(1.dp)
                                .height(26.dp)
                                .background(Color(0x33FFFFFF))
                        )
                    }
                    dock.forEachIndexed { i, pkg ->
                        key(pkg) {
                            val cx = pad + pitch * 2 + (if (dock.isNotEmpty()) sepW else 0f) + i * pitch + pitch / 2f
                            val targetX: Float = i * pitch + if (draggingPkg == pkg) dragOffset else 0f
                            val animX by animateFloatAsState(
                                targetValue = targetX,
                                animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
                                label = "dockItemX_$pkg"
                            )
                            Box(Modifier.graphicsLayer { translationX = animX - i * pitch }) {
                                DockApp(
                                    pkg = pkg,
                                    liftTarget = liftFor(cx),
                                    dragging = draggingPkg == pkg,
                                    dragOffset = 0f,
                                    onDragStart = {
                                        draggingPkg = pkg
                                        dragOffset = 0f
                                    },
                                    onDrag = { dx: Float ->
                                        dragOffset += dx
                                        val list = currentDock
                                        val idx = list.indexOf(pkg)
                                        if (dragOffset > pitch / 2f && idx >= 0 && idx < list.lastIndex) {
                                            onMove(pkg, list[idx + 1])
                                            dragOffset -= pitch
                                        } else if (dragOffset < -pitch / 2f && idx > 0) {
                                            onMove(pkg, list[idx - 1])
                                            dragOffset += pitch
                                        }
                                    },
                                    onDragEnd = {
                                        draggingPkg = null
                                        dragOffset = 0f
                                        onCommit()
                                    },
                                    onRemove = { onRemove(pkg) }
                                )
                            }
                        }
                    }
                }

                if (snow && barWidthPx > 0) {
                    SnowCap(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .width(with(dens) { barWidthPx.toDp() })
                            .height(14.dp)
                            .offset(y = (-9).dp)
                            .padding(horizontal = 14.dp),
                        amount = snowAmount.value
                    )
                }
            }
        }
    }
}

// ---------- 検索（中央ウィンドウ＋グリッド） ----------

@Composable
fun AppGridCell(
    app: AppItem,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Color(0x22FFFFFF) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) Color(0x66FFFFFF) else Color.Transparent,
                shape = shape
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIcon(app.pkg, 42.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            app.label,
            color = Color.White,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SearchScreen(
    apps: List<AppItem>,
    dock: List<String>,
    onClose: () -> Unit,
    onToggle: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPower: () -> Unit
) {
    val ctx = LocalContext.current
    var q by remember { mutableStateOf("") }
    var menuFor by remember { mutableStateOf<String?>(null) }
    val fr = remember { FocusRequester() }
    BackHandler(onBack = onClose)
    val list = remember(apps, q) {
        if (q.isBlank()) apps else apps.filter { it.label.contains(q.trim(), ignoreCase = true) }
    }

    Box(
        Modifier
            .fillMaxSize()
            .padding(bottom = 80.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose)
        )
        GlassBox(
            Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.86f)
                .height(480.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            RoundedCornerShape(22.dp),
            offFill = Color(0xF0161520),
            extraDim = Color(0x44000000)
        ) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                TextField(
                    value = q,
                    onValueChange = { q = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            stringResource(R.string.search_placeholder),
                            fontSize = 13.sp,
                            color = Color(0x99FFFFFF)
                        )
                    },
                    leadingIcon = { QIcon(Icons.Filled.Search, 16.dp) },
                    textStyle = TextStyle(fontSize = 13.sp),
                    shape = RoundedCornerShape(14.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x33FFFFFF),
                        unfocusedContainerColor = Color(0x26FFFFFF),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Color.White,
                        focusedLeadingIconColor = Color(0xCCFFFFFF),
                        unfocusedLeadingIconColor = Color(0xCCFFFFFF)
                    ),
                    modifier = Modifier.fillMaxWidth().height(46.dp).focusRequester(fr)
                )

                Spacer(Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list, key = { it.pkg }) { app ->
                        Box(Modifier.fillMaxWidth()) {
                            AppGridCell(
                                app = app,
                                selected = menuFor == app.pkg,
                                onClick = {
                                    if (menuFor == null) {
                                        launchApp(ctx, app.pkg)
                                        onClose()
                                    } else {
                                        menuFor = null
                                    }
                                },
                                onLongClick = { menuFor = app.pkg }
                            )
                            DropdownMenu(
                                expanded = menuFor == app.pkg,
                                onDismissRequest = { menuFor = null }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            stringResource(
                                                if (app.pkg in dock) R.string.remove_from_dock
                                                else R.string.add_to_dock
                                            )
                                        )
                                    },
                                    onClick = {
                                        menuFor = null
                                        onToggle(app.pkg)
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(QBlue, QViolet))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("A", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(7.dp))
                        Text("Atlas", color = Color.White, fontSize = 11.sp)
                    }
                    Text(
                        stringResource(R.string.search_hint),
                        color = Color(0x88FFFFFF),
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            Toast.makeText(ctx, "Coming soon", Toast.LENGTH_SHORT).show()
                        }) {
                            QIcon(Icons.Filled.SettingsIcon, 18.dp)
                        }
                        IconButton(onClick = onOpenPower) {
                            QIcon(Icons.Filled.PowerSettingsNew, 18.dp)
                        }
                    }
                }
            }
        }
    }
}
