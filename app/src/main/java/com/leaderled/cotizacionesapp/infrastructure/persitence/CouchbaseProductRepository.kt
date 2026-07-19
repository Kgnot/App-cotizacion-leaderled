package com.leaderled.cotizacionesapp.infrastructure.persitence

import android.util.Log
import com.couchbase.lite.Collection
import com.couchbase.lite.DataSource
import com.couchbase.lite.Expression
import com.couchbase.lite.Meta
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.infrastructure.persitence.mapper.ProductDocumentMapper

class CouchbaseProductRepository(private val collection: Collection) : ProductRepository {

    override fun save(product: Product) {
        try {
            collection.save(ProductDocumentMapper.toDocument(product))
        } catch (e: Exception) {
            Log.e("CouchbaseProductRepository", "Failed to save product ${product.id}", e)
            throw e
        }
    }

    override fun findAll(): List<Product> {
        val query = QueryBuilder
            .select(SelectResult.all(), SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(Expression.property("tipo").equalTo(Expression.string(ProductDocumentMapper.documentType())))

        return query.execute().allResults()
            .mapNotNull { row ->
                val docId = row.getString("id")
                val fields = row.getDictionary(collection.name)?.toMap()?.toMutableMap()
                if (docId != null && fields != null) {
                    fields["id"] = docId
                    ProductDocumentMapper.toDomain(fields)
                } else null
            }
    }

    override fun findByExactDescription(description: String): Product? =
        findAll().firstOrNull { it.description.equals(description, ignoreCase = true) }

    override fun search(query: String, limit: Int): List<Product> =
        findAll()
            .filter { it.description.contains(query, ignoreCase = true) }
            .take(limit)
}