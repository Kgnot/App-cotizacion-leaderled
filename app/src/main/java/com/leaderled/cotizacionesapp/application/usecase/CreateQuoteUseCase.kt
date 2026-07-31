package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.events.config.EventBus
import com.leaderled.cotizacionesapp.application.events.payloads.ItemDescription
import com.leaderled.cotizacionesapp.application.events.payloads.QuoteCreatedEvent
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.application.port.out.EmbeddingProvider
import com.leaderled.cotizacionesapp.application.services.toSearchableText
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.domain.model.TaxSettings
import com.leaderled.cotizacionesapp.domain.services.QuoteConditions
import com.leaderled.cotizacionesapp.domain.services.tax.TaxPipeline
import javax.inject.Inject

class CreateQuoteUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
    private val resolveOrCreateProduct: ResolveOrCreateProductUseCase,
    private val embeddingProvider: EmbeddingProvider,
    private val eventBus: EventBus,
) {
    suspend operator fun invoke(
        client: Client,
        items: List<QuoteItem>,
        status: QuoteStatus,
        taxSettings: TaxSettings,
        conditions: QuoteConditions = QuoteConditions(),
    ): Quote {

        items.forEach { item ->
            resolveOrCreateProduct(item.description.trim(), item.brand.trim())
        }

        val count = quoteRepository.countAll()
        val taxResult = TaxPipeline.calculate(items, taxSettings)  //Pipeline

        val quote = Quote(
            client = client,
            items = items,
            number = "COT-${count + 1}",
            status = status,
            taxSettings = taxSettings,
            conditions = conditions,
            total = taxResult.grandTotal,  // grandTotal
        )

        val searchableText = quote.toSearchableText()
        val embedding = embeddingProvider.embed(searchableText)
        val quoteWithEmbedding = quote.copy(embedding = embedding)

        quoteRepository.save(quoteWithEmbedding)

        val event = QuoteCreatedEvent(
            quoteId = quote.id,
            clientId = client.id,
            totalAmount = quote.total,
            itemsDescriptions = items.map { item ->
                ItemDescription(
                    description = item.description,
                    unitPrice = item.unitPrice,
                )
            },
        )
        eventBus.publish(event)

        return quote
    }
}