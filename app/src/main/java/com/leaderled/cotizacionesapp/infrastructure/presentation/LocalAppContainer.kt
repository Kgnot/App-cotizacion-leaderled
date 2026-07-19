package com.leaderled.cotizacionesapp.infrastructure.presentation

import androidx.compose.runtime.compositionLocalOf

/** Avoids drilling AppContainer through every screen's parameters. */
val LocalAppContainer = compositionLocalOf<AppContainer> {
    error("AppContainer not provided — wrap the app content with CompositionLocalProvider")
}