package com.leaderled.cotizacionesapp.application.port.`in`

import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.ClientStats

interface ClientRepository {
    fun save(client: Client)
    fun findAll(): List<Client>
    fun findById(id: String): Client?
    fun findByExactName(name: String): Client?
    fun search(query: String, limit: Int = 8): List<Client>
    fun getTopClients(limit: Int = 5): List<ClientStats>
    fun delete(id: String)
    suspend fun addQuoteStats(clientId: String, totalAmount: Double)
    suspend fun updateApprovedStats(clientId: String, isApproved: Boolean)

}