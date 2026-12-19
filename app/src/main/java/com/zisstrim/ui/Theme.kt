package com.zisstrim.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val VioletPrimary = Color(0xFF8B5CF6)
val VioletDeep = Color(0xFF6D28D9)
val ObsidianBg = Color(0xFF0B0B10)
val ObsidianSurface = Color(0xFF14141C)
val ObsidianElevated = Color(0xFF1E1E2B)

private val DarkColors = darkColorScheme(
    primary = VioletPrimary,
    onPrimary = Color.White,
    secondary = Color(0xFFA78BFA),
    background = ObsidianBg,
    surface = ObsidianSurface,
    surfaceVariant = ObsidianElevated,
    onBackground = Color(0xFFF4F3F8),
    onSurface = Color(0xFFF4F3F8),
    onSurfaceVariant = Color(0xFFA6A3B8)
)

private val LightColors = lightColorScheme(
    primary = VioletDeep,
    onPrimary = Color.White,
    secondary = VioletPrimary,
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    surfaceVariant = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569)
)

@Composable
fun ZissTrimTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
