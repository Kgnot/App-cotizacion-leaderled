package com.leaderled.cotizacionesapp.application.services

import com.leaderled.cotizacionesapp.application.usecase.CreateQuoteUseCase
import com.leaderled.cotizacionesapp.application.usecase.GenerateQuotePdfUseCase
import com.leaderled.cotizacionesapp.application.usecase.ResolveOrCreateClientUseCase
import com.leaderled.cotizacionesapp.application.usecase.UpdateQuoteUseCase
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.domain.model.TaxSettings
import com.leaderled.cotizacionesapp.domain.services.QuoteConditions
import java.io.File
import javax.inject.Inject

data class ClientInput(
    val name: String,
    val nit: String,
    val address: String,
)

sealed interface SubmitQuoteResult {
    data class Draft(val quote: Quote) : SubmitQuoteResult
    data class WithPdf(val quote: Quote, val file: File) : SubmitQuoteResult
}

class SubmitQuoteService @Inject constructor(
    private val resolveOrCreateClient: ResolveOrCreateClientUseCase,
    private val createQuote: CreateQuoteUseCase,
    private val updateQuote: UpdateQuoteUseCase,
    private val generateQuotePdf: GenerateQuotePdfUseCase,
) {
    suspend fun submit(
        existingQuote: Quote?,
        clientInput: ClientInput,
        items: List<QuoteItem>,
        taxSettings: TaxSettings,
        conditions: QuoteConditions,
        status: QuoteStatus,
    ): SubmitQuoteResult {
        val client = resolveOrCreateClient(
            clientInput.name, clientInput.nit, clientInput.address
        )

        val quote = if (existingQuote != null) {
            updateQuote(
                existingQuote.copy(
                    client = client,
                    items = items,
                    status = status,
                    taxSettings = taxSettings,
                    conditions = conditions,
                )
            )
        } else {
            createQuote(client, items, status, taxSettings, conditions)
        }

        return if (status == QuoteStatus.DRAFT) {
            SubmitQuoteResult.Draft(quote)
        } else {
            val file = generateQuotePdf(quote) // suspend
            SubmitQuoteResult.WithPdf(quote, file)
        }
    }
}