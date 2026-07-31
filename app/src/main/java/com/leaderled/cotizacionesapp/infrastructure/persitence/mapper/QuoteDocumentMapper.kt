package com.leaderled.cotizacionesapp.infrastructure.persitence.mapper

import com.couchbase.lite.MutableArray
import com.couchbase.lite.MutableDictionary
import com.couchbase.lite.MutableDocument
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.domain.model.TaxSettings
import com.leaderled.cotizacionesapp.domain.services.QuoteConditions

object QuoteDocumentMapper {
    private const val DOC_TYPE = "cotizacion"

    fun toDocument(quote: Quote): MutableDocument {
        val embeddingArray = MutableArray()
        quote.embedding.forEach { embeddingArray.addDouble(it) }

        return MutableDocument(quote.id).apply {
            setString("tipo", DOC_TYPE)
            setString("numero", quote.number)
            setLong("fecha", quote.issuedAt)
            setString("observaciones", quote.observations)
            setString("estado", quote.status.name)
            setDouble("total", quote.total) // discutible el TOTAL hmm
            // Cliente como MutableDictionary
            val clientDict = MutableDictionary()
            clientDict.setString("id", quote.client.id)
            clientDict.setString("nombre", quote.client.name)
            clientDict.setString("atencion", quote.client.contactPerson)
            clientDict.setString("email", quote.client.email)
            clientDict.setString("nit", quote.client.taxId)
            clientDict.setString("telefono", quote.client.phone)
            clientDict.setString("direccion", quote.client.address)
            clientDict.setString("ciudad", quote.client.city)
            clientDict.setString("fotoUrl", quote.client.photoUrl)

            // Guardamos stats del cliente en el documento de la cotización
            // Esto es un "Snapshot" para no tener que consultar la tabla de clientes al listar cotizaciones
            clientDict.setInt("totalCotizaciones", quote.client.totalQuotes)
            clientDict.setInt("cotizacionesAprobadas", quote.client.approvedQuotes)

            setDictionary("cliente", clientDict)

            // Items como MutableArray
            val itemsArray = MutableArray()
            quote.items.forEach { item ->
                val itemDict = MutableDictionary()
                itemDict.setString("descripcion", item.description)
                itemDict.setString("marca", item.brand)
                itemDict.setInt("cantidad", item.quantity)
                itemDict.setDouble("valorUnitario", item.unitPrice)
                itemsArray.addDictionary(itemDict)
            }
            setArray("items", itemsArray)

            // Embedding
            setArray("embedding", embeddingArray)

            // TaxSettings
            setBoolean("aplicaDescuento", quote.taxSettings.discountApplies)
            setDouble("valorDescuento", quote.taxSettings.discountValue)
            setBoolean("aplicaIva", quote.taxSettings.ivaApplies)
            setDouble("porcentajeIva", quote.taxSettings.ivaPercentage)
            setBoolean("aplicaRteFte", quote.taxSettings.withholdingApplies)
            setDouble("porcentajeRteFte", quote.taxSettings.withholdingPercentage)
            setBoolean("aplicaIca", quote.taxSettings.icaApplies)
            setDouble("tarifaIcaXMil", quote.taxSettings.icaRatePerThousand)

            // QuoteConditions (condiciones comerciales digitadas por quien cotiza; opcionales)
            setString("condicionesPago", quote.conditions.paymentConditions)
            setString("validezOferta", quote.conditions.offerValidity)
            setString("tiempoEntrega", quote.conditions.deliveryTime)
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun toDomain(fields: Map<String, Any?>): Quote? {
        val id = fields["id"] as? String ?: return null
        val clientMap = fields["cliente"] as? Map<String, Any?> ?: return null
        val embeddingList = (fields["embedding"] as? List<Any?>)?.mapNotNull {
            (it as? Number)?.toDouble()
        } ?: emptyList()

        val client = Client(
            id = clientMap["id"] as? String ?: "",
            name = clientMap["nombre"] as? String ?: "",
            contactPerson = clientMap["atencion"] as? String ?: "",
            email = clientMap["email"] as? String ?: "",
            taxId = clientMap["nit"] as? String ?: "",
            phone = clientMap["telefono"] as? String ?: "",
            address = clientMap["direccion"] as? String ?: "",
            city = clientMap["ciudad"] as? String ?: "",
            photoUrl = clientMap["fotoUrl"] as? String ?: "",
            totalQuotes = (clientMap["totalCotizaciones"] as? Number)?.toInt() ?: 0,
            approvedQuotes = (clientMap["cotizacionesAprobadas"] as? Number)?.toInt() ?: 0,
        )

        val itemsList = (fields["items"] as? List<Map<String, Any?>>).orEmpty().map { itemMap ->
            QuoteItem(
                description = itemMap["descripcion"] as? String ?: "",
                brand = itemMap["marca"] as? String ?: "",
                quantity = (itemMap["cantidad"] as? Number)?.toInt() ?: 0,
                unitPrice = (itemMap["valorUnitario"] as? Number)?.toDouble() ?: 0.0,
            )
        }

        val taxSettings = TaxSettings(
            discountApplies = fields["aplicaDescuento"] as? Boolean ?: false,
            discountValue = (fields["valorDescuento"] as? Number)?.toDouble() ?: 0.0,
            ivaApplies = fields["aplicaIva"] as? Boolean ?: true,
            ivaPercentage = (fields["porcentajeIva"] as? Number)?.toDouble() ?: 19.0,
            withholdingApplies = fields["aplicaRteFte"] as? Boolean ?: false,
            withholdingPercentage = (fields["porcentajeRteFte"] as? Number)?.toDouble() ?: 2.5,
            icaApplies = fields["aplicaIca"] as? Boolean ?: false,
            icaRatePerThousand = (fields["tarifaIcaXMil"] as? Number)?.toDouble() ?: 11.04,

            )

        val conditions = QuoteConditions(
            paymentConditions = fields["condicionesPago"] as? String ?: "",
            offerValidity = fields["validezOferta"] as? String ?: "",
            deliveryTime = fields["tiempoEntrega"] as? String ?: "",
        )

        // Reconocer los nuevos estados APPROVED y CANCELLED
        val status = when (fields["estado"] as? String) {
            "DRAFT" -> QuoteStatus.DRAFT
            "APPROVED" -> QuoteStatus.APPROVED
            "CANCELLED" -> QuoteStatus.CANCELLED
            else -> QuoteStatus.FINAL
        }

        return Quote(
            id = id,
            number = fields["numero"] as? String ?: "",
            issuedAt = (fields["fecha"] as? Number)?.toLong() ?: 0L,
            client = client,
            items = itemsList,
            observations = fields["observaciones"] as? String ?: "",
            taxSettings = taxSettings,
            conditions = conditions,
            status = status,
            embedding = embeddingList,
            total = (fields["total"] as? Number)?.toDouble() ?: 0.0
        )
    }

    fun documentType(): String = DOC_TYPE
}