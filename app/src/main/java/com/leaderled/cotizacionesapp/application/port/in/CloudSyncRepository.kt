package com.leaderled.cotizacionesapp.application.port.`in`

interface CloudSyncRepository {
    //backup
    suspend fun backupClients(clients: List<Map<String, Any>>)
    suspend fun backupProducts(products: List<Map<String, Any>>)
    suspend fun backupQuotes(quotes: List<Map<String, Any>>)
    suspend fun backupReceivables(receivables: List<Map<String, Any>>)

    //fetch
    suspend fun fetchClients(): List<Map<String, Any>>
    suspend fun fetchProducts(): List<Map<String, Any>>
    suspend fun fetchQuotes(): List<Map<String, Any>>
    suspend fun fetchReceivables(): List<Map<String, Any>>

    // Delete
    suspend fun deleteClient(id: String)
    suspend fun deleteProduct(id: String)
    suspend fun deleteQuote(id: String)
    suspend fun deleteReceivable(id: String)
    //
}