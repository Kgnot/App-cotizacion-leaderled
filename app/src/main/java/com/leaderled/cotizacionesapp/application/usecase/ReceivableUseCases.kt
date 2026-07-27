package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ReceivableRepository
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.Receivable
import com.leaderled.cotizacionesapp.domain.model.ReceivableItem
import javax.inject.Inject

class CreateReceivableUseCase @Inject constructor(
    private val receivableRepository: ReceivableRepository,
    private val resolveOrCreateProduct: ResolveOrCreateProductUseCase
) {
    operator fun invoke(receivable: Receivable): Receivable {
        receivable.items.forEach { item ->
            resolveOrCreateProduct(item.description, "")
        }
        receivableRepository.save(receivable)
        return receivable
    }
}

class RegisterPaymentUseCase @Inject constructor(
    private val receivableRepository: ReceivableRepository
) {
    operator fun invoke(receivableId: String, paymentAmount: Double) {
        val receivable = receivableRepository.findById(receivableId) ?: return
        val newAmountPaid = receivable.amountPaid + paymentAmount
        val updated = receivable.copy(amountPaid = newAmountPaid)
        receivableRepository.save(updated)
    }
}

class ConvertQuoteToReceivableUseCase @Inject constructor(
    private val createReceivable: CreateReceivableUseCase
) {
    operator fun invoke(quote: Quote, dueDate: Long): Receivable {
        val items = quote.items.map {
            ReceivableItem(description = it.description, amount = it.lineTotal)
        }
        val total = items.sumOf { it.amount }

        val receivable = Receivable(
            clientId = quote.client.id,
            clientName = quote.client.name,
            items = items,
            totalAmount = total,
            dueDate = dueDate
        )

        return createReceivable(receivable)
    }
}