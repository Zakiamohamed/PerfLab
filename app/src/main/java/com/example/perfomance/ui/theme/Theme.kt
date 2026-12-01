package com.example.perfomance.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PerfColors = lightColorScheme(
    primary = Color(0xFF5B4BDB),
    onPrimary = Color.White,
    secondary = Color(0xFF3F7CF4),
    secondaryContainer = Color(0xFFE6E0FF),
    onSecondaryContainer = Color(0xFF1B1464),
    background = Color(0xFFF5F3FF),
    surface = Color.White,
    onSurface = Color(0xFF1C1B2E)
)

@Composable
fun PerfomanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PerfColors,
        typography = Typography,
        content = content
    )
}