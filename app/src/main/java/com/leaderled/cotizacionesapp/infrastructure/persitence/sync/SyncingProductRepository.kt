package com.leaderled.cotizacionesapp.infrastructure.persitence.sync

import android.util.Log
import com.leaderled.cotizacionesapp.application.port.`in`.CloudSyncRepository
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.domain.model.map.toMap
import com.leaderled.cotizacionesapp.infrastructure.di.shared.AppScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

class SyncingProductRepository @Inject constructor(
    @Named("local") private val local: ProductRepository,
    private val cloudSync: CloudSyncRepository,
    @AppScope private val externalScope: CoroutineScope
) : ProductRepository {

    override fun save(product: Product) {
        local.save(product)
        externalScope.launch(Dispatchers.IO) {
            try { cloudSync.backupProducts(listOf(product.toMap())) }
            catch (e: Exception) { Log.e("SyncingProductRepository", "Error subiendo producto ${product.id}", e) }
        }
    }

    override fun delete(id: String) {
        local.delete(id)
        externalScope.launch(Dispatchers.IO) {
            try { cloudSync.deleteProduct(id) }
            catch (e: Exception) { Log.e("SyncingProductRepository", "Error borrando producto $id en la nube", e) }
        }
    }

    override fun findById(id: String) = local.findById(id)
    override fun findAll() = local.findAll()
    override fun findByExactDescription(description: String) = local.findByExactDescription(description)
    override fun search(query: String, limit: Int) = local.search(query, limit)
    override fun registerQuotation(id: String, quotedPrice: Double) = local.registerQuotation(id, quotedPrice)
    override fun updateEmbedding(id: String, embedding: List<Double>) = local.updateEmbedding(id, embedding)
}