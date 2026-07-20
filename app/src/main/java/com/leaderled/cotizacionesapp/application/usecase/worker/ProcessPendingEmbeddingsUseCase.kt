package com.leaderled.cotizacionesapp.application.usecase.worker

import android.util.Log
import com.leaderled.cotizacionesapp.application.port.`in`.PendingVectorRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.out.EmbeddingProvider
import javax.inject.Inject

class ProcessPendingEmbeddingsUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val pendingVectorRepository: PendingVectorRepository,
    private val embeddingProvider: EmbeddingProvider
) {
    suspend fun execute() {
        val pendingIds = pendingVectorRepository.getPendingIds()
        if (pendingIds.isEmpty()) return

        Log.d("OutboxProcessor", "Procesando ${pendingIds.size} productos pendientes...")

        for (id in pendingIds) {
            val product = productRepository.findById(id)

            if (product.embedding.isNotEmpty()) {
                pendingVectorRepository.removePending(id)
                continue
            }

            val embedding = embeddingProvider.embed("${product.description} ${product.brand}")
            if (embedding.isNotEmpty()) {
                productRepository.updateEmbedding(id, embedding)
                pendingVectorRepository.removePending(id)
                Log.d("OutboxProcessor", "Vector recuperado para: ${product.description}")
            } else {
                // Si vuelve a fallar, paramos el proceso para no saturar la API y reintentamos después
                Log.w("OutboxProcessor", "La IA sigue fallando. Se reintentará después.")
                break
            }
        }
    }
}