package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.application.usecase.GetGlobalStatsUseCase
import com.leaderled.cotizacionesapp.application.usecase.GetMonthlyTrendUseCase
import com.leaderled.cotizacionesapp.application.usecase.GetTopClientsUseCase
import com.leaderled.cotizacionesapp.domain.model.ClientStats
import com.leaderled.cotizacionesapp.domain.model.stats.MonthlyTrend
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTopClients: GetTopClientsUseCase,
    private val getGlobalStats: GetGlobalStatsUseCase,
    private val getMonthlyTrend: GetMonthlyTrendUseCase,
) : ViewModel() {

    var stats by mutableStateOf<List<ClientStats>>(emptyList())
        private set

    var totalClients by mutableIntStateOf(0)
        private set
    var totalProducts by mutableIntStateOf(0)
        private set
    var totalQuotes by mutableIntStateOf(0)
        private set
    var totalRevenue by mutableDoubleStateOf(0.0)
        private set

    var trendData by mutableStateOf<List<MonthlyTrend>>(emptyList())
        private set

    var approvedQuotes by mutableIntStateOf(0)
        private set
    var cancelledQuotes by mutableIntStateOf(0)
        private set
    var pendingQuotes by mutableIntStateOf(0)
        private set

    // Métricas derivadas
    val conversionRate: Int get() = if (totalQuotes > 0) (approvedQuotes * 100 / totalQuotes) else 0
    val avgQuoteValue: Double get() = if (totalQuotes > 0) totalRevenue / totalQuotes else 0.0

    var isLoading by mutableStateOf(true)
        private set

    init { refresh() }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true

            stats = getTopClients(5)
            val globalStats = getGlobalStats()
            totalClients = globalStats.totalClients
            totalProducts = globalStats.totalProducts
            totalQuotes = globalStats.totalQuotes
            totalRevenue = globalStats.totalRevenue
            approvedQuotes = globalStats.approvedQuotes
            cancelledQuotes = globalStats.cancelledQuotes
            pendingQuotes = globalStats.pendingQuotes

            trendData = getMonthlyTrend(6)

            isLoading = false
        }
    }
}