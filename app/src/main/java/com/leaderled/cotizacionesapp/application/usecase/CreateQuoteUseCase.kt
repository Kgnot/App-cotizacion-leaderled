package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.events.config.EventBus
import com.leaderled.cotizacionesapp.application.events.payloads.ItemDescription
import com.leaderled.cotizacionesapp.application.events.payloads.QuoteCreatedEvent
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.domain.model.TaxSettings
import kotlinx.coroutines.DelicateCoroutinesApi

class CreateQuoteUseCase(
    private val quoteRepository: QuoteRepository,
    private val resolveOrCreateProduct: ResolveOrCreateProductUseCase,
    private val eventBus: EventBus
) {
    @OptIn(DelicateCoroutinesApi::class)
    suspend operator fun invoke(
        client: Client,
        items: List<QuoteItem>,
        status: QuoteStatus,
        taxSettings: TaxSettings
    ): Quote {

        items.forEach { item ->
            resolveOrCreateProduct(item.description, item.brand)
        }

        val count = quoteRepository.countAll()

        val quote = Quote(
            client = client,
            items = items,
            number = "COT-${count + 1}",
            status = status,
            taxSettings = taxSettings
        )

        quoteRepository.save(quote)

        val event = QuoteCreatedEvent(
            quoteId = quote.id,
            clientId = client.id,
            itemsDescriptions = items.map { item ->
                ItemDescription(
                    description = item.description,
                    unitPrice = item.unitPrice
                )
            }
        )
        eventBus.publish(event)

        return quote
    }
}