package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.leaderled.cotizacionesapp.application.usecase.GetGlobalStatsUseCase
import com.leaderled.cotizacionesapp.application.usecase.GetMonthlyQuoteTrendUseCase
import com.leaderled.cotizacionesapp.application.usecase.GetTopClientsUseCase
import com.leaderled.cotizacionesapp.domain.model.ClientStats
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTopClients: GetTopClientsUseCase,
    private val getGlobalStats: GetGlobalStatsUseCase,
    private val getMonthlyQuoteTrend: GetMonthlyQuoteTrendUseCase
) : ViewModel() {

    var stats by mutableStateOf<List<ClientStats>>(emptyList())
        private set

    var totalClients by mutableIntStateOf(0)
        private set

    var totalProducts by mutableIntStateOf(0)
        private set

    var totalQuotes by mutableIntStateOf(0)
        private set

    var trendData by mutableStateOf<List<Float>>(List(6) { 0f })
        private set

    init { refresh() }

    fun refresh() {
        // 1. Top Clientes
        stats = getTopClients(5)
        // 2. Totales globales
        val globalStats = getGlobalStats()
        totalClients = globalStats.totalClients
        totalProducts = globalStats.totalProducts
        totalQuotes = globalStats.totalQuotes
        // 3. Tendencia de la gráfica (6 meses)
        trendData = getMonthlyQuoteTrend(6)
    }
}