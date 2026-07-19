package com.leaderled.cotizacionesapp.domain.model

data class QuoteItem(
    val description: String,
    val brand: String = "",
    val quantity: Int,
    val unitPrice: Double,
) {
    val lineTotal: Double get() = quantity * unitPrice
}