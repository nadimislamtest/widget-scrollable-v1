package com.shimul.adaptivewidget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService

class AppGridFactory(private val c:Context,private val id:Int):RemoteViewsService.RemoteViewsFactory {
    private var apps:List<String> = emptyList()
    override fun onCreate(){load()}
    override fun onDataSetChanged(){load()}
    private fun load(){
        apps=WidgetPrefs.load(c,id).packages.filter {
            try { c.packageManager.getApplicationInfo(it,0); c.packageManager.getLaunchIntentForPackage(it)!=null }
            catch(_:Exception){false}
        }
    }
    private fun dimensions():Pair<Int,Int> {
        val o=AppWidgetManager.getInstance(c).getAppWidgetOptions(id)
        val landscape=c.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE
        val wk=if(landscape) AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH
        val hk=if(landscape) AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT
        val w=o.getInt(wk,o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,110)).coerceAtLeast(64)
        val h=o.getInt(hk,o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,70)).coerceAtLeast(64)
        return Pair(w,h)
    }
    override fun getCount()=apps.size
    override fun getViewAt(position:Int):RemoteViews {
        val v=RemoteViews(c.packageName,R.layout.widget_app_item)
        val pkg=apps.getOrNull(position)?:return v
        val cfg=WidgetPrefs.load(c,id)
        val (width,height)=dimensions()
        val density=c.resources.displayMetrics.density
        val byWidth=((width-14)/2f)
        val byHeight=((height-10)/2f)
        val tile=byWidth.coerceAtMost(byHeight.coerceAtLeast(28f)).coerceIn(24f,124f)
        val icon=(tile*(if(tile < 48f) 0.62f else 0.66f)).toInt().coerceIn(16,82)
        val pad=(tile*.055f*density).toInt().coerceAtLeast((2*density).toInt())
        try {
            val pm=c.packageManager
            val info=pm.getApplicationInfo(pkg,0)
            val d=pm.getApplicationIcon(info)
            val w=d.intrinsicWidth.coerceAtLeast(1);val h=d.intrinsicHeight.coerceAtLeast(1)
            val b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
            val canvas=Canvas(b);d.setBounds(0,0,w,h);d.draw(canvas)
            v.setImageViewBitmap(R.id.app_icon,b)
            v.setTextViewText(R.id.app_label,pm.getApplicationLabel(info))
            v.setViewVisibility(R.id.app_label,if(cfg.showLabels && tile>=42f) View.VISIBLE else View.GONE)
            v.setTextViewTextSize(R.id.app_label,TypedValue.COMPLEX_UNIT_SP,if(tile<54f)8f else 10f)
            v.setViewPadding(R.id.app_tile,pad,pad,pad,pad)
            if(Build.VERSION.SDK_INT>=31){
                v.setViewLayoutWidth(R.id.app_tile,tile,TypedValue.COMPLEX_UNIT_DIP)
                v.setViewLayoutHeight(R.id.app_tile,tile,TypedValue.COMPLEX_UNIT_DIP)
                v.setViewLayoutWidth(R.id.app_icon,icon.toFloat(),TypedValue.COMPLEX_UNIT_DIP)
                v.setViewLayoutHeight(R.id.app_icon,icon.toFloat(),TypedValue.COMPLEX_UNIT_DIP)
            }
            v.setOnClickFillInIntent(R.id.app_tile,android.content.Intent().putExtra(AppLaunchActivity.EXTRA_PACKAGE,pkg))
        } catch(_:Exception){v.setTextViewText(R.id.app_label,"Unavailable")}
        return v
    }
    override fun getLoadingView():RemoteViews?=null
    override fun getViewTypeCount()=1
    override fun getItemId(p:Int)=apps.getOrNull(p)?.hashCode()?.toLong()?:p.toLong()
    override fun hasStableIds()=true
    override fun onDestroy(){}
}