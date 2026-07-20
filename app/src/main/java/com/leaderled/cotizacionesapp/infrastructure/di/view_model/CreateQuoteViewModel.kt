package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.application.usecase.CreateQuoteUseCase
import com.leaderled.cotizacionesapp.application.usecase.GenerateQuotePdfUseCase
import com.leaderled.cotizacionesapp.application.usecase.ResolveOrCreateClientUseCase
import com.leaderled.cotizacionesapp.application.usecase.ResolveOrCreateProductUseCase
import com.leaderled.cotizacionesapp.application.usecase.SearchClientsUseCase
import com.leaderled.cotizacionesapp.application.usecase.SearchProductsUseCase
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.domain.model.TaxSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

private const val TAG = "CreateQuoteViewModel"

@HiltViewModel
class CreateQuoteViewModel @Inject constructor(
    private val quoteRepository: QuoteRepository,
    private val resolveOrCreateClient: ResolveOrCreateClientUseCase,
    private val resolveOrCreateProduct: ResolveOrCreateProductUseCase,
    private val searchClients: SearchClientsUseCase,
    private val searchProducts: SearchProductsUseCase,
    private val createQuote: CreateQuoteUseCase,
    private val generateQuotePdf: GenerateQuotePdfUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val quoteId: String? = savedStateHandle["quoteId"]
    val isEditing: Boolean = quoteId != null

    private val existingQuote: Quote? = quoteId?.let { quoteRepository.findById(it) }

    // --- Cliente ---
    var clientName by mutableStateOf(existingQuote?.client?.name ?: "")
        private set
    var clientNit by mutableStateOf(existingQuote?.client?.taxId ?: "")
    var clientAddress by mutableStateOf(existingQuote?.client?.address ?: "")
    var clientSuggestions by mutableStateOf<List<Client>>(emptyList())
        private set

    // --- Producto en edición (el formulario de "agregar") ---
    var itemDescription by mutableStateOf("")
        private set
    var itemBrand by mutableStateOf("")
    var itemQuantity by mutableStateOf("1")
    var itemPrice by mutableStateOf("")
    var productSuggestions by mutableStateOf<List<Product>>(emptyList())
        private set

    val items = mutableStateListOf<QuoteItem>().apply {
        existingQuote?.items?.let { addAll(it) }
    }

    // --- Impuestos ---
    var discountApplies by mutableStateOf(existingQuote?.taxSettings?.discountApplies ?: false)
    var discountValue by mutableStateOf(
        (existingQuote?.taxSettings?.discountValue ?: 0.0).toString()
    )
    var ivaApplies by mutableStateOf(existingQuote?.taxSettings?.ivaApplies ?: true)
    var ivaPercentage by mutableStateOf(
        (existingQuote?.taxSettings?.ivaPercentage ?: 19.0).toString()
    )
    var withholdingApplies by mutableStateOf(
        existingQuote?.taxSettings?.withholdingApplies ?: false
    )
    var withholdingPercentage by mutableStateOf(
        (existingQuote?.taxSettings?.withholdingPercentage ?: 2.5).toString()
    )

    // --- Estado de UI ---
    var isSaving by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var statusMessage by mutableStateOf<String?>(null)
        private set
    var generatedPdfFile by mutableStateOf<File?>(null)
        private set

    // --- Cálculos derivados ---
    val subtotal: Double get() = items.sumOf { it.lineTotal }
    val discountAmt: Double
        get() = if (discountApplies) subtotal * ((discountValue.toDoubleOrNull()
            ?: 0.0) / 100.0) else 0.0
    val baseForTaxes: Double get() = subtotal - discountAmt
    val ivaAmt: Double
        get() = if (ivaApplies) baseForTaxes * ((ivaPercentage.toDoubleOrNull()
            ?: 0.0) / 100.0) else 0.0
    val withholdingAmt: Double
        get() = if (withholdingApplies) baseForTaxes * ((withholdingPercentage.toDoubleOrNull()
            ?: 0.0) / 100.0) else 0.0
    val grandTotal: Double get() = baseForTaxes + ivaAmt - withholdingAmt

    // --- Handlers de input ---

    fun onClientNameChange(text: String) {
        clientName = text
        clientSuggestions = if (text.length >= 2) searchClients(text) else emptyList()
    }

    fun onClientSuggestionSelected(selected: Client) {
        clientName = selected.name
        clientNit = selected.taxId
        clientAddress = selected.address
        clientSuggestions = emptyList()
    }

    fun onItemDescriptionChange(text: String) {
        itemDescription = text
        if (text.length >= 2) {
            viewModelScope.launch {
                productSuggestions = searchProducts(text)
            }
        } else {
            productSuggestions = emptyList()
        }
    }

    fun onProductSuggestionSelected(selected: Product) {
        itemDescription = selected.description
        itemBrand = selected.brand
        productSuggestions = emptyList()
    }

    fun addItem() {
        val quantity = itemQuantity.toIntOrNull() ?: 1
        val price = itemPrice.toDoubleOrNull() ?: 0.0
        if (itemDescription.isNotBlank() && price > 0) {
            items.add(QuoteItem(itemDescription, itemBrand, quantity, price))
            resolveOrCreateProduct(itemDescription, itemBrand)
            itemDescription = ""
            itemBrand = ""
            itemQuantity = "1"
            itemPrice = ""
        } else {
            errorMessage = "Ingresa descripción y valor unitario"
        }
    }

    fun removeItem(index: Int) {
        items.removeAt(index)
    }

    // --- Guardado ---

    fun submitQuote(status: QuoteStatus) {
        if (clientName.isBlank()) {
            errorMessage = "Ingresa el nombre del cliente"
            return
        }
        if (status == QuoteStatus.FINAL && items.isEmpty()) {
            errorMessage = "Agrega al menos un producto"
            return
        }
        isSaving = true
        errorMessage = null
        statusMessage = null

        try {
            val client = resolveOrCreateClient(clientName, clientNit, clientAddress)
            val taxSettings = TaxSettings(
                discountApplies = discountApplies,
                discountValue = discountValue.toDoubleOrNull() ?: 0.0,
                ivaApplies = ivaApplies,
                ivaPercentage = ivaPercentage.toDoubleOrNull() ?: 19.0,
                withholdingApplies = withholdingApplies,
                withholdingPercentage = withholdingPercentage.toDoubleOrNull() ?: 2.5
            )

            if (isEditing && existingQuote != null) {
                val updatedQuote = existingQuote.copy(
                    client = client,
                    items = items.toList(),
                    status = status,
                    taxSettings = taxSettings
                )
                quoteRepository.save(updatedQuote)

                if (status == QuoteStatus.DRAFT) {
                    isSaving = false
                    statusMessage = "Borrador actualizado correctamente"
                    return
                }

                generateQuotePdf(updatedQuote) { file ->
                    isSaving = false
                    generatedPdfFile = file
                }
            } else {
                viewModelScope.launch {
                    val quote = createQuote(client, items.toList(), status, taxSettings)
                    if (status == QuoteStatus.DRAFT) {
                        isSaving = false
                        statusMessage = "Borrador guardado correctamente"
                    }

                    generateQuotePdf(quote) { file ->
                        isSaving = false
                        generatedPdfFile = file
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save quote", e)
            isSaving = false
            errorMessage = "No se pudo guardar la cotización: ${e.message}"
        }
    }
}