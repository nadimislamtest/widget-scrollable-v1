package com.shimul.adaptivewidget

import android.content.Context

data class WidgetConfig(
    val packages: List<String> = emptyList(),
    val columns: Int = 2,
    val iconSize: Int = 40,
    val gap: Int = 5,
    val showLabels: Boolean = true,
    val backgroundColor: Int = 0xCC17212B.toInt(),
    val radius: Int = 22
)

object WidgetPrefs {
    private fun prefs(c: Context) = c.getSharedPreferences("widget_configs", Context.MODE_PRIVATE)
    private fun key(id: Int) = "widget_$id"

    fun load(c: Context, id: Int): WidgetConfig {
        val p = prefs(c)
        val k = key(id)
        val d = loadDefault(c)
        return WidgetConfig(
            packages = p.getString("$k.apps", null)?.split("|")?.filter { it.isNotBlank() } ?: d.packages,
            columns = p.getInt("$k.columns", d.columns),
            iconSize = p.getInt("$k.icon", d.iconSize),
            gap = p.getInt("$k.gap", d.gap),
            showLabels = p.getBoolean("$k.labels", d.showLabels),
            backgroundColor = p.getInt("$k.bg", d.backgroundColor),
            radius = p.getInt("$k.radius", d.radius)
        )
    }

    fun hasConfig(c: Context, id: Int) = prefs(c).contains("${key(id)}.apps")

    fun loadDefault(c: Context): WidgetConfig {
        val p = prefs(c)
        val k = "default"
        return WidgetConfig(
            packages = p.getString("$k.apps", "")!!.split("|").filter { it.isNotBlank() },
            columns = p.getInt("$k.columns", 2),
            iconSize = p.getInt("$k.icon", 40),
            gap = p.getInt("$k.gap", 5),
            showLabels = p.getBoolean("$k.labels", true),
            backgroundColor = p.getInt("$k.bg", 0xCC17212B.toInt()),
            radius = p.getInt("$k.radius", 22)
        )
    }

    fun saveDefault(c: Context, v: WidgetConfig) = saveWithKey(c, "default", v)
    fun save(c: Context, id: Int, v: WidgetConfig) = saveWithKey(c, key(id), v)

    private fun saveWithKey(c: Context, k: String, v: WidgetConfig) {
        prefs(c).edit()
            .putString("$k.apps", v.packages.distinct().joinToString("|"))
            .putInt("$k.columns", v.columns.coerceIn(2, 6))
            .putInt("$k.icon", v.iconSize.coerceIn(24, 64))
            .putInt("$k.gap", v.gap.coerceIn(0, 16))
            .putBoolean("$k.labels", v.showLabels)
            .putInt("$k.bg", v.backgroundColor)
            .putInt("$k.radius", v.radius.coerceIn(8, 32))
            .apply()
    }

    fun delete(c: Context, id: Int) {
        val k = key(id)
        prefs(c).edit().remove("$k.apps").remove("$k.columns").remove("$k.icon")
            .remove("$k.gap").remove("$k.labels").remove("$k.bg").remove("$k.radius").apply()
    }
}
