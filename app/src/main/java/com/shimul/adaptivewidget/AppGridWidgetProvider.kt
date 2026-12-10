package com.shimul.adaptivewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.View
import android.widget.RemoteViews

class AppGridWidgetProvider : AppWidgetProvider() {
    override fun onReceive(c: Context, intent: Intent) {
        super.onReceive(c, intent)
        if ((intent.action == Intent.ACTION_PACKAGE_REMOVED && !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val manager = AppWidgetManager.getInstance(c)
            manager.getAppWidgetIds(ComponentName(c, AppGridWidgetProvider::class.java))
                .forEach { update(c, manager, it) }
        }
    }

    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(c, m, it) }
    }

    override fun onAppWidgetOptionsChanged(c: Context, m: AppWidgetManager, id: Int, options: android.os.Bundle) {
        update(c, m, id)
    }

    override fun onDeleted(c: Context, ids: IntArray) {
        ids.forEach { WidgetPrefs.delete(c, it) }
    }

    companion object {
        fun update(c: Context, m: AppWidgetManager, id: Int) {
            if (!WidgetPrefs.hasConfig(c, id)) WidgetPrefs.save(c, id, WidgetPrefs.loadDefault(c))
            val cfg = WidgetPrefs.load(c, id)
            val views = RemoteViews(c.packageName, R.layout.widget_grid)

            // Use a real AppWidget collection view. Unlike a static GridLayout this
            // provides native vertical scrolling and lets the launcher host handle
            // collection gestures instead of opening the app drawer.
            val serviceIntent = Intent(c, AppGridRemoteViewsService::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .setData(Uri.parse("adaptive-widgets://collection/$id"))
            views.setRemoteAdapter(R.id.widget_grid, serviceIntent)
            views.setEmptyView(R.id.widget_grid, R.id.widget_empty)

            val templateIntent = Intent(c, AppLaunchActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            val templateFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
            val appTemplate = PendingIntent.getActivity(
                c, id + 100000, templateIntent, templateFlags
            )
            views.setPendingIntentTemplate(R.id.widget_grid, appTemplate)

            val folderIntent = Intent(c, FolderActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val folderPendingIntent = PendingIntent.getActivity(
                c, id + 200000, folderIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_open_folder, folderPendingIntent)

            val bg = when (cfg.backgroundColor) {
                0xF0000000.toInt() -> R.drawable.widget_background_black
                0x66101720 -> R.drawable.widget_background_subtle
                else -> R.drawable.widget_background
            }
            views.setInt(R.id.widget_root, "setBackgroundResource", bg)
            views.setViewVisibility(R.id.widget_open_folder, if (cfg.packages.isEmpty()) View.GONE else View.VISIBLE)
            m.updateAppWidget(id, views)
            m.notifyAppWidgetViewDataChanged(id, R.id.widget_grid)
        }
    }
}