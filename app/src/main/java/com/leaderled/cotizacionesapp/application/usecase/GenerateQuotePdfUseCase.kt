package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.port.out.PdfGenerator
import com.leaderled.cotizacionesapp.domain.model.Quote
import java.io.File
import javax.inject.Inject

class GenerateQuotePdfUseCase @Inject constructor(
    private val pdfGenerator: PdfGenerator,
    private val clientRepository: ClientRepository
) {
    suspend operator fun invoke(quote: Quote): File {
        val freshClient = clientRepository.findById(quote.client.id)
        val quoteWithFreshClient = if (freshClient != null) {
            quote.copy(client = freshClient)
        } else {
            quote
        }
        return pdfGenerator.generate(quoteWithFreshClient)
    }
}