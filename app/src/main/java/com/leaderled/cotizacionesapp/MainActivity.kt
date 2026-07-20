package com.leaderled.cotizacionesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.utils.SnackbarController
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.AppNavHost
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.LeaderLedTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LeaderLedTheme {
                val snackbarHostState = remember {  SnackbarHostState() }

                LaunchedEffect(Unit) {
                    SnackbarController.events.collectLatest { message ->
                        snackbarHostState.showSnackbar(
                            message = message,
                            duration = SnackbarDuration.Short // Desaparece a los segundos
                        )
                    }
                }
                Scaffold(
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { paddingValues ->
                    // Le pasamos el padding para que la SnackBar no tape la navegación
                    AppNavHost(modifier = Modifier.padding(paddingValues))
                }
            }
        }
    }
}