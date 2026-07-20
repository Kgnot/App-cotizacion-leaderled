package com.leaderled.cotizacionesapp.application.events.config

import kotlinx.coroutines.flow.SharedFlow

interface EventBus {

    /**
     * Publica un evento de forma asíncrona.
     * En una implementación local, lo empuja a un Flow.
     * En una implementación cloud, lo mandaría a un topic de Kafka.
     */
    suspend fun publish(event: DomainEvent)

    /**
     * Expone el flujo de eventos para que los suscriptores (handlers) puedan escuchar.
     */
    fun events(): SharedFlow<DomainEvent>
}