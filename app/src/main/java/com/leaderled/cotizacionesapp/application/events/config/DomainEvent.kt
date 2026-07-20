package com.leaderled.cotizacionesapp.application.events.config

import java.util.UUID

/**
 * Clase base para todos los eventos del dominio.
 * Cumple con los requisitos: ID único, Payload (datos específicos del evento) y Fecha de envío.
 */
abstract class DomainEvent(
    val eventId: String = UUID.randomUUID().toString(),
    val occurredAt: Long = System.currentTimeMillis()
)