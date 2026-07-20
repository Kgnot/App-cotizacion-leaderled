package com.leaderled.cotizacionesapp.application.services

import com.leaderled.cotizacionesapp.domain.model.Quote
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Quote.toSearchableText(): String {
    val dateFormat = SimpleDateFormat("MMMM 'de' yyyy", Locale("es", "CO"))
    val dateStr = dateFormat.format(Date(issuedAt))

    val itemsSummary = items.joinToString(", ") {
        "${it.quantity} ${it.description} ${it.brand}"
    }

    return "Cotización para ${client.name}. NIT: ${client.taxId}. Fecha: $dateStr. Productos: $itemsSummary. Total estimado: ${
        calculateTotal(
            this
        )
    }"
}

// Pequeña función para calcular el total rápido (o usa tu QuoteCalculator)
private fun calculateTotal(quote: Quote): String {
    val subtotal = quote.items.sumOf { it.lineTotal }
    return "$${"%,.0f".format(subtotal)}"
}