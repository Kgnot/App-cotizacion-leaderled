package com.leaderled.cotizacionesapp.infrastructure.persitence

import android.util.Log
import com.couchbase.lite.Collection
import com.couchbase.lite.DataSource
import com.couchbase.lite.Expression
import com.couchbase.lite.Function
import com.couchbase.lite.Meta
import com.couchbase.lite.MutableArray
import com.couchbase.lite.MutableDictionary
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.infrastructure.persitence.mapper.ProductDocumentMapper
import javax.inject.Inject

class CouchbaseProductRepository @Inject constructor(
    private val collection: Collection
) : ProductRepository {

    override fun save(product: Product) {
        try {
            val normalizedProduct = product.copy(
                description = product.description.trim().uppercase(),
                brand = product.brand.trim().uppercase()
            )
            collection.save(ProductDocumentMapper.toDocument(normalizedProduct))
        } catch (e: Exception) {
            Log.e("CouchbaseProductRepository", "Failed to save product ${product.id}", e)
            throw e
        }
    }

    override fun updateEmbedding(id: String, embedding: List<Double>) {
        try {
            val doc = collection.getDocument(id)?.toMutable() ?: run {
                Log.w("CouchbaseProductRepository", "No se encontró el producto $id para actualizar embedding")
                return
            }
            val embeddingArray = MutableArray()
            embedding.forEach { embeddingArray.addDouble(it) }
            doc.setArray("embedding", embeddingArray)
            collection.save(doc)
        } catch (e: Exception) {
            Log.e("CouchbaseProductRepository", "Failed to update embedding for product $id", e)
            throw e
        }
    }

    override fun findById(id: String): Product {
        val document = collection.getDocument(id)
            ?: throw NoSuchElementException("No existe un producto con id: $id")

        val fields = document.toMap().toMutableMap()
        fields["id"] = document.id

        return ProductDocumentMapper.toDomain(fields)
            ?: throw IllegalStateException("No fue posible convertir el documento $id a Product")
    }

    override fun findAll(): List<Product> {
        val query = QueryBuilder
            .select(SelectResult.all(), SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(
                Expression.property("tipo")
                    .equalTo(Expression.string(ProductDocumentMapper.documentType()))
            )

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

    override fun findByExactDescription(description: String): Product? {
        val query = QueryBuilder
            .select(SelectResult.all(), SelectResult.expression(Meta.id))
            .from(DataSource.collection(collection))
            .where(
                Expression.property("tipo")
                    .equalTo(Expression.string(ProductDocumentMapper.documentType()))
                    .and(
                        Function.lower(Expression.property("descripcion"))
                            .equalTo(Expression.string(description.trim().lowercase()))
                    )
            )

        val result = query.execute().allResults().firstOrNull() ?: return null
        val docId = result.getString("id")
        val fields = result.getDictionary(collection.name)?.toMap()?.toMutableMap()

        return if (docId != null && fields != null) {
            fields["id"] = docId
            ProductDocumentMapper.toDomain(fields)
        } else {
            null
        }
    }

    override fun search(query: String, limit: Int): List<Product> =
        findAll()
            .filter { it.description.contains(query, ignoreCase = true) }
            .take(limit)

    override fun registerQuotation(id: String, quotedPrice: Double) {
        try {
            val document = collection.getDocument(id)?.toMutable() ?: run {
                Log.w("CouchbaseProductRepository", "No se encontró el producto $id")
                return
            }

            //
            val currentTimes = document.getInt("vecesCotizado")
            val currentAverage = document.getDouble("precioMedio")

            val newTimes = currentTimes + 1

            val newAverage = if (currentTimes == 0) {
                quotedPrice
            } else {
                ((currentAverage * currentTimes) + quotedPrice) / newTimes
            }
            val historyArray = document.getArray("historialPrecios")?.toMutable() ?: MutableArray()
            val newEntry = MutableDictionary()
            newEntry.setLong("fecha", System.currentTimeMillis())
            newEntry.setDouble("precio", quotedPrice)
            historyArray.addDictionary(newEntry)
            document.setArray("historialPrecios", historyArray)
            //
            document.setInt("vecesCotizado", newTimes)
            document.setDouble("precioMedio", newAverage)

            collection.save(document)

        } catch (e: Exception) {
            Log.e("CouchbaseProductRepository", "Error actualizando estadísticas para $id", e)
            throw e
        }
    }

    override fun delete(id: String) {
        try {
            val document = collection.getDocument(id) ?: return
            collection.delete(document)
            Log.d("CouchbaseProductRepository", "Producto eliminado: $id")
        } catch (e: Exception) {
            Log.e("CouchbaseProductRepository", "Error eliminando producto $id", e)
            throw e
        }
    }
}