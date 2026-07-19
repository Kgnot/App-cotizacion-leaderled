package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.domain.model.Product

class ResolveOrCreateProductUseCase(private val productRepository: ProductRepository) {
    operator fun invoke(description: String, brand: String): Product {
        productRepository.findByExactDescription(description)?.let { return it }
        val product = Product(description = description, brand = brand)
        productRepository.save(product)
        return product
    }
}