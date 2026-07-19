package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.domain.model.TaxSettings
import java.util.Calendar

class CreateQuoteUseCase(
    private val quoteRepository: QuoteRepository,
    private val resolveOrCreateProduct: ResolveOrCreateProductUseCase
) {
    operator fun invoke(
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
        return quote
    }
}