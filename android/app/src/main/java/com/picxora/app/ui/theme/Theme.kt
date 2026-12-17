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
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF141414),
    surface = Color.White,
    onSurface = Color(0xFF141414),
    surfaceVariant = Color(0xFFF0F0F3),
    onSurfaceVariant = Color(0xFF5E5E66),
    outline = Color(0xFFE0E0E5)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF5C8D),
    onPrimary = Color.Black,
    secondary = InstaOrange,
    onSecondary = Color.Black,
    tertiary = Color(0xFFB374E8),
    background = Color(0xFF0E0E10),
    onBackground = Color(0xFFF4F4F6),
    surface = Color(0xFF18181B),
    onSurface = Color(0xFFF4F4F6),
    surfaceVariant = Color(0xFF27272B),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF2E2E34)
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
