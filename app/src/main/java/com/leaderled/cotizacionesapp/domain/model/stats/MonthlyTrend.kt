package com.leaderled.cotizacionesapp.domain.model.stats

data class MonthlyTrend(
    val monthLabel: String,  // "Ene", "Feb", "Mar"
    val yearMonth: String,   // "2025-01" para ordenamiento
    val quoteCount: Int,
    val revenue: Double,
)