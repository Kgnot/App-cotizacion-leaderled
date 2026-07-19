package com.leaderled.cotizacionesapp.application.port.out

import com.leaderled.cotizacionesapp.domain.model.Quote
import java.io.File

interface PdfGenerator {
    fun generate(quote: Quote, onReady: (File) -> Unit)
}