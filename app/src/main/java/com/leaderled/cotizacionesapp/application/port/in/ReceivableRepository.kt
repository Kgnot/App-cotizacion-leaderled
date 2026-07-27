package com.leaderled.cotizacionesapp.application.port.`in`

import com.leaderled.cotizacionesapp.domain.model.Receivable

interface ReceivableRepository {
    fun save(receivable: Receivable)
    fun findAll(): List<Receivable>
    fun findById(id: String): Receivable?
    fun delete(id: String)
}