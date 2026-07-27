package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.domain.model.ClientStats
import javax.inject.Inject

class GetTopClientsUseCase @Inject constructor(
    private val clientRepository: ClientRepository
) {
    operator fun invoke(limit: Int = 5): List<ClientStats> {
        return clientRepository.getTopClients(limit)
    }
}