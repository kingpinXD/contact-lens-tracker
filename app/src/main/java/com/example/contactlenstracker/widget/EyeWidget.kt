package com.example.contactlenstracker.widget

import android.content.Context
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.size
import androidx.glance.layout.width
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

private val EYE_GAP = 4.dp

class EyeWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = LensDatabase.getInstance(context).lensChangeDao()
        val changesFlow = dao.observeAll()
        val initial = changesFlow.first()
        provideContent {
            val changes by changesFlow.collectAsState(initial)
            val eyeSize = eyeSize(LocalSize.current)
            Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier.fillMaxSize().clickable(actionStartActivity<MainActivity>())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Eye.entries.forEachIndexed { index, eye ->
                        if (index > 0) Spacer(GlanceModifier.width(EYE_GAP))
                        AnimatedEye(eye, currentDay(latestFor(changes, eye)), eyeSize)
                    }
                }
            }
        }
    }
}

/** Largest 3:4 (width:height) oval size that fits two of them, [EYE_GAP] apart, inside [widget]. */
internal fun eyeSize(widget: DpSize): DpSize {
    val height = min(widget.height, (widget.width - EYE_GAP) / 2 * 4f / 3f)
    return DpSize(height * 3f / 4f, height)
}

internal fun eyeDescription(eye: Eye, day: Int?): String =
    "${eye.label()} lens, " + (day?.let { "day $it" } ?: "nothing logged")

/** The eyeball tinted with the day's colour, with the looping pupil frames on top. */
@Composable
private fun AnimatedEye(eye: Eye, day: Int?, size: DpSize) {
    val context = LocalContext.current
    Box(modifier = GlanceModifier.size(size.width, size.height)) {
        Image(
            provider = ImageProvider(R.drawable.eye_ball),
            contentDescription = eyeDescription(eye, day),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(ColorProvider(Color(colourForDay(day)))),
            modifier = GlanceModifier.fillMaxSize()
        )
        AndroidRemoteViews(
            RemoteViews(context.packageName, R.layout.pupil_flipper),
            GlanceModifier.fillMaxSize()
        )
    }
}

class EyeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = EyeWidget()
}
