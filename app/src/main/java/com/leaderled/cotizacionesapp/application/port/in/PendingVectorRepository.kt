package com.leaderled.cotizacionesapp.application.port.`in`

interface PendingVectorRepository {
    fun addPending(productId: String)
    fun getPendingIds(): List<String>
    fun removePending(productId: String)
}