package com.example.contactlenstracker

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.contactlenstracker.ui.LensScreen
import com.example.contactlenstracker.ui.theme.LensTheme
import com.example.contactlenstracker.widget.EyeWidgetReceiver

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BuildConfig.DEBUG && intent.getBooleanExtra("pinWidget", false)) requestPinWidget()
        setContent { LensTheme { LensScreen() } }
    }

    private fun requestPinWidget() {
        AppWidgetManager.getInstance(this)
            .requestPinAppWidget(ComponentName(this, EyeWidgetReceiver::class.java), null, null)
    }
}
