package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.stats.MonthlyTrend
import javax.inject.Inject

class GetMonthlyTrendUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
) {
    operator fun invoke(months: Int = 6): List<MonthlyTrend> {
        return quoteRepository.getMonthlyTrend(months)
    }
}