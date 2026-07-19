package com.leaderled.cotizacionesapp.application.port.`in`

import com.leaderled.cotizacionesapp.domain.model.Quote


interface QuoteRepository {
    fun save(quote: Quote)
    fun findAll(): List<Quote>
    fun countAll(): Int
}