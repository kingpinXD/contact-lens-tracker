package com.example.contactlenstracker.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.unit.ColorProvider
import com.example.contactlenstracker.R
import com.example.contactlenstracker.data.LensDatabase
import com.example.contactlenstracker.data.colourForDay
import com.example.contactlenstracker.data.currentDay
import com.example.contactlenstracker.lensRepository

class EyeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = LensDatabase.getInstance(context).lensChangeDao()
        val initial = dao.latest()
        provideContent {
            val latestFlow = remember { dao.observeLatest() }
            val latest by latestFlow.collectAsState(initial)
            Eye(colourForDay(currentDay(latest)))
        }
    }
}

@Composable
private fun Eye(colour: Long) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<LogChangeAction>())
    ) {
        Image(
            provider = ImageProvider(R.drawable.eye_fill),
            contentDescription = "Log lens change",
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(ColorProvider(Color(colour))),
            modifier = GlanceModifier.fillMaxSize()
        )
        Image(
            provider = ImageProvider(R.drawable.eye_detail),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = GlanceModifier.fillMaxSize()
        )
    }
}

class LogChangeAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        lensRepository(context).logChange(System.currentTimeMillis())
    }
}

class EyeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = EyeWidget()
}
