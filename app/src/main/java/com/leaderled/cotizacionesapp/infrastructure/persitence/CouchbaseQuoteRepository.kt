package com.leaderled.cotizacionesapp.infrastructure.persitence

import android.util.Log
import com.couchbase.lite.DataSource
import com.couchbase.lite.Expression
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.infrastructure.persitence.mapper.QuoteDocumentMapper
import com.couchbase.lite.Collection
import com.couchbase.lite.Meta

class CouchbaseQuoteRepository(private val collection: Collection) : QuoteRepository {

    override fun save(quote: Quote) {
        try {
            collection.save(QuoteDocumentMapper.toDocument(quote))
            Log.d("CouchbaseQuoteRepository", "Cotización guardada: ${quote.id}")
        } catch (e: Exception) {
            Log.e("CouchbaseQuoteRepository", "Failed to save quote ${quote.id}", e)
            throw e
        }
    }

    override fun findAll(): List<Quote> {
        val query = QueryBuilder
            .select(SelectResult.all(), SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(
                Expression.property("tipo")
                    .equalTo(Expression.string(QuoteDocumentMapper.documentType()))
            )

        return query.execute().allResults()
            .mapNotNull { row ->
                // Extraer el ID real del documento
                val docId = row.getString("id")
                val fields = row.getDictionary(collection.name)?.toMap()?.toMutableMap()

                if (docId != null && fields != null) {
                    // Inyectar el ID en el mapa para que el mapper lo encuentre
                    fields["id"] = docId
                    QuoteDocumentMapper.toDomain(fields)
                } else {
                    null
                }
            }
            .sortedByDescending { it.issuedAt }
    }

    override fun countAll(): Int {
        val query = QueryBuilder
            .select(SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(
                Expression.property("tipo")
                    .equalTo(Expression.string(QuoteDocumentMapper.documentType()))
            )

        return query.execute().allResults().size
    }
}