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

class AppGridWidgetProvider:AppWidgetProvider(){
    override fun onReceive(c:Context,intent:Intent){
        super.onReceive(c,intent)
        if((intent.action==Intent.ACTION_PACKAGE_REMOVED&&!intent.getBooleanExtra(Intent.EXTRA_REPLACING,false))||intent.action==Intent.ACTION_MY_PACKAGE_REPLACED){
            val m=AppWidgetManager.getInstance(c)
            m.getAppWidgetIds(ComponentName(c,AppGridWidgetProvider::class.java)).forEach{update(c,m,it)}
        }
    }
    override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray){ids.forEach{update(c,m,it)}}
    override fun onAppWidgetOptionsChanged(c:Context,m:AppWidgetManager,id:Int,options:android.os.Bundle){update(c,m,id)}
    override fun onDeleted(c:Context,ids:IntArray){ids.forEach{WidgetPrefs.delete(c,it)}}
    companion object{
        private fun tileDp(c:Context,m:AppWidgetManager,id:Int):Int{
            val o=m.getAppWidgetOptions(id)
            val w=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,
                o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,110)).coerceAtLeast(64)
            val h=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,
                o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,70)).coerceAtLeast(64)
            val byWidth=(w-14)/2f
            val byHeight=(h-10)/2f
            return byWidth.coerceAtMost(byHeight.coerceAtLeast(28f)).toInt().coerceIn(24,124)
        }
        fun update(c:Context,m:AppWidgetManager,id:Int){
            if(!WidgetPrefs.hasConfig(c,id))WidgetPrefs.save(c,id,WidgetPrefs.loadDefault(c))
            val cfg=WidgetPrefs.load(c,id)
            val v=RemoteViews(c.packageName,R.layout.widget_grid)
            val service=Intent(c,AppGridRemoteViewsService::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
                .also{it.data=Uri.parse(it.toUri(Intent.URI_INTENT_SCHEME)+"/$id")}
            v.setRemoteAdapter(R.id.widget_grid,service)
            val launch=Intent(c,AppLaunchActivity::class.java)
            v.setPendingIntentTemplate(R.id.widget_grid,PendingIntent.getActivity(c,id+100000,launch,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE))
            val tile=tileDp(c,m,id);val density=c.resources.displayMetrics.density
            val gap=(tile*.07f).toInt().coerceIn(2,8)
            v.setInt(R.id.widget_grid,"setNumColumns",2)
            v.setInt(R.id.widget_grid,"setColumnWidth",(tile*density).toInt())
            v.setInt(R.id.widget_grid,"setHorizontalSpacing",(gap*density).toInt())
            v.setInt(R.id.widget_grid,"setVerticalSpacing",(gap*density).toInt())
            v.setInt(R.id.widget_grid,"setStretchMode",GridView.STRETCH_COLUMN_WIDTH)
            val bg=when(cfg.backgroundColor){
                0xF0000000.toInt()->R.drawable.widget_background_black
                0x66101720->R.drawable.widget_background_subtle
                else->R.drawable.widget_background
            }
            v.setInt(R.id.widget_root,"setBackgroundResource",bg)
            v.setViewVisibility(R.id.widget_empty,if(cfg.packages.isEmpty())View.VISIBLE else View.GONE)
            val folder=Intent(c,FolderActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
            v.setOnClickPendingIntent(R.id.widget_open_all,PendingIntent.getActivity(c,id+200000,folder,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            m.updateAppWidget(id,v)
            m.notifyAppWidgetViewDataChanged(id,R.id.widget_grid)
        }
    }
}