package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.application.usecase.ChangeQuoteStatusUseCase
import com.leaderled.cotizacionesapp.application.usecase.GetQuoteByIdUseCase
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.utils.SnackbarController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuoteDetailViewModel @Inject constructor(
    private val getQuoteById: GetQuoteByIdUseCase,
    private val changeQuoteStatus: ChangeQuoteStatusUseCase,
    savedStateHandle: SavedStateHandle
): ViewModel(){

    private val quoteId: String = savedStateHandle["quoteId"] ?: ""

    var quote by mutableStateOf<Quote?>(null)
        private set

    init {
        loadQuote()
    }

    fun loadQuote(){
        if(quoteId.isNotBlank()){
            quote = getQuoteById(quoteId)
        }
    }

    fun updateStatus(newStatus: QuoteStatus) {
        val currentQuote = quote ?: return
        viewModelScope.launch {
            changeQuoteStatus(currentQuote, newStatus)

            val msg = when (newStatus) {
                QuoteStatus.APPROVED -> "Cotización aprobada "
                QuoteStatus.CANCELLED -> "Cotización rechazada "
                QuoteStatus.FINAL -> "Cotización restablecida a Generada "
                QuoteStatus.DRAFT -> "Cotización en Borrador "
            }
            SnackbarController.sendMessage(msg)

            loadQuote()
        }
    }
}