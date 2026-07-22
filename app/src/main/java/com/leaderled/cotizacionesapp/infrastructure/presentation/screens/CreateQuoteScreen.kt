package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.CreateQuoteViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AddedItemsList
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AutocompleteTextField
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.SectionCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.ui.PdfIntentLauncher
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateQuoteScreen(
    navController: NavHostController,
    viewModel: CreateQuoteViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    val locale = Locale.Builder().setLanguage("es").setRegion("CO").build()
    val currencyFormat = NumberFormat.getCurrencyInstance(locale)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Editar cotización" else "Nueva cotización") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(Modifier.padding(20.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Subtotal:", style = MaterialTheme.typography.bodyMedium)
                            Text(currencyFormat.format(viewModel.subtotal), style = MaterialTheme.typography.bodyMedium)
                        }
                        if (viewModel.discountApplies) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Descuento (${viewModel.discountValue}%):", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                Text("- ${currencyFormat.format(viewModel.discountAmt)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        if (viewModel.ivaApplies) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("IVA (${viewModel.ivaPercentage}%):", style = MaterialTheme.typography.bodyMedium)
                                Text(currencyFormat.format(viewModel.ivaAmt), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (viewModel.withholdingApplies) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Rte Fuente (${viewModel.withholdingPercentage}%):", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                Text("- ${currencyFormat.format(viewModel.withholdingAmt)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Total:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(currencyFormat.format(viewModel.grandTotal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    if (viewModel.generatedPdfFile == null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                enabled = !viewModel.isSaving,
                                onClick = { viewModel.submitQuote(QuoteStatus.DRAFT) },
                                modifier = Modifier.weight(1f),
                            ) { Text(if (viewModel.isEditing) "Actualizar borrador" else "Borrador") }

                            Button(
                                enabled = !viewModel.isSaving,
                                onClick = { viewModel.submitQuote(QuoteStatus.FINAL) },
                                modifier = Modifier.weight(1f),
                            ) { Text(if (viewModel.isSaving) "Generando..." else "Generar") }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { PdfIntentLauncher.preview(context, viewModel.generatedPdfFile!!) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ver PDF")
                            }
                            Button(
                                onClick = { PdfIntentLauncher.share(context, viewModel.generatedPdfFile!!) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Compartir")
                            }
                        }
                        TextButton(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Volver a cotizaciones")
                        }
                    }

                    viewModel.statusMessage?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                    }
                    viewModel.errorMessage?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionCard(title = "Cliente") {
                AutocompleteTextField(
                    value = viewModel.clientName,
                    onValueChange = viewModel::onClientNameChange,
                    suggestions = viewModel.clientSuggestions,
                    suggestionLabel = { it.name },
                    onSuggestionSelected = viewModel::onClientSuggestionSelected,
                    placeholder = "Nombre del cliente *",
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = viewModel.clientNit,
                        onValueChange = { viewModel.clientNit = it },
                        placeholder = { Text("NIT / CC") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = viewModel.clientAddress,
                        onValueChange = { viewModel.clientAddress = it },
                        placeholder = { Text("Dirección") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.5f)
                    )
                }
            }

            SectionCard(title = "Agregar producto") {
                AutocompleteTextField(
                    value = viewModel.itemDescription,
                    onValueChange = viewModel::onItemDescriptionChange,
                    suggestions = viewModel.productSuggestions,
                    suggestionLabel = { "${it.description} ${if (it.brand.isNotBlank()) "- ${it.brand}" else ""}" },
                    onSuggestionSelected = viewModel::onProductSuggestionSelected,
                    placeholder = "Descripción del producto *",
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = viewModel.itemBrand,
                    onValueChange = { viewModel.itemBrand = it },
                    placeholder = { Text("Marca (opcional)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = viewModel.itemQuantity,
                        onValueChange = { viewModel.itemQuantity = it },
                        placeholder = { Text("Cant.") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = viewModel.itemPrice,
                        onValueChange = { viewModel.itemPrice = it },
                        placeholder = { Text("Valor unitario") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.5f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = viewModel::addItem, modifier = Modifier.fillMaxWidth()) {
                    Text("Agregar producto")
                }
            }

            SectionCard(title = "Impuestos y Descuentos") {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Descuento", modifier = Modifier.weight(1f))
                    Switch(checked = viewModel.discountApplies, onCheckedChange = { viewModel.discountApplies = it })
                }
                if (viewModel.discountApplies) {
                    OutlinedTextField(
                        value = viewModel.discountValue,
                        onValueChange = { viewModel.discountValue = it },
                        placeholder = { Text("% Descuento") },
                        suffix = { Text("%") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("IVA", modifier = Modifier.weight(1f))
                    Switch(checked = viewModel.ivaApplies, onCheckedChange = { viewModel.ivaApplies = it })
                }
                if (viewModel.ivaApplies) {
                    OutlinedTextField(
                        value = viewModel.ivaPercentage,
                        onValueChange = { viewModel.ivaPercentage = it },
                        placeholder = { Text("% IVA") },
                        suffix = { Text("%") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Rte Fuente", modifier = Modifier.weight(1f))
                    Switch(checked = viewModel.withholdingApplies, onCheckedChange = { viewModel.withholdingApplies = it })
                }
                if (viewModel.withholdingApplies) {
                    OutlinedTextField(
                        value = viewModel.withholdingPercentage,
                        onValueChange = { viewModel.withholdingPercentage = it },
                        placeholder = { Text("% Retención") },
                        suffix = { Text("%") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }

            SectionCard(title = "Condiciones comerciales (opcional)") {
                OutlinedTextField(
                    value = viewModel.paymentConditions,
                    onValueChange = { viewModel.paymentConditions = it },
                    placeholder = { Text("Condiciones de pago, ej: Crédito 30 días") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = viewModel.offerValidity,
                    onValueChange = { viewModel.offerValidity = it },
                    placeholder = { Text("Validez de la oferta, ej: 15 días") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = viewModel.deliveryTime,
                    onValueChange = { viewModel.deliveryTime = it },
                    placeholder = { Text("Tiempo de entrega, ej: Inmediata") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    "Si dejas un campo vacío, esa línea no aparece en el PDF.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (viewModel.items.isNotEmpty()) {
                SectionCard(title = "Productos agregados (${viewModel.items.size})") {
                    AddedItemsList(items = viewModel.items, onRemove = viewModel::removeItem)
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}