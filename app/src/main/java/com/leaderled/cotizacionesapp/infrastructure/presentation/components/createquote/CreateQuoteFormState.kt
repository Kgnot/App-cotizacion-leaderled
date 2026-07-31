package com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.TaxSettings
import com.leaderled.cotizacionesapp.domain.services.tax.TaxPipeline
import com.leaderled.cotizacionesapp.domain.services.tax.TaxResult

class CreateQuoteFormState(initialQuote: Quote? = null) {

    // ── Cliente ──
    var clientName by mutableStateOf(initialQuote?.client?.name ?: "")
    var clientNit by mutableStateOf(initialQuote?.client?.taxId ?: "")
    var clientAddress by mutableStateOf(initialQuote?.client?.address ?: "")

    // ── Producto en edición ──
    var itemDescription by mutableStateOf("")
    var itemBrand by mutableStateOf("")
    var itemQuantity by mutableStateOf("1")
    var itemPrice by mutableStateOf("")

    // ── Items ──
    val items = mutableStateListOf<QuoteItem>().apply {
        initialQuote?.items?.let { addAll(it) }
    }

    // ── Impuestos ──
    var discountApplies by mutableStateOf(initialQuote?.taxSettings?.discountApplies ?: false)
    var discountValue by mutableStateOf((initialQuote?.taxSettings?.discountValue ?: 0.0).toString())
    var ivaApplies by mutableStateOf(initialQuote?.taxSettings?.ivaApplies ?: true)
    var ivaPercentage by mutableStateOf((initialQuote?.taxSettings?.ivaPercentage ?: 19.0).toString())
    var withholdingApplies by mutableStateOf(initialQuote?.taxSettings?.withholdingApplies ?: false)
    var withholdingPercentage by mutableStateOf((initialQuote?.taxSettings?.withholdingPercentage ?: 2.5).toString())
    var icaApplies by mutableStateOf(initialQuote?.taxSettings?.icaApplies ?: false)
    var icaRatePerThousand by mutableStateOf((initialQuote?.taxSettings?.icaRatePerThousand ?: 11.04).toString())

    // ── Condiciones ──
    var paymentConditions by mutableStateOf(initialQuote?.conditions?.paymentConditions ?: "")
    var offerValidity by mutableStateOf(initialQuote?.conditions?.offerValidity ?: "")
    var deliveryTime by mutableStateOf(initialQuote?.conditions?.deliveryTime ?: "")

    // ── Derivados ──

    val taxSettings: TaxSettings
        get() = TaxSettings(
            discountApplies = discountApplies,
            discountValue = discountValue.toDoubleOrNull() ?: 0.0,
            ivaApplies = ivaApplies,
            ivaPercentage = ivaPercentage.toDoubleOrNull() ?: 19.0,
            withholdingApplies = withholdingApplies,
            withholdingPercentage = withholdingPercentage.toDoubleOrNull() ?: 2.5,
            icaApplies = icaApplies,
            icaRatePerThousand = icaRatePerThousand.toDoubleOrNull() ?: 11.04,
        )

    val taxResult: TaxResult
        get() = TaxPipeline.calculate(items.sumOf { it.lineTotal }, taxSettings)

    val subtotal: Double get() = taxResult.subtotal
    val grandTotal: Double get() = taxResult.grandTotal

    // ── Acciones ──

    fun addItem(): Boolean {
        val quantity = itemQuantity.toIntOrNull() ?: 1
        val price = itemPrice.toDoubleOrNull() ?: 0.0
        if (itemDescription.isNotBlank() && price > 0) {
            items.add(QuoteItem(
                itemDescription.trim().uppercase(),
                itemBrand.trim().uppercase(),
                quantity,
                price,
            ))
            resetItemFields()
            return true
        }
        return false
    }

    fun removeItem(index: Int) {
        items.removeAt(index)
    }

    fun resetItemFields() {
        itemDescription = ""
        itemBrand = ""
        itemQuantity = "1"
        itemPrice = ""
    }
}