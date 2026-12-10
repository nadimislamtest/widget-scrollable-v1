package com.shimul.adaptivewidget
import android.app.Activity
import android.os.Bundle
class AppLaunchActivity:Activity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val pkg=intent.getStringExtra(EXTRA_PACKAGE)
  if(!pkg.isNullOrBlank()){
   try{packageManager.getLaunchIntentForPackage(pkg)?.let{startActivity(it)}}catch(_:Exception){}
  }
  finish()
 }
 companion object{const val EXTRA_PACKAGE="com.shimul.adaptivewidget.extra.PACKAGE"}
}
