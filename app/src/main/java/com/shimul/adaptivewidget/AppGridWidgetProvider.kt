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
import android.view.View
import android.widget.GridLayout
import android.widget.RemoteViews
import kotlin.math.floor
import kotlin.math.min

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
        private data class WidgetSize(val width: Int, val height: Int)

        private fun dimensions(c: Context, m: AppWidgetManager, id: Int): WidgetSize {
            val o = m.getAppWidgetOptions(id)
            val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val wKey = if (landscape) AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH
            val hKey = if (landscape) AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT
            val w = o.getInt(wKey, 110).coerceAtLeast(40)
            val h = o.getInt(hKey, 110).coerceAtLeast(40)
            return WidgetSize(w, h)
        }

        fun update(c: Context, m: AppWidgetManager, id: Int) {
            if (!WidgetPrefs.hasConfig(c, id)) WidgetPrefs.save(c, id, WidgetPrefs.loadDefault(c))
            val cfg = WidgetPrefs.load(c, id)
            val size = dimensions(c, m, id)
            val density = c.resources.displayMetrics.density
            val width = (size.width - 12).coerceAtLeast(32)
            val height = (size.height - 12).coerceAtLeast(32)

            // A non-scrollable native RemoteViews grid avoids Honor Home stealing
            // vertical gestures for its app-drawer gesture. Tap the folder to open
            // the full, scrollable app list instead.
            val minCell = if (width < 100 || height < 76) 40 else 58
            val columns = floor(width.toFloat() / minCell).toInt().coerceIn(1, 4)
            val rows = floor(height.toFloat() / minCell).toInt().coerceIn(1, 4)
            val cellW = (width / columns).coerceIn(32, 140)
            val cellH = (height / rows).coerceIn(34, 140)
            val iconSide = min(cellW * .58f, cellH * if (cfg.showLabels && cellH >= 54) .55f else .72f)
                .toInt().coerceIn(18, 82)

            val v = RemoteViews(c.packageName, R.layout.widget_grid)
            v.setInt(R.id.widget_grid, "setColumnCount", columns)
            v.setInt(R.id.widget_grid, "setRowCount", rows)
            v.removeAllViews(R.id.widget_grid)

            val validApps = cfg.packages.filter { pkg ->
                try { c.packageManager.getApplicationInfo(pkg, 0); c.packageManager.getLaunchIntentForPackage(pkg) != null }
                catch (_: Exception) { false }
            }
            val maxVisible = (columns * rows).coerceAtLeast(1)
            val showMore = validApps.size > maxVisible
            val visibleCount = if (showMore && maxVisible > 1) maxVisible else min(validApps.size, maxVisible)

            validApps.take(visibleCount).forEachIndexed { index, pkg ->
                try {
                    val info = c.packageManager.getApplicationInfo(pkg, 0)
                    val item = RemoteViews(c.packageName, R.layout.widget_app_item)
                    item.setImageViewBitmap(R.id.app_icon, c.packageManager.getApplicationIcon(info).toBitmap())
                    item.setTextViewText(R.id.app_label, c.packageManager.getApplicationLabel(info))
                    val showLabel = cfg.showLabels && cellH >= 54 && cellW >= 52
                    item.setViewVisibility(R.id.app_label, if (showLabel) View.VISIBLE else View.GONE)
                    item.setTextViewTextSize(R.id.app_label, android.util.TypedValue.COMPLEX_UNIT_SP, if (cellW < 64) 8f else 9f)
                    item.setViewPadding(R.id.app_tile, 2, 2, 2, 2)
                    if (android.os.Build.VERSION.SDK_INT >= 31) {
                        item.setViewLayoutWidth(R.id.app_tile, (cellW - 4).toFloat(), android.util.TypedValue.COMPLEX_UNIT_DIP)
                        item.setViewLayoutHeight(R.id.app_tile, (cellH - 4).toFloat(), android.util.TypedValue.COMPLEX_UNIT_DIP)
                        item.setViewLayoutWidth(R.id.app_icon, iconSide.toFloat(), android.util.TypedValue.COMPLEX_UNIT_DIP)
                        item.setViewLayoutHeight(R.id.app_icon, iconSide.toFloat(), android.util.TypedValue.COMPLEX_UNIT_DIP)
                    }
                    val launch = c.packageManager.getLaunchIntentForPackage(pkg) ?: return@forEachIndexed
                    val pi = PendingIntent.getActivity(c, id * 1000 + index + 1, launch,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                    item.setOnClickPendingIntent(R.id.app_tile, pi)
                    v.addView(R.id.widget_grid, item)
                } catch (_: Exception) { }
            }

            // Folder background / unused area opens the complete scrollable app list.
            val folder = Intent(c, FolderActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            val folderPi = PendingIntent.getActivity(c, id + 200000, folder,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            v.setOnClickPendingIntent(R.id.widget_root, folderPi)

            val bg = when (cfg.backgroundColor) {
                0xF0000000.toInt() -> R.drawable.widget_background_black
                0x66101720 -> R.drawable.widget_background_subtle
                else -> R.drawable.widget_background
            }
            v.setInt(R.id.widget_root, "setBackgroundResource", bg)
            v.setViewVisibility(R.id.widget_empty, if (validApps.isEmpty()) View.VISIBLE else View.GONE)
            m.updateAppWidget(id, v)
        }

        private fun Drawable.toBitmap(): Bitmap {
            val w = intrinsicWidth.coerceIn(1, 256)
            val h = intrinsicHeight.coerceIn(1, 256)
            return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                val canvas = Canvas(it)
                setBounds(0, 0, w, h)
                draw(canvas)
            }
        }
    }
}
