package com.leaderled.cotizacionesapp.application.port.`in`

import com.leaderled.cotizacionesapp.domain.model.Client

interface ClientRepository {
    fun save(client: Client)
    fun findAll(): List<Client>
    fun findById(id: String): Client?
    fun findByExactName(name: String): Client?
    fun search(query: String, limit: Int = 8): List<Client>

    fun delete(id: String)

}