package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.application.port.`in`.QuoteRepository
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.QuoteSearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val quoteRepository: QuoteRepository
) : ViewModel() {

    private val _results = MutableStateFlow<List<QuoteSearchResult>>(emptyList())
    val results: StateFlow<List<QuoteSearchResult>> = _results.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun searchQuotesSemantic(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            _results.value = emptyList()

            val foundQuotes = quoteRepository.searchQuotesSemantic(query)

            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("es", "CO"))
            val currencyFormat = NumberFormat.getCurrencyInstance(
                Locale.Builder().setLanguage("es").setRegion("CO").build()
            )

            _results.value = foundQuotes.map { q ->
                QuoteSearchResult(
                    number = q.number,
                    clientName = q.client.name,
                    dateLabel = dateFormat.format(Date(q.issuedAt)),
                    totalLabel = currencyFormat.format(q.items.sumOf { it.lineTotal })
                )
            }

            _isLoading.value = false
        }
    }
}