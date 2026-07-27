package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ReceivableRepository
import com.leaderled.cotizacionesapp.domain.model.Receivable
import javax.inject.Inject

class GetReceivableByIdUseCase @Inject constructor(
    private val receivableRepository: ReceivableRepository
) {
    operator fun invoke(id: String): Receivable? {
        return receivableRepository.findById(id)
    }
}