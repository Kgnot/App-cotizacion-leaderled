package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.domain.model.Client


class SearchClientsUseCase(private val clientRepository: ClientRepository) {
    operator fun invoke(query: String): List<Client> =
        if (query.isBlank()) emptyList() else clientRepository.search(query)
}