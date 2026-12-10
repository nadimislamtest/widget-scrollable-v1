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
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF75E0C2),background=Color(0xFF101820),surface=Color(0xFF1B2833))){
 Column(Modifier.fillMaxSize().background(Color(0xFF101820)).padding(22.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Rounded.Widgets,null,tint=Color(0xFF75E0C2),modifier=Modifier.size(36.dp));Spacer(Modifier.width(12.dp));Column{Text("Adaptive Widgets",color=Color.White,fontSize=25.sp);Text("Your apps, your grid.",color=Color(0xFF9DB2C0))}}
 Spacer(Modifier.height(26.dp));Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF1B2833)),shape=RoundedCornerShape(24.dp)){Column(Modifier.padding(18.dp)){Text("Create your home widget",color=Color.White,fontSize=19.sp);Spacer(Modifier.height(8.dp));Text("Add Adaptive Widgets from your launcher's widget picker. Each instance keeps its own app list, columns and label setting.",color=Color(0xFFB7C7D1));Spacer(Modifier.height(14.dp));Button(onClick={startActivity(Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER,ComponentName(this@MainActivity,AppGridWidgetProvider::class.java)))},modifier=Modifier.fillMaxWidth()){Text("Add widget")}}}
 Spacer(Modifier.height(18.dp));Text("How it works",color=Color(0xFF75E0C2),fontSize=17.sp);Text("• Scroll vertically to reach more apps\n• Choose 2–6 columns per widget\n• Resize from the home screen\n• Tap a widget to edit its selection\n• Widgets stay independent",color=Color.White,lineHeight=26.sp)
 }
 }
 }}
}
