package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import javax.inject.Inject


data class GlobalStats(
    val totalClients: Int,
    val totalProducts: Int,
    val totalQuotes: Int
)

class GetGlobalStatsUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
    private val productRepository: ProductRepository,
    private val clientRepository: ClientRepository
) {
    operator fun invoke(): GlobalStats {
        return GlobalStats(
            totalClients = clientRepository.findAll().size,
            totalProducts = productRepository.findAll().size,
            totalQuotes = quoteRepository.findAll().size
        )
    }
}