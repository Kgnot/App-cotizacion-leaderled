package com.leaderled.cotizacionesapp.infrastructure.persitence.mapper

import com.couchbase.lite.MutableDocument
import com.leaderled.cotizacionesapp.domain.model.Product


object ProductDocumentMapper {
    private const val DOC_TYPE = "producto"

    fun toDocument(product: Product): MutableDocument =
        MutableDocument(product.id).apply {
            setString("tipo", DOC_TYPE)
            setString("descripcion", product.description)
            setString("marca", product.brand)
        }

    fun toDomain(fields: Map<String, Any?>): Product? {
        val id = fields["id"] as? String ?: return null
        return Product(
            id = id,
            description = fields["descripcion"] as? String ?: "",
            brand = fields["marca"] as? String ?: "",
        )
    }

    fun documentType(): String = DOC_TYPE
}