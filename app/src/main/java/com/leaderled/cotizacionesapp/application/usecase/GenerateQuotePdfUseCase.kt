package com.leaderled.cotizacionesapp.application.usecase

import com.leaderled.cotizacionesapp.application.port.out.PdfGenerator
import com.leaderled.cotizacionesapp.domain.model.Quote
import java.io.File
import javax.inject.Inject

class GenerateQuotePdfUseCase @Inject constructor(private val pdfGenerator: PdfGenerator) {
    operator fun invoke(quote: Quote, onReady: (File) -> Unit) {
        pdfGenerator.generate(quote, onReady)
    }
}