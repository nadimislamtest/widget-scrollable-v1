package com.shimul.adaptivewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.view.View
import android.widget.GridView
import android.widget.RemoteViews

class AppGridWidgetProvider : AppWidgetProvider() {
    override fun onReceive(c: Context, intent: Intent) {
        super.onReceive(c, intent)
        if ((intent.action == Intent.ACTION_PACKAGE_REMOVED && !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val manager = AppWidgetManager.getInstance(c)
            manager.getAppWidgetIds(ComponentName(c, AppGridWidgetProvider::class.java)).forEach { update(c, manager, it) }
        }
    }
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) = ids.forEach { update(c, m, it) }
    override fun onAppWidgetOptionsChanged(c: Context, m: AppWidgetManager, id: Int, options: android.os.Bundle) = update(c, m, id)
    override fun onDeleted(c: Context, ids: IntArray) = ids.forEach { WidgetPrefs.delete(c, it) }

    companion object {
        private fun dimensions(c: Context, m: AppWidgetManager, id: Int): Pair<Int, Int> {
            val o = m.getAppWidgetOptions(id)
            val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val w = o.getInt(if (landscape) AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110).coerceAtLeast(40)
            val h = o.getInt(if (landscape) AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 110).coerceAtLeast(40)
            return w to h
        }
        fun update(c: Context, m: AppWidgetManager, id: Int) {
            if (!WidgetPrefs.hasConfig(c, id)) WidgetPrefs.save(c, id, WidgetPrefs.loadDefault(c))
            val cfg = WidgetPrefs.load(c, id)
            val (width, height) = dimensions(c, m, id)
            val compact = width < 100 || height < 100
            val v = RemoteViews(c.packageName, R.layout.widget_grid)
            val service = Intent(c, AppGridRemoteViewsService::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .also { it.data = Uri.parse(it.toUri(Intent.URI_INTENT_SCHEME) + "/$id") }
            v.setRemoteAdapter(R.id.widget_grid, service)
            val launch = Intent(c, AppLaunchActivity::class.java)
            v.setPendingIntentTemplate(R.id.widget_grid, PendingIntent.getActivity(c, id + 100000, launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE))
            val tile = if (compact) minOf(width - 6, height - 6).coerceIn(32, 76) else minOf((width - 14) / 2, (height - 10) / 2).coerceIn(36, 124)
            val density = c.resources.displayMetrics.density
            val gap = if (compact) 0 else (tile * .07f).toInt().coerceIn(2, 8)
            v.setInt(R.id.widget_grid, "setNumColumns", if (compact) 1 else 2)
            v.setInt(R.id.widget_grid, "setColumnWidth", (tile * density).toInt())
            v.setInt(R.id.widget_grid, "setHorizontalSpacing", (gap * density).toInt())
            v.setInt(R.id.widget_grid, "setVerticalSpacing", (gap * density).toInt())
            v.setInt(R.id.widget_grid, "setStretchMode", GridView.STRETCH_COLUMN_WIDTH)
            v.setViewPadding(R.id.widget_grid, if (compact) 0 else 2, if (compact) 0 else 2, if (compact) 0 else 2, if (compact) 0 else 2)
            val bg = when (cfg.backgroundColor) {
                0xF0000000.toInt() -> R.drawable.widget_background_black
                0x66101720 -> R.drawable.widget_background_subtle
                else -> R.drawable.widget_background
            }
            v.setInt(R.id.widget_root, "setBackgroundResource", bg)
            v.setViewVisibility(R.id.widget_empty, if (cfg.packages.isEmpty()) View.VISIBLE else View.GONE)
            val folder = Intent(c, FolderActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            v.setOnClickPendingIntent(R.id.widget_open_all, PendingIntent.getActivity(c, id + 200000, folder, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            v.setViewVisibility(R.id.widget_open_all, if (compact) View.GONE else View.VISIBLE)
            m.updateAppWidget(id, v)
            m.notifyAppWidgetViewDataChanged(id, R.id.widget_grid)
        }
    }
}
