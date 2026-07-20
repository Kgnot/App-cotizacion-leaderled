package com.leaderled.cotizacionesapp.application.events.config

interface DomainEventHandler {
    /**
     * Determina si este handler debe procesar el evento.
     */
    fun canHandle(event: DomainEvent): Boolean

    /**
     * Procesa el evento. Se ejecuta en una corrutina en segundo plano.
     */
    suspend fun handle(event: DomainEvent)
}