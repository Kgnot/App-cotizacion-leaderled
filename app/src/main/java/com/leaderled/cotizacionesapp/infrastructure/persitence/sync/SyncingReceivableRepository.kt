package com.leaderled.cotizacionesapp.infrastructure.persitence.sync

import android.util.Log
import com.leaderled.cotizacionesapp.application.port.`in`.CloudSyncRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ReceivableRepository
import com.leaderled.cotizacionesapp.domain.model.Receivable
import com.leaderled.cotizacionesapp.infrastructure.di.shared.AppScope
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseReceivableRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class SyncingReceivableRepository @Inject constructor(
    private val local: CouchbaseReceivableRepository,
    private val cloudSyncRepository: CloudSyncRepository,
    @AppScope private val externalScope: CoroutineScope
) : ReceivableRepository {

    override fun save(receivable: Receivable) {
        local.save(receivable) // Local síncrono

        // Nube asíncrona
        externalScope.launch(Dispatchers.IO) {
            try {
                val map = mapOf(
                    "id" to receivable.id,
                    "clientId" to receivable.clientId,
                    "clientName" to receivable.clientName,
                    "totalAmount" to receivable.totalAmount,
                    "amountPaid" to receivable.amountPaid,
                    "issueDate" to receivable.issueDate,
                    "dueDate" to receivable.dueDate
                )
                cloudSyncRepository.backupReceivables(listOf(map))
            } catch (e: Exception) {
                Log.e("SyncReceivable", "Error sincronizando cuenta", e)
            }
        }
    }

    override fun findAll() = local.findAll()
    override fun findById(id: String) = local.findById(id)
    override fun delete(id: String) = local.delete(id)
}