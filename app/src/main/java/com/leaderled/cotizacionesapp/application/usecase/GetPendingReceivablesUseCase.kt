package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ReceivableRepository
import com.leaderled.cotizacionesapp.domain.model.Receivable
import javax.inject.Inject

class GetPendingReceivablesUseCase @Inject constructor(
    private val receivableRepository: ReceivableRepository
) {
    operator fun invoke(): List<Receivable> {
        val now = System.currentTimeMillis()
        return receivableRepository.findAll().filter { !it.isFullyPaid && it.dueDate < now }
    }
}