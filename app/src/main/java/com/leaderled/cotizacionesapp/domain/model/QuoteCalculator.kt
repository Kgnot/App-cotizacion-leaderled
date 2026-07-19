package com.leaderled.cotizacionesapp.domain.model

data class QuoteTotals(
    val subtotal: Double,
    val discount: Double,
    val iva: Double,
    val withholding: Double,
    val total: Double,
)

object QuoteCalculator {
    fun calculate(quote: Quote): QuoteTotals {
        val subtotal = quote.items.sumOf { it.lineTotal }
        val tax = quote.taxSettings

        val discount = if (tax.discountApplies) subtotal * (tax.discountValue / 100.0) else 0.0
        val base = subtotal - discount

        val iva = if (tax.ivaApplies) base * (tax.ivaPercentage / 100) else 0.0
        val withholding = if (tax.withholdingApplies) base * (tax.withholdingPercentage / 100) else 0.0

        return QuoteTotals(
            subtotal = subtotal,
            discount = discount,
            iva = iva,
            withholding = withholding,
            total = base + iva - withholding,
        )
    }
}