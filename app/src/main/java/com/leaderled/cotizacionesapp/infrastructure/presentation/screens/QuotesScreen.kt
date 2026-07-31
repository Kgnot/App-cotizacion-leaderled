package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.QuotesViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.quotes.QuoteFilterChips
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.quotes.QuotesList
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import com.leaderled.cotizacionesapp.infrastructure.presentation.ui.PdfIntentLauncher
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun QuotesScreen(
    navController: NavHostController,
    viewModel: QuotesViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build())
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            ScreenTopBar(
                title = "Cotizaciones",
                onAddClick = { navController.navigate(Screen.CreateQuote.createRoute()) },
                addContentDescription = "Nueva cotización",
            )
        },
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                Column(
                    Modifier
                        .padding(16.dp)
                        .fillMaxSize(),
                ) {
                    Text(
                        text = "${viewModel.filteredQuotes.size} en total · " +
                                currencyFormat.format(viewModel.filteredQuotes.sumOf { it.total }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = viewModel.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        placeholder = { Text("Buscar por cliente...") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )

                    Spacer(Modifier.height(12.dp))

                    QuoteFilterChips(
                        selected = viewModel.selectedFilter,
                        onSelect = viewModel::onFilterChange,
                    )

                    Spacer(Modifier.height(16.dp))

                    if (viewModel.filteredQuotes.isEmpty()) {
                        Text(
                            text = if (viewModel.searchQuery.isNotBlank()) {
                                "Sin resultados para '${viewModel.searchQuery}'"
                            } else {
                                "Aún no hay cotizaciones generadas."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        QuotesList(
                            quotes = viewModel.filteredQuotes,
                            currencyFormat = currencyFormat,
                            contentPadding = PaddingValues(bottom = 24.dp),
                            onQuoteClick = { navController.navigate(Screen.QuoteDetail.createRoute(it.id)) },
                            onPreview = { quote ->
                                scope.launch {
                                    val file = viewModel.preview(quote)
                                    PdfIntentLauncher.preview(context, file)
                                }
                            },
                            onShare = { quote ->
                                scope.launch {
                                    val file = viewModel.share(quote)
                                    PdfIntentLauncher.share(context, file)
                                }
                            },
                            onEdit = { navController.navigate(Screen.CreateQuote.createRoute(it.id)) },
                            onDelete = { viewModel.deleteQuote(it.id) },
                        )
                    }
                }
            }
        }
    }
}