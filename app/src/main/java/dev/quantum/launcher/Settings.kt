package dev.quantum.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings as SettingsIcon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val LANGS = listOf("", "en", "ja", "zh-CN", "zh-TW", "ru")

@Composable
fun langName(tag: String): String = when (tag) {
    "en" -> "English"
    "ja" -> "日本語"
    "zh-CN" -> "简体中文"
    "zh-TW" -> "繁體中文"
    "ru" -> "Русский"
    else -> stringResource(R.string.lang_system)
}

@Composable
fun LanguagePill(current: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Pill(onClick = { open = true }) {
            QIcon(Icons.Filled.Language, 14.dp)
            Text(langName(current), color = Color.White, fontSize = 11.sp)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            LANGS.forEach { tag ->
                DropdownMenuItem(
                    text = { Text(langName(tag)) },
                    onClick = { open = false; onSelect(tag) }
                )
            }
        }
    }
}

@Composable
fun glassName(g: GlassStyle): String = stringResource(
    when (g) {
        GlassStyle.Off -> R.string.glass_off
        GlassStyle.Frosted -> R.string.glass_frosted
        GlassStyle.Clear -> R.string.glass_clear
    }
)

@Composable
private fun seasonName(s: Season): String = stringResource(
    when (s) {
        Season.SPRING -> R.string.season_spring
        Season.SUMMER -> R.string.season_summer
        Season.AUTUMN -> R.string.season_autumn
        Season.WINTER -> R.string.season_winter
    }
)

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = QViolet, fontSize = 12.sp,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
    )
}

@Composable
private fun OptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .bounceClickable(onClick)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
        if (selected) QIcon(Icons.Filled.Check, 18.dp, QViolet)
    }
}

@Composable
private fun PositionSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    Column(Modifier.padding(horizontal = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Color(0xCCFFFFFF), fontSize = 12.sp, modifier = Modifier.width(60.dp))
            Slider(
                value = value.toFloat(),
                onValueChange = { onChange(it.toInt()) },
                valueRange = -255f..255f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = QViolet,
                    inactiveTrackColor = Color(0x33FFFFFF)
                ),
                modifier = Modifier.weight(1f)
            )
            Text("$value", color = Color.White, fontSize = 12.sp, modifier = Modifier.width(36.dp))
        }
    }
}

enum class SettingsTab(val labelRes: Int) {
    GENERAL(R.string.tab_general),
    VIDEO(R.string.tab_video),
    DESKTOP(R.string.tab_desktop)
}

@Composable
fun SettingsScreen(
    currentLang: String,
    onLang: (String) -> Unit,
    glass: GlassStyle,
    onGlass: (GlassStyle) -> Unit,
    liquidOpt: Boolean,
    onLiquidOpt: (Boolean) -> Unit,
    bgMode: String,
    onBgMode: (String) -> Unit,
    onPickImage: () -> Unit,
    onPickVideo: () -> Unit,
    particlesOn: Boolean,
    onParticlesOn: (Boolean) -> Unit,
    season: Season,
    onSeason: (Season) -> Unit,
    sysWidgetOn: Boolean,
    onSysWidgetOn: (Boolean) -> Unit,
    sysCpu: Boolean, onSysCpu: (Boolean) -> Unit,
    sysMem: Boolean, onSysMem: (Boolean) -> Unit,
    sysDisk: Boolean, onSysDisk: (Boolean) -> Unit,
    sysBat: Boolean, onSysBat: (Boolean) -> Unit,
    clockColor: Color, onClockColor: (Color) -> Unit,
    sysColor: Color, onSysColor: (Color) -> Unit,
    loginColor: Color, onLoginColor: (Color) -> Unit,
    clockX: Int, onClockX: (Int) -> Unit,
    clockY: Int, onClockY: (Int) -> Unit,
    sysX: Int, onSysX: (Int) -> Unit,
    sysY: Int, onSysY: (Int) -> Unit,
    loginX: Int, onLoginX: (Int) -> Unit,
    loginY: Int, onLoginY: (Int) -> Unit,
    clockSize: String, onClockSize: (String) -> Unit,
    clockRot: Float, onClockRot: (Float) -> Unit,
    showClock: Boolean, onShowClock: (Boolean) -> Unit,
    showWidget: Boolean, onShowWidget: (Boolean) -> Unit,
    showLogin: Boolean, onShowLogin: (Boolean) -> Unit,
    initialTab: SettingsTab,
    onTabChanged: (SettingsTab) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    var tab by remember { mutableStateOf(initialTab) }
    var maximized by remember { mutableStateOf(false) }

    var width by remember { mutableStateOf(560.dp) }
    var height by remember { mutableStateOf(540.dp) }
    val dens = LocalDensity.current

    val minW = 380.dp
    val minH = 340.dp
    val maxW = 1100.dp
    val maxH = 850.dp

    val winW: Dp = if (maximized) maxW else width.coerceIn(minW, maxW)
    val winH: Dp = if (maximized) maxH else height.coerceIn(minH, maxH)

    fun selectTab(t: SettingsTab) {
        tab = t
        onTabChanged(t)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x88000000))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Box {
            GlassBox(
                Modifier
                    .width(winW)
                    .height(winH)
                    .clickable(enabled = false) {},
                RoundedCornerShape(16.dp),
                offFill = Color(0xF2090912),
                extraDim = Color(0x66000000)
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Color(0x22000000))
                            .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QIcon(Icons.Filled.SettingsIcon, 16.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.settings_title),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onMinimize, modifier = Modifier.size(32.dp)) {
                            QIcon(Icons.Filled.Remove, 16.dp)
                        }
                        IconButton(
                            onClick = { maximized = !maximized },
                            modifier = Modifier.size(32.dp)
                        ) {
                            QIcon(Icons.Filled.CropSquare, 14.dp)
                        }
                        IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                            QIcon(Icons.Filled.Close, 16.dp)
                        }
                    }

                    Row(Modifier.fillMaxSize()) {
                        Column(
                            Modifier
                                .width(150.dp)
                                .fillMaxHeight()
                                .background(Color(0x11000000))
                                .padding(vertical = 8.dp)
                        ) {
                            SettingsTab.values().forEach { t ->
                                val selected = t == tab
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { selectTab(t) }
                                        .background(if (selected) Color(0x33FFFFFF) else Color.Transparent)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        stringResource(t.labelRes),
                                        color = if (selected) Color.White else Color(0xCCFFFFFF),
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        Box(
                            Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(Color(0x22FFFFFF))
                        )

                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            when (tab) {
                                SettingsTab.GENERAL -> {
                                    SectionTitle(stringResource(R.string.language))
                                    LANGS.forEach { tag ->
                                        OptionRow(langName(tag), tag == currentLang) { onLang(tag) }
                                    }

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.lock_show_title))
                                    OptionRow(stringResource(R.string.show_clock), showClock) { onShowClock(!showClock) }
                                    OptionRow(stringResource(R.string.show_widget), showWidget) { onShowWidget(!showWidget) }
                                    OptionRow(stringResource(R.string.show_login), showLogin) { onShowLogin(!showLogin) }

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.clock_color_title))
                                    MiniColorPicker(clockColor, onClockColor, Modifier.padding(horizontal = 8.dp))

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.sys_color_title))
                                    MiniColorPicker(sysColor, onSysColor, Modifier.padding(horizontal = 8.dp))

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.login_color_title))
                                    MiniColorPicker(loginColor, onLoginColor, Modifier.padding(horizontal = 8.dp))

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.clock_pos_xy_title))
                                    PositionSlider("X", clockX, onClockX)
                                    PositionSlider("Y", clockY, onClockY)

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.sys_pos_xy_title))
                                    PositionSlider("X", sysX, onSysX)
                                    PositionSlider("Y", sysY, onSysY)

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.login_pos_xy_title))
                                    PositionSlider("X", loginX, onLoginX)
                                    PositionSlider("Y", loginY, onLoginY)

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.clock_size_title))
                                    OptionRow(stringResource(R.string.size_small), clockSize == "small") { onClockSize("small") }
                                    OptionRow(stringResource(R.string.size_medium), clockSize == "medium") { onClockSize("medium") }
                                    OptionRow(stringResource(R.string.size_large), clockSize == "large") { onClockSize("large") }

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.clock_rot_title))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Slider(
                                            value = clockRot,
                                            onValueChange = onClockRot,
                                            valueRange = -15f..15f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = Color.White,
                                                activeTrackColor = QViolet,
                                                inactiveTrackColor = Color(0x33FFFFFF)
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text("${clockRot.toInt()}°", color = Color.White, fontSize = 12.sp)
                                    }
                                }

                                SettingsTab.VIDEO -> {
                                    SectionTitle(stringResource(R.string.bg_title))
                                    OptionRow(stringResource(R.string.bg_cosmic), bgMode == "cosmic") { onBgMode("cosmic") }
                                    OptionRow(stringResource(R.string.bg_photo), bgMode == "image") { onBgMode("image") }
                                    OptionRow(stringResource(R.string.bg_pick), false) { onPickImage() }
                                    OptionRow(stringResource(R.string.bg_video), bgMode == "video") { onBgMode("video") }
                                    OptionRow(stringResource(R.string.bg_pick_video), false) { onPickVideo() }

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.effects_title))
                                    OptionRow(stringResource(R.string.effects_on), particlesOn) { onParticlesOn(true) }
                                    OptionRow(stringResource(R.string.effects_off), !particlesOn) { onParticlesOn(false) }
                                    if (particlesOn) {
                                        Season.values().forEach { s ->
                                            OptionRow(seasonName(s), s == season) { onSeason(s) }
                                        }
                                    }

                                    Spacer(Modifier.height(16.dp))
                                    SectionTitle(stringResource(R.string.sys_widget_title))
                                    OptionRow(stringResource(R.string.effects_on), sysWidgetOn) { onSysWidgetOn(true) }
                                    OptionRow(stringResource(R.string.effects_off), !sysWidgetOn) { onSysWidgetOn(false) }
                                    if (sysWidgetOn) {
                                        OptionRow("CPU", sysCpu) { onSysCpu(!sysCpu) }
                                        OptionRow("MEM", sysMem) { onSysMem(!sysMem) }
                                        OptionRow("DISK", sysDisk) { onSysDisk(!sysDisk) }
                                        OptionRow("BAT", sysBat) { onSysBat(!sysBat) }
                                    }
                                }

                                SettingsTab.DESKTOP -> {
                                    SectionTitle(stringResource(R.string.glass_title))
                                    GlassStyle.values().forEach { g ->
                                        OptionRow(glassName(g), g == glass) { onGlass(g) }
                                    }
                                    if (glass == GlassStyle.Clear) {
                                        Spacer(Modifier.height(8.dp))
                                        SectionTitle(stringResource(R.string.liquid_opt_title))
                                        OptionRow(stringResource(R.string.opt_on), liquidOpt) { onLiquidOpt(true) }
                                        OptionRow(stringResource(R.string.opt_off), !liquidOpt) { onLiquidOpt(false) }
                                        if (!liquidOpt) {
                                            Text(
                                                stringResource(R.string.liquid_opt_warning),
                                                color = Color(0xFFFFB86B),
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!maximized) {
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(10.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val deltaDp = with(dens) { dragAmount.x.toDp() }
                                width = (width + deltaDp).coerceIn(minW, maxW)
                            }
                        }
                )
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(10.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val deltaDp = with(dens) { dragAmount.y.toDp() }
                                height = (height + deltaDp).coerceIn(minH, maxH)
                            }
                        }
                )
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val dx = with(dens) { dragAmount.x.toDp() }
                                val dy = with(dens) { dragAmount.y.toDp() }
                                width = (width + dx).coerceIn(minW, maxW)
                                height = (height + dy).coerceIn(minH, maxH)
                            }
                        }
                )
            }
        }
    }
}
