package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.QuotesViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.quotes.QuoteFilterChips
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.quotes.QuoteListCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import com.leaderled.cotizacionesapp.infrastructure.presentation.ui.PdfIntentLauncher
import java.text.NumberFormat
import java.util.Locale

@Composable
fun QuotesScreen(
    navController: NavHostController,
    viewModel: QuotesViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currencyFormat = androidx.compose.runtime.remember {
        NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build())
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (viewModel.showStatusDialog && viewModel.selectedQuote != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDialog() },
            title = { Text("Actualizar Estado") },
            text = { Text("¿Qué deseas hacer con la cotización N° ${viewModel.selectedQuote!!.number}?") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.changeStatus(QuoteStatus.APPROVED) }
                ) {
                    Text("Aprobar", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.changeStatus(QuoteStatus.CANCELLED) }
                ) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.error)
                }
            }
        )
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
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
        ) {
            // Resumen rápido: cuenta y valor total cotizado, reemplaza el vacío
            // que había entre el top bar y el buscador.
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
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(viewModel.filteredQuotes, key = { it.id }) { quote ->
                        QuoteListCard(
                            quote = quote,
                            totalFormatted = currencyFormat.format(quote.total),
                            relativeDate = quote.issuedAt.toString(),
                            onClick = { viewModel.onQuoteSelected(quote) },
                            onPreview = {
                                viewModel.preview(quote) { file -> PdfIntentLauncher.preview(context, file) }
                            },
                            onShare = {
                                viewModel.share(quote) { file -> PdfIntentLauncher.share(context, file) }
                            },
                            onEdit = { navController.navigate(Screen.CreateQuote.createRoute(quote.id)) },
                            onDelete = { viewModel.deleteQuote(quote.id) },
                        )
                    }
                }
            }
        }
    }
}