package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.QuoteDetailViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteDetailScreen(
    navController: NavHostController,
    viewModel: QuoteDetailViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currencyFormat = NumberFormat.getCurrencyInstance(
        Locale.Builder()
            .setLanguage("es")
            .setRegion("CO")
            .build()
    )

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadQuote()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val quote = viewModel.quote

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Cotización ${quote?.number ?: ""}")
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },

        bottomBar = {
            quote?.let { currentQuote ->

                Surface(
                    tonalElevation = 3.dp,
                    shadowElevation = 8.dp
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        if (currentQuote.status != QuoteStatus.APPROVED) {
                            Button(
                                onClick = {
                                    viewModel.updateStatus(QuoteStatus.APPROVED)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Aceptar cotización")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            if (currentQuote.status != QuoteStatus.CANCELLED) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.updateStatus(QuoteStatus.CANCELLED)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text("Rechazar")
                                }
                            }

                            if (currentQuote.status != QuoteStatus.FINAL) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.updateStatus(QuoteStatus.FINAL)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Marcar generada")
                                }
                            }
                        }

                        if (currentQuote.status == QuoteStatus.APPROVED) {
                            Button(
                                onClick = {
                                    navController.navigate(
                                        Screen.CreateReceivable.createRoute(
                                           quoteId =  currentQuote.id
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary
                                )
                            ) {
                                Text(
                                    "Generar cuenta por cobrar",
                                    color = MaterialTheme.colorScheme.onTertiary
                                )
                            }
                        }
                    }
                }
            }
        }

    ) { padding ->

        if (quote == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val statusColor = when (quote.status) {
            QuoteStatus.APPROVED -> MaterialTheme.colorScheme.primary
            QuoteStatus.CANCELLED -> MaterialTheme.colorScheme.error
            QuoteStatus.DRAFT -> MaterialTheme.colorScheme.tertiary
            QuoteStatus.FINAL -> MaterialTheme.colorScheme.onSurfaceVariant
        }

        val statusText = when (quote.status) {
            QuoteStatus.DRAFT -> "Borrador"
            QuoteStatus.APPROVED -> "Aprobada"
            QuoteStatus.CANCELLED -> "Cancelada"
            QuoteStatus.FINAL -> "Generada"
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            AssistChip(
                onClick = {},
                label = {
                    Text("Estado: $statusText")
                },
                colors = AssistChipDefaults.assistChipColors(
                    labelColor = statusColor
                )
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = "Cliente",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = quote.client.name,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    if (quote.client.taxId.isNotBlank()) {
                        Text("NIT/CC: ${quote.client.taxId}")
                    }

                    if (quote.client.phone.isNotBlank()) {
                        Text("Teléfono: ${quote.client.phone}")
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Detalle de la cotización",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = currencyFormat.format(quote.total),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    HorizontalDivider()

                    quote.items.forEach { item ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )

                                Text(
                                    text = "Cantidad: ${item.quantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = currencyFormat.format(item.lineTotal),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (item != quote.items.last()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}