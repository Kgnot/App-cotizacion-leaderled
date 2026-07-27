package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.application.usecase.CreateReceivableUseCase
import com.leaderled.cotizacionesapp.application.usecase.GetQuoteByIdUseCase
import com.leaderled.cotizacionesapp.application.usecase.GetReceivableByIdUseCase
import com.leaderled.cotizacionesapp.application.usecase.RegisterPaymentUseCase
import com.leaderled.cotizacionesapp.domain.model.Receivable
import com.leaderled.cotizacionesapp.domain.model.ReceivableItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CreateReceivableViewModel @Inject constructor(
    private val getReceivableById: GetReceivableByIdUseCase,
    private val getQuoteById: GetQuoteByIdUseCase,
    private val createReceivable: CreateReceivableUseCase,
    private val registerPaymentUseCase: RegisterPaymentUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val receivableId: String? = savedStateHandle["id"]
    private val quoteId: String? = savedStateHandle["quoteId"]

    val isEditing: Boolean = receivableId != null

    var clientName by mutableStateOf("")
    var clientId by mutableStateOf("")
    var dueDate by mutableStateOf(System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000))
    val items = mutableStateListOf<ReceivableItem>()

    var amountPaid by mutableStateOf(0.0)
        private set

    private var currentReceivable: Receivable? = null

    init {
        if (receivableId != null) loadReceivable(receivableId!!)
        else if (quoteId != null) loadFromQuote(quoteId!!)
    }

    private fun loadReceivable(id: String) {
        getReceivableById(id)?.let { rec ->
            currentReceivable = rec
            clientName = rec.clientName
            clientId = rec.clientId
            dueDate = rec.dueDate
            items.clear()
            items.addAll(rec.items)
            amountPaid = rec.amountPaid
        }
    }

    private fun loadFromQuote(qId: String) {
        viewModelScope.launch {
            getQuoteById(qId)?.let { quote ->
                clientName = quote.client.name
                clientId = quote.client.id // 👈 Traemos el ID real del cliente
                items.clear()
                items.addAll(quote.items.map { qItem -> ReceivableItem(qItem.description, qItem.lineTotal) })
            }
        }
    }

    val formattedDueDate: String
        get() = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(dueDate)

    val totalAmount: Double
        get() = items.sumOf { it.amount }

    val pendingAmount: Double
        get() = (totalAmount - amountPaid).coerceAtLeast(0.0)

    val isFullyPaid: Boolean
        get() = amountPaid >= totalAmount && totalAmount > 0

    fun onDueDateSelected(timestamp: Long) { dueDate = timestamp }

    fun onItemChange(index: Int, description: String, amount: Double) {
        items[index] = items[index].copy(description = description, amount = amount)
    }

    fun addItem() {
        items.add(ReceivableItem("", 0.0))
    }

    fun registerPayment(amount: Double) {
        if (amount <= 0) return
        amountPaid += amount
        currentReceivable?.let {
            registerPaymentUseCase(it.id, amount)
        }
    }

    fun save(): Boolean {
        if (clientName.isBlank() || items.isEmpty()) return false

        val receivable = currentReceivable?.copy(
            clientName = clientName,
            clientId = clientId,
            dueDate = dueDate,
            items = items.toList(),
            totalAmount = totalAmount
        ) ?: Receivable(
            clientId = clientId.ifBlank { "manual_${System.currentTimeMillis()}" },
            clientName = clientName,
            items = items.toList(),
            totalAmount = totalAmount,
            dueDate = dueDate
        )

        createReceivable(receivable)
        return true
    }
}