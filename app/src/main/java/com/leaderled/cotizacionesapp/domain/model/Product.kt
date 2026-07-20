package com.leaderled.cotizacionesapp.domain.model

import java.util.UUID

data class Product(
    val id: String = "product_${UUID.randomUUID()}",
    val description: String,
    val brand: String = "",
    val photoUrl: String = "",
    val embedding: List<Double> = emptyList(),
    // stats
    val timesQuoted: Int = 0,
    val averagePrice: Double = 0.0,
    val priceHistory: List<PriceHistory> = emptyList()
)