package com.shimul.adaptivewidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private var widgetIds by mutableStateOf(intArrayOf())
    private fun refreshWidgets() {
        widgetIds = AppWidgetManager.getInstance(this)
            .getAppWidgetIds(ComponentName(this, AppGridWidgetProvider::class.java))
    }
    override fun onResume() { super.onResume(); refreshWidgets() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val bg = Color(0xFF090F17)
            val panel = Color(0xFF172331)
            MaterialTheme(colorScheme = darkColorScheme(primary=Color(0xFF7CE7CE), background=bg, surface=panel)) {
                LazyColumn(
                    Modifier.fillMaxSize().background(bg).padding(horizontal=18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top=28.dp, bottom=28.dp)
                ) {
                    item {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Surface(shape=RoundedCornerShape(18.dp), color=Color(0xFF213B45), modifier=Modifier.size(54.dp)) {
                                Box(contentAlignment=Alignment.Center) { Icon(Icons.Rounded.Widgets,null,tint=Color(0xFF7CE7CE),modifier=Modifier.size(32.dp)) }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text("Adaptive Widgets", color=Color.White, fontSize=25.sp)
                                Text("Your home screen, your layout", color=Color(0xFF9FB2C3), fontSize=13.sp)
                            }
                        }
                    }
                    item {
                        Card(colors=CardDefaults.cardColors(containerColor=panel), shape=RoundedCornerShape(26.dp)) {
                            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement=Arrangement.spacedBy(11.dp)) {
                                Text("Create a folder", color=Color.White, fontSize=19.sp)
                                Text("Choose apps and customize each folder independently.", color=Color(0xFFB2C2CF), fontSize=13.sp)
                                Button(onClick={
                                    startActivity(Intent(this@MainActivity,WidgetConfigActivity::class.java)
                                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1))
                                }, modifier=Modifier.fillMaxWidth(), shape=RoundedCornerShape(16.dp)) {
                                    Text("Choose Apps & Customize")
                                }
                                OutlinedButton(onClick={
                                    val manager=AppWidgetManager.getInstance(this@MainActivity)
                                    manager.requestPinAppWidget(ComponentName(this@MainActivity,AppGridWidgetProvider::class.java),null,null)
                                }, modifier=Modifier.fillMaxWidth(), shape=RoundedCornerShape(16.dp)) {
                                    Icon(Icons.Rounded.Add,null); Spacer(Modifier.width(7.dp)); Text("Add another Home Widget")
                                }
                            }
                        }
                    }
                    item {
                        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF152B32)), shape=RoundedCornerShape(24.dp)) {
                            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.GridView,null,tint=Color(0xFF7CE7CE),modifier=Modifier.size(25.dp))
                                    Spacer(Modifier.width(9.dp))
                                    Text("5 × 6 App Grid",color=Color.White,fontSize=18.sp)
                                }
                                Text("Open your selected apps in a scrollable 5-column grid with up to 6 rows visible. Keep compact folder widgets side-by-side on a 5×6 home layout.",color=Color(0xFFB2C2CF),fontSize=13.sp,lineHeight=19.sp)
                                OutlinedButton(onClick={
                                    val c=WidgetPrefs.loadDefault(this@MainActivity)
                                    WidgetPrefs.saveDefault(this@MainActivity,c.copy(columns=5))
                                    startActivity(Intent(this@MainActivity,FolderActivity::class.java))
                                },modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(15.dp)) { Text("Open 5×6 App Grid") }
                            }
                        }
                    }
                    item {
                        Text("Home Screen Widgets",color=Color(0xFF7CE7CE),fontSize=17.sp)
                        Text("You can add more than one. Each widget has its own app selection and settings.",color=Color(0xFF93A7B7),fontSize=12.sp)
                    }
                    if(widgetIds.isEmpty()) item {
                        Surface(color=Color(0xFF121D28),shape=RoundedCornerShape(18.dp)) {
                            Text("No widget added yet. Tap “Add another Home Widget” and place it on your home screen.",color=Color(0xFF9FB2C3),modifier=Modifier.padding(16.dp),fontSize=13.sp)
                        }
                    }
                    items(widgetIds.toList(), key={it}) { id ->
                        Surface(color=panel,shape=RoundedCornerShape(18.dp)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Folder Widget #${id}",color=Color.White,fontSize=14.sp)
                                    Text("${WidgetPrefs.load(this@MainActivity,id).packages.size} apps selected",color=Color(0xFF9FB2C3),fontSize=12.sp)
                                }
                                TextButton(onClick={
                                    startActivity(Intent(this@MainActivity,WidgetConfigActivity::class.java)
                                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id))
                                }) { Text("Edit") }
                            }
                        }
                    }
                }
            }
        }
    }
}