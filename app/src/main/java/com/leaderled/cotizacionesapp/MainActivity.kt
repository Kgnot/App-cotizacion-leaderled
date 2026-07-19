package com.leaderled.cotizacionesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import com.leaderled.cotizacionesapp.infrastructure.di.AppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.AppNavHost
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.LeaderLedTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = AppContainer(this)
        setContent {
            LeaderLedTheme {
                CompositionLocalProvider(LocalAppContainer provides container) {
                    AppNavHost()
                }
            }
        }
    }
}