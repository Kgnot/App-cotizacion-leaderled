package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import javax.inject.Inject

class DeleteClientUseCase @Inject constructor(
    private val clientRepository: ClientRepository,
    private val quoteRepository: QuoteRepository
) {
    operator fun invoke(clientId: String): Result<Unit> {
        val hasQuotes = quoteRepository.findAll().any { it.client.id == clientId }
        return if (hasQuotes) {
            Result.failure(Exception("No se puede eliminar: el cliente tiene cotizaciones asociadas."))
        } else {
            clientRepository.delete(clientId)
            Result.success(Unit)
        }
    }
}