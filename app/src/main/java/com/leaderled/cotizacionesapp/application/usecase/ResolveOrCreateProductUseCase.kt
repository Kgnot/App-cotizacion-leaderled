package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.PendingVectorRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.out.EmbeddingProvider
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.infrastructure.di.shared.AppScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class ResolveOrCreateProductUseCase @Inject constructor(
    private val repository: ProductRepository,
    private val embeddingProvider: EmbeddingProvider,
    private val pendingVectorRepository: PendingVectorRepository,
    @AppScope private val externalScope: CoroutineScope
) {
    operator fun invoke(description: String, brand: String = ""): Product {
        val existing = repository.findByExactDescription(description)

        return if (existing != null) {
            existing
        } else {
            val newProduct = Product(description = description, brand = brand, embedding = emptyList())
            repository.save(newProduct)

            externalScope.launch(Dispatchers.IO) {
                try {
                    val embedding = embeddingProvider.embed("$description $brand")
                    if (embedding.isNotEmpty()) {
                        repository.updateEmbedding(newProduct.id, embedding)
                    } else {
                        // Lo mandamos a la bandeja de pendientes
                        pendingVectorRepository.addPending(newProduct.id)
                    }
                } catch (e: Exception) {
                    // Lo mandamos a la bandeja de pendientes
                    pendingVectorRepository.addPending(newProduct.id)
                }
            }

            newProduct
        }
    }
}