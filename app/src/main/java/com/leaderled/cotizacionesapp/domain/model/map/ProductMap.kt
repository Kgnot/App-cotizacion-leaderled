package com.leaderled.cotizacionesapp.domain.model.map

import com.leaderled.cotizacionesapp.domain.model.PriceHistory
import com.leaderled.cotizacionesapp.domain.model.Product

fun Product.toMap(): Map<String, Any> = mapOf(
    "id" to id,
    "descripcion" to description,
    "marca" to brand,
    "fotoUrl" to photoUrl,
    "vecesCotizado" to timesQuoted,
    "precioMedio" to averagePrice,
    "embedding" to embedding,
    "historialPrecios" to priceHistory.map { it.toMap() }
)

fun PriceHistory.toMap(): Map<String, Any> = mapOf(
    "fecha" to timestamp,
    "precio" to price
)
