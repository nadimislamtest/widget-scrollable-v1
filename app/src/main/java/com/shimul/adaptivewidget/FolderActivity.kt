package com.shimul.adaptivewidget

import android.appwidget.AppWidgetManager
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class FolderActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 19)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 19)

        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)
        val config = if (id >= 0) WidgetPrefs.load(this, id) else WidgetPrefs.loadDefault(this)
        val apps = config.packages.distinct().mapNotNull { pkg ->
            try {
                val info = packageManager.getApplicationInfo(pkg, 0)
                if (packageManager.getLaunchIntentForPackage(pkg) == null) null
                else AppEntry(pkg, packageManager.getApplicationLabel(info).toString())
            } catch (_: Exception) { null }
        }.sortedBy { it.label.lowercase() }

        setContent {
            var query by remember { mutableStateOf("") }
            val filtered = remember(query, apps) {
                if (query.isBlank()) apps else apps.filter {
                    it.label.contains(query, true) || it.pkg.contains(query, true)
                }
            }
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF8DE8D2),
                background = Color(0xFF080D13),
                surface = Color(0xFF17232F)
            )) {
                Column(
                    Modifier.fillMaxSize().background(Color(0xFF080D13))
                        .statusBarsPadding().navigationBarsPadding()
                        .padding(horizontal = 18.dp)
                ) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { finish() }) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Spacer(Modifier.width(4.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Your folder", color = Color.White, fontSize = 23.sp)
                            Text("${apps.size} apps · swipe to browse", color = Color(0xFF93A6B7), fontSize = 12.sp)
                        }
                        Surface(color = Color(0xFF193C3B), shape = RoundedCornerShape(14.dp)) {
                            Text("${filtered.size}", color = Color(0xFF8DE8D2),
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp), fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(17.dp),
                        placeholder = { Text("Search apps", color = Color(0xFF8495A5)) },
                        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color(0xFF8DE8D2)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF65CDB7),
                            unfocusedBorderColor = Color(0xFF344554),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color(0xFF8DE8D2)
                        )
                    )
                    Spacer(Modifier.height(14.dp))
                    if (filtered.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(if (apps.isEmpty()) "No apps in this folder yet" else "No matching apps",
                                color = Color(0xFF9AABB9), fontSize = 14.sp)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 76.dp),
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filtered, key = { it.pkg }) { app ->
                                val icon = remember(app.pkg) {
                                    drawableBitmap(packageManager.getApplicationIcon(app.pkg))
                                }
                                Column(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp))
                                        .background(Color(0xFF17232F))
                                        .clickable {
                                            packageManager.getLaunchIntentForPackage(app.pkg)?.let { startActivity(it) }
                                        }.padding(horizontal = 5.dp, vertical = 13.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(icon.asImageBitmap(), app.label,
                                        Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)))
                                    Spacer(Modifier.height(8.dp))
                                    Text(app.label, color = Color(0xFFEAF2F6), fontSize = 10.sp,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun drawableBitmap(d: Drawable): Bitmap {
        val w = d.intrinsicWidth.coerceIn(1, 256)
        val h = d.intrinsicHeight.coerceIn(1, 256)
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bitmap ->
            val canvas = Canvas(bitmap)
            d.setBounds(0, 0, w, h)
            d.draw(canvas)
        }
    }
}
