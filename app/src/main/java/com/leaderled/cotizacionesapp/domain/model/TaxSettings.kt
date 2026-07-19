package com.leaderled.cotizacionesapp.domain.model

data class TaxSettings(
    val discountApplies: Boolean = false,
    val discountValue: Double = 0.0,
    val ivaApplies: Boolean = true,
    val ivaPercentage: Double = 19.0,
    val withholdingApplies: Boolean = false, // retencion en la fuente
    val withholdingPercentage: Double = 2.5,
)