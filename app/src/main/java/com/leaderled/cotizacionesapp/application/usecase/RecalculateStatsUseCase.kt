package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import javax.inject.Inject

class RecalculateStatsUseCase @Inject constructor(
    private val clientRepository: ClientRepository,
    private val productRepository: ProductRepository,
    private val quoteRepository: QuoteRepository
) {
    suspend operator fun invoke() {
        val allQuotes = quoteRepository.findAll().filter { it.status != QuoteStatus.DRAFT }
        val allClients = clientRepository.findAll()
        val allProducts = productRepository.findAll()

        // recalkculamos clientes
        allClients.forEach { client ->
            val clientQuotes = allQuotes.filter { it.client.id == client.id }
            val totalQuotes = clientQuotes.size
            val approvedQuotes = clientQuotes.count { it.status == QuoteStatus.APPROVED }
            val totalRevenue = clientQuotes.sumOf { it.total }

            if (client.totalQuotes != totalQuotes || client.approvedQuotes != approvedQuotes || client.totalRevenue != totalRevenue) {
                clientRepository.save(
                    client.copy(
                        totalQuotes = totalQuotes,
                        approvedQuotes = approvedQuotes,
                        totalRevenue = totalRevenue
                    )
                )
            }
        }
        // ahora productos
        allProducts.forEach { product ->
            var timesQuoted = 0
            val prices = mutableListOf<Double>()

            allQuotes.forEach { quote ->
                quote.items.forEach { item ->
                    if (item.description.trim().equals(product.description, ignoreCase = true)) {
                        timesQuoted++
                        prices.add(item.unitPrice)
                    }
                }
            }

            val newAverage = if (prices.isNotEmpty()) prices.average() else 0.0

            if (product.timesQuoted != timesQuoted || product.averagePrice != newAverage) {
                // Para actualizar el historial, primero reseteamos el documento
                val resetProduct =
                    product.copy(timesQuoted = 0, averagePrice = 0.0, priceHistory = emptyList())
                productRepository.save(resetProduct)
                // Luego registramos cada cotización para que reconstruya el historial y el promedio
                prices.forEach { price ->
                    productRepository.registerQuotation(product.id, price)
                }
            }
        }
    }
}