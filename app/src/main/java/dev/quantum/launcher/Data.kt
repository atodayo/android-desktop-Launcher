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

    fun clockColor(): Int = sp.getInt("clock_color", 0xFFF4A6B8.toInt())
    fun setClockColor(argb: Int) { sp.edit().putInt("clock_color", argb).apply() }

    fun clockPos(): String = sp.getString("clock_pos", "center") ?: "center"
    fun setClockPos(pos: String) { sp.edit().putString("clock_pos", pos).apply() }

    // 自由配置（0f..1f）
    fun clockX(): Float = sp.getFloat("clock_x", 0.5f)
    fun setClockX(x: Float) { sp.edit().putFloat("clock_x", x).apply() }
    fun clockY(): Float = sp.getFloat("clock_y", 0.35f)
    fun setClockY(y: Float) { sp.edit().putFloat("clock_y", y).apply() }

    // 時計サイズ（small / medium / large）
    fun clockSize(): String = sp.getString("clock_size", "medium") ?: "medium"
    fun setClockSize(s: String) { sp.edit().putString("clock_size", s).apply() }

    // 回転（度）
    fun clockRot(): Float = sp.getFloat("clock_rot", 0f)
    fun setClockRot(r: Float) { sp.edit().putFloat("clock_rot", r).apply() }

    // 要素表示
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
