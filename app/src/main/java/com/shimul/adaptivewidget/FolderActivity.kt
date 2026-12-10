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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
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
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)
        val config = if (id >= 0) WidgetPrefs.load(this, id) else WidgetPrefs.loadDefault(this)
        val apps = config.packages.mapNotNull { pkg ->
            try {
                val info = packageManager.getApplicationInfo(pkg, 0)
                if (packageManager.getLaunchIntentForPackage(pkg) == null) null
                else AppEntry(pkg, packageManager.getApplicationLabel(info).toString())
            } catch (_: Exception) { null }
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF9BE8D3),
                background = Color(0xFF111820),
                surface = Color(0xDDFFFFFF)
            )) {
                Box(Modifier.fillMaxSize().background(Color(0xCC101820)).padding(18.dp), contentAlignment = Alignment.Center) {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                        .background(Color(0xDDE8E5F5)).padding(18.dp)) {
                        Text("My Apps", color = Color(0xFF20212A), fontSize = 20.sp)
                        Text("${apps.size} apps", color = Color(0xFF555766), fontSize = 12.sp)
                        Spacer(Modifier.height(14.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(config.columns.coerceIn(2, 6)),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(apps, key = { it.pkg }) { app ->
                                val icon = remember(app.pkg) { drawableBitmap(packageManager.getApplicationIcon(app.pkg)) }
                                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                    .background(Color(0x44FFFFFF)).clickable {
                                        packageManager.getLaunchIntentForPackage(app.pkg)?.let { startActivity(it) }
                                        finish()
                                    }.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                    Image(icon.asImageBitmap(), app.label, Modifier.size(48.dp).clip(RoundedCornerShape(13.dp)))
                                    Spacer(Modifier.height(5.dp))
                                    Text(app.label, color = Color(0xFF252631), fontSize = 11.sp,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun drawableBitmap(drawable: Drawable): Bitmap {
        val w = drawable.intrinsicWidth.coerceAtLeast(1)
        val h = drawable.intrinsicHeight.coerceAtLeast(1)
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bitmap ->
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, w, h)
            drawable.draw(canvas)
        }
    }
}