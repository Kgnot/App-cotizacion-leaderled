package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.domain.model.Product
import javax.inject.Inject

class ListProductsUseCase @Inject constructor(private val repository: ProductRepository) {
    operator fun invoke(): List<Product> = repository.findAll()
}