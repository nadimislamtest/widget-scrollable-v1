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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
data class AppEntry(val pkg:String,val label:String)
class WidgetConfigActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val id=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);if(id<0){setResult(Activity.RESULT_CANCELED);finish();return}
 val initial=WidgetPrefs.load(this,id);val apps=packageManager.getInstalledApplications(0).mapNotNull{a->if(a.packageName==packageName||packageManager.getLaunchIntentForPackage(a.packageName)==null)null else AppEntry(a.packageName,packageManager.getApplicationLabel(a).toString())}.sortedBy{it.label.lowercase()}
 setContent{var chosen by remember{mutableStateOf(initial.packages.toSet())};var cols by remember{mutableIntStateOf(initial.columns)};var labels by remember{mutableStateOf(initial.showLabels)};var query by remember{mutableStateOf("")}
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF75E0C2),background=Color(0xFF101820),surface=Color(0xFF1B2833))){
 Column(Modifier.fillMaxSize().background(Color(0xFF101820)).padding(18.dp)){
 Text("Configure widget",color=Color.White,fontSize=25.sp);Text("Select apps · ${chosen.size} selected",color=Color(0xFF9DB2C0));Spacer(Modifier.height(10.dp))
 OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text("Search apps")},singleLine=true)
 Text("Grid columns",color=Color.White);Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){(2..6).forEach{n->FilterChip(selected=cols==n,onClick={cols=n},label={Text("$n")})}}
 Row(verticalAlignment=Alignment.CenterVertically){Text("Show app names",color=Color.White,modifier=Modifier.weight(1f));Switch(labels,{labels=it})}
 LazyColumn(Modifier.weight(1f)){items(apps.filter{it.label.contains(query,true)||it.pkg.contains(query,true)},key={it.pkg}){a->Row(Modifier.fillMaxWidth().clickable{chosen=if(a.pkg in chosen)chosen-a.pkg else chosen+a.pkg}.padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically){Checkbox(a.pkg in chosen,{v->chosen=if(v)chosen+a.pkg else chosen-a.pkg});Text(a.label,color=Color.White)}}}
 Button(onClick={WidgetPrefs.save(this@WidgetConfigActivity,id,initial.copy(packages=apps.map{it.pkg}.filter{it in chosen},columns=cols,showLabels=labels));AppGridWidgetProvider.update(this@WidgetConfigActivity,AppWidgetManager.getInstance(this@WidgetConfigActivity),id);setResult(Activity.RESULT_OK,Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));finish()},modifier=Modifier.fillMaxWidth()){Text("Save widget")}
 }
 }
 }
 }
}
