package com.leaderled.cotizacionesapp.infrastructure.di

import android.app.Activity
import com.leaderled.cotizacionesapp.application.usecase.*
import com.leaderled.cotizacionesapp.application.usecase.worker.ProcessPendingEmbeddingsUseCase
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.infrastructure.ai.GeminiEmbeddingProvider
import com.leaderled.cotizacionesapp.infrastructure.ai.retrofit.GeminiEmbeddingApi
import com.leaderled.cotizacionesapp.infrastructure.pdf.CanvasQuotePdfGenerator
import com.leaderled.cotizacionesapp.infrastructure.persitence.*
import com.leaderled.cotizacionesapp.infrastructure.storage.LocalImageStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import com.leaderled.cotizacionesapp.BuildConfig
import com.leaderled.cotizacionesapp.application.events.config.EventBus
import com.leaderled.cotizacionesapp.application.events.config.LocalEventBus
import com.leaderled.cotizacionesapp.application.events.handlers.UpdateClientStatsHandler
import com.leaderled.cotizacionesapp.application.events.handlers.UpdateProductStatsHandler
import com.leaderled.cotizacionesapp.application.services.toSearchableText
import kotlinx.coroutines.launch

class AppContainer(private val activity: Activity) {

    // ──────────────────────────────────────────────
    // 1. INIT & CONFIG
    // ──────────────────────────────────────────────
    init {
        CouchbaseDatabaseProvider.initialize(activity.applicationContext)
    }

    private val ioScope = CoroutineScope(Dispatchers.IO)
    val appSettings = AppSettings(activity.applicationContext)
    private val geminiApiKey = BuildConfig.GEMINI_API_KEY

    // Event bus
    val eventBus: EventBus = LocalEventBus()


    // ──────────────────────────────────────────────
    // 2. EXTERNAL SERVICES (IA & PDF)
    // ──────────────────────────────────────────────
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val geminiApi = retrofit.create(GeminiEmbeddingApi::class.java)
    private val embeddingProvider = GeminiEmbeddingProvider(geminiApi, apiKey = geminiApiKey)
    private val pdfGenerator = CanvasQuotePdfGenerator(activity, appSettings)

    // ──────────────────────────────────────────────
    // 3. LOCAL STORAGE
    // ──────────────────────────────────────────────
    val imageStorage = LocalImageStorage(activity.applicationContext)

    // ──────────────────────────────────────────────
    // 4. DATABASE & REPOSITORIES
    // ──────────────────────────────────────────────
    private val collection = CouchbaseDatabaseProvider.defaultCollection()

    private val pendingVectorRepository = CouchbasePendingVectorRepository(collection)
    private val clientRepository = CouchbaseClientRepository(collection)
    private val productRepository = CouchbaseProductRepository(collection)
    private val quoteRepository = CouchbaseQuoteRepository(collection)

    // ──────────────────────────────────────────────
    // 5. USE CASES: CLIENTS
    // ──────────────────────────────────────────────
    val createClient = CreateClientUseCase(clientRepository)
    val resolveOrCreateClient = ResolveOrCreateClientUseCase(clientRepository)
    val listClients = ListClientsUseCase(clientRepository)
    val searchClients = SearchClientsUseCase(clientRepository)
    val getClientById: (String) -> Client? = { clientRepository.findById(it) }
    val updateClient: (Client) -> Unit = { clientRepository.save(it) }
    val deleteClient = DeleteClientUseCase(clientRepository, quoteRepository)

    // ──────────────────────────────────────────────
    // 6. USE CASES: PRODUCTS
    // ──────────────────────────────────────────────
    val resolveOrCreateProduct = ResolveOrCreateProductUseCase(
        productRepository, embeddingProvider, pendingVectorRepository, ioScope
    )
    val listProducts = ListProductsUseCase(productRepository)
    val searchProducts = SearchProductsUseCase(productRepository, embeddingProvider)
    val getProductById: (String) -> Product? = { productRepository.findById(it) }
    val updateProduct: (Product) -> Unit = { productRepository.save(it) }
    val deleteProduct = DeleteProductUseCase(productRepository, quoteRepository)

    // ──────────────────────────────────────────────
    // 7. USE CASES: QUOTES
    // ──────────────────────────────────────────────
    val createQuote = CreateQuoteUseCase(quoteRepository, resolveOrCreateProduct,eventBus)
    val generateQuotePdf = GenerateQuotePdfUseCase(pdfGenerator)
    val listQuotes: () -> List<Quote> = { quoteRepository.findAll() }
    val getQuoteById: (String) -> Quote? = { quoteRepository.findById(it) }
    val updateQuote: (Quote) -> Unit = { quoteRepository.save(it) }
    val deleteQuote = DeleteQuoteUseCase(quoteRepository)
    val getTopClients = GetTopClientsUseCase(quoteRepository)

    // ──────────────────────────────────────────────
    // 8. USE CASES: WORKERS / BACKGROUND
    // ──────────────────────────────────────────────
    val processPendingEmbeddings = ProcessPendingEmbeddingsUseCase(
        productRepository, pendingVectorRepository, embeddingProvider
    )

    // ──────────────────────────────────────────────
    // EMBEDDINGS:
    // ──────────────────────────────────────────────
    // Actualizamos la función que guarda citas para que vectorice
    fun saveQuoteAndVectorize(quote: Quote) { // TODO puede ser un servicio no?
        quoteRepository.save(quote)

        ioScope.launch {
            try {
                // 1. Generamos el texto de búsqueda
                val searchText = quote.toSearchableText()
                // 2. Pedimos el vector a Gemini
                val embedding = embeddingProvider.embed(searchText)
                if (embedding.isNotEmpty()) {
                    // 3. Guardamos el vector en la misma cotización
                    quoteRepository.save(quote.copy(embedding = embedding))
                }
            } catch (e: Exception) {
                // Si falla, la cotización ya está guardada, solo falta el vector
            }
        }
    }
    val searchQuotesSemantic = SearchQuotesSemanticUseCase(quoteRepository, embeddingProvider)

    // ──────────────────────────────────────────────
    // 9. UTILITY ACTIONS (For Settings Screen)
    // ──────────────────────────────────────────────
    fun clearDatabase() {
        CouchbaseDatabaseProvider.resetDatabase()
    }

    fun clearPdfs() {
        val folder = File(activity.getExternalFilesDir(null), "pdfs")
        if (folder.exists() && folder.isDirectory) {
            folder.listFiles()?.forEach { it.delete() }
        }
    }

    suspend fun syncPendingVectors() {
        processPendingEmbeddings.execute()
    }

    // hanlders del event bus
    private val clientStatsHandler = UpdateClientStatsHandler(clientRepository, quoteRepository)
    private val productStatsHandler = UpdateProductStatsHandler(productRepository)
    private val allHandlers = listOf(clientStatsHandler, productStatsHandler)

    init {
        ioScope.launch {
            eventBus.events().collect { event ->
                allHandlers.filter { it.canHandle(event) }.forEach { handler ->
                    try {
                        handler.handle(event)
                    } catch (e: Exception) {
                        // Si un handler falla, no debería romper a los demás
                        android.util.Log.e("EventBus", "Error handling event ${event.eventId}", e)
                    }
                }
            }
        }
    }
}