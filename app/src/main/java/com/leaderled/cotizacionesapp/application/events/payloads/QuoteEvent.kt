package com.leaderled.cotizacionesapp.application.events.payloads

import com.leaderled.cotizacionesapp.application.events.config.DomainEvent
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus

// Evento: Se creó una cotización

data class ItemDescription (
    val description:String,
    val unitPrice: Double
)

data class QuoteCreatedEvent(
    val quoteId: String,
    val clientId: String,
    val totalAmount: Double,
    val itemsDescriptions: List<ItemDescription> // Solo pasamos lo mínimo necesario (payload ligero)
) : DomainEvent()

// Evento: Cambió el estado de una cotización (Aprobada / Cancelada)
data class QuoteStatusChangedEvent(
    val quoteId: String,
    val clientId: String,
    val newStatus: QuoteStatus
) : DomainEvent()