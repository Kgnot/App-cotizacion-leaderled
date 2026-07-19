package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.domain.model.Client

class ListClientsUseCase(private val clientRepository: ClientRepository) {
    operator fun invoke(): List<Client> = clientRepository.findAll()
}