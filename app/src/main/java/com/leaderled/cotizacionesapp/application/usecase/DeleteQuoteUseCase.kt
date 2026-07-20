package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import javax.inject.Inject

class DeleteQuoteUseCase @Inject constructor(private val quoteRepository: QuoteRepository) {
    operator fun invoke(quoteId: String) {
        quoteRepository.delete(quoteId)
    }
}