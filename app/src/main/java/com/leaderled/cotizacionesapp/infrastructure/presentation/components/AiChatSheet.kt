package com.leaderled.cotizacionesapp.infrastructure.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.AiChatViewModel

data class QuoteSearchResult(
    val number: String,
    val clientName: String,
    val dateLabel: String,
    val totalLabel: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiChatSheet(
    onDismiss: () -> Unit,
    viewModel: AiChatViewModel = hiltViewModel()
) {
    var query by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()
    val results by viewModel.results.collectAsState()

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
                    onClick = { viewModel.searchQuotesSemantic(query) },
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