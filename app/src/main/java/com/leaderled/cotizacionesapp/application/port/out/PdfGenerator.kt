package com.leaderled.cotizacionesapp.application.port.out

import com.leaderled.cotizacionesapp.domain.model.Quote
import java.io.File

interface PdfGenerator {
    suspend fun generate(quote: Quote): File
}