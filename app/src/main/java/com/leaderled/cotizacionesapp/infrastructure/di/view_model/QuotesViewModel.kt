package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.application.usecase.ChangeQuoteStatusUseCase
import com.leaderled.cotizacionesapp.application.usecase.DeleteQuoteUseCase
import com.leaderled.cotizacionesapp.application.usecase.GenerateQuotePdfUseCase
import com.leaderled.cotizacionesapp.application.usecase.GetAllQuotesUseCase
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.QuoteFilter
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.utils.SnackbarController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class QuotesViewModel @Inject constructor(
    private val getAllQuotes: GetAllQuotesUseCase,
    private val deleteQuoteUseCase: DeleteQuoteUseCase,
    private val generateQuotePdf: GenerateQuotePdfUseCase,
    private val changeQuoteStatus: ChangeQuoteStatusUseCase
) : ViewModel() {

    var allQuotes by mutableStateOf<List<Quote>>(emptyList())
        private set

    var selectedFilter by mutableStateOf(QuoteFilter.ALL)
        private set

    var selectedQuoteId by mutableStateOf<String?>(null)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var showStatusDialog by mutableStateOf(false)
        private set
    var selectedQuote by mutableStateOf<Quote?>(null)
        private set

    init {
        refresh()
    }

    fun refresh() {
        allQuotes = getAllQuotes()
    }

    fun onFilterChange(filter: QuoteFilter) {
        selectedFilter = filter
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun deleteQuote(id: String) {
        deleteQuoteUseCase.invoke(id)
        refresh()
    }

    fun onQuoteSelected(quote: Quote) {
        selectedQuote = quote
        showStatusDialog = true
    }

    fun dismissDialog() {
        showStatusDialog = false
        selectedQuote = null
    }

    fun changeStatus(newStatus: QuoteStatus) {
        val currentQuote = selectedQuote ?: return
        viewModelScope.launch {
            changeQuoteStatus(currentQuote, newStatus)
            val msg = if (newStatus == QuoteStatus.APPROVED) "Cotización aprobada" else "Cotización cancelada"
            SnackbarController.sendMessage(msg)
            dismissDialog()
            refresh()
        }
    }

    fun preview(quote: Quote, onReady: (File) -> Unit) {
        selectedQuoteId = quote.id
        generateQuotePdf(quote, onReady)
    }

    fun share(quote: Quote, onReady: (File) -> Unit) {
        generateQuotePdf(quote, onReady)
    }

    val filteredQuotes: List<Quote>
        get() = allQuotes
            .filter { quote ->
                when (selectedFilter) {
                    QuoteFilter.ALL -> true
                    QuoteFilter.CREATED -> quote.status == QuoteStatus.FINAL
                    QuoteFilter.DRAFT -> quote.status == QuoteStatus.DRAFT
                }
            }
            .filter { quote ->
                if (searchQuery.isBlank()) true
                else {
                    val matchClient = quote.client.name.contains(searchQuery, ignoreCase = true)
                    val matchProduct = quote.items.any {
                        it.description.contains(searchQuery, ignoreCase = true) ||
                                it.brand.contains(searchQuery, ignoreCase = true)
                    }
                    matchClient || matchProduct
                }
            }
}