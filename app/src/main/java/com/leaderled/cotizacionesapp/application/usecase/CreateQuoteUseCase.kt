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
    private val resolveOrCreateProduct: ResolveOrCreateProductUseCase,
) {
    operator fun invoke(
        client: Client,
        items: List<QuoteItem>,
        status: QuoteStatus,
        observations: String = "",
        taxSettings: TaxSettings = TaxSettings(),
    ): Quote {
        // "cuando el producto no existe se debe guardar" — register each item
        // in the product history so future quotes can suggest it.
        items.forEach { resolveOrCreateProduct(it.description, it.brand) }

        val quote = Quote(
            number = nextQuoteNumber(),
            client = client,
            items = items,
            observations = observations,
            taxSettings = taxSettings,
            status = status,
        )
        quoteRepository.save(quote)
        return quote
    }

    private fun nextQuoteNumber(): String {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val sequence = quoteRepository.countAll() + 1
        return "$year${sequence.toString().padStart(3, '0')}"
    }
}