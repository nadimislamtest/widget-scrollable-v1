package com.shimul.adaptivewidget
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
data class AppEntry(val pkg:String,val label:String)
class WidgetConfigActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val id=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1)
  if(id<0){setResult(Activity.RESULT_CANCELED);finish();return}
  val initial=WidgetPrefs.load(this,id)
  val apps=packageManager.getInstalledApplications(0).mapNotNull{a->
   if(a.packageName==packageName||packageManager.getLaunchIntentForPackage(a.packageName)==null)null
   else AppEntry(a.packageName,packageManager.getApplicationLabel(a).toString())
  }.sortedBy{it.label.lowercase()}
  setContent{
   var selectedOrder by remember{mutableStateOf(initial.packages.filter{p->apps.any{it.pkg==p}})}
   var cols by remember{mutableIntStateOf(initial.columns)}
   var iconSize by remember{mutableFloatStateOf(initial.iconSize.toFloat())}
   var gap by remember{mutableFloatStateOf(initial.gap.toFloat())}
   var labels by remember{mutableStateOf(initial.showLabels)}
   var bg by remember{mutableIntStateOf(initial.backgroundColor)}
   var query by remember{mutableStateOf("")}
   val darkGlass=0xCC17212B.toInt();val black=0xF0000000.toInt();val clear=0x66101720
   MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF75E0C2),background=Color(0xFF101820),surface=Color(0xFF1B2833))){
    Column(Modifier.fillMaxSize().background(Color(0xFF101820)).padding(16.dp)){
     Text("Configure widget",color=Color.White,fontSize=24.sp)
     Text("${selectedOrder.size} apps selected",color=Color(0xFF9DB2C0))
     Spacer(Modifier.height(8.dp))
     Text("Grid columns",color=Color.White)
     Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){(2..6).forEach{n->FilterChip(selected=cols==n,onClick={cols=n},label={Text("$n")})}}
     Text("Icon size · ${iconSize.toInt()} dp",color=Color.White)
     Slider(value=iconSize,onValueChange={iconSize=it},valueRange=24f..56f)
     Text("Icon spacing · ${gap.toInt()} dp",color=Color.White)
     Slider(value=gap,onValueChange={gap=it},valueRange=0f..14f)
     Row(verticalAlignment=Alignment.CenterVertically){Text("Show app names",color=Color.White,modifier=Modifier.weight(1f));Switch(labels,{labels=it})}
     Text("Widget background",color=Color.White)
     Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
      FilterChip(selected=bg==darkGlass,onClick={bg=darkGlass},label={Text("Glass")})
      FilterChip(selected=bg==black,onClick={bg=black},label={Text("AMOLED")})
      FilterChip(selected=bg==clear,onClick={bg=clear},label={Text("Subtle")})
     }
     if(selectedOrder.isNotEmpty()){
      Text("Selected order · use arrows to rearrange",color=Color(0xFF75E0C2),fontSize=13.sp)
      selectedOrder.take(4).forEachIndexed{index,pkg->
       val title=apps.firstOrNull{it.pkg==pkg}?.label?:pkg
       Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()){
        Text(title,color=Color.White,modifier=Modifier.weight(1f),maxLines=1)
        IconButton(onClick={if(index>0){val a=selectedOrder.toMutableList();val t=a[index];a[index]=a[index-1];a[index-1]=t;selectedOrder=a}},enabled=index>0){Icon(Icons.Rounded.ArrowUpward,null,tint=Color.White)}
        IconButton(onClick={if(index<selectedOrder.lastIndex){val a=selectedOrder.toMutableList();val t=a[index];a[index]=a[index+1];a[index+1]=t;selectedOrder=a}},enabled=index<selectedOrder.lastIndex){Icon(Icons.Rounded.ArrowDownward,null,tint=Color.White)}
       }
      }
     }
     OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text("Search installed apps")},singleLine=true)
     LazyColumn(Modifier.weight(1f)){
      items(apps.filter{it.label.contains(query,true)||it.pkg.contains(query,true)},key={it.pkg}){a->
       val checked=a.pkg in selectedOrder
       Row(Modifier.fillMaxWidth().clickable{
        selectedOrder=if(checked)selectedOrder-a.pkg else selectedOrder+a.pkg
       }.padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically){
        Checkbox(checked,{v->selectedOrder=if(v)selectedOrder+a.pkg else selectedOrder-a.pkg})
        Text(a.label,color=Color.White)
       }
      }
     }
     Button(onClick={
      WidgetPrefs.save(this@WidgetConfigActivity,id,initial.copy(packages=selectedOrder,columns=cols,iconSize=iconSize.toInt(),gap=gap.toInt(),showLabels=labels,backgroundColor=bg))
      AppGridWidgetProvider.update(this@WidgetConfigActivity,AppWidgetManager.getInstance(this@WidgetConfigActivity),id)
      setResult(Activity.RESULT_OK,Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));finish()
     },modifier=Modifier.fillMaxWidth()){Text("Save widget")}
    }
   }
  }
 }
}
