package com.leaderled.cotizacionesapp.domain.model.map

import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem

fun Quote.toMap(): Map<String, Any> = mapOf(
    "id" to id,
    "numero" to number,
    "fecha" to issuedAt,
    "observaciones" to observations,
    "estado" to status.name,
    "total" to total,
    "cliente" to client.toMap(),
    "items" to items.map { it.toMap() },
    "embedding" to embedding,
    "aplicaDescuento" to taxSettings.discountApplies,
    "valorDescuento" to taxSettings.discountValue,
    "aplicaIva" to taxSettings.ivaApplies,
    "porcentajeIva" to taxSettings.ivaPercentage,
    "aplicaRteFte" to taxSettings.withholdingApplies,
    "porcentajeRteFte" to taxSettings.withholdingPercentage,
    "condicionesPago" to conditions.paymentConditions,
    "validezOferta" to conditions.offerValidity,
    "tiempoEntrega" to conditions.deliveryTime
)

fun QuoteItem.toMap(): Map<String, Any> = mapOf(
    "descripcion" to description,
    "marca" to brand,
    "cantidad" to quantity,
    "valorUnitario" to unitPrice
)