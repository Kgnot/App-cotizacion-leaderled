package com.leaderled.cotizacionesapp.infrastructure.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val AppColorScheme = lightColorScheme(
    background = BackgroundOffWhite,
    surface = SurfaceOffWhite,
    onBackground = TextCharcoal,
    onSurface = TextCharcoal,
    primary = BrandGreen,
    onPrimary = SurfaceOffWhite,
    primaryContainer = BrandGreenSoft,
    onPrimaryContainer = BrandGreenDark,
    secondary = TextMutedCharcoal,
    outline = DividerSoft,
)

@Composable
fun LeaderLedTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content,
    )
}