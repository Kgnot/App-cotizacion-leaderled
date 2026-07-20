package com.leaderled.cotizacionesapp.application.port.`in`

import com.leaderled.cotizacionesapp.domain.model.Product

interface ProductRepository {
    fun save(product: Product)
    fun findById(id: String): Product
    fun findAll(): List<Product>
    fun findByExactDescription(description: String): Product?
    fun search(query: String, limit: Int = 8): List<Product>

    fun registerQuotation(id:String,quotedPrice: Double)
    fun delete(id: String)
    fun updateEmbedding(id: String, embedding: List<Double>)
}