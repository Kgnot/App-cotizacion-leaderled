package com.leaderled.cotizacionesapp.infrastructure.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColorScheme = lightColorScheme(
    // Primarios (Tu marca Verde)
    primary = BrandGreen,
    onPrimary = SurfaceOffWhite, // Texto sobre botones verdes
    primaryContainer = BrandGreenSoft, // Fondo de chips o tabs seleccionados
    onPrimaryContainer = BrandGreenDark, // Texto dentro de containers suaves

    // Secundarios (Tus grises de texto)
    secondary = TextMutedCharcoal,
    onSecondary = SurfaceOffWhite,
    secondaryContainer = SurfaceVariantSoft,
    onSecondaryContainer = TextCharcoal,

    // Terciario (El ámbar de Luz/Acción)
    tertiary = AccentAmber,
    onTertiary = SurfaceOffWhite,
    tertiaryContainer = AccentAmberSoft,
    onTertiaryContainer = AccentAmberDark,

    // Fondos y Superficies
    background = BackgroundOffWhite,
    onBackground = TextCharcoal,
    surface = SurfaceOffWhite,
    onSurface = TextCharcoal,
    surfaceVariant = SurfaceVariantSoft, // Importante: Fondo de TextFields y Cards
    onSurfaceVariant = TextMutedCharcoal, // Labels e iconos secundarios

    // Bordes y Outlines (Importante para TextFields y Dividers)
    outline = DividerSoft,
    outlineVariant = SurfaceVariantSoft,

    // Errores
    error = ErrorRed,
    onError = SurfaceOffWhite,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),

    // Inversos (Para Snackbars o elementos puntuales)
    inverseSurface = TextCharcoal,
    inverseOnSurface = BackgroundOffWhite,
    inversePrimary = BrandGreenSoft,
)

@Composable
fun LeaderLedTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}