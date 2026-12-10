package com.shimul.adaptivewidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AppEntry(val pkg: String, val label: String)

class WidgetConfigActivity : ComponentActivity() {
    private fun drawableBitmap(drawable: Drawable): Bitmap {
        val w = drawable.intrinsicWidth.coerceAtLeast(1)
        val h = drawable.intrinsicHeight.coerceAtLeast(1)
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bitmap ->
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, w, h)
            drawable.draw(canvas)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)
        val isDefaultSetup = id < 0
        if (!isDefaultSetup && id == AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(Activity.RESULT_CANCELED)
            finish()
            return
        }

        val apps = packageManager.getInstalledApplications(0).mapNotNull { app ->
            if (app.packageName == packageName || packageManager.getLaunchIntentForPackage(app.packageName) == null) null
            else AppEntry(app.packageName, packageManager.getApplicationLabel(app).toString())
        }.sortedBy { it.label.lowercase() }

        val initial = if (isDefaultSetup) WidgetPrefs.loadDefault(this) else WidgetPrefs.load(this, id)
        setContent {
            var selectedOrder by remember { mutableStateOf(initial.packages.filter { p -> apps.any { it.pkg == p } }) }
            var columns by remember { mutableIntStateOf(initial.columns.coerceIn(2, 6)) }
            var iconSize by remember { mutableFloatStateOf(initial.iconSize.toFloat()) }
            var gap by remember { mutableFloatStateOf(initial.gap.toFloat()) }
            var labels by remember { mutableStateOf(initial.showLabels) }
            var backgroundColor by remember { mutableIntStateOf(initial.backgroundColor) }
            var query by remember { mutableStateOf("") }

            val glass = 0xCC17212B.toInt()
            val amoled = 0xF0000000.toInt()
            val subtle = 0x66101720
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF75E0C2),
                background = Color(0xFF101820),
                surface = Color(0xFF1B2833)
            )) {
                Column(Modifier.fillMaxSize().background(Color(0xFF101820)).padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("Choose apps for your widget", color = Color.White, fontSize = 22.sp)
                    Text("${selectedOrder.size} apps selected", color = Color(0xFF75E0C2), fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Icon size · ${iconSize.toInt()} dp", color = Color.White)
                    Slider(value = iconSize, onValueChange = { iconSize = it }, valueRange = 24f..56f)
                    Text("Spacing · ${gap.toInt()} dp", color = Color.White)
                    Slider(value = gap, onValueChange = { gap = it }, valueRange = 0f..14f)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Show app names", color = Color.White, modifier = Modifier.weight(1f))
                        Switch(checked = labels, onCheckedChange = { labels = it })
                    }
                    Text("Folder grid layout", color = Color(0xFF75E0C2), fontSize = 16.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = columns == 2, onClick = { columns = 2 }, label = { Text("2 × 2") })
                        FilterChip(selected = columns == 5, onClick = { columns = 5 }, label = { Text("5 × 6") })
                        FilterChip(selected = columns == 6, onClick = { columns = 6 }, label = { Text("6 cols") })
                    }
                    Text("5 × 6 mode opens a scrollable app grid; use compact widgets to place up to three folders across a 5-column home screen.", color = Color(0xFFB7C7D1), fontSize = 11.sp)
                    Text("Background", color = Color.White)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = backgroundColor == glass, onClick = { backgroundColor = glass }, label = { Text("Glass") })
                        FilterChip(selected = backgroundColor == amoled, onClick = { backgroundColor = amoled }, label = { Text("AMOLED") })
                        FilterChip(selected = backgroundColor == subtle, onClick = { backgroundColor = subtle }, label = { Text("Subtle") })
                    }
                    Text("Folder preview", color = Color(0xFF75E0C2), fontSize = 16.sp)
                    val previewApps = selectedOrder.mapNotNull { pkg -> apps.firstOrNull { it.pkg == pkg } }.take(4)
                    if (previewApps.isEmpty()) {
                        Text("Select apps below to preview your folder.", color = Color(0xFFB7C7D1))
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxWidth().height(112.dp)
                                .background(Color(0x33FFFFFF), RoundedCornerShape(18.dp)).padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            gridItems(previewApps, key = { it.pkg }) { app ->
                                val bitmap = remember(app.pkg) { drawableBitmap(packageManager.getApplicationIcon(app.pkg)) }
                                Column(
                                    Modifier.fillMaxWidth().background(Color(0x33FFFFFF), RoundedCornerShape(12.dp)).padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(bitmap.asImageBitmap(), app.label, Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)))
                                    if (labels) Text(app.label, color = Color.White, fontSize = 9.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Search installed apps") }, singleLine = true
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Installed apps", color = Color(0xFF75E0C2))
                        TextButton(onClick = { selectedOrder = apps.map { it.pkg } }) { Text("Select all") }
                        TextButton(onClick = { selectedOrder = emptyList() }) { Text("Clear") }
                    }
                    LazyColumn(Modifier.weight(1f)) {
                        items(apps.filter { it.label.contains(query, true) || it.pkg.contains(query, true) }, key = { it.pkg }) { app ->
                            val checked = app.pkg in selectedOrder
                            Row(
                                Modifier.fillMaxWidth().clickable {
                                    selectedOrder = if (checked) selectedOrder - app.pkg else selectedOrder + app.pkg
                                }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = { value ->
                                    selectedOrder = if (value) selectedOrder + app.pkg else selectedOrder - app.pkg
                                })
                                Text(app.label, color = Color.White, modifier = Modifier.weight(1f), maxLines = 1)
                                if (checked) {
                                    val index = selectedOrder.indexOf(app.pkg)
                                    IconButton(onClick = {
                                        if (index > 0) {
                                            val list = selectedOrder.toMutableList()
                                            val item = list.removeAt(index)
                                            list.add(index - 1, item)
                                            selectedOrder = list
                                        }
                                    }, enabled = index > 0) {
                                        Icon(Icons.Rounded.ArrowUpward, null, tint = Color.White)
                                    }
                                    IconButton(onClick = {
                                        if (index < selectedOrder.lastIndex) {
                                            val list = selectedOrder.toMutableList()
                                            val item = list.removeAt(index)
                                            list.add(index + 1, item)
                                            selectedOrder = list
                                        }
                                    }, enabled = index < selectedOrder.lastIndex) {
                                        Icon(Icons.Rounded.ArrowDownward, null, tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val config = WidgetConfig(
                                packages = selectedOrder, columns = columns, iconSize = iconSize.toInt(),
                                gap = gap.toInt(), showLabels = labels, backgroundColor = backgroundColor
                            )
                            if (isDefaultSetup) {
                                WidgetPrefs.saveDefault(this@WidgetConfigActivity, config)
                            } else {
                                WidgetPrefs.save(this@WidgetConfigActivity, id, config)
                                AppGridWidgetProvider.update(
                                    this@WidgetConfigActivity, AppWidgetManager.getInstance(this@WidgetConfigActivity), id
                                )
                                setResult(Activity.RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
                            }
                            finish()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (isDefaultSetup) "Save app selection" else "Save widget") }
                }
            }
        }
    }
}
