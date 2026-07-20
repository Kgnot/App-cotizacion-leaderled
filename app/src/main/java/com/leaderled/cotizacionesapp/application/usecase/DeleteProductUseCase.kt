package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import javax.inject.Inject

class DeleteProductUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val quoteRepository: QuoteRepository
) {
    operator fun invoke(productId: String): Result<Unit> {
        val hasQuotes = quoteRepository.findAll().any { quote ->
            quote.items.any { it.description == productRepository.findById(productId)?.description }
        }
        return if (hasQuotes) {
            Result.failure(Exception("No se puede eliminar: el producto está en cotizaciones."))
        } else {
            productRepository.delete(productId)
            Result.success(Unit)
        }
    }
}