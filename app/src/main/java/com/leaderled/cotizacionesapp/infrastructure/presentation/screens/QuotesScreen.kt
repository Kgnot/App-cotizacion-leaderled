package com.leaderled.cotizacionesapp.infrastructure.presentation.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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

    // Reloads every time this screen comes back to the foreground (e.g.
    // returning from CreateQuoteScreen via popBackStack), not just once.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                allQuotes = container.listQuotes()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val filteredQuotes = when (selectedFilter) {
        QuoteFilter.ALL -> allQuotes
        QuoteFilter.CREATED -> allQuotes.filter { it.status == com.leaderled.cotizacionesapp.domain.model.QuoteStatus.FINAL }
        QuoteFilter.DRAFT -> allQuotes.filter { it.status == com.leaderled.cotizacionesapp.domain.model.QuoteStatus.DRAFT }
    }

    Scaffold(
        topBar = {
            ScreenTopBar(
                title = "Cotizaciones",
                onAddClick = { navController.navigate(Screen.CreateQuote.route) },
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
                if (filteredQuotes.isEmpty()) {
                    Text(
                        if (selectedFilter == QuoteFilter.DRAFT) "Aún no hay borradores guardados."
                        else "Aún no hay cotizaciones generadas.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 72.dp),
                    ) {
                        items(filteredQuotes, key = { it.id }) { quote ->
                            QuoteCard(
                                quote = quote,
                                isSelected = quote.id == selectedQuoteId,
                                onPreview = {
                                    selectedQuoteId = quote.id
                                    container.generateQuotePdf(quote) { file ->
                                        PdfIntentLauncher.preview(
                                            context,
                                            file
                                        )
                                    }
                                },
                                onShare = {
                                    container.generateQuotePdf(quote) { file ->
                                        PdfIntentLauncher.share(
                                            context,
                                            file
                                        )
                                    }
                                },
                            )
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