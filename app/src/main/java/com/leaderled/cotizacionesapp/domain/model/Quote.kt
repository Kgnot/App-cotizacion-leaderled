package com.leaderled.cotizacionesapp.domain.model

import com.leaderled.cotizacionesapp.domain.services.QuoteConditions
import java.util.UUID

// esta es la cotizacion
data class Quote(
    val id: String = "quote_${UUID.randomUUID()}",
    val number: String,
    val issuedAt: Long = System.currentTimeMillis(),
    val client: Client,
    val items: List<QuoteItem>,
    val observations: String = "",
    val taxSettings: TaxSettings = TaxSettings(),
    val conditions: QuoteConditions = QuoteConditions(),
    val status: QuoteStatus = QuoteStatus.FINAL,
    val total: Double,
    //embedding
    val embedding: List<Double> = emptyList()
)