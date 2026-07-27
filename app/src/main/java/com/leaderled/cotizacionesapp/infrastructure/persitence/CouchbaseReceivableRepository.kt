package com.leaderled.cotizacionesapp.infrastructure.persitence

import android.util.Log
import com.couchbase.lite.Collection
import com.couchbase.lite.DataSource
import com.couchbase.lite.Expression
import com.couchbase.lite.Meta
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import com.leaderled.cotizacionesapp.application.port.`in`.ReceivableRepository
import com.leaderled.cotizacionesapp.domain.model.Receivable
import com.leaderled.cotizacionesapp.infrastructure.persitence.mapper.ReceivableDocumentMapper
import javax.inject.Inject

class CouchbaseReceivableRepository @Inject constructor(
    private val collection: Collection
) : ReceivableRepository {

    override fun save(receivable: Receivable) {
        try {
            collection.save(ReceivableDocumentMapper.toDocument(receivable))
        } catch (e: Exception) {
            Log.e("ReceivableRepo", "Error guardando cuenta", e)
        }
    }

    override fun findAll(): List<Receivable> {
        val query = QueryBuilder
            .select(SelectResult.all(), SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(Expression.property("tipo").equalTo(Expression.string(ReceivableDocumentMapper.documentType())))

        return query.execute().allResults().mapNotNull { row ->
            val docId = row.getString("id")
            val fields = row.getDictionary(collection.name)?.toMap()?.toMutableMap()
            if (docId != null && fields != null) {
                fields["id"] = docId
                ReceivableDocumentMapper.toDomain(fields)
            } else null
        }.sortedBy { it.dueDate } // Ordenadas por fecha de vencimiento
    }

    override fun findById(id: String): Receivable? {
        val document = collection.getDocument(id) ?: return null
        return ReceivableDocumentMapper.toDomain(document.toMap() + ("id" to document.id))
    }

    override fun delete(id: String) {
        try {
            collection.getDocument(id)?.let { collection.delete(it) }
        } catch (e: Exception) {
            Log.e("ReceivableRepo", "Error eliminando cuenta", e)
        }
    }
}