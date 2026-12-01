package com.example.contactlenstracker.ui

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.example.contactlenstracker.data.LensChange
import com.example.contactlenstracker.data.colourForDay
import com.example.contactlenstracker.data.currentDay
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

@Composable
fun LensScreen(viewModel: LensViewModel = viewModel()) {
    val changes by viewModel.changes.collectAsState()
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<LensChange?>(null) }
    val newest = changes.firstOrNull()
    val day = currentDay(newest)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = day?.toString() ?: "–",
            style = MaterialTheme.typography.displayLarge,
            color = Color.White
        )
        Text(
            text = if (day == null) "No changes logged" else "days since last change",
            color = TextSecondary
        )
        EyeImage(colourForDay(day), Modifier.fillMaxWidth(0.7f).aspectRatio(2f))
        if (newest != null) {
            Text("Changed ${formatChange(newest.changedAt)}", color = TextSecondary)
        }
        PillButton(
            text = "Log change",
            onClick = {
                viewModel.logChange {
                    Toast.makeText(context, "Already logged", Toast.LENGTH_SHORT).show()
                }
            },
            color = Color.White,
            contentColor = Color.Black,
            modifier = Modifier.fillMaxWidth()
        )
        ChangeLog(changes, onLongPress = { pendingDelete = it }, modifier = Modifier.weight(1f))
    }

    pendingDelete?.let { change ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this entry?") },
            text = { Text(formatChange(change.changedAt)) },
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

@Composable
private fun EyeImage(colour: Long, modifier: Modifier = Modifier) {
    Box(modifier) {
        Image(
            painter = painterResource(R.drawable.eye_fill),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color(colour)),
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(R.drawable.eye_detail),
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
            Text(
                text = formatChange(change.changedAt),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(onClick = {}, onLongClick = { onLongPress(change) })
                    .padding(vertical = 14.dp)
            )
            HorizontalDivider(color = Hairline)
        }
    }
}
