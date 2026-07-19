package com.leaderled.cotizacionesapp.infrastructure.persitence.mapper

import com.couchbase.lite.MutableDocument
import com.leaderled.cotizacionesapp.domain.model.Client

/** Translates between the domain Client and its Spanish-keyed document representation. */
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
        )
    }

    fun documentType(): String = DOC_TYPE
}