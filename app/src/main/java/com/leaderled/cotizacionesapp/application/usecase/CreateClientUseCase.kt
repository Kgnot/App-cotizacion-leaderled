package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.domain.model.Client

class CreateClientUseCase(private val clientRepository: ClientRepository) {
    operator fun invoke(name: String): Client {
        val client = Client(name = name)
        clientRepository.save(client)
        return client
    }
}