package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.QuoteCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.QuoteFilter
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.QuoteFilterButton
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import com.leaderled.cotizacionesapp.infrastructure.presentation.ui.PdfIntentLauncher

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotesScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var allQuotes by remember { mutableStateOf<List<Quote>>(emptyList()) }
    var selectedFilter by remember { mutableStateOf(QuoteFilter.ALL) }
    var selectedQuoteId by remember { mutableStateOf<String?>(null) }

    // Estado para búsqueda
    var searchQuery by remember { mutableStateOf("") }

    // Refrescar lista al volver a la pantalla
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                allQuotes = container.listQuotes()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Filtrado combinado (Por estado y por búsqueda de cliente)
    val filteredQuotes = allQuotes
        .filter { quote ->
            when (selectedFilter) {
                QuoteFilter.ALL -> true
                QuoteFilter.CREATED -> quote.status == com.leaderled.cotizacionesapp.domain.model.QuoteStatus.FINAL
                QuoteFilter.DRAFT -> quote.status == com.leaderled.cotizacionesapp.domain.model.QuoteStatus.DRAFT
            }
        }
        .filter { quote ->
            if (searchQuery.isBlank()) true
            else {
                // Búsqueda local: Coincide con el nombre del cliente O con algún producto
                val matchClient = quote.client.name.contains(searchQuery, ignoreCase = true)
                val matchProduct = quote.items.any {
                    it.description.contains(searchQuery, ignoreCase = true) ||
                            it.brand.contains(searchQuery, ignoreCase = true)
                }
                matchClient || matchProduct
            }
        }

    Scaffold(
        topBar = {
            ScreenTopBar(
                title = "Cotizaciones",
                onAddClick = { navController.navigate(Screen.CreateQuote.createRoute()) },
                addContentDescription = "Nueva cotización",
            )
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Column(
                Modifier
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                // Barra de búsqueda
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar por cliente...") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(16.dp))

                if (filteredQuotes.isEmpty()) {
                    Text(
                        if (searchQuery.isNotBlank()) "Sin resultados para '$searchQuery'"
                        else if (selectedFilter == QuoteFilter.DRAFT) "Aún no hay borradores guardados."
                        else "Aún no hay cotizaciones generadas.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 72.dp),
                    ) {
                        items(filteredQuotes, key = { it.id }) { quote ->
                            // Tarjeta con botones de acción
                            Box {
                                QuoteCard(
                                    quote = quote,
                                    isSelected = quote.id == selectedQuoteId,
                                    onPreview = {
                                        selectedQuoteId = quote.id
                                        container.generateQuotePdf(quote) { file ->
                                            PdfIntentLauncher.preview(context, file)
                                        }
                                    },
                                    onShare = {
                                        container.generateQuotePdf(quote) { file ->
                                            PdfIntentLauncher.share(context, file)
                                        }
                                    },
                                )

                                // Botones de Editar y Eliminar flotando arriba a la derecha
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = { navController.navigate(Screen.CreateQuote.createRoute(quote.id)) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            container.deleteQuote(quote.id)
                                            allQuotes = container.listQuotes() // Refrescar
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            QuoteFilterButton(
                selected = selectedFilter,
                onSelect = { selectedFilter = it },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
            )
        }
    }
}