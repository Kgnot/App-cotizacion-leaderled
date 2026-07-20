package com.leaderled.cotizacionesapp.application.events.handlers

import com.leaderled.cotizacionesapp.application.events.config.DomainEvent
import com.leaderled.cotizacionesapp.application.events.config.DomainEventHandler
import com.leaderled.cotizacionesapp.application.events.payloads.QuoteCreatedEvent
import com.leaderled.cotizacionesapp.application.events.payloads.QuoteStatusChangedEvent
import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus

class UpdateClientStatsHandler(
    private val clientRepository: ClientRepository,
    private val quoteRepository: QuoteRepository
) : DomainEventHandler {


    override fun canHandle(event: DomainEvent): Boolean { // aqui me suscribo básicamente o determino que eventos quiero escuchar
        return event is QuoteCreatedEvent || event is QuoteStatusChangedEvent
    }

    override suspend fun handle(event: DomainEvent) {
        val clientId = when (event) {
            is QuoteCreatedEvent -> event.clientId

            is QuoteStatusChangedEvent -> event.clientId
            else -> return
        }
    // TODO: determinar si esto se hace desde el repositorio, sería mejor hacer solo un aumento al crear el evento
        val client = clientRepository.findById(clientId) ?: return
        val allClientQuotes = quoteRepository.findAll().filter { it.client.id == clientId }

        val total = allClientQuotes.size
        val approved = allClientQuotes.count { it.status == QuoteStatus.APPROVED }

        clientRepository.save(client.copy(totalQuotes = total, approvedQuotes = approved))
    }


}