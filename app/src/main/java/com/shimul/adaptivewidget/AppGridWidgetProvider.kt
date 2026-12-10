package com.shimul.adaptivewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import kotlin.math.min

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
        private data class WidgetBounds(val width: Int, val height: Int)

        private fun widgetBounds(c: Context, m: AppWidgetManager, id: Int): WidgetBounds {
            val o = m.getAppWidgetOptions(id)
            val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val widthKey = if (landscape) AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH
            val heightKey = if (landscape) AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT
            return WidgetBounds(
                o.getInt(widthKey, 100).coerceAtLeast(40),
                o.getInt(heightKey, 100).coerceAtLeast(40)
            )
        }

        fun update(c: Context, m: AppWidgetManager, id: Int) {
            if (!WidgetPrefs.hasConfig(c, id)) WidgetPrefs.save(c, id, WidgetPrefs.loadDefault(c))
            val cfg = WidgetPrefs.load(c, id)
            val bounds = widgetBounds(c, m, id)
            val width = (bounds.width - 8).coerceAtLeast(32)
            val height = (bounds.height - 8).coerceAtLeast(32)

            // A compact 2x2 glass folder. Tile width and height are calculated
            // independently so wide/tall widget resizing never distorts spacing.
            val tileW = ((width - 6) / 2).coerceIn(18, 180)
            val tileH = ((height - 6) / 2).coerceIn(18, 180)
            val shortSide = min(tileW, tileH)
            val showLabel = cfg.showLabels && shortSide >= 62
            val iconSide = (shortSide * if (showLabel) 0.48f else 0.66f).toInt().coerceIn(16, 76)

            val views = RemoteViews(c.packageName, R.layout.widget_grid)
            views.removeAllViews(R.id.widget_grid)
            views.setInt(R.id.widget_grid, "setColumnCount", 2)
            views.setInt(R.id.widget_grid, "setRowCount", 2)
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                views.setViewLayoutWidth(R.id.widget_grid, bounds.width.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutHeight(R.id.widget_grid, bounds.height.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
            }

            val apps = cfg.packages.distinct().filter { pkg ->
                try {
                    c.packageManager.getApplicationInfo(pkg, 0)
                    c.packageManager.getLaunchIntentForPackage(pkg) != null
                } catch (_: Exception) { false }
            }

            apps.take(4).forEachIndexed { index, pkg ->
                try {
                    val info = c.packageManager.getApplicationInfo(pkg, 0)
                    val item = RemoteViews(c.packageName, R.layout.widget_app_item)
                    item.setImageViewBitmap(R.id.app_icon, c.packageManager.getApplicationIcon(info).toBitmap())
                    item.setTextViewText(R.id.app_label, c.packageManager.getApplicationLabel(info))
                    item.setViewVisibility(R.id.app_label, if (showLabel) View.VISIBLE else View.GONE)
                    item.setTextViewTextSize(
                        R.id.app_label,
                        TypedValue.COMPLEX_UNIT_SP,
                        if (shortSide < 76) 8f else 10f
                    )
                    item.setViewPadding(R.id.app_tile, 2, 2, 2, 2)
                    if (android.os.Build.VERSION.SDK_INT >= 31) {
                        item.setViewLayoutWidth(R.id.app_tile, tileW.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                        item.setViewLayoutHeight(R.id.app_tile, tileH.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                        item.setViewLayoutWidth(R.id.app_icon, iconSide.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                        item.setViewLayoutHeight(R.id.app_icon, iconSide.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                    }
                    val launch = c.packageManager.getLaunchIntentForPackage(pkg)
                    if (launch != null) {
                        val appIntent = PendingIntent.getActivity(
                            c, id * 1000 + index + 1, launch,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        item.setOnClickPendingIntent(R.id.app_tile, appIntent)
                    }
                    views.addView(R.id.widget_grid, item)
                } catch (_: Exception) { }
            }

            // Tap the glass surface (not an icon) to open the full, genuinely
            // scrollable folder screen. This avoids Honor Home stealing drag gestures.
            val folderIntent = Intent(c, FolderActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val folderPendingIntent = PendingIntent.getActivity(
                c, id + 200000, folderIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, folderPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_grid, folderPendingIntent)

            val bg = when (cfg.backgroundColor) {
                0xF0000000.toInt() -> R.drawable.widget_background_black
                0x66101720 -> R.drawable.widget_background_subtle
                else -> R.drawable.widget_background
            }
            views.setInt(R.id.widget_grid, "setBackgroundResource", bg)
            m.updateAppWidget(id, views)
        }

        private fun Drawable.toBitmap(): Bitmap {
            val w = intrinsicWidth.coerceIn(1, 256)
            val h = intrinsicHeight.coerceIn(1, 256)
            return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bitmap ->
                val canvas = Canvas(bitmap)
                setBounds(0, 0, w, h)
                draw(canvas)
            }
        }
    }
}
