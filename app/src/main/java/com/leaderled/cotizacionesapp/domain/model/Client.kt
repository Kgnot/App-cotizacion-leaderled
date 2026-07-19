package com.leaderled.cotizacionesapp.domain.model

import java.util.UUID

data class Client(
    val id: String = "client_${UUID.randomUUID()}",
    val name: String,
    val contactPerson: String = "",
    val email: String = "",
    val taxId: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "",
)