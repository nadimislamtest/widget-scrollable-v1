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
        val id=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1)
        val config=if(id>=0) WidgetPrefs.load(this,id) else WidgetPrefs.loadDefault(this)
        val apps=config.packages.mapNotNull { pkg ->
            try {
                val info=packageManager.getApplicationInfo(pkg,0)
                if(packageManager.getLaunchIntentForPackage(pkg)==null) null
                else AppEntry(pkg,packageManager.getApplicationLabel(info).toString())
            } catch(_:Exception){null}
        }
        setContent {
            MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF8CE8D2),background=Color(0xFF090F17),surface=Color(0xFF172331))) {
                Column(Modifier.fillMaxSize().background(Color(0xFF090F17)).padding(horizontal=18.dp,vertical=22.dp)) {
                    Text("Your Apps",color=Color.White,fontSize=26.sp)
                    Text("${apps.size} apps  ·  ${config.columns.coerceIn(2,6)} columns",color=Color(0xFF93A7B7),fontSize=13.sp)
                    Spacer(Modifier.height(16.dp))
                    LazyVerticalGrid(
                        columns=GridCells.Fixed(config.columns.coerceIn(2,6)),
                        modifier=Modifier.fillMaxSize(),
                        horizontalArrangement=Arrangement.spacedBy(10.dp),
                        verticalArrangement=Arrangement.spacedBy(12.dp),
                        contentPadding=PaddingValues(bottom=24.dp)
                    ) {
                        items(apps,key={it.pkg}) { app ->
                            val icon=remember(app.pkg){drawableBitmap(packageManager.getApplicationIcon(app.pkg))}
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp))
                                .background(Color(0xFF172331)).clickable {
                                    packageManager.getLaunchIntentForPackage(app.pkg)?.let{startActivity(it)}
                                }.padding(vertical=12.dp,horizontal=4.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                Image(icon.asImageBitmap(),app.label,Modifier.size(if(config.columns>=5)42.dp else 50.dp).clip(RoundedCornerShape(13.dp)))
                                Spacer(Modifier.height(6.dp))
                                Text(app.label,color=Color.White,fontSize=if(config.columns>=5)10.sp else 11.sp,
                                    maxLines=1,overflow=TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
    private fun drawableBitmap(d:Drawable):Bitmap {
        val w=d.intrinsicWidth.coerceAtLeast(1);val h=d.intrinsicHeight.coerceAtLeast(1)
        return Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888).also{b->val c=Canvas(b);d.setBounds(0,0,w,h);d.draw(c)}
    }
}