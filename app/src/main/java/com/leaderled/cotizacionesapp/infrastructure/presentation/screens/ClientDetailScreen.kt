package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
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
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.ClientDetailViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.clients.ClientAvatarRing
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.clients.fidelityColor
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import com.leaderled.cotizacionesapp.domain.services.fidelity
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.quotes.QuotesList
import com.leaderled.cotizacionesapp.infrastructure.presentation.ui.PdfIntentLauncher
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailScreen(
    navController: NavHostController,
    viewModel: ClientDetailViewModel = hiltViewModel(),
) {

    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build())
    }

    // Refrescar al volver a la pantalla
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.loadData()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val client = viewModel.client

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Cliente") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (client == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // 1. Encabezado del Cliente (Avatar, Nombre, Stats)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val tier = client.fidelity()
                val approvalRate = if (client.totalQuotes > 0) {
                    client.approvedQuotes.toFloat() / client.totalQuotes.toFloat()
                } else 0f

                ClientAvatarRing(
                    photoUrl = client.photoUrl,
                    name = client.name,
                    tierColor = fidelityColor(tier.tier),
                    approvalRate = approvalRate,
                    size = 80.dp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    client.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                if (client.contactPerson.isNotBlank()) {
                    Text(
                        "Atención: ${client.contactPerson}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (client.phone.isNotBlank() || client.email.isNotBlank()) {
                    Text(
                        listOfNotNull(
                            client.phone.takeIf { it.isNotBlank() },
                            client.email.takeIf { it.isNotBlank() }
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(Modifier.padding(horizontal = 16.dp))

            // 2. Título de la sección de cotizaciones
            Text(
                "Cotizaciones (${viewModel.quotes.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
            )

            // 3. Lista de Cotizaciones
            QuotesList(
                quotes = viewModel.quotes,
                currencyFormat = currencyFormat,
                emptyMessage = "Este cliente aún no tiene cotizaciones.",
                onQuoteClick = { navController.navigate(Screen.QuoteDetail.createRoute(it.id)) },
                onPreview = { viewModel.preview(it) { file -> PdfIntentLauncher.preview(context, file) } },
                onShare = { viewModel.share(it) { file -> PdfIntentLauncher.share(context, file) } },
                onEdit = { navController.navigate(Screen.CreateQuote.createRoute(it.id)) },
                onDelete = { viewModel.deleteQuote(it.id) },
            )
        }
    }
}