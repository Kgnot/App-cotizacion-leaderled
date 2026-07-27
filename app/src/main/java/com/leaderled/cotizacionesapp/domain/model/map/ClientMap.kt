package com.leaderled.cotizacionesapp.domain.model.map

import com.leaderled.cotizacionesapp.domain.model.Client


fun Client.toMap(): Map<String, Any> = mapOf(
    "id" to id,
    "nombre" to name,
    "atencion" to contactPerson,
    "email" to email,
    "nit" to taxId,
    "telefono" to phone,
    "direccion" to address,
    "ciudad" to city,
    "fotoUrl" to photoUrl,
    "totalCotizaciones" to totalQuotes,
    "cotizacionesAprobadas" to approvedQuotes,
    "ingresosTotales" to totalRevenue
)