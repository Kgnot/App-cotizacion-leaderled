package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.domain.model.Client

class CreateClientUseCase(private val clientRepository: ClientRepository) {
    operator fun invoke(client: Client): Client {
        clientRepository.save(client)
        return client
    }
}