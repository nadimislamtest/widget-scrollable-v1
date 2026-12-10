package com.shimul.adaptivewidget
import android.content.Context
data class WidgetConfig(val packages:List<String> = emptyList(), val columns:Int=4, val iconSize:Int=40, val gap:Int=5, val showLabels:Boolean=true, val backgroundColor:Int=0xCC17212B.toInt(), val radius:Int=22)
object WidgetPrefs {
 private fun p(c:Context)=c.getSharedPreferences("widget_configs",Context.MODE_PRIVATE)
 fun load(c:Context,id:Int):WidgetConfig { val x=p(c); val k="widget_$id"; return WidgetConfig(x.getString("$k.apps","")!!.split("|").filter{it.isNotBlank()},x.getInt("$k.columns",4),x.getInt("$k.icon",40),x.getInt("$k.gap",5),x.getBoolean("$k.labels",true),x.getInt("$k.bg",0xCC17212B.toInt()),x.getInt("$k.radius",22)) }
 fun save(c:Context,id:Int,v:WidgetConfig){val k="widget_$id";p(c).edit().putString("$k.apps",v.packages.joinToString("|")).putInt("$k.columns",v.columns.coerceIn(2,6)).putInt("$k.icon",v.iconSize.coerceIn(24,64)).putInt("$k.gap",v.gap.coerceIn(0,16)).putBoolean("$k.labels",v.showLabels).putInt("$k.bg",v.backgroundColor).putInt("$k.radius",v.radius.coerceIn(8,32)).apply()}
 fun delete(c:Context,id:Int){val k="widget_$id";p(c).edit().remove("$k.apps").remove("$k.columns").remove("$k.icon").remove("$k.gap").remove("$k.labels").remove("$k.bg").remove("$k.radius").apply()}
}
