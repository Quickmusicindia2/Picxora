package com.picxora.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val InstaPink = Color(0xFFE1306C)
val InstaOrange = Color(0xFFF77737)
val InstaPurple = Color(0xFF833AB4)

val PicxoraBrandGradient = Brush.linearGradient(
    colors = listOf(InstaPurple, InstaPink, InstaOrange)
)

private val LightColors = lightColorScheme(
    primary = InstaPink,
    onPrimary = Color.White,
    secondary = InstaOrange,
    onSecondary = Color.White,
    tertiary = InstaPurple,
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF12101B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF12101B),
    surfaceVariant = Color(0xFFF3F2F8),
    onSurfaceVariant = Color(0xFF625F75),
    outline = Color(0xFFE3E1EE)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF4D8D),
    onPrimary = Color.White,
    secondary = InstaOrange,
    onSecondary = Color.White,
    tertiary = Color(0xFFB374E8),
    background = Color(0xFF08070E),
    onBackground = Color(0xFFF5F4FA),
    surface = Color(0xFF110F1B),
    onSurface = Color(0xFFF5F4FA),
    surfaceVariant = Color(0xFF1B1829),
    onSurfaceVariant = Color(0xFFA29EB8),
    outline = Color(0xFF28243A)
)

@Composable
fun PicxoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
