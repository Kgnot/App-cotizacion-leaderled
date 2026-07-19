package com.leaderled.cotizacionesapp.domain.model

data class ClientStats(
    val clientName: String,
    val quoteCount: Int,
    val totalRevenue: Double
)