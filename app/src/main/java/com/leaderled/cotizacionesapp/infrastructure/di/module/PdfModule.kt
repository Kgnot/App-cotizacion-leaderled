package com.leaderled.cotizacionesapp.infrastructure.di.module

import com.leaderled.cotizacionesapp.application.port.out.PdfGenerator
import com.leaderled.cotizacionesapp.infrastructure.pdf.CanvasQuotePdfGenerator
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PdfModule{

    @Binds
    abstract fun bindPdfGenerator(
        impl: CanvasQuotePdfGenerator
    ): PdfGenerator
}