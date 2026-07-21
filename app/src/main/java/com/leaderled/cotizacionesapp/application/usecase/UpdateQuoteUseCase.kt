package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.application.port.out.EmbeddingProvider
import com.leaderled.cotizacionesapp.application.services.toSearchableText
import com.leaderled.cotizacionesapp.domain.model.Quote
import javax.inject.Inject

class UpdateQuoteUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
    private val resolveOrCreateProduct: ResolveOrCreateProductUseCase,
    private val embeddingProvider: EmbeddingProvider
) {
    suspend operator fun invoke(updatedQuote: Quote): Quote {
        // 1. Aseguramos que cualquier producto nuevo se guarde en la BD
        updatedQuote.items.forEach { item ->
            resolveOrCreateProduct(item.description.trim(), item.brand.trim())
        }
        // 2. Regeneramos el embedding por si cambiaron los items o precios
        val searchableText = updatedQuote.toSearchableText()
        val embedding = embeddingProvider.embed(searchableText)
        val quoteWithEmbedding = updatedQuote.copy(embedding = embedding)

        // 3. Guardamos en la base de datos
        quoteRepository.save(quoteWithEmbedding)

        return quoteWithEmbedding
    }
}