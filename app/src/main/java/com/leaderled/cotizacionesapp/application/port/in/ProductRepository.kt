package com.leaderled.cotizacionesapp.application.port.`in`

import com.leaderled.cotizacionesapp.domain.model.Product

interface ProductRepository {
    fun save(product: Product)
    fun findAll(): List<Product>
    fun findByExactDescription(description: String): Product?
    fun search(query: String, limit: Int = 8): List<Product>
}