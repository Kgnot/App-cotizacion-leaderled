package com.leaderled.cotizacionesapp.domain.model

import java.util.UUID

data class Product(
    val id: String = "product_${UUID.randomUUID()}",
    val description: String,
    val brand: String = "",
)