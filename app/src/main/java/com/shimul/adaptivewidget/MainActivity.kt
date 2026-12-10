package com.shimul.adaptivewidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF75E0C2),
                background = Color(0xFF101820),
                surface = Color(0xFF1B2833)
            )) {
                Column(
                    Modifier.fillMaxSize().background(Color(0xFF101820)).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Widgets, null, tint = Color(0xFF75E0C2), modifier = Modifier.size(38.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Adaptive Widgets", color = Color.White, fontSize = 25.sp)
                            Text("Your apps, your grid.", color = Color(0xFF9DB2C0))
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2833)),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("1. Choose your apps", color = Color.White, fontSize = 20.sp)
                            Text("Select installed apps first. Your selection will be used when you add a widget.", color = Color(0xFFB7C7D1))
                            Button(
                                onClick = {
                                    startActivity(Intent(this@MainActivity, WidgetConfigActivity::class.java)
                                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Select Apps & Customize") }
                            OutlinedButton(
                                onClick = {
                                    AppWidgetManager.getInstance(this@MainActivity).requestPinAppWidget(
                                        ComponentName(this@MainActivity, AppGridWidgetProvider::class.java), null, null
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("2. Add widget to Home Screen") }
                        }
                    }
                    Text("Automatic layout", color = Color(0xFF75E0C2), fontSize = 18.sp)
                    Text(
                        "• Widget grid adapts to its resized width\n" +
                        "• App icons shrink to fit the available cell size\n" +
                        "• Selected apps stay in your chosen order\n" +
                        "• Scroll vertically inside the widget for more apps\n" +
                        "• Every widget can keep its own settings",
                        color = Color.White,
                        lineHeight = 25.sp
                    )
                }
            }
        }
    }
}
