package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.Quote
import javax.inject.Inject

class GetQuoteByIdUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository
) {
    operator fun invoke(id: String): Quote {
        return quoteRepository.findById(id)
    }
}