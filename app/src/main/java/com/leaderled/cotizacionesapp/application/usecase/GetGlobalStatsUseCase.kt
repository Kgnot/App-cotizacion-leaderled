package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import javax.inject.Inject

data class GlobalStats(
    val totalClients: Int,
    val totalProducts: Int,
    val totalQuotes: Int,
    val totalRevenue: Double,
    val approvedQuotes: Int,
    val cancelledQuotes: Int,
    val pendingQuotes: Int
)

class GetGlobalStatsUseCase @Inject constructor(
    private val clientRepository: ClientRepository,
    private val productRepository: ProductRepository,
    private val quoteRepository: QuoteRepository
) {
    operator fun invoke(): GlobalStats {
        val clients = clientRepository.findAll()
        val products = productRepository.findAll()
        val quotes = quoteRepository.findAll()

        val approved = quotes.count { it.status == QuoteStatus.APPROVED }
        val cancelled = quotes.count { it.status == QuoteStatus.CANCELLED }
        // FINAL y DRAFT se consideran pendientes de pago/acuerdo
        val pending = quotes.count { it.status == QuoteStatus.FINAL || it.status == QuoteStatus.DRAFT }

        return GlobalStats(
            totalClients = clients.size,
            totalProducts = products.size,
            totalQuotes = quotes.size,
            totalRevenue = clients.sumOf { it.totalRevenue },
            approvedQuotes = approved,
            cancelledQuotes = cancelled,
            pendingQuotes = pending
        )
    }
}