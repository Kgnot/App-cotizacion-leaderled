package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.out.EmbeddingProvider
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.application.services.CosineSimilarity
import com.leaderled.cotizacionesapp.domain.model.Quote
import javax.inject.Inject

class SearchQuotesSemanticUseCase @Inject constructor (
    private val quoteRepository: QuoteRepository,
    private val embeddingProvider: EmbeddingProvider
) {
    suspend operator fun invoke(query: String, limit: Int = 10): List<Quote> {
        // 1. Búsqueda clásica por texto (por si acaso)
        val textResults = quoteRepository.findAll().filter {
            it.client.name.contains(query, ignoreCase = true) ||
                    it.number.contains(query)
        }.toMutableList()

        // 2. Búsqueda Semántica con IA
        val queryEmbedding = embeddingProvider.embed(query)
        if (queryEmbedding.isEmpty()) return textResults

        val allQuotes = quoteRepository.findAll().filter { it.embedding.isNotEmpty() }

        val semanticResults = allQuotes.mapNotNull { quote ->
            val score = CosineSimilarity.calculate(queryEmbedding, quote.embedding)
            // Umbral de confianza: 0.55 es bueno para texto en español, ajusta según veas
            if (score > 0.55) quote to score else null
        }
            .sortedByDescending { it.second } // Ordenados por relevancia
            .map { it.first }

        // 3. Combinar y eliminar duplicados
        semanticResults.forEach { semQuote ->
            if (textResults.none { it.id == semQuote.id }) {
                textResults.add(semQuote)
            }
        }

        return textResults.take(limit)
    }
}