package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.CloudSyncRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.map.toMap
import javax.inject.Inject

class SyncDatabaseWithCloudUseCase @Inject constructor(
    private val clientRepository: ClientRepository,
    private val productRepository: ProductRepository,
    private val quoteRepository: QuoteRepository,
    private val cloudSyncRepository: CloudSyncRepository
) {
    suspend fun execute() {
        // 1. Obtener todos los datos locales
        val clients = clientRepository.findAll().map { it.toMap() }
        val products = productRepository.findAll().map { it.toMap() }
        val quotes = quoteRepository.findAll().map { it.toMap() }

        // 2. Subirlos a Firebase
        cloudSyncRepository.backupClients(clients)
        cloudSyncRepository.backupProducts(products)
        cloudSyncRepository.backupQuotes(quotes)
    }
}