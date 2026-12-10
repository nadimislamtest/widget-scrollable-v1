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
import androidx.compose.material3.*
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
                primary = Color(0xFF8CE8D2),
                background = Color(0xFF080D13),
                surface = Color(0xFF172331)
            )) {
                Column(
                    Modifier.fillMaxSize().background(Color(0xFF080D13))
                        .statusBarsPadding().padding(horizontal = 16.dp)
                ) {
                    Spacer(Modifier.height(18.dp))
                    Text("Your folder", color = Color.White, fontSize = 25.sp)
                    Text(apps.size.toString() + " apps · automatically fitted grid",
                        color = Color(0xFF91A5B6), fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 68.dp),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 26.dp)
                    ) {
                        items(apps, key = { it.pkg }) { app ->
                            val icon = remember(app.pkg) { drawableBitmap(packageManager.getApplicationIcon(app.pkg)) }
                            Column(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                                    .background(Color(0xFF172331)).clickable {
                                        packageManager.getLaunchIntentForPackage(app.pkg)?.let { startActivity(it) }
                                    }.padding(horizontal = 4.dp, vertical = 11.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(icon.asImageBitmap(), app.label,
                                    Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)))
                                Spacer(Modifier.height(6.dp))
                                Text(app.label, color = Color.White, fontSize = 10.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { b ->
            val c = Canvas(b)
            d.setBounds(0, 0, w, h)
            d.draw(c)
        }
    }
}