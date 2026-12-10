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
import androidx.compose.material.icons.rounded.Edit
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
            val bg = Color(0xFF080D13)
            val panel = Color(0xFF15222E)
            val mint = Color(0xFF8DE8D2)
            MaterialTheme(colorScheme = darkColorScheme(primary = mint, background = bg, surface = panel)) {
                LazyColumn(
                    Modifier.fillMaxSize().background(bg).padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 25.dp, bottom = 30.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFF203943), modifier = Modifier.size(58.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Widgets, null, tint = mint, modifier = Modifier.size(33.dp))
                                }
                            }
                            Spacer(Modifier.width(13.dp))
                            Column {
                                Text("Adaptive Widgets", color = Color.White, fontSize = 23.sp)
                                Text("Your home screen, your layout", color = Color(0xFF9AABBA), fontSize = 13.sp)
                            }
                        }
                    }
                    item {
                        Surface(color = panel, shape = RoundedCornerShape(25.dp)) {
                            Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                                Text("Build your folder", color = Color.White, fontSize = 20.sp)
                                Text("Pick your favorite apps. Resize the folder on your home screen and the 2 × 2 preview adapts automatically.",
                                    color = Color(0xFFB5C4CF), fontSize = 13.sp, lineHeight = 19.sp)
                                Button(
                                    onClick = {
                                        startActivity(Intent(this@MainActivity, WidgetConfigActivity::class.java)
                                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1))
                                    },
                                    modifier = Modifier.fillMaxWidth().height(51.dp),
                                    shape = RoundedCornerShape(16.dp)
                                ) { Text("Choose apps & customize") }
                                OutlinedButton(
                                    onClick = {
                                        AppWidgetManager.getInstance(this@MainActivity).requestPinAppWidget(
                                            ComponentName(this@MainActivity, AppGridWidgetProvider::class.java), null, null
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().height(49.dp),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Add another home widget")
                                }
                            }
                        }
                    }
                    item {
                        Surface(color = Color(0xFF102B2D), shape = RoundedCornerShape(22.dp)) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.GridView, null, tint = mint, modifier = Modifier.size(27.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Compact 2 × 2 glass folder", color = Color.White, fontSize = 14.sp)
                                    Text("4 home icons · tap the folder to browse the full scrollable app list",
                                        color = Color(0xFF9BBAB8), fontSize = 11.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Your home widgets", color = mint, fontSize = 18.sp)
                            Spacer(Modifier.weight(1f))
                            Text("${widgetIds.size} active", color = Color(0xFF91A2B2), fontSize = 12.sp)
                        }
                    }
                    if (widgetIds.isEmpty()) item {
                        Surface(color = Color(0xFF111A24), shape = RoundedCornerShape(18.dp)) {
                            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Widgets, null, tint = mint, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("No folders added yet. Create one, then add the widget from your home screen.",
                                    color = Color(0xFF9EADBA), fontSize = 13.sp)
                            }
                        }
                    }
                    items(widgetIds.toList(), key = { it }) { id ->
                        Surface(color = panel, shape = RoundedCornerShape(19.dp)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = Color(0xFF203943), shape = RoundedCornerShape(13.dp), modifier = Modifier.size(42.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.GridView, null, tint = mint)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Folder ${id}", color = Color.White, fontSize = 14.sp)
                                    Text("${WidgetPrefs.load(this@MainActivity, id).packages.size} apps selected",
                                        color = Color(0xFF9AABBA), fontSize = 11.sp)
                                }
                                TextButton(onClick = {
                                    startActivity(Intent(this@MainActivity, WidgetConfigActivity::class.java)
                                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
                                }) {
                                    Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Edit")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
