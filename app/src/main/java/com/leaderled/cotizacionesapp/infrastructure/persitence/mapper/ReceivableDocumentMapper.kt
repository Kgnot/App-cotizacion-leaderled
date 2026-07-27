package com.leaderled.cotizacionesapp.infrastructure.persitence.mapper

import com.couchbase.lite.MutableArray
import com.couchbase.lite.MutableDictionary
import com.couchbase.lite.MutableDocument
import com.leaderled.cotizacionesapp.domain.model.Receivable
import com.leaderled.cotizacionesapp.domain.model.ReceivableItem

object ReceivableDocumentMapper {
    private const val DOC_TYPE = "cuenta_por_cobrar"

    fun toDocument(receivable: Receivable): MutableDocument {
        return MutableDocument(receivable.id).apply {
            setString("tipo", DOC_TYPE)
            setString("clientId", receivable.clientId)
            setString("clientName", receivable.clientName)
            setDouble("totalAmount", receivable.totalAmount)
            setDouble("amountPaid", receivable.amountPaid)
            setLong("issueDate", receivable.issueDate)
            setLong("dueDate", receivable.dueDate)
            setString("photoUrl", receivable.photoUrl)

            val itemsArray = MutableArray()
            receivable.items.forEach { item ->
                val dict = MutableDictionary()
                dict.setString("description", item.description)
                dict.setDouble("amount", item.amount)
                itemsArray.addDictionary(dict)
            }
            setArray("items", itemsArray)
        }
    }

    fun toDomain(fields: Map<String, Any?>): Receivable? {
        val id = fields["id"] as? String ?: return null

        val itemsList = (fields["items"] as? List<*>)?.mapNotNull {
            val map = it as? Map<*, *> ?: return@mapNotNull null
            ReceivableItem(
                description = map["description"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toDouble() ?: 0.0
            )
        } ?: emptyList()

        return Receivable(
            id = id,
            clientId = fields["clientId"] as? String ?: "",
            clientName = fields["clientName"] as? String ?: "",
            items = itemsList,
            totalAmount = (fields["totalAmount"] as? Number)?.toDouble() ?: 0.0,
            amountPaid = (fields["amountPaid"] as? Number)?.toDouble() ?: 0.0,
            issueDate = (fields["issueDate"] as? Number)?.toLong() ?: 0L,
            dueDate = (fields["dueDate"] as? Number)?.toLong() ?: 0L,
            photoUrl = fields["photoUrl"] as? String ?: ""
        )
    }

    fun documentType(): String = DOC_TYPE
}