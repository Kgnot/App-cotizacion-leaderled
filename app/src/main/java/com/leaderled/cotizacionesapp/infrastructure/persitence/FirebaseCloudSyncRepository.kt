package com.leaderled.cotizacionesapp.infrastructure.persitence

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.leaderled.cotizacionesapp.application.port.`in`.CloudSyncRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseCloudSyncRepository @Inject constructor(
    private val db: FirebaseFirestore
) : CloudSyncRepository {

    override suspend fun backupClients(clients: List<Map<String, Any>>) {
        uploadBatch("clients", clients)
    }

    override suspend fun backupProducts(products: List<Map<String, Any>>) {
        uploadBatch("products", products)
    }

    override suspend fun backupQuotes(quotes: List<Map<String, Any>>) {
        uploadBatch("quotes", quotes)
    }

    private suspend fun uploadBatch(collection: String, items: List<Map<String, Any>>) {
        if (items.isEmpty()) return
        try {
            val batch = db.batch()
            items.forEach { item ->
                val id = item["id"] as? String ?: return@forEach
                val ref = db.collection(collection).document(id)
                batch.set(ref, item)
            }
            batch.commit().await() // Esperamos a que termine de subir
            Log.d("CloudSync", "Subidos ${items.size} documentos a $collection")
        } catch (e: Exception) {
            Log.e("CloudSync", "Error subiendo a $collection", e)
            throw e
        }
    }
}