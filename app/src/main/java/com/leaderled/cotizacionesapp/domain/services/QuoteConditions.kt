package com.leaderled.cotizacionesapp.domain.services

data class QuoteConditions(
    val paymentConditions: String = "",
    val offerValidity: String = "",
    val deliveryTime: String = ""
) {
    fun isEmpty(): Boolean {
        return paymentConditions.isBlank() && offerValidity.isBlank() && deliveryTime.isBlank()
    }
}
