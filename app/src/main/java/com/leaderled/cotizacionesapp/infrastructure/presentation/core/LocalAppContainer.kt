package com.leaderled.cotizacionesapp.infrastructure.presentation.core

import androidx.compose.runtime.compositionLocalOf
import com.leaderled.cotizacionesapp.infrastructure.di.AppContainer

/** Avoids drilling AppContainer through every screen's parameters. */
val LocalAppContainer = compositionLocalOf<AppContainer> {
    error("AppContainer not provided — wrap the app content with CompositionLocalProvider")
}