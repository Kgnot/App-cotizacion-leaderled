package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.domain.model.Client

/** "cuando el cliente no existe se debe guardar": looks up by exact name
 *  first so re-typing an existing client never creates a duplicate. */
class ResolveOrCreateClientUseCase(private val clientRepository: ClientRepository) {
    operator fun invoke(name: String): Client {
        clientRepository.findByExactName(name)?.let { return it }
        val client = Client(name = name)
        clientRepository.save(client)
        return client
    }
}