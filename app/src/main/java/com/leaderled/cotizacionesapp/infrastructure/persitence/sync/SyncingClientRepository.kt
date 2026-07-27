package com.leaderled.cotizacionesapp.infrastructure.persitence.sync

import android.util.Log
import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.`in`.CloudSyncRepository
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.map.toMap
import com.leaderled.cotizacionesapp.infrastructure.di.shared.AppScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

class SyncingClientRepository @Inject constructor(
    @Named("local") private val local: ClientRepository,
    private val cloudSync: CloudSyncRepository,
    @AppScope private val externalScope: CoroutineScope
) : ClientRepository {

    override fun save(client: Client) {
        local.save(client)
        externalScope.launch(Dispatchers.IO) {
            try {
                cloudSync.backupClients(listOf(client.toMap()))
            } catch (e: Exception) {
                Log.e("SyncingClientRepository", "Error subiendo cliente ${client.id}", e)
            }
        }
    }

    override fun delete(id: String) {
        local.delete(id)
        externalScope.launch(Dispatchers.IO) {
            try {
                cloudSync.deleteClient(id)
            } catch (e: Exception) {
                Log.e("SyncingClientRepository", "Error borrando cliente $id en la nube", e)
            }
        }
    }

    override fun findAll() = local.findAll()
    override fun findById(id: String) = local.findById(id)
    override fun findByExactName(name: String) = local.findByExactName(name)
    override fun search(query: String, limit: Int) = local.search(query, limit)
    override fun getTopClients(limit: Int) = local.getTopClients(limit)
    override suspend fun addQuoteStats(clientId: String, totalAmount: Double) =
        local.addQuoteStats(clientId, totalAmount)

    override suspend fun updateApprovedStats(clientId: String, isApproved: Boolean) =
        local.updateApprovedStats(clientId, isApproved)
}