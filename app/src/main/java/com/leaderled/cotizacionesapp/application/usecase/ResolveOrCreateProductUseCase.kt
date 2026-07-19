package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.domain.model.Product

class ResolveOrCreateProductUseCase(private val repository: ProductRepository) {
    operator fun invoke(description: String, brand: String = ""): Product {
        val existing = repository.findByExactDescription(description)
        return if (existing != null) {
            existing
        } else {
            val newProduct = Product(description = description, brand = brand)
            repository.save(newProduct)
            newProduct
        }
    }
}