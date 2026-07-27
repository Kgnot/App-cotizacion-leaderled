package com.leaderled.cotizacionesapp.application.port.`in`

import com.leaderled.cotizacionesapp.domain.model.Quote


interface QuoteRepository {
    fun save(quote: Quote)
    fun findAll(): List<Quote>
    fun countAll(): Int
    fun findByClientId(clientId: String): List<Quote>
    fun delete(id: String)
    fun searchByClient(query: String): List<Quote>

    fun findById(id: String): Quote

    suspend fun searchQuotesSemantic(query: String): List<Quote>

}