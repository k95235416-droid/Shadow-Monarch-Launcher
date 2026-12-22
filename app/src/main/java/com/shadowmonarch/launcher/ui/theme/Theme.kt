package com.shadowmonarch.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ShadowColorScheme = darkColorScheme(
    primary = MonarchPurple,
    onPrimary = Color.White,
    primaryContainer = DeepViolet,
    onPrimaryContainer = PaleViolet,
    secondary = ElectricViolet,
    onSecondary = Obsidian,
    surface = Obsidian,
    onSurface = PaleViolet,
    surfaceVariant = CardBlack,
    onSurfaceVariant = Color(0xFFC4B5FD),
    background = Obsidian,
    onBackground = PaleViolet,
    error = Color(0xFFFF7A90),
    outline = Color(0xFF6D5A94)
)

@Composable
fun ShadowMonarchTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShadowColorScheme,
        typography = Typography,
        content = content
    )
}
