package com.example.contactlenstracker.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

private val confirmHaptic =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM
    else HapticFeedbackConstants.VIRTUAL_KEY

private const val PRESSED_SCALE = 0.97f
private const val PRESSED_ALPHA = 0.8f

/** Fully rounded 48 dp filled button. */
@Composable
internal fun PillButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                val scale = if (isPressed) PRESSED_SCALE else 1f
                scaleX = scale
                scaleY = scale
                alpha = if (isPressed) PRESSED_ALPHA else 1f
            }
            .background(color, CircleShape)
            .clickable(interactionSource = interactionSource, indication = null, role = Role.Button) {
                view.performHapticFeedback(confirmHaptic)
                onClick()
            }
            .padding(horizontal = 16.dp)
    ) {
        Text(text = text, color = contentColor, style = MaterialTheme.typography.titleMedium)
    }
}
