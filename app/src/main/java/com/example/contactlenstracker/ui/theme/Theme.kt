package com.example.contactlenstracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TextSecondary = Color(0xFF8E8E93)
val Hairline = Color.White.copy(alpha = 0.06f)

private val BlackSilverColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF2C2C2E),
    secondary = Color(0xFF8E8E93),
    surface = Color(0xFF1C1C1E),
    background = Color(0xFF0A0A0A),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFF8E8E93),
    outline = Color(0xFF38383A),
    error = Color(0xFFFF453A),
)

@Composable
fun LensTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BlackSilverColorScheme, content = content)
}
