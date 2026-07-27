package com.leaderled.cotizacionesapp.infrastructure.persitence.mapper

import com.couchbase.lite.MutableArray
import com.couchbase.lite.MutableDictionary
import com.couchbase.lite.MutableDocument
import com.leaderled.cotizacionesapp.domain.model.PriceHistory
import com.leaderled.cotizacionesapp.domain.model.Product

object ProductDocumentMapper {
    private const val DOC_TYPE = "producto"

    fun toDocument(product: Product): MutableDocument =
        MutableDocument(product.id).apply {
            setString("tipo", DOC_TYPE)
            setString("descripcion", product.description)
            setString("marca", product.brand)
            setString("fotoUrl", product.photoUrl)

            // Stats nuevos
            setInt("vecesCotizado", product.timesQuoted)
            setDouble("precioMedio", product.averagePrice)

            // Guardar embedding (Vector de IA)
            val embeddingArray = MutableArray()
            product.embedding.forEach { embeddingArray.addDouble(it) }
            setArray("embedding", embeddingArray)
            // price history
            val historyArray = MutableArray()
            product.priceHistory.forEach { history ->
                val dict = MutableDictionary()
                dict.setLong("fecha", history.timestamp)
                dict.setDouble("precio", history.price)
                historyArray.addDictionary(dict)
            }
            setArray("historialPrecios", historyArray)
        }

    fun toDomain(fields: Map<String, Any?>): Product? {
        val id = fields["id"] as? String ?: return null

        val historyList = (fields["historialPrecios"] as? List<*>)?.mapNotNull {
            val map = it as? Map<*, *> ?: return@mapNotNull null
            PriceHistory(
                timestamp = (map["fecha"] as? Number)?.toLong() ?: return@mapNotNull null,
                price = (map["precio"] as? Number)?.toDouble() ?: return@mapNotNull null
            )
        } ?: emptyList()

        // Leer el array de Couchbase y convertirlo a List<Double> de forma segura
        val embeddingList = (fields["embedding"] as? List<Any?>)?.mapNotNull {
            (it as? Number)?.toDouble()
        } ?: emptyList()

        return Product(
            id = id,
            description = fields["descripcion"] as? String ?: "",
            brand = fields["marca"] as? String ?: "",
            photoUrl = fields["fotoUrl"] as? String ?: "",

            // Stats nuevos
            timesQuoted = (fields["vecesCotizado"] as? Number)?.toInt() ?: 0,
            averagePrice = (fields["precioMedio"] as? Number)?.toDouble() ?: 0.0,

            embedding = embeddingList,
            priceHistory = historyList
        )
    }

    fun documentType(): String = DOC_TYPE
}