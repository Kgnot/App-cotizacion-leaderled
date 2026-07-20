package com.leaderled.cotizacionesapp.infrastructure.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColorScheme = lightColorScheme(
    // Primarios (Tu marca Verde)
    primary = BrandGreen,
    onPrimary = Color.White, // Texto blanco sobre botones verdes
    primaryContainer = BrandGreenSoft, // Fondo verde menta brillante
    onPrimaryContainer = BrandGreenDark, // Texto verde oscuro sobre el fondo menta

    // Secundarios (Grises de texto)
    secondary = TextMutedCharcoal,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantSoft,
    onSecondaryContainer = TextCharcoal,

    // Terciario (El ámbar de Luz/Acción)
    tertiary = AccentAmber,
    onTertiary = Color.White,
    tertiaryContainer = AccentAmberSoft, // Fondo melocotón suave
    onTertiaryContainer = AccentAmberDark, // Texto marrón anaranjado

    // Fondos y Superficies
    background = BackgroundOffWhite, // El fondo general sutil
    onBackground = TextCharcoal,
    surface = SurfacePureWhite, // Las tarjetas brillantes
    onSurface = TextCharcoal,
    surfaceVariant = SurfaceVariantSoft, // Fondo de TextFields y Cards desactivadas
    onSurfaceVariant = TextMutedCharcoal,

    // Bordes y Outlines (Importante para TextFields)
    outline = Color(0xFF6F7975), // Borde gris medio
    outlineVariant = Color(0xFFBFC9C5), // Borde muy claro

    // Errores
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),

    // Inversos (Para Snackbars)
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