package com.biblioteca.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BibliotecaColorScheme = darkColorScheme(
    primary = PurplePrimary,
    onPrimary = TextPrimary,
    primaryContainer = PurpleDeep,
    onPrimaryContainer = TextPrimary,
    secondary = PurpleGlow,
    onSecondary = BackgroundDark,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = Border,
    error = DangerRed,
    onError = TextPrimary
)

/**
 * Tema global: siempre oscuro con acentos púrpura (según wireframe a color).
 */
@Composable
fun BibliotecaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BibliotecaColorScheme,
        typography = Typography,
        content = content
    )
}
