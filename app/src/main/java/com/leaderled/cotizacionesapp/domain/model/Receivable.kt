package com.leaderled.cotizacionesapp.domain.model

import java.util.UUID
import java.util.concurrent.TimeUnit


data class ReceivableItem(
    val description: String,
    val amount: Double
)


data class Receivable(
    val id: String = "rec_${UUID.randomUUID()}",
    val clientId: String,
    val clientName: String,
    val items: List<ReceivableItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val amountPaid: Double = 0.0, // obonos parciales
    val isPaid: Boolean = false,
    val issueDate: Long = System.currentTimeMillis(),
    val dueDate: Long = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000), // +30 días
    val photoUrl: String = "" // Foto de la factura física
){
    val isFullyPaid: Boolean get() = amountPaid >= totalAmount
    val pendingAmount: Double get() = (totalAmount - amountPaid).coerceAtLeast(0.0)

    // Lógica de vencimiento
    val daysUntilDue: Long get() {
        val diffMillis = dueDate - System.currentTimeMillis()
        return TimeUnit.MILLISECONDS.toDays(diffMillis)
    }

    val status: ReceivableStatus get() = when {
        isFullyPaid -> ReceivableStatus.PAID
        daysUntilDue < 0 -> ReceivableStatus.OVERDUE
        daysUntilDue <= 3 -> ReceivableStatus.WARNING
        else -> ReceivableStatus.SAFE
    }
}

enum class ReceivableStatus {
    PAID, SAFE, WARNING, OVERDUE
}