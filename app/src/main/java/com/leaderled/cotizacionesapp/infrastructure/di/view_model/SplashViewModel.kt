package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.application.usecase.PullFromCloudUseCase
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.utils.SnackbarController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val pullFromCloudUseCase: PullFromCloudUseCase
) : ViewModel() {

    fun startSync(onFinish: () -> Unit) {
        viewModelScope.launch {
            // Limitamos la espera a 10 segundos (10,000 ms)
            val success = withTimeoutOrNull(10_000L) {
                pullFromCloudUseCase()
                true // Si termina antes de 10s, devuelve true
            }
            if (success == null) {
                // Si pasó de 10 segundos, el resultado es null (timeout)
                SnackbarController.sendMessage("Sin conexión. Modo offline activado.")
            }
            // Sin importar si terminó bien o por timeout, avanzamos a la siguiente pantalla
            onFinish()
        }
    }
}