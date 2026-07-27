package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.application.usecase.dto.ClientDetail
import javax.inject.Inject

class GetClientDetailUseCase @Inject constructor(
    private val clientRepository: ClientRepository,
    private val quoteRepository: QuoteRepository
) {
    operator fun invoke(clientId: String): ClientDetail? {
        val client = clientRepository.findById(clientId) ?: return null
        val quotes = quoteRepository.findByClientId(clientId)
        return ClientDetail(client = client, quotes = quotes)
    }
}