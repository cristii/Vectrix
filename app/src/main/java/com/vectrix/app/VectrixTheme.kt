package com.vectrix.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colors = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    secondary = Color(0xFF2DD4BF),
    tertiary = Color(0xFFF59E0B),
    background = Color(0xFF0D0F14),
    surface = Color(0xFF171A21),
    surfaceVariant = Color(0xFF222631),
    onPrimary = Color(0xFF06111A),
    onBackground = Color(0xFFE5E7EB),
    onSurface = Color(0xFFE5E7EB),
    onSurfaceVariant = Color(0xFFC9D1D9),
)

@Composable
fun VectrixTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
