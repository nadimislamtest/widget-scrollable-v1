package com.shimul.adaptivewidget
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
class AppGridWidgetProvider:AppWidgetProvider(){
 override fun onReceive(c:Context,intent:Intent){
  super.onReceive(c,intent)
  if((intent.action==Intent.ACTION_PACKAGE_REMOVED&&!intent.getBooleanExtra(Intent.EXTRA_REPLACING,false))||intent.action==Intent.ACTION_MY_PACKAGE_REPLACED){
   val m=AppWidgetManager.getInstance(c);val ids=m.getAppWidgetIds(ComponentName(c,AppGridWidgetProvider::class.java));ids.forEach{update(c,m,it)}
  }
 }
 override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray){ids.forEach{update(c,m,it)}}
 override fun onAppWidgetOptionsChanged(c:Context,m:AppWidgetManager,id:Int,o:android.os.Bundle){update(c,m,id)}
 override fun onDeleted(c:Context,ids:IntArray){ids.forEach{WidgetPrefs.delete(c,it)}}
 companion object {
  fun update(c:Context,m:AppWidgetManager,id:Int){
   val cfg=WidgetPrefs.load(c,id);val v=RemoteViews(c.packageName,R.layout.widget_grid)
   val svc=Intent(c,AppGridRemoteViewsService::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id).also{it.data=Uri.parse(it.toUri(Intent.URI_INTENT_SCHEME)+"/$id")}
   v.setRemoteAdapter(R.id.widget_grid,svc)
   val template=Intent(c,AppLaunchActivity::class.java)
   val launchPendingIntent=PendingIntent.getActivity(c,id+100000,template,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)
   v.setPendingIntentTemplate(R.id.widget_grid,launchPendingIntent)
   val widthDp=m.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,180).coerceAtLeast(80)
   val density=c.resources.displayMetrics.density
   val cols=cfg.columns.coerceIn(2,6);val gapPx=(cfg.gap*density).toInt()
   val widthPx=(widthDp*density).toInt()
   val cellPx=((widthPx-(12*density).toInt()-gapPx*(cols-1))/cols).coerceAtLeast((28*density).toInt())
   v.setInt(R.id.widget_grid,"setNumColumns",cols);v.setInt(R.id.widget_grid,"setColumnWidth",cellPx)
   v.setInt(R.id.widget_grid,"setHorizontalSpacing",gapPx);v.setInt(R.id.widget_grid,"setVerticalSpacing",gapPx)
   val bg=when(cfg.backgroundColor){0xF0000000.toInt()->R.drawable.widget_background_black;0x66101720->R.drawable.widget_background_subtle;else->R.drawable.widget_background}
   v.setInt(R.id.widget_root,"setBackgroundResource",bg)
   val edit=Intent(c,WidgetConfigActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
   v.setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(c,id,edit,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
   m.updateAppWidget(id,v);m.notifyAppWidgetViewDataChanged(id,R.id.widget_grid)
  }
 }
}
