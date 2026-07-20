package com.leaderled.cotizacionesapp.domain.services

import com.leaderled.cotizacionesapp.domain.model.Client

enum class FidelityTier(val label: String) {
    NEW("Nuevo"),
    LOW("Bajo"),
    REGULAR("Regular"),
    GOOD("Bueno"),
    EXCELLENT("Excelente")
}

data class ClientFidelity(
    val tier: FidelityTier,
    val approvalRate: Float, // 0f..1f
    val totalQuotes: Int,
    val approvedQuotes: Int
)

fun Client.fidelity(): ClientFidelity {
    if (totalQuotes <= 0) {
        return ClientFidelity(FidelityTier.NEW, 0f, 0, 0)
    }
    val rate = approvedQuotes.toFloat() / totalQuotes.toFloat()
    val tier = when {
        rate >= 0.8f && totalQuotes >= 5 -> FidelityTier.EXCELLENT
        rate >= 0.6f -> FidelityTier.GOOD
        rate >= 0.3f -> FidelityTier.REGULAR
        else -> FidelityTier.LOW
    }
    return ClientFidelity(tier, rate.coerceIn(0f, 1f), totalQuotes, approvedQuotes)
}