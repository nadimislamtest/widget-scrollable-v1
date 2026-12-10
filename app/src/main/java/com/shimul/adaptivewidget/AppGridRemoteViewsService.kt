package com.shimul.adaptivewidget
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.widget.RemoteViewsService
class AppGridRemoteViewsService:RemoteViewsService(){override fun onGetViewFactory(i:Intent)=AppGridFactory(applicationContext,i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1))}
