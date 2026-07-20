package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.ClientStats
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import javax.inject.Inject

class GetTopClientsUseCase @Inject constructor(private val quoteRepository: QuoteRepository) {

    operator fun invoke(limit: Int = 5): List<ClientStats> {
        return quoteRepository.findAll()
            // Opcional: Solo contar cotizaciones finalizadas, no borradores
            .filter { it.status == QuoteStatus.FINAL }
            .groupBy { it.client.name }
            .map { (name, quotes) ->
                ClientStats(
                    clientName = name,
                    quoteCount = quotes.size,
                    totalRevenue = quotes.sumOf { quote -> calculateTotal(quote) }
                )
            }
            .sortedByDescending { it.totalRevenue }
            .take(limit)
    }

    private fun calculateTotal(quote: com.leaderled.cotizacionesapp.domain.model.Quote): Double {
        val subtotal = quote.items.sumOf { it.lineTotal }
        val discount = if (quote.taxSettings.discountApplies) subtotal * (quote.taxSettings.discountValue / 100) else 0.0
        val base = subtotal - discount
        val iva = if (quote.taxSettings.ivaApplies) base * (quote.taxSettings.ivaPercentage / 100) else 0.0
        val rete = if (quote.taxSettings.withholdingApplies) base * (quote.taxSettings.withholdingPercentage / 100) else 0.0
        return base + iva - rete
    }
}