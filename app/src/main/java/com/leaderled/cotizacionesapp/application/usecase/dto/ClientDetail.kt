package com.leaderled.cotizacionesapp.application.usecase.dto

import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Quote

data class ClientDetail(
    val client: Client,
    val quotes: List<Quote>
)