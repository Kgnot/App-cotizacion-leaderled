package com.leaderled.cotizacionesapp.infrastructure.persitence.mapper

import com.couchbase.lite.MutableDocument
import com.leaderled.cotizacionesapp.domain.model.Client

object ClientDocumentMapper {
    private const val DOC_TYPE = "cliente"

    fun toDocument(client: Client): MutableDocument =
        MutableDocument(client.id).apply {
            setString("tipo", DOC_TYPE)
            setString("nombre", client.name)
            setString("atencion", client.contactPerson)
            setString("email", client.email)
            setString("nit", client.taxId)
            setString("telefono", client.phone)
            setString("direccion", client.address)
            setString("ciudad", client.city)
            setString("fotoUrl", client.photoUrl)

            // Stats
            setInt("totalCotizaciones", client.totalQuotes)
            setInt("cotizacionesAprobadas", client.approvedQuotes)
            setDouble("ingresosTotales", client.totalRevenue)
        }

    fun toDomain(fields: Map<String, Any?>): Client? {
        val id = fields["id"] as? String ?: return null
        return Client(
            id = id,
            name = fields["nombre"] as? String ?: "",
            contactPerson = fields["atencion"] as? String ?: "",
            email = fields["email"] as? String ?: "",
            taxId = fields["nit"] as? String ?: "",
            phone = fields["telefono"] as? String ?: "",
            address = fields["direccion"] as? String ?: "",
            city = fields["ciudad"] as? String ?: "",
            photoUrl = fields["fotoUrl"] as? String ?: "",

            // Stats
            totalQuotes = (fields["totalCotizaciones"] as? Number)?.toInt() ?: 0,
            approvedQuotes = (fields["cotizacionesAprobadas"] as? Number)?.toInt() ?: 0,
            totalRevenue = (fields["ingresosTotales"] as? Number)?.toDouble() ?: 0.0

        )
    }

    fun documentType(): String = DOC_TYPE
}