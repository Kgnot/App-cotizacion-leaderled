package com.leaderled.cotizacionesapp.infrastructure.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.infrastructure.presentation.AppContainer
import java.io.File

@Composable
fun QuoteScreen(container: AppContainer) {
    val context = LocalContext.current

    var clientName by remember { mutableStateOf("") }
    var itemDescription by remember { mutableStateOf("") }
    var itemQuantity by remember { mutableStateOf("1") }
    var itemPrice by remember { mutableStateOf("") }
    val items = remember { mutableStateListOf<QuoteItem>() }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var generatedPdf by remember { mutableStateOf<File?>(null) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Nueva cotización", style = MaterialTheme.typography.headlineSmall)

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text("Nombre del cliente") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))
            Text("Agregar producto", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = itemDescription,
                onValueChange = { itemDescription = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )
            Row {
                OutlinedTextField(
                    value = itemQuantity,
                    onValueChange = { itemQuantity = it },
                    label = { Text("Cantidad") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = itemPrice,
                    onValueChange = { itemPrice = it },
                    label = { Text("Valor unitario") },
                    modifier = Modifier.weight(1f)
                )
            }
            Button(onClick = {
                val quantity = itemQuantity.toIntOrNull() ?: 1
                val price = itemPrice.toDoubleOrNull() ?: 0.0
                if (itemDescription.isNotBlank() && price > 0) {
                    items.add(QuoteItem(itemDescription, quantity = quantity, unitPrice = price))
                    itemDescription = ""
                    itemQuantity = "1"
                    itemPrice = ""
                }
            }) { Text("Agregar producto") }

            Spacer(Modifier.height(16.dp))
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(items) { item ->
                    Text("${item.description} x${item.quantity} = ${item.lineTotal}")
                }
            }

            Button(
                onClick = {
                    if (clientName.isBlank() || items.isEmpty()) {
                        statusMessage = "Falta el cliente o los productos"
                        return@Button
                    }
                    val client = container.createClient(clientName)
                    val quote = container.createQuote(
                        client = client,
                        items = items.toList(),
                        status = QuoteStatus.FINAL
                    )

                    container.generateQuotePdf(quote) { file ->
                        generatedPdf = file
                        statusMessage = "PDF generado correctamente"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Generar cotización") }

            statusMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it)
            }

            generatedPdf?.let { file ->
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { PdfIntentLauncher.preview(context, file) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Previsualizar") }

                    Button(
                        onClick = { PdfIntentLauncher.share(context, file) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Compartir") }
                }
            }
        }
    }
}