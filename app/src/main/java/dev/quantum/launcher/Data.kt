package dev.quantum.launcher

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import java.security.MessageDigest
import java.util.Locale

data class AppItem(val label: String, val pkg: String)

object Session {
    var unlocked = false
}

enum class Season(val tag: String) {
    SPRING("spring"),
    SUMMER("summer"),
    AUTUMN("autumn"),
    WINTER("winter");

    companion object {
        fun fromTag(tag: String): Season =
            values().firstOrNull { it.tag == tag } ?: SPRING
    }
}

class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("quantum", Context.MODE_PRIVATE)

    fun dock(): List<String> =
        (sp.getString("dock", "") ?: "").split(",").filter { it.isNotBlank() }

    fun saveDock(list: List<String>) {
        sp.edit().putString("dock", list.joinToString(",")).apply()
    }

    fun lang(): String = sp.getString("lang", "") ?: ""
    fun setLang(tag: String) { sp.edit().putString("lang", tag).apply() }

    fun glass(): String = sp.getString("glass", "frosted") ?: "frosted"
    fun setGlass(tag: String) { sp.edit().putString("glass", tag).apply() }

    fun particlesOn(): Boolean = sp.getBoolean("particles_on", false)
    fun setParticlesOn(on: Boolean) { sp.edit().putBoolean("particles_on", on).apply() }

    fun season(): String = sp.getString("season", Season.SPRING.tag) ?: Season.SPRING.tag
    fun setSeason(tag: String) { sp.edit().putString("season", tag).apply() }

    fun sysWidgetOn(): Boolean = sp.getBoolean("sys_widget", false)
    fun setSysWidgetOn(on: Boolean) { sp.edit().putBoolean("sys_widget", on).apply() }

    // システムウィジェットの個別表示
    fun sysCpu(): Boolean = sp.getBoolean("sys_cpu", true)
    fun setSysCpu(on: Boolean) { sp.edit().putBoolean("sys_cpu", on).apply() }
    fun sysMem(): Boolean = sp.getBoolean("sys_mem", true)
    fun setSysMem(on: Boolean) { sp.edit().putBoolean("sys_mem", on).apply() }
    fun sysDisk(): Boolean = sp.getBoolean("sys_disk", true)
    fun setSysDisk(on: Boolean) { sp.edit().putBoolean("sys_disk", on).apply() }
    fun sysBat(): Boolean = sp.getBoolean("sys_bat", true)
    fun setSysBat(on: Boolean) { sp.edit().putBoolean("sys_bat", on).apply() }

    // 各ブロックの位置（-255..255、0が中央）
    fun clockX(): Int = sp.getInt("clock_x", 0)
    fun setClockX(x: Int) { sp.edit().putInt("clock_x", x).apply() }
    fun clockY(): Int = sp.getInt("clock_y", -180)
    fun setClockY(y: Int) { sp.edit().putInt("clock_y", y).apply() }

    fun sysX(): Int = sp.getInt("sys_x", 200)
    fun setSysX(x: Int) { sp.edit().putInt("sys_x", x).apply() }
    fun sysY(): Int = sp.getInt("sys_y",-220)
    fun setSysY(y: Int) { sp.edit().putInt("sys_y", y).apply() }

    fun loginX(): Int = sp.getInt("login_x", 0)
    fun setLoginX(x: Int) { sp.edit().putInt("login_x", x).apply() }
    fun loginY(): Int = sp.getInt("login_y", 0)
    fun setLoginY(y: Int) { sp.edit().putInt("login_y", y).apply() }

    // 色
    fun clockColor(): Int = sp.getInt("clock_color", 0xFFF4A6B8.toInt())
    fun setClockColor(argb: Int) { sp.edit().putInt("clock_color", argb).apply() }

    fun sysColor(): Int = sp.getInt("sys_color", 0xFFFFFFFF.toInt())
    fun setSysColor(argb: Int) { sp.edit().putInt("sys_color", argb).apply() }

    fun loginColor(): Int = sp.getInt("login_color", 0xFFFFFFFF.toInt())
    fun setLoginColor(argb: Int) { sp.edit().putInt("login_color", argb).apply() }

    fun clockPos(): String = sp.getString("clock_pos", "center") ?: "center"
    fun setClockPos(pos: String) { sp.edit().putString("clock_pos", pos).apply() }

    fun clockSize(): String = sp.getString("clock_size", "medium") ?: "medium"
    fun setClockSize(s: String) { sp.edit().putString("clock_size", s).apply() }

    fun clockRot(): Float = sp.getFloat("clock_rot", 0f)
    fun setClockRot(r: Float) { sp.edit().putFloat("clock_rot", r).apply() }

    fun showClock(): Boolean = sp.getBoolean("show_clock", true)
    fun setShowClock(on: Boolean) { sp.edit().putBoolean("show_clock", on).apply() }
    fun showWidget(): Boolean = sp.getBoolean("show_widget", true)
    fun setShowWidget(on: Boolean) { sp.edit().putBoolean("show_widget", on).apply() }
    fun showLogin(): Boolean = sp.getBoolean("show_login", true)
    fun setShowLogin(on: Boolean) { sp.edit().putBoolean("show_login", on).apply() }

    fun liquidOptimized(): Boolean = sp.getBoolean("liquid_opt", true)
    fun setLiquidOptimized(on: Boolean) { sp.edit().putBoolean("liquid_opt", on).apply() }

    fun hasPw(): Boolean = sp.contains("pw")
    fun setPw(p: String) { sp.edit().putString("pw", hash(p)).apply() }
    fun checkPw(p: String): Boolean = sp.getString("pw", null) == hash(p)

    private fun hash(p: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(("quantum:$p").toByteArray())
            .joinToString("") { "%02x".format(it) }
}

fun loadApps(ctx: Context): List<AppItem> {
    val pm = ctx.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .map { AppItem(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
        .filter { it.pkg != ctx.packageName }
        .distinctBy { it.pkg }
        .sortedBy { it.label.lowercase() }
}

fun launchApp(ctx: Context, pkg: String) {
    ctx.packageManager.getLaunchIntentForPackage(pkg)?.let { ctx.startActivity(it) }
}

object LocaleHelper {
    fun wrap(ctx: Context): Context {
        val tag = ctx.getSharedPreferences("quantum", Context.MODE_PRIVATE).getString("lang", "") ?: ""
        if (tag.isEmpty()) {
            Locale.setDefault(Resources.getSystem().configuration.locales[0])
            return ctx
        }
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val conf = Configuration(ctx.resources.configuration)
        conf.setLocale(locale)
        return ctx.createConfigurationContext(conf)
    }
}
