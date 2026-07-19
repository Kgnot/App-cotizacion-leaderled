package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.domain.model.Product

class ListProductsUseCase(private val repository: ProductRepository) {
    operator fun invoke(): List<Product> = repository.findAll()
}