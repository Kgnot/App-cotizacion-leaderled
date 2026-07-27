package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.leaderled.cotizacionesapp.application.usecase.DeleteQuoteUseCase
import com.leaderled.cotizacionesapp.application.usecase.GenerateQuotePdfUseCase
import com.leaderled.cotizacionesapp.application.usecase.GetClientDetailUseCase
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Quote
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ClientDetailViewModel @Inject constructor(
    private val getClientDetailUseCase: GetClientDetailUseCase,
    private val generateQuotePdf: GenerateQuotePdfUseCase,
    private val deleteQuoteUseCase: DeleteQuoteUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val clientId: String = savedStateHandle["clientId"] ?: ""

    var client by mutableStateOf<Client?>(null)
        private set

    var quotes by mutableStateOf<List<Quote>>(emptyList())
        private set

    init {
        loadData()
    }

    fun loadData() {
        if (clientId.isNotBlank()) {
            val detail = getClientDetailUseCase(clientId)
            client = detail?.client
            quotes = detail?.quotes ?: emptyList()
        }
    }

    fun preview(quote: Quote, onReady: (File) -> Unit) {
        generateQuotePdf(quote, onReady)
    }

    fun share(quote: Quote, onReady: (File) -> Unit) {
        generateQuotePdf(quote, onReady)
    }

    fun deleteQuote(id: String) {
        deleteQuoteUseCase.invoke(id)
        loadData() // recarga la lista de cotizaciones de este cliente
    }
}