package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.domain.model.Client
import javax.inject.Inject


class ResolveOrCreateClientUseCase @Inject constructor (private val repository: ClientRepository) {
    operator fun invoke(name: String, nit: String = "", address: String = ""): Client {
        val existing = repository.findByExactName(name)
        return if (existing != null) {
            // Opcional: Actualizar NIT y dirección si se proporcionaron nuevos
            val updated = existing.copy(taxId = nit.ifBlank { existing.taxId }, address = address.ifBlank { existing.address })
            repository.save(updated)
            updated
        } else {
            val newClient = Client(name = name, taxId = nit, address = address)
            repository.save(newClient)
            newClient
        }
    }
}