package com.shimul.adaptivewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.RemoteViews

class AppGridWidgetProvider : AppWidgetProvider() {
    override fun onReceive(c: Context, intent: Intent) {
        super.onReceive(c, intent)
        if ((intent.action == Intent.ACTION_PACKAGE_REMOVED && !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val manager = AppWidgetManager.getInstance(c)
            manager.getAppWidgetIds(ComponentName(c, AppGridWidgetProvider::class.java)).forEach { update(c, manager, it) }
        }
    }
    override fun onUpdate(c: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(c, manager, it) }
    }
    override fun onAppWidgetOptionsChanged(c: Context, manager: AppWidgetManager, id: Int, options: android.os.Bundle) {
        update(c, manager, id)
    }
    override fun onDeleted(c: Context, ids: IntArray) {
        ids.forEach { WidgetPrefs.delete(c, it) }
    }

    companion object {
        fun update(c: Context, manager: AppWidgetManager, id: Int) {
            if (!WidgetPrefs.hasConfig(c, id)) WidgetPrefs.save(c, id, WidgetPrefs.loadDefault(c))
            val config = WidgetPrefs.load(c, id)
            val views = RemoteViews(c.packageName, R.layout.widget_grid)
            val service = Intent(c, AppGridRemoteViewsService::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .also { it.data = Uri.parse(it.toUri(Intent.URI_INTENT_SCHEME) + "/$id") }
            views.setRemoteAdapter(R.id.widget_grid, service)
            val template = Intent(c, FolderActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            val launch = PendingIntent.getActivity(c, id + 100000, template,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)
            views.setPendingIntentTemplate(R.id.widget_grid, launch)

            val options = manager.getAppWidgetOptions(id)
            val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180).coerceAtLeast(80)
            val density = c.resources.displayMetrics.density
            val columns = config.columns.coerceIn(2, 6)
            val gapPx = (config.gap * density).toInt()
            val widthPx = (widthDp * density).toInt()
            val cellPx = ((widthPx - (12 * density).toInt() - gapPx * (columns - 1)) / columns)
                .coerceAtLeast((28 * density).toInt())
            views.setInt(R.id.widget_grid, "setNumColumns", columns)
            views.setInt(R.id.widget_grid, "setColumnWidth", cellPx)
            views.setInt(R.id.widget_grid, "setHorizontalSpacing", gapPx)
            views.setInt(R.id.widget_grid, "setVerticalSpacing", gapPx)

            val bg = when (config.backgroundColor) {
                0xF0000000.toInt() -> R.drawable.widget_background_black
                0x66101720 -> R.drawable.widget_background_subtle
                else -> R.drawable.widget_background
            }
            views.setInt(R.id.widget_root, "setBackgroundResource", bg)
            views.setViewVisibility(R.id.widget_empty, if (config.packages.isEmpty()) View.VISIBLE else View.GONE)
            val click = if (config.packages.isEmpty()) {
                Intent(c, WidgetConfigActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            } else {
                Intent(c, FolderActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            }
            views.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(c, id, click,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            manager.updateAppWidget(id, views)
            manager.notifyAppWidgetViewDataChanged(id, R.id.widget_grid)
        }
    }
}