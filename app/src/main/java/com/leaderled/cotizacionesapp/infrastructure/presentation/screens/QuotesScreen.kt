package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.QuotesViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.QuoteCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.QuoteFilterButton
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import com.leaderled.cotizacionesapp.infrastructure.presentation.ui.PdfIntentLauncher

@Composable
fun QuotesScreen(
    navController: NavHostController,
    viewModel: QuotesViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // logica del modal
    if (viewModel.showStatusDialog && viewModel.selectedQuote != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDialog() },
            title = { Text("Actualizar Estado") },
            text = { Text("¿Qué deseas hacer con la cotización N° ${viewModel.selectedQuote!!.number}?") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.changeQuoteStatus(QuoteStatus.APPROVED) }
                ) {
                    Text("Aprobar", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.changeQuoteStatus(QuoteStatus.CANCELLED) }
                ) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }
    //resto de la logica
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
                .fillMaxSize()) {
            Column(
                Modifier
                    .padding(16.dp)
                    .fillMaxSize()) {
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("Buscar por cliente...") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(16.dp))

                if (viewModel.filteredQuotes.isEmpty()) {
                    Text(
                        if (viewModel.searchQuery.isNotBlank()) "Sin resultados para '${viewModel.searchQuery}'"
                        else "Aún no hay cotizaciones generadas.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 72.dp),
                    ) {
                        items(viewModel.filteredQuotes, key = { it.id }) { quote ->

                            val statusColor = when (quote.status) {
                                QuoteStatus.APPROVED -> Color(0xFF4CAF50).copy(alpha = 0.1f) // Verde sutil (10% opacidad)
                                QuoteStatus.CANCELLED -> Color(0xFFF44336).copy(alpha = 0.1f) // Rojo sutil (10% opacidad)
                                else -> Color.Transparent // Transparente para DRAFT y FINAL
                            }
                            val statusBorderColor = when (quote.status) {
                                QuoteStatus.APPROVED -> Color(0xFF4CAF50).copy(alpha = 0.4f)
                                QuoteStatus.CANCELLED -> Color(0xFFF44336).copy(alpha = 0.4f)
                                else -> Color.Transparent
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(statusColor)
                                    .border(
                                        width = 1.dp,
                                        color = statusBorderColor,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { viewModel.onQuoteSelected(quote) }
                            ) {
                                QuoteCard(
                                    quote = quote,
                                    isSelected = quote.id == viewModel.selectedQuoteId,
                                    onPreview = {
                                        viewModel.preview(quote) { file ->
                                            PdfIntentLauncher.preview(
                                                context,
                                                file
                                            )
                                        }
                                    },
                                    onShare = {
                                        viewModel.share(quote) { file ->
                                            PdfIntentLauncher.share(
                                                context,
                                                file
                                            )
                                        }
                                    },
                                )

                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            navController.navigate(
                                                Screen.CreateQuote.createRoute(
                                                    quote.id
                                                )
                                            )
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Editar",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteQuote(quote.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            QuoteFilterButton(
                selected = viewModel.selectedFilter,
                onSelect = viewModel::onFilterChange,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
            )
        }
    }
}