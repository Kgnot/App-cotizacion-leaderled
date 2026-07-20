package com.leaderled.cotizacionesapp.infrastructure.persitence

import android.util.Log
import com.couchbase.lite.Collection
import com.couchbase.lite.MutableDocument
import com.leaderled.cotizacionesapp.application.port.`in`.PendingVectorRepository
import javax.inject.Inject

class CouchbasePendingVectorRepository @Inject constructor(private val collection: Collection) :
    PendingVectorRepository {

    companion object {
        private const val DOC_ID = "pending_vectors_outbox"
        private const val FIELD_IDS = "pending_ids"
    }

    override fun addPending(productId: String) {
        try {
            val doc = collection.getDocument(DOC_ID) ?: MutableDocument(DOC_ID)
            val mutableDoc = doc.toMutable()
            val currentList = mutableDoc.getArray(FIELD_IDS)?.toList()?.filterIsInstance<String>()
                ?.toMutableList() ?: mutableListOf()

            if (productId !in currentList) {
                currentList.add(productId)
                val array = com.couchbase.lite.MutableArray(
                    currentList.map { it as Any }.toMutableList()
                )
                mutableDoc.setArray(FIELD_IDS, array)
                collection.save(mutableDoc)
            }
        } catch (e: Exception) {
            Log.e("PendingVector", "Error adding pending ID", e)
        }
    }

    override fun getPendingIds(): List<String> {
        val doc = collection.getDocument(DOC_ID) ?: return emptyList()
        return doc.getArray(FIELD_IDS)?.toList()?.mapNotNull { it as? String } ?: emptyList()
    }

    override fun removePending(productId: String) {
        try {
            val doc = collection.getDocument(DOC_ID) ?: return
            val mutableDoc = doc.toMutable()
            val currentList = mutableDoc.getArray(FIELD_IDS)?.toList()?.mapNotNull { it as? String }
                ?.toMutableList() ?: mutableListOf()

            if (currentList.remove(productId)) {
                val array = com.couchbase.lite.MutableArray(
                    currentList.map { it as Any }.toMutableList()
                )
                mutableDoc.setArray(FIELD_IDS, array)
                collection.save(mutableDoc)
            }
        } catch (e: Exception) {
            Log.e("PendingVector", "Error removing pending ID", e)
        }
    }
}