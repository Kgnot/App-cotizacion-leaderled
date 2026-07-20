package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.out.EmbeddingProvider
import com.leaderled.cotizacionesapp.application.services.CosineSimilarity
import com.leaderled.cotizacionesapp.domain.model.Product
import javax.inject.Inject

class SearchProductsUseCase @Inject constructor (
    private val repository: ProductRepository,
    private val embeddingProvider: EmbeddingProvider
) {
    suspend operator fun invoke(query: String, limit: Int = 10): List<Product> {
        // 1. Siempre hacemos la búsqueda clásica (Rápida, local, 100% confiable)
        val textResults = repository.search(query, limit)

        // 2. Intentamos la búsqueda semántica
        val queryEmbedding = embeddingProvider.embed(query)

        // Si la IA falló o no hay key, devolvemos solo los resultados de texto
        if (queryEmbedding.isEmpty()) {
            return textResults
        }

        // 3. Si la IA funcionó, buscamos similitudes
        val allProducts = repository.findAll().filter { it.embedding.isNotEmpty() }

        val semanticResults = allProducts.mapNotNull { product ->
            val score = CosineSimilarity.calculate(queryEmbedding, product.embedding)
            if (score > 0.65) product to score else null // Umbral de 65%
        }
            .sortedByDescending { it.second }
            .map { it.first }

        // 4. Combinamos: priorizamos texto, y añadimos los de IA que no estén duplicados
        val finalList = textResults.toMutableList()
        semanticResults.forEach { semProd ->
            if (finalList.none { it.id == semProd.id }) {
                finalList.add(semProd)
            }
        }

        return finalList.take(limit)
    }
}