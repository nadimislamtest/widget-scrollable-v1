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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AppEntry(val pkg: String, val label: String)

class WidgetConfigActivity : ComponentActivity() {
    private fun drawableBitmap(drawable: Drawable): Bitmap {
        val w = drawable.intrinsicWidth.coerceIn(1, 256)
        val h = drawable.intrinsicHeight.coerceIn(1, 256)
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
            var selected by remember { mutableStateOf(initial.packages.filter { p -> apps.any { it.pkg == p } }) }
            var labels by remember { mutableStateOf(initial.showLabels) }
            var background by remember { mutableIntStateOf(initial.backgroundColor) }
            var query by remember { mutableStateOf("") }
            val mint = Color(0xFF8DE8D2)
            val bg = Color(0xFF080D13)
            val panel = Color(0xFF17232F)
            val filtered = remember(query, apps) {
                apps.filter { it.label.contains(query, true) || it.pkg.contains(query, true) }
            }
            MaterialTheme(colorScheme = darkColorScheme(primary = mint, background = bg, surface = panel)) {
                Column(Modifier.fillMaxSize().background(bg).statusBarsPadding()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(if (isDefaultSetup) "Create a folder" else "Edit folder",
                                color = Color.White, fontSize = 24.sp)
                            Text("Make your home screen feel yours", color = Color(0xFF92A6B6), fontSize = 12.sp)
                        }
                        Surface(color = Color(0xFF193C3B), shape = RoundedCornerShape(14.dp)) {
                            Text("${selected.size} selected", color = mint,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontSize = 12.sp)
                        }
                    }

                    LazyColumn(
                        Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        item {
                            Surface(color = panel, shape = RoundedCornerShape(24.dp)) {
                                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("Live folder preview", color = Color.White, fontSize = 16.sp)
                                            Text("First four apps · adaptive 2 × 2", color = Color(0xFF91A5B5), fontSize = 11.sp)
                                        }
                                        Text("AUTO FIT", color = mint, fontSize = 10.sp)
                                    }
                                    Spacer(Modifier.height(13.dp))
                                    val preview = selected.mapNotNull { p -> apps.firstOrNull { it.pkg == p } }.take(4)
                                    Box(
                                        Modifier.fillMaxWidth().height(150.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0x55384B5A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (preview.isEmpty()) {
                                            Text("Choose apps to see your folder", color = Color(0xFF9AABB8), fontSize = 12.sp)
                                        } else {
                                            LazyVerticalGrid(
                                                columns = GridCells.Fixed(2),
                                                modifier = Modifier.widthIn(max = 210.dp).fillMaxHeight(0.92f),
                                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                verticalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                gridItems(preview, key = { it.pkg }) { app ->
                                                    val icon = remember(app.pkg) {
                                                        drawableBitmap(packageManager.getApplicationIcon(app.pkg))
                                                    }
                                                    Column(
                                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                                                            .background(Color(0x44FFFFFF)).padding(7.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Image(icon.asImageBitmap(), app.label,
                                                            Modifier.size(35.dp).clip(RoundedCornerShape(11.dp)))
                                                        if (labels) Text(app.label, color = Color.White, fontSize = 8.sp,
                                                            maxLines = 1)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("Show app names", color = Color.White, fontSize = 13.sp)
                                            Text("Hide labels for a cleaner compact look", color = Color(0xFF8FA2B2), fontSize = 10.sp)
                                        }
                                        Switch(checked = labels, onCheckedChange = { labels = it })
                                    }
                                }
                            }
                        }
                        item {
                            Surface(color = panel, shape = RoundedCornerShape(20.dp)) {
                                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                                    Text("Folder appearance", color = Color.White, fontSize = 15.sp)
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(selected = background == 0xCC17212B.toInt(),
                                            onClick = { background = 0xCC17212B.toInt() }, label = { Text("Glass") })
                                        FilterChip(selected = background == 0xF0000000.toInt(),
                                            onClick = { background = 0xF0000000.toInt() }, label = { Text("AMOLED") })
                                        FilterChip(selected = background == 0x66101720,
                                            onClick = { background = 0x66101720 }, label = { Text("Soft") })
                                    }
                                }
                            }
                        }
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Choose apps", color = mint, fontSize = 16.sp)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { selected = apps.map { it.pkg } }) { Text("Select all") }
                                TextButton(onClick = { selected = emptyList() }) { Text("Clear") }
                            }
                            OutlinedTextField(
                                value = query, onValueChange = { query = it },
                                modifier = Modifier.fillMaxWidth(), singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                placeholder = { Text("Search installed apps") },
                                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = mint) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = mint, unfocusedBorderColor = Color(0xFF344554),
                                    focusedTextColor = Color.White, unfocusedTextColor = Color.White
                                )
                            )
                        }
                        items(filtered, key = { it.pkg }) { app ->
                            val checked = app.pkg in selected
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                                    .background(panel).clickable {
                                        selected = if (checked) selected - app.pkg else selected + app.pkg
                                    }.padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val icon = remember(app.pkg) { drawableBitmap(packageManager.getApplicationIcon(app.pkg)) }
                                Image(icon.asImageBitmap(), app.label, Modifier.size(37.dp).clip(RoundedCornerShape(11.dp)))
                                Spacer(Modifier.width(11.dp))
                                Text(app.label, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f), maxLines = 1)
                                Checkbox(checked = checked, onCheckedChange = { value ->
                                    selected = if (value) selected + app.pkg else selected - app.pkg
                                })
                                if (checked) {
                                    val index = selected.indexOf(app.pkg)
                                    IconButton(onClick = {
                                        if (index > 0) {
                                            val copy = selected.toMutableList()
                                            val v = copy.removeAt(index)
                                            copy.add(index - 1, v)
                                            selected = copy
                                        }
                                    }, enabled = index > 0) {
                                        Icon(Icons.Rounded.ArrowUpward, null, tint = Color(0xFFB9CAD5))
                                    }
                                    IconButton(onClick = {
                                        if (index < selected.lastIndex) {
                                            val copy = selected.toMutableList()
                                            val v = copy.removeAt(index)
                                            copy.add(index + 1, v)
                                            selected = copy
                                        }
                                    }, enabled = index < selected.lastIndex) {
                                        Icon(Icons.Rounded.ArrowDownward, null, tint = Color(0xFFB9CAD5))
                                    }
                                }
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val config = WidgetConfig(
                                packages = selected, columns = 2, iconSize = 40,
                                gap = 5, showLabels = labels, backgroundColor = background
                            )
                            if (isDefaultSetup) WidgetPrefs.saveDefault(this@WidgetConfigActivity, config)
                            else {
                                WidgetPrefs.save(this@WidgetConfigActivity, id, config)
                                AppGridWidgetProvider.update(this@WidgetConfigActivity,
                                    AppWidgetManager.getInstance(this@WidgetConfigActivity), id)
                                setResult(Activity.RESULT_OK,
                                    Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
                            }
                            finish()
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp).height(54.dp),
                        shape = RoundedCornerShape(17.dp)
                    ) { Text(if (isDefaultSetup) "Save folder setup" else "Save changes", fontSize = 15.sp) }
                }
            }
        }
    }
}
