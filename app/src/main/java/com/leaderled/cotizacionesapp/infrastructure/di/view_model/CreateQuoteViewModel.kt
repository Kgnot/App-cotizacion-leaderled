package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.application.services.ClientInput
import com.leaderled.cotizacionesapp.application.services.SubmitQuoteResult
import com.leaderled.cotizacionesapp.application.services.SubmitQuoteService
import com.leaderled.cotizacionesapp.application.usecase.GetQuoteByIdUseCase
import com.leaderled.cotizacionesapp.application.usecase.SearchClientsUseCase
import com.leaderled.cotizacionesapp.application.usecase.SearchProductsUseCase
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.domain.services.QuoteConditions
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote.CreateQuoteFormState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject


@HiltViewModel
class CreateQuoteViewModel @Inject constructor(
    private val getQuoteById: GetQuoteByIdUseCase,
    private val searchClients: SearchClientsUseCase,
    private val searchProducts: SearchProductsUseCase,
    private val submitQuoteService: SubmitQuoteService,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val quoteId: String? = savedStateHandle["quoteId"]
    val isEditing: Boolean = quoteId != null
    private val existingQuote: Quote? = quoteId?.let { getQuoteById(it) }

    val form = CreateQuoteFormState(existingQuote)

    // ── Suggestions ──
    var clientSuggestions by mutableStateOf<List<Client>>(emptyList())
        private set
    var productSuggestions by mutableStateOf<List<Product>>(emptyList())
        private set

    // ── UI State ──
    var isSaving by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var statusMessage by mutableStateOf<String?>(null)
        private set
    var generatedPdfFile by mutableStateOf<File?>(null)
        private set

    // ── Handlers ──

    fun onClientNameChange(text: String) {
        form.clientName = text
        clientSuggestions = if (text.length >= 2) searchClients(text) else emptyList()
    }

    fun onClientSuggestionSelected(selected: Client) {
        form.clientName = selected.name
        form.clientNit = selected.taxId
        form.clientAddress = selected.address
        clientSuggestions = emptyList()
    }

    fun onItemDescriptionChange(text: String) {
        form.itemDescription = text.uppercase()
        if (text.length >= 2) {
            viewModelScope.launch { productSuggestions = searchProducts(text) }
        } else {
            productSuggestions = emptyList()
        }
    }

    fun onProductSuggestionSelected(selected: Product) {
        form.itemDescription = selected.description.uppercase()
        form.itemBrand = selected.brand.uppercase()
        productSuggestions = emptyList()
    }

    fun addItem() {
        if (!form.addItem()) {
            errorMessage = "Ingresa descripción y valor unitario"
        }
    }

    fun removeItem(index: Int) = form.removeItem(index)

    // ── Guardado ──

    fun submitQuote(status: QuoteStatus) {
        if (form.clientName.isBlank()) {
            errorMessage = "Ingresa el nombre del cliente"
            return
        }
        if (status == QuoteStatus.FINAL && form.items.isEmpty()) {
            errorMessage = "Agrega al menos un producto"
            return
        }

        isSaving = true
        errorMessage = null
        statusMessage = null

        viewModelScope.launch {
            try {
                val result = submitQuoteService.submit(
                    existingQuote = existingQuote,
                    clientInput = ClientInput(form.clientName, form.clientNit, form.clientAddress),
                    items = form.items.toList(),
                    taxSettings = form.taxSettings,
                    conditions = QuoteConditions(
                        paymentConditions = form.paymentConditions.trim(),
                        offerValidity = form.offerValidity.trim(),
                        deliveryTime = form.deliveryTime.trim(),
                    ),
                    status = status,
                )

                isSaving = false
                when (result) {
                    is SubmitQuoteResult.Draft -> {
                        statusMessage =
                            if (isEditing) "Borrador actualizado" else "Borrador guardado"
                    }

                    is SubmitQuoteResult.WithPdf -> {
                        generatedPdfFile = result.file
                    }
                }
            } catch (e: Exception) {
                isSaving = false
                errorMessage = "No se pudo guardar: ${e.message}"
            }
        }
    }

    companion object {
        private const val TAG = "CreateQuoteVM"
    }
}