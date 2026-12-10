package com.shimul.adaptivewidget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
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
    private val compact get() = widthDp < 100 || heightDp < 100

    override fun onCreate() = load()
    override fun onDataSetChanged() = load()

    private fun load() {
        val manager = AppWidgetManager.getInstance(c)
        val options = manager.getAppWidgetOptions(id)
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        widthDp = options.getInt(if (landscape) AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110).coerceAtLeast(40)
        heightDp = options.getInt(if (landscape) AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 110).coerceAtLeast(40)
        apps = WidgetPrefs.load(c, id).packages.filter {
            try { c.packageManager.getApplicationInfo(it, 0); c.packageManager.getLaunchIntentForPackage(it) != null }
            catch (_: Exception) { false }
        }
    }

    override fun getCount() = if (compact) if (apps.isEmpty()) 0 else 1 else apps.size

    override fun getViewAt(position: Int): RemoteViews {
        val view = RemoteViews(c.packageName, R.layout.widget_app_item)
        if (compact) {
            if (position != 0 || apps.isEmpty()) return view
            val side = min(widthDp - 6, heightDp - 6).coerceIn(32, 76)
            view.setImageViewBitmap(R.id.app_icon, folderPreview())
            view.setTextViewText(R.id.app_label, "Apps")
            view.setViewVisibility(R.id.app_label, View.VISIBLE)
            view.setTextViewTextSize(R.id.app_label, TypedValue.COMPLEX_UNIT_SP, 8f)
            if (Build.VERSION.SDK_INT >= 31) {
                view.setViewLayoutWidth(R.id.app_tile, side.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                view.setViewLayoutHeight(R.id.app_tile, side.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                val icon = (side * .72f).toInt()
                view.setViewLayoutWidth(R.id.app_icon, icon.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                view.setViewLayoutHeight(R.id.app_icon, icon.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
            }
            view.setOnClickFillInIntent(R.id.app_tile, android.content.Intent()
                .putExtra("open_folder", true).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
            return view
        }

        val pkg = apps.getOrNull(position) ?: return view
        val cfg = WidgetPrefs.load(c, id)
        val density = c.resources.displayMetrics.density
        val tile = min((widthDp - 14) / 2f, (heightDp - 10) / 2f).coerceIn(36f, 124f)
        val icon = (tile * .68f).toInt().coerceIn(20, 82)
        val pad = (tile * .055f * density).toInt().coerceAtLeast((2 * density).toInt())
        try {
            val pm = c.packageManager
            val info = pm.getApplicationInfo(pkg, 0)
            val drawable = pm.getApplicationIcon(info)
            val bitmap = drawable.toBitmap()
            view.setImageViewBitmap(R.id.app_icon, bitmap)
            view.setTextViewText(R.id.app_label, pm.getApplicationLabel(info))
            view.setViewVisibility(R.id.app_label, if (cfg.showLabels && tile >= 48f) View.VISIBLE else View.GONE)
            view.setTextViewTextSize(R.id.app_label, TypedValue.COMPLEX_UNIT_SP, if (tile < 58f) 8f else 10f)
            view.setViewPadding(R.id.app_tile, pad, pad, pad, pad)
            if (Build.VERSION.SDK_INT >= 31) {
                view.setViewLayoutWidth(R.id.app_tile, tile, TypedValue.COMPLEX_UNIT_DIP)
                view.setViewLayoutHeight(R.id.app_tile, tile, TypedValue.COMPLEX_UNIT_DIP)
                view.setViewLayoutWidth(R.id.app_icon, icon.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                view.setViewLayoutHeight(R.id.app_icon, icon.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
            }
            view.setOnClickFillInIntent(R.id.app_tile, android.content.Intent().putExtra(AppLaunchActivity.EXTRA_PACKAGE, pkg))
        } catch (_: Exception) { view.setTextViewText(R.id.app_label, "Unavailable") }
        return view
    }

    private fun folderPreview(): Bitmap {
        val size = 192
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val gap = 9f
        val pad = 13f
        val cell = (size - 2 * pad - gap) / 2f
        apps.take(4).forEachIndexed { index, pkg ->
            val x = pad + (index % 2) * (cell + gap)
            val y = pad + (index / 2) * (cell + gap)
            paint.color = 0x44FFFFFF
            canvas.drawRoundRect(RectF(x, y, x + cell, y + cell), 17f, 17f, paint)
            try {
                val d = c.packageManager.getApplicationIcon(pkg)
                val inset = cell * .13f
                d.setBounds((x + inset).toInt(), (y + inset).toInt(), (x + cell - inset).toInt(), (y + cell - inset).toInt())
                d.draw(canvas)
            } catch (_: Exception) { }
        }
        if (apps.size > 4) {
            paint.color = 0xDD17212B.toInt()
            canvas.drawCircle(size - 28f, size - 28f, 24f, paint)
            paint.color = -1
            paint.textSize = 21f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("+", size - 28f, size - 20f, paint)
        }
        return bitmap
    }

    private fun Drawable.toBitmap(): Bitmap {
        val w = intrinsicWidth.coerceAtLeast(1)
        val h = intrinsicHeight.coerceAtLeast(1)
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
            val canvas = Canvas(it)
            setBounds(0, 0, w, h)
            draw(canvas)
        }
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount() = 1
    override fun getItemId(position: Int) = if (compact) id.toLong() else apps.getOrNull(position)?.hashCode()?.toLong() ?: position.toLong()
    override fun hasStableIds() = true
    override fun onDestroy() {}
}
