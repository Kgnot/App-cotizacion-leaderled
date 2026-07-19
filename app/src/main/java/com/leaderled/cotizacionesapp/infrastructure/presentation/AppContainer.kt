package com.leaderled.cotizacionesapp.infrastructure.presentation

import android.app.Activity
import com.leaderled.cotizacionesapp.application.usecase.CreateClientUseCase
import com.leaderled.cotizacionesapp.application.usecase.CreateQuoteUseCase
import com.leaderled.cotizacionesapp.application.usecase.GenerateQuotePdfUseCase
import com.leaderled.cotizacionesapp.application.usecase.ListClientsUseCase
import com.leaderled.cotizacionesapp.application.usecase.ResolveOrCreateClientUseCase
import com.leaderled.cotizacionesapp.application.usecase.ResolveOrCreateProductUseCase
import com.leaderled.cotizacionesapp.application.usecase.SearchClientsUseCase
import com.leaderled.cotizacionesapp.application.usecase.SearchProductsUseCase
import com.leaderled.cotizacionesapp.infrastructure.pdf.CanvasQuotePdfGenerator
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseClientRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseDatabaseProvider
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseProductRepository
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseQuoteRepository

class AppContainer(private val activity: Activity) {
    init {
        CouchbaseDatabaseProvider.initialize(activity.applicationContext)
    }

    private val collection = CouchbaseDatabaseProvider.defaultCollection()

    private val clientRepository = CouchbaseClientRepository(collection)
    private val productRepository = CouchbaseProductRepository(collection)
    private val quoteRepository = CouchbaseQuoteRepository(collection)
    private val pdfGenerator = CanvasQuotePdfGenerator(activity)

    private val resolveOrCreateProduct = ResolveOrCreateProductUseCase(productRepository)

    val createClient = CreateClientUseCase(clientRepository)
    val resolveOrCreateClient = ResolveOrCreateClientUseCase(clientRepository)
    val listClients = ListClientsUseCase(clientRepository)
    val searchClients = SearchClientsUseCase(clientRepository)

    val searchProducts = SearchProductsUseCase(productRepository)

    val createQuote = CreateQuoteUseCase(quoteRepository, resolveOrCreateProduct)
    val generateQuotePdf = GenerateQuotePdfUseCase(pdfGenerator)
    val listQuotes: () -> List<com.leaderled.cotizacionesapp.domain.model.Quote> = { quoteRepository.findAll() }
}