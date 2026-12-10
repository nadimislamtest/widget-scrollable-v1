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
            val bg = Color(0xFF080D13)
            val panel = Color(0xFF141F2B)
            val mint = Color(0xFF8BE5CF)
            MaterialTheme(colorScheme = darkColorScheme(primary=mint, background=bg, surface=panel)) {
                LazyColumn(
                    Modifier.fillMaxSize().background(bg).padding(horizontal=18.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp),
                    contentPadding = PaddingValues(top=26.dp, bottom=30.dp)
                ) {
                    item {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Surface(shape=RoundedCornerShape(20.dp), color=Color(0xFF203943), modifier=Modifier.size(62.dp)) {
                                Box(contentAlignment=Alignment.Center) { Icon(Icons.Rounded.Widgets,null,tint=mint,modifier=Modifier.size(35.dp)) }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text("Adaptive Widgets", color=Color.White, fontSize=24.sp)
                                Text("Folders that fit your home screen", color=Color(0xFF9AABBA), fontSize=13.sp)
                            }
                        }
                    }
                    item {
                        Card(colors=CardDefaults.cardColors(containerColor=panel), shape=RoundedCornerShape(25.dp)) {
                            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                                Text("Create a folder", color=Color.White, fontSize=21.sp)
                                Text("Choose your apps. The folder adjusts its layout to the space you give it.", color=Color(0xFFB4C2CE), fontSize=14.sp, lineHeight=20.sp)
                                Button(onClick={
                                    startActivity(Intent(this@MainActivity,WidgetConfigActivity::class.java)
                                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1))
                                }, modifier=Modifier.fillMaxWidth().height(52.dp), shape=RoundedCornerShape(16.dp)) {
                                    Text("Choose apps & customize", fontSize=15.sp)
                                }
                                OutlinedButton(onClick={
                                    val manager=AppWidgetManager.getInstance(this@MainActivity)
                                    manager.requestPinAppWidget(ComponentName(this@MainActivity,AppGridWidgetProvider::class.java),null,null)
                                }, modifier=Modifier.fillMaxWidth().height(50.dp), shape=RoundedCornerShape(16.dp)) {
                                    Icon(Icons.Rounded.Add,null); Spacer(Modifier.width(8.dp)); Text("Add another home widget")
                                }
                            }
                        }
                    }
                    item {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Text("Home screen widgets",color=mint,fontSize=18.sp)
                            Spacer(Modifier.weight(1f))
                            Text("${widgetIds.size} added",color=Color(0xFF91A2B2),fontSize=12.sp)
                        }
                        Text("Each folder keeps its own apps and settings. Tap a folder to open its full app list.",color=Color(0xFF91A2B2),fontSize=13.sp,lineHeight=19.sp)
                    }
                    if(widgetIds.isEmpty()) item {
                        Surface(color=Color(0xFF111A24),shape=RoundedCornerShape(18.dp)) {
                            Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Widgets,null,tint=mint,modifier=Modifier.size(28.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("No widgets yet. Add one and place it on your home screen.",color=Color(0xFF9EADBA),fontSize=13.sp)
                            }
                        }
                    }
                    items(widgetIds.toList(), key={it}) { id ->
                        Surface(color=panel,shape=RoundedCornerShape(18.dp)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=14.dp),verticalAlignment=Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Folder widget",color=Color.White,fontSize=15.sp)
                                    Text("${WidgetPrefs.load(this@MainActivity,id).packages.size} apps selected",color=Color(0xFF9AABBA),fontSize=12.sp)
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
