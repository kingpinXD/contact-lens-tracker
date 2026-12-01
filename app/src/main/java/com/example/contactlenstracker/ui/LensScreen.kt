package com.example.contactlenstracker.ui

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.contactlenstracker.LensViewModel
import com.example.contactlenstracker.R
import com.example.contactlenstracker.data.Eye
import com.example.contactlenstracker.data.LensChange
import com.example.contactlenstracker.data.colourForDay
import com.example.contactlenstracker.data.currentDay
import com.example.contactlenstracker.data.latestFor
import com.example.contactlenstracker.data.sharedDay
import com.example.contactlenstracker.label
import com.example.contactlenstracker.ui.theme.Hairline
import com.example.contactlenstracker.ui.theme.TextSecondary
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CHANGE_FORMAT = DateTimeFormatter.ofPattern("EEE d MMM, h:mm a", Locale.ENGLISH)

/** e.g. "Tue 1 Dec, 9:14 AM". */
internal fun formatChange(changedAt: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    CHANGE_FORMAT.format(Instant.ofEpochMilli(changedAt).atZone(zone))

private val RESET_BUTTONS = listOf(
    "Reset left" to listOf(Eye.LEFT),
    "Reset both" to Eye.entries,
    "Reset right" to listOf(Eye.RIGHT),
)

@Composable
fun LensScreen(viewModel: LensViewModel = viewModel()) {
    val changes by viewModel.changes.collectAsState()
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<LensChange?>(null) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            RESET_BUTTONS.forEach { (text, eyes) ->
                PillButton(
                    text = text,
                    onClick = {
                        viewModel.logChange(eyes) {
                            Toast.makeText(context, "Already logged", Toast.LENGTH_SHORT).show()
                        }
                    },
                    color = Color.White,
                    contentColor = Color.Black,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        val days = Eye.entries.associateWith { currentDay(latestFor(changes, it)) }
        val shared = sharedDay(days.getValue(Eye.LEFT), days.getValue(Eye.RIGHT))
        if (shared != null) {
            DayNumber(shared)
            Text("Both eyes", color = TextSecondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Eye.entries.forEach { eye ->
                EyeStatus(eye, days.getValue(eye), showDay = shared == null, Modifier.weight(1f))
            }
        }
        ChangeLog(changes, onLongPress = { pendingDelete = it }, modifier = Modifier.weight(1f))
    }

    pendingDelete?.let { change ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this entry?") },
            text = { Text("${change.eye.label()} eye, ${formatChange(change.changedAt)}") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(change)
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

/** Big day number (no upper limit); "–" when nothing is logged. */
@Composable
private fun DayNumber(day: Int?) {
    Text(
        text = day?.toString() ?: "–",
        style = MaterialTheme.typography.displayLarge,
        color = Color.White
    )
}

/** The eye's own day number (unless shared above), its name, then the eye in that day's colour. */
@Composable
private fun EyeStatus(eye: Eye, day: Int?, showDay: Boolean, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        if (showDay) DayNumber(day)
        Text(eye.label(), color = TextSecondary)
        EyeImage(colourForDay(day), Modifier.height(120.dp).aspectRatio(0.75f))
    }
}

@Composable
private fun EyeImage(colour: Long, modifier: Modifier = Modifier) {
    Box(modifier) {
        Image(
            painter = painterResource(R.drawable.eye_ball),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color(colour)),
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(R.drawable.pupil_centre),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChangeLog(
    changes: List<LensChange>,
    onLongPress: (LensChange) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier.fillMaxWidth()) {
        items(changes, key = { it.id }) { change ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(onClick = {}, onLongClick = { onLongPress(change) })
                    .padding(vertical = 14.dp)
            ) {
                Text(change.eye.label(), color = TextSecondary, modifier = Modifier.width(56.dp))
                Text(formatChange(change.changedAt), color = Color.White)
            }
            HorizontalDivider(color = Hairline)
        }
    }
}
