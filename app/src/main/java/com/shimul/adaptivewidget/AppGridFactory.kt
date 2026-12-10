package com.shimul.adaptivewidget
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.RemoteViews
import android.widget.RemoteViewsService
class AppGridFactory(private val c:Context,private val id:Int):RemoteViewsService.RemoteViewsFactory{
 private var apps:List<String> = emptyList()
 override fun onCreate(){load()}
 override fun onDataSetChanged(){load()}
 private fun load(){apps=WidgetPrefs.load(c,id).packages.filter{try{c.packageManager.getApplicationInfo(it,0);c.packageManager.getLaunchIntentForPackage(it)!=null}catch(_:Exception){false}}}
 override fun getCount()=apps.size
 override fun getViewAt(position:Int):RemoteViews{
  val v=RemoteViews(c.packageName,R.layout.widget_app_item);val pkg=apps.getOrNull(position)?:return v;val pm=c.packageManager;val cfg=WidgetPrefs.load(c,id)
  try{val info=pm.getApplicationInfo(pkg,0);val d=pm.getApplicationIcon(info);val w=d.intrinsicWidth.coerceAtLeast(1);val h=d.intrinsicHeight.coerceAtLeast(1);val b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);val canvas=Canvas(b);d.setBounds(0,0,w,h);d.draw(canvas)
   v.setImageViewBitmap(R.id.app_icon,b);v.setTextViewText(R.id.app_label,pm.getApplicationLabel(info));v.setViewVisibility(R.id.app_label,if(cfg.showLabels)android.view.View.VISIBLE else android.view.View.GONE)
   pm.getLaunchIntentForPackage(pkg)?.let{launch->val pi=android.app.PendingIntent.getActivity(c,id*10000+position,launch,android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.app_icon,pi);v.setOnClickPendingIntent(R.id.app_label,pi)}
  }catch(_:Exception){v.setTextViewText(R.id.app_label,"Unavailable")}
  return v
 }
 override fun getLoadingView():RemoteViews?=null
 override fun getViewTypeCount()=1
 override fun getItemId(p:Int)=apps.getOrNull(p)?.hashCode()?.toLong()?:p.toLong()
 override fun hasStableIds()=true
 override fun onDestroy(){}
}
