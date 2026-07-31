package com.leaderled.cotizacionesapp.infrastructure.persitence.sync

import android.util.Log
import com.leaderled.cotizacionesapp.application.port.`in`.CloudSyncRepository
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.map.toMap
import com.leaderled.cotizacionesapp.domain.model.stats.MonthlyTrend
import com.leaderled.cotizacionesapp.infrastructure.di.shared.AppScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

class SyncingQuoteRepository @Inject constructor(
    @Named("local") private val local: QuoteRepository,
    private val cloudSync: CloudSyncRepository,
    @AppScope private val externalScope: CoroutineScope
) : QuoteRepository {

    override fun save(quote: Quote) {
        local.save(quote)
        externalScope.launch(Dispatchers.IO) {
            try { cloudSync.backupQuotes(listOf(quote.toMap())) }
            catch (e: Exception) { Log.e("SyncingQuoteRepository", "Error subiendo cotización ${quote.id}", e) }
        }
    }

    override fun delete(id: String) {
        local.delete(id)
        externalScope.launch(Dispatchers.IO) {
            try { cloudSync.deleteQuote(id) }
            catch (e: Exception) { Log.e("SyncingQuoteRepository", "Error borrando cotización $id en la nube", e) }
        }
    }

    override fun findAll() = local.findAll()
    override fun countAll() = local.countAll()
    override fun findByClientId(clientId: String) = local.findByClientId(clientId)
    override fun searchByClient(query: String) = local.searchByClient(query)
    override fun findById(id: String) = local.findById(id)
    override suspend fun searchQuotesSemantic(query: String) = local.searchQuotesSemantic(query)
    override fun getMonthlyTrend(months: Int): List<MonthlyTrend> = local.getMonthlyTrend(months)
}