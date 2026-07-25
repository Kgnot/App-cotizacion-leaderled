package com.leaderled.cotizacionesapp.application.port.`in`

interface CloudSyncRepository {
    suspend fun backupClients(clients: List<Map<String, Any>>)
    suspend fun backupProducts(products: List<Map<String, Any>>)
    suspend fun backupQuotes(quotes: List<Map<String, Any>>)
}