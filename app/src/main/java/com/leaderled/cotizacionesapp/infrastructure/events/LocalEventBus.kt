package com.leaderled.cotizacionesapp.infrastructure.events

import com.leaderled.cotizacionesapp.application.events.config.DomainEvent
import com.leaderled.cotizacionesapp.application.events.config.EventBus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

class LocalEventBus @Inject constructor() : EventBus {

    // Configuramos el Flow para que retenga un poco de buffer por si alguien se suscribe tarde,
    // y replay=1 para que los nuevos suscriptores reciban el último evento si hubo.
    private val _events = MutableSharedFlow<DomainEvent>(replay = 0, extraBufferCapacity = 10)
    private val events = _events.asSharedFlow();

    override suspend fun publish(event: DomainEvent) {
        _events.emit(event)
    }

    override fun events(): SharedFlow<DomainEvent> = events
}