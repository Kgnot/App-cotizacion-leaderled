package com.leaderled.cotizacionesapp.infrastructure.presentation.components.utils

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

object SnackbarController {
    // Usamos un Channel con capacidad 1 para no acumular mensajes si se lanzan muy rápido
    private val _events = Channel<String>(capacity = Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Esta función la llamaremos desde cualquier ViewModel
    fun sendMessage(message: String) {
        _events.trySend(message)
    }
}