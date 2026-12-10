package com.shimul.adaptivewidget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import kotlin.math.min

class AppGridFactory(private val c: Context, private val id: Int) : RemoteViewsService.RemoteViewsFactory {
    private var apps: List<String> = emptyList()
    private var widthDp = 110
    private var heightDp = 110

    override fun onCreate() = load()
    override fun onDataSetChanged() = load()

    private fun load() {
        val manager = AppWidgetManager.getInstance(c)
        val options = manager.getAppWidgetOptions(id)
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        // AppWidgetManager reports min dimensions for portrait and max dimensions
        // for landscape. The old code mixed portrait width with landscape height,
        // which caused wrong tile sizing and large unused black areas.
        widthDp = options.getInt(
            if (landscape) AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,
            110
        ).coerceAtLeast(40)
        heightDp = options.getInt(
            if (landscape) AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,
            110
        ).coerceAtLeast(40)

        apps = WidgetPrefs.load(c, id).packages.distinct().filter { pkg ->
            try {
                c.packageManager.getApplicationInfo(pkg, 0)
                c.packageManager.getLaunchIntentForPackage(pkg) != null
            } catch (_: Exception) { false }
        }
    }

    // Keep every selected app in the collection. The GridView displays the rows
    // that fit and scrolls to the remaining rows instead of silently truncating.
    override fun getCount() = apps.size

    override fun getViewAt(position: Int): RemoteViews {
        val view = RemoteViews(c.packageName, R.layout.widget_app_item)
        val pkg = apps.getOrNull(position) ?: return view
        val cfg = WidgetPrefs.load(c, id)

        // GridView always uses two columns. Cell width follows the real widget
        // bounds; row height follows both width and height so 5x6 and 6x12
        // launcher grids naturally produce different, non-overlapping tile sizes.
        val cellWidth = ((widthDp - 16) / 2f).coerceIn(34f, 160f)
        val halfHeight = ((heightDp - 8) / 2f).coerceAtLeast(34f)
        val tileHeight = min(cellWidth, halfHeight).coerceIn(34f, 160f)
        val iconSide = (min(cellWidth, tileHeight) * 0.62f).toInt().coerceIn(18, 88)
        val showLabel = cfg.showLabels && tileHeight >= 58f
        val density = c.resources.displayMetrics.density
        val paddingPx = (min(cellWidth, tileHeight) * 0.045f * density).toInt().coerceIn(2, (6 * density).toInt())

        try {
            val pm = c.packageManager
            val info = pm.getApplicationInfo(pkg, 0)
            view.setImageViewBitmap(R.id.app_icon, pm.getApplicationIcon(info).toBitmap())
            view.setTextViewText(R.id.app_label, pm.getApplicationLabel(info))
            view.setViewVisibility(R.id.app_label, if (showLabel) View.VISIBLE else View.GONE)
            view.setTextViewTextSize(
                R.id.app_label,
                TypedValue.COMPLEX_UNIT_SP,
                if (tileHeight < 72f) 9f else 11f
            )
            view.setViewPadding(R.id.app_tile, paddingPx, paddingPx, paddingPx, paddingPx)

            if (Build.VERSION.SDK_INT >= 31) {
                view.setViewLayoutWidth(R.id.app_tile, cellWidth, TypedValue.COMPLEX_UNIT_DIP)
                view.setViewLayoutHeight(R.id.app_tile, tileHeight, TypedValue.COMPLEX_UNIT_DIP)
                view.setViewLayoutWidth(R.id.app_icon, iconSide.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                view.setViewLayoutHeight(R.id.app_icon, iconSide.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
            } else {
                view.setInt(R.id.app_tile, "setMinimumHeight", (tileHeight * density).toInt())
                view.setInt(R.id.app_icon, "setMaxWidth", (iconSide * density).toInt())
                view.setInt(R.id.app_icon, "setMaxHeight", (iconSide * density).toInt())
            }

            view.setOnClickFillInIntent(
                R.id.app_tile,
                Intent().putExtra(AppLaunchActivity.EXTRA_PACKAGE, pkg)
            )
        } catch (_: Exception) {
            view.setTextViewText(R.id.app_label, "Unavailable")
        }
        return view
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

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount() = 1
    override fun getItemId(position: Int) = apps.getOrNull(position)?.hashCode()?.toLong() ?: position.toLong()
    override fun hasStableIds() = true
    override fun onDestroy() {}
}