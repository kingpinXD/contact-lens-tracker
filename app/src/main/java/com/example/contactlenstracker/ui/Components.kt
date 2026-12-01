package com.example.contactlenstracker.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role

private val confirmHaptic =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM
    else HapticFeedbackConstants.VIRTUAL_KEY

private const val PRESSED_SCALE = 0.97f
private const val PRESSED_ALPHA = 0.8f

/** Tap target with a press feedback (slight shrink and fade) and a confirm buzz. */
@Composable
internal fun Modifier.pressable(onClickLabel: String, onClick: () -> Unit): Modifier {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    return graphicsLayer {
        val scale = if (isPressed) PRESSED_SCALE else 1f
        scaleX = scale
        scaleY = scale
        alpha = if (isPressed) PRESSED_ALPHA else 1f
    }.clickable(
        interactionSource = interactionSource,
        indication = null,
        onClickLabel = onClickLabel,
        role = Role.Button
    ) {
        view.performHapticFeedback(confirmHaptic)
        onClick()
    }
}
