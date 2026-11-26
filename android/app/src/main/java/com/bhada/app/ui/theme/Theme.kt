package com.bhada.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Coral = Color(0xFFE8473B)
val CoralDark = Color(0xFFC9342A)
val WindowYellow = Color(0xFFFFCF70)
val PaidGreen = Color(0xFF1D7A4A)
val PaidGreenDark = Color(0xFF4CC488)

private val Light = lightColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDE8E6),
    onPrimaryContainer = Color(0xFF5A120C),
    secondary = Color(0xFF1B1C20),
    onSecondary = Color.White,
    surface = Color.White,
    onSurface = Color(0xFF1B1C20),
    surfaceVariant = Color(0xFFF6F4F1),
    onSurfaceVariant = Color(0xFF62646C),
    background = Color.White,
    onBackground = Color(0xFF1B1C20),
    outline = Color(0xFFE2DFDA)
)

private val Dark = darkColorScheme(
    primary = Color(0xFFFF6B5F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3D1A17),
    onPrimaryContainer = Color(0xFFFFD9D5),
    secondary = Color(0xFFF2F1EE),
    onSecondary = Color(0xFF17181C),
    surface = Color(0xFF17181C),
    onSurface = Color(0xFFF2F1EE),
    surfaceVariant = Color(0xFF212228),
    onSurfaceVariant = Color(0xFFA3A5AD),
    background = Color(0xFF17181C),
    onBackground = Color(0xFFF2F1EE),
    outline = Color(0xFF2E3036)
)

@Composable
fun BhadaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}

@Composable
fun paidColor(): Color = if (isSystemInDarkTheme()) PaidGreenDark else PaidGreen
