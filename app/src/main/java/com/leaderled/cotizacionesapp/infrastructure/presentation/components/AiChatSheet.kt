package com.leaderled.cotizacionesapp.infrastructure.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Lightweight quote metadata shown in AI search results — never the full PDF. */
data class QuoteSearchResult(
    val number: String,
    val clientName: String,
    val dateLabel: String,
    val totalLabel: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiChatSheet(onDismiss: () -> Unit) {
    val container = LocalAppContainer.current
    val coroutineScope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val results = remember { mutableStateListOf<QuoteSearchResult>() }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(16.dp).fillMaxWidth()) {
            Text("Buscar en cotizaciones", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Ej: drivers en junio") },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading,
                    singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (query.isNotBlank()) {
                            coroutineScope.launch {
                                isLoading = true
                                results.clear()
                                val foundQuotes = container.searchQuotesSemantic(query)
                                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("es", "CO"))
                                val currencyFormat = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build())

                                results.addAll(foundQuotes.map { q ->
                                    QuoteSearchResult(
                                        number = q.number,
                                        clientName = q.client.name,
                                        dateLabel = dateFormat.format(Date(q.issuedAt)),
                                        totalLabel = currencyFormat.format(q.items.sumOf { it.lineTotal })
                                    )
                                })
                                isLoading = false
                            }
                        }
                    },
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Buscar")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (results.isEmpty() && !isLoading) {
                Text(
                    "Escribe una búsqueda para ver cotizaciones relacionadas.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(results) { result ->
                        ListItem(
                            headlineContent = { Text("N° ${result.number} · ${result.clientName}") },
                            supportingContent = { Text("${result.dateLabel} · ${result.totalLabel}") },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}