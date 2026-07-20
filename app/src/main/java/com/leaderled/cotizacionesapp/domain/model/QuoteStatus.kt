package com.leaderled.cotizacionesapp.domain.model


enum class QuoteStatus {
    DRAFT,      // Borrador
    FINAL,      // Generada/Enviada
    APPROVED,   // El cliente dijo que sí
    CANCELLED   // Cancelada/Descartada
}