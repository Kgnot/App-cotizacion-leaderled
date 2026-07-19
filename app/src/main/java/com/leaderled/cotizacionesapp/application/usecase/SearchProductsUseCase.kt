package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.domain.model.Product

class SearchProductsUseCase(private val productRepository: ProductRepository) {
    operator fun invoke(query: String): List<Product> =
        if (query.isBlank()) emptyList() else productRepository.search(query)
}