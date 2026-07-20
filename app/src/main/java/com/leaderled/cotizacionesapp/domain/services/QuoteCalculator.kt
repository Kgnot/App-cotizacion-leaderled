package com.leaderled.cotizacionesapp.domain.services

import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.TaxSettings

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
        val withholding =
            if (tax.withholdingApplies) base * (tax.withholdingPercentage / 100) else 0.0

        return QuoteTotals(
            subtotal = subtotal,
            discount = discount,
            iva = iva,
            withholding = withholding,
            total = base + iva - withholding,
        )
    }

    fun calculate(items: List<QuoteItem>, taxSettings: TaxSettings): QuoteTotals {
        val subtotal = items.sumOf { it.lineTotal }

        val discount = if (taxSettings.discountApplies) subtotal * (taxSettings.discountValue / 100.0) else 0.0
        val base = subtotal - discount

        val iva = if (taxSettings.ivaApplies) base * (taxSettings.ivaPercentage / 100) else 0.0
        val withholding =
            if (taxSettings.withholdingApplies) base * (taxSettings.withholdingPercentage / 100) else 0.0

        return QuoteTotals(
            subtotal = subtotal,
            discount = discount,
            iva = iva,
            withholding = withholding,
            total = base + iva - withholding,
        )
    }
}