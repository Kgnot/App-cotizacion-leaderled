package com.leaderled.cotizacionesapp.application.events.handlers

import com.leaderled.cotizacionesapp.application.events.config.DomainEvent
import com.leaderled.cotizacionesapp.application.events.config.DomainEventHandler
import com.leaderled.cotizacionesapp.application.events.payloads.QuoteCreatedEvent
import com.leaderled.cotizacionesapp.application.events.payloads.QuoteStatusChangedEvent
import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import javax.inject.Inject

class UpdateClientStatsHandler @Inject constructor(
    private val clientRepository: ClientRepository
) : DomainEventHandler {

    override fun canHandle(event: DomainEvent): Boolean {
        return event is QuoteCreatedEvent || event is QuoteStatusChangedEvent
    }

    override suspend fun handle(event: DomainEvent) {
        when (event) {
            is QuoteCreatedEvent -> {
                // Sumamos 1 cotización y sumamos el dinero al cliente
                clientRepository.addQuoteStats(event.clientId, event.totalAmount)
            }

            is QuoteStatusChangedEvent -> {
                // Actualizamos el contador de aprobadas
                val isApproved = (event.newStatus == QuoteStatus.APPROVED)
                clientRepository.updateApprovedStats(event.clientId, isApproved)
            }

            else -> return
        }
    }
}