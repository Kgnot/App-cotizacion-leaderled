package com.leaderled.cotizacionesapp.application.usecase


import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import java.util.Calendar
import javax.inject.Inject

class GetMonthlyQuoteTrendUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository
) {
    operator fun invoke(monthsToTrack: Int = 6): List<Float> {
        val quoteDates = quoteRepository.findAll().map { it.issuedAt }
        return calculateTrend(quoteDates, monthsToTrack)
    }

    private fun calculateTrend(quoteDates: List<Long>, monthsToTrack: Int): List<Float> {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        val trend = MutableList(monthsToTrack) { 0f }

        quoteDates.forEach { timestamp ->
            calendar.timeInMillis = timestamp
            val quoteMonth = calendar.get(Calendar.MONTH)
            val quoteYear = calendar.get(Calendar.YEAR)

            // Calculamos cuántos meses atrás fue esta cotización
            val monthsAgo = (currentYear - quoteYear) * 12 + (currentMonth - quoteMonth)

            // Si está dentro del rango que queremos rastrear, lo sumamos
            if (monthsAgo in 0 until monthsToTrack) {
                // El índice 0 es el mes más antiguo, el último índice es el mes actual
                trend[monthsToTrack - 1 - monthsAgo] += 1f
            }
        }

        return trend
    }
}