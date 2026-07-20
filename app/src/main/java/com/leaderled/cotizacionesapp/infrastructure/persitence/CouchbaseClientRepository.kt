package com.leaderled.cotizacionesapp.infrastructure.persitence

import android.util.Log
import com.couchbase.lite.DataSource
import com.couchbase.lite.Expression
import com.couchbase.lite.Meta
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.infrastructure.persitence.mapper.ClientDocumentMapper
import com.couchbase.lite.Collection

class CouchbaseClientRepository(private val collection: Collection) : ClientRepository {

    override fun save(client: Client) {
        try {
            collection.save(ClientDocumentMapper.toDocument(client))
        } catch (e: Exception) {
            Log.e("CouchbaseClientRepository", "Failed to save client ${client.id}", e)
            throw e
        }
    }

    override fun findAll(): List<Client> {
        val query = QueryBuilder
            .select(SelectResult.all(), SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(Expression.property("tipo").equalTo(Expression.string(ClientDocumentMapper.documentType())))

        return query.execute().allResults()
            .mapNotNull { row ->
                val docId = row.getString("id")
                val fields = row.getDictionary(collection.name)?.toMap()?.toMutableMap()
                if (docId != null && fields != null) {
                    fields["id"] = docId // inyectamos el id
                    ClientDocumentMapper.toDomain(fields)
                } else null
            }
    }

    override fun findById(id: String): Client? {
        val document = collection.getDocument(id) ?: return null
        return ClientDocumentMapper.toDomain(document.toMap() + ("id" to document.id))
    }

    override fun findByExactName(name: String): Client? =
        findAll().firstOrNull { it.name.equals(name, ignoreCase = true) }

    override fun search(query: String, limit: Int): List<Client> =
        findAll()
            .filter { it.name.contains(query, ignoreCase = true) }
            .take(limit)

    override fun delete(id: String) {
        try {
            val document = collection.getDocument(id) ?: return
            collection.delete(document)
            Log.d("CouchbaseClientRepository", "Cliente eliminado: $id")
        } catch (e: Exception) {
            Log.e("CouchbaseClientRepository", "Error eliminando cliente $id", e)
            throw e
        }
    }
}