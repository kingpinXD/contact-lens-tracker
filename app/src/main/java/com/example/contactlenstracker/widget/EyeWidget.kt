package com.example.contactlenstracker.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.contactlenstracker.MainActivity
import com.example.contactlenstracker.R
import com.example.contactlenstracker.data.Eye
import com.example.contactlenstracker.data.LensDatabase
import com.example.contactlenstracker.data.colourForDay
import com.example.contactlenstracker.data.currentDay
import com.example.contactlenstracker.data.latestFor
import com.example.contactlenstracker.label
import kotlinx.coroutines.flow.first

class EyeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = LensDatabase.getInstance(context).lensChangeDao()
        val changesFlow = dao.observeAll()
        val initial = changesFlow.first()
        provideContent {
            val changes by changesFlow.collectAsState(initial)
            Row(modifier = GlanceModifier.fillMaxSize().clickable(actionStartActivity<MainActivity>())) {
                Eye.entries.forEach { eye -> EyeButton(eye, colourForDay(currentDay(latestFor(changes, eye)))) }
            }
        }
    }
}

private val LabelColour = ColorProvider(Color(0xFFE5E5EA))

@Composable
private fun RowScope.EyeButton(eye: Eye, colour: Long) {
    val label = eye.label()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.defaultWeight().fillMaxHeight()
    ) {
        Box(contentAlignment = Alignment.Center, modifier = GlanceModifier.defaultWeight().fillMaxWidth()) {
            Image(
                provider = ImageProvider(R.drawable.eye_fill),
                contentDescription = "$label lens",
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
        Text(text = label.take(1), style = TextStyle(color = LabelColour))
    }
}

class EyeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = EyeWidget()
}
