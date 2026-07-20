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
    operator fun invoke(quote: Quote, onReady: (File) -> Unit) {
        // 1. Obtenemos la versión más reciente del cliente desde la BD
        val freshClient = clientRepository.findById(quote.client.id)

        // 2. Si existe, reemplazamos el cliente viejo por el actualizado
        val quoteWithFreshClient = if (freshClient != null) {
            quote.copy(client = freshClient)
        } else {
            quote
        }

        // 3. Generamos el PDF con los datos frescos
        pdfGenerator.generate(quoteWithFreshClient, onReady)
    }
}