package com.ulpgc.EmailGame.view.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * Tema de la app. Siempre oscuro y con los colores de la marca
 * (no usa los colores del fondo de pantalla del móvil, para que la app se vea igual en cualquier móvil).
 */
private val EmailGameColors = darkColorScheme(
    primary = Lavender,
    onPrimary = VioletDeep,
    primaryContainer = Violet,
    onPrimaryContainer = TextPrimary,
    secondary = Violet,
    onSecondary = TextPrimary,
    background = Night,
    onBackground = TextPrimary,
    surface = Night,
    onSurface = TextPrimary,
    surfaceVariant = NightSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = NightSurface,
    outline = NightBorder,
    outlineVariant = NightBorder,
    error = ErrorRed,
)

@Composable
fun EmailGameTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EmailGameColors,
        typography = Typography,
        content = content,
    )
}
