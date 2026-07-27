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

    override suspend fun backupReceivables(receivables: List<Map<String, Any>>) {
        uploadBatch("receivables", receivables)
    }

    override suspend fun fetchClients(): List<Map<String, Any>> {
        return try {
            db.collection("clients").get().await().documents.mapNotNull { it.data }
        } catch (e: Exception) {
            Log.e("FirebaseCloudSyncRepository", "Error obteniendo clientes", e)
            emptyList()
        }
    }

    override suspend fun fetchProducts(): List<Map<String, Any>> {
        return try {
            db.collection("products").get().await().documents.mapNotNull { it.data }
        } catch (e: Exception) {
            Log.e("FirebaseCloudSyncRepository", "Error obteniendo productos", e)
            emptyList()
        }
    }

    override suspend fun fetchQuotes(): List<Map<String, Any>> {
        return try {
            db.collection("quotes").get().await().documents.mapNotNull { it.data }
        } catch (e: Exception) {
            Log.e("FirebaseCloudSyncRepository", "Error obteniendo cotizaciones", e)
            emptyList()
        }
    }

    override suspend fun fetchReceivables(): List<Map<String, Any>> {
        return try {
            db.collection("receivables").get().await().documents.mapNotNull { it.data }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun deleteClient(id: String) = deleteDoc("clients", id)
    override suspend fun deleteProduct(id: String) = deleteDoc("products", id)
    override suspend fun deleteQuote(id: String) = deleteDoc("quotes", id)
    override suspend fun deleteReceivable(id: String) = deleteDoc("receivables", id)

    private suspend fun deleteDoc(collection: String, id: String) {
        try {
            db.collection(collection).document(id).delete().await()
            Log.d("FirebaseCloudSyncRepository", "Eliminado $id de $collection")
        } catch (e: Exception) {
            Log.e("FirebaseCloudSyncRepository", "Error eliminando $id de $collection", e)
        }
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