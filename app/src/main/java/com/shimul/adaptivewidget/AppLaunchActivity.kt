package com.shimul.adaptivewidget
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
class AppLaunchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.getBooleanExtra("open_folder", false)) {
            startActivity(Intent(this, FolderActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)))
        } else {
            val pkg = intent.getStringExtra(EXTRA_PACKAGE)
            if (!pkg.isNullOrBlank()) try { packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) } } catch (_: Exception) {}
        }
        finish()
    }
    companion object { const val EXTRA_PACKAGE = "com.shimul.adaptivewidget.extra.PACKAGE" }
}
