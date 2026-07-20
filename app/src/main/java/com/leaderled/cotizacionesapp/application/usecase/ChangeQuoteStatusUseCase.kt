package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.events.config.EventBus
import com.leaderled.cotizacionesapp.application.events.payloads.QuoteStatusChangedEvent
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import javax.inject.Inject

class ChangeQuoteStatusUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
    private val eventBus: EventBus
) {
    suspend operator fun invoke(quote: Quote, newStatus: QuoteStatus) {
        // 1. Actualizar en la BD
        val updatedQuote = quote.copy(status = newStatus)
        quoteRepository.save(updatedQuote)

        // 2. Disparar el evento para que el Handler actualice las stats del cliente
        val event = QuoteStatusChangedEvent(
            quoteId = updatedQuote.id,
            clientId = updatedQuote.client.id,
            newStatus = newStatus
        )
        eventBus.publish(event)
    }
}