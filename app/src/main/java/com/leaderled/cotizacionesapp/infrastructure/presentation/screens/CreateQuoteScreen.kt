package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import android.util.Log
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.domain.model.QuoteItem
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.domain.model.TaxSettings
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AddedItemsList
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AutocompleteTextField
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.SectionCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.ui.PdfIntentLauncher
import kotlinx.coroutines.launch
import java.io.File
import java.text.NumberFormat
import java.util.Locale

private const val TAG = "CreateQuoteScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateQuoteScreen(navController: NavHostController, quoteId: String? = null) {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val isEditing = quoteId != null
    //corutina
    val coroutineScope = rememberCoroutineScope()


    // Cargar cotización existente si estamos editando
    val existingQuote = remember(quoteId) { quoteId?.let { container.getQuoteById(it) } }

    // Client state
    var clientName by remember { mutableStateOf(existingQuote?.client?.name ?: "") }
    var clientNit by remember { mutableStateOf(existingQuote?.client?.taxId ?: "") }
    var clientAddress by remember { mutableStateOf(existingQuote?.client?.address ?: "") }
    var clientSuggestions by remember { mutableStateOf<List<Client>>(emptyList()) }

    // Product state
    var itemDescription by remember { mutableStateOf("") }
    var itemBrand by remember { mutableStateOf("") }
    var itemQuantity by remember { mutableStateOf("1") }
    var itemPrice by remember { mutableStateOf("") }
    var productSuggestions by remember { mutableStateOf<List<Product>>(emptyList()) }

    val items =
        remember { mutableStateListOf<QuoteItem>().apply { existingQuote?.items?.let { addAll(it) } } }

    // Tax state
    var discountApplies by remember {
        mutableStateOf(
            existingQuote?.taxSettings?.discountApplies ?: false
        )
    }
    var discountValue by remember {
        mutableStateOf(
            (existingQuote?.taxSettings?.discountValue ?: 0.0).toString()
        )
    }
    var ivaApplies by remember { mutableStateOf(existingQuote?.taxSettings?.ivaApplies ?: true) }
    var ivaPercentage by remember {
        mutableStateOf(
            (existingQuote?.taxSettings?.ivaPercentage ?: 19.0).toString()
        )
    }
    var withholdingApplies by remember {
        mutableStateOf(
            existingQuote?.taxSettings?.withholdingApplies ?: false
        )
    }
    var withholdingPercentage by remember {
        mutableStateOf(
            (existingQuote?.taxSettings?.withholdingPercentage ?: 2.5).toString()
        )
    }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) } // Para mensaje de borrador guardado
    var generatedPdfFile by remember { mutableStateOf<File?>(null) }

    val locale = remember { Locale.Builder().setLanguage("es").setRegion("CO").build() }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(locale) }

    // Calculations
    val subtotal = items.sumOf { it.lineTotal }
    val discountAmt =
        if (discountApplies) subtotal * ((discountValue.toDoubleOrNull() ?: 0.0) / 100.0) else 0.0
    val baseForTaxes = subtotal - discountAmt
    val ivaAmt =
        if (ivaApplies) baseForTaxes * ((ivaPercentage.toDoubleOrNull() ?: 0.0) / 100.0) else 0.0
    val withholdingAmt =
        if (withholdingApplies) baseForTaxes * ((withholdingPercentage.toDoubleOrNull()
            ?: 0.0) / 100.0) else 0.0
    val grandTotal = baseForTaxes + ivaAmt - withholdingAmt

    fun submitQuote(status: QuoteStatus) {
        if (clientName.isBlank()) {
            errorMessage = "Ingresa el nombre del cliente"
            return
        }
        if (status == QuoteStatus.FINAL && items.isEmpty()) {
            errorMessage = "Agrega al menos un producto"
            return
        }
        isSaving = true
        errorMessage = null
        statusMessage = null

        try {
            val client = container.resolveOrCreateClient(clientName, clientNit, clientAddress)
            val taxSettings = TaxSettings(
                discountApplies = discountApplies,
                discountValue = discountValue.toDoubleOrNull() ?: 0.0,
                ivaApplies = ivaApplies,
                ivaPercentage = ivaPercentage.toDoubleOrNull() ?: 19.0,
                withholdingApplies = withholdingApplies,
                withholdingPercentage = withholdingPercentage.toDoubleOrNull() ?: 2.5
            )

            if (isEditing && existingQuote != null) {
                // MODO EDICIÓN: Actualizar la cotización existente
                val updatedQuote = existingQuote.copy(
                    client = client,
                    items = items.toList(),
                    status = status,
                    taxSettings = taxSettings
                )
                container.updateQuote(updatedQuote)

                if (status == QuoteStatus.DRAFT) {
                    isSaving = false
                    statusMessage = "Borrador actualizado correctamente"
                    return
                }

                // Si es FINAL, generamos PDF
                container.generateQuotePdf(updatedQuote) { file ->
                    isSaving = false
                    generatedPdfFile = file
                }
            } else {
                // MODO CREACIÓN: Crear nueva cotización
                coroutineScope.launch {
                    val quote = container.createQuote(client, items.toList(), status, taxSettings)
                    if (status == QuoteStatus.DRAFT) {
                        isSaving = false
                        statusMessage = "Borrador guardado correctamente"
                    }

                    container.generateQuotePdf(quote) { file ->
                        isSaving = false
                        generatedPdfFile = file
                    }
                }


            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save quote", e)
            isSaving = false
            errorMessage = "No se pudo guardar la cotización: ${e.message}"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar cotización" else "Nueva cotización") },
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
                    // Desglose de totales
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Subtotal:", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                currencyFormat.format(subtotal),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (discountApplies) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text(
                                    "Descuento (${discountValue}%):",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    "- ${currencyFormat.format(discountAmt)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        if (ivaApplies) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text(
                                    "IVA (${ivaPercentage}%):",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    currencyFormat.format(ivaAmt),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        if (withholdingApplies) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text(
                                    "Rte Fuente (${withholdingPercentage}%):",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    "- ${currencyFormat.format(withholdingAmt)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text(
                                "Total:",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                currencyFormat.format(grandTotal),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    if (generatedPdfFile == null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                enabled = !isSaving,
                                onClick = { submitQuote(QuoteStatus.DRAFT) },
                                modifier = Modifier.weight(1f),
                            ) { Text(if (isEditing) "Actualizar borrador" else "Borrador") }

                            Button(
                                enabled = !isSaving,
                                onClick = { submitQuote(QuoteStatus.FINAL) },
                                modifier = Modifier.weight(1f),
                            ) { Text(if (isSaving) "Generando..." else "Generar") }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    PdfIntentLauncher.preview(
                                        context,
                                        generatedPdfFile!!
                                    )
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    Icons.Default.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Ver PDF")
                            }
                            Button(
                                onClick = { PdfIntentLauncher.share(context, generatedPdfFile!!) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Compartir")
                            }
                        }
                        TextButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Volver a cotizaciones")
                        }
                    }

                    // Mensajes de estado
                    statusMessage?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    errorMessage?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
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
            // El resto de la UI (Secciones) permanece exactamente igual...
            SectionCard(title = "Cliente") {
                AutocompleteTextField(
                    value = clientName,
                    onValueChange = { text ->
                        clientName = text
                        clientSuggestions =
                            if (text.length >= 2) container.searchClients(text) else emptyList()
                    },
                    suggestions = clientSuggestions,
                    suggestionLabel = { it.name },
                    onSuggestionSelected = { selected ->
                        clientName = selected.name
                        clientNit = selected.taxId
                        clientAddress = selected.address
                        clientSuggestions = emptyList()
                    },
                    placeholder = "Nombre del cliente *",
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = clientNit,
                        onValueChange = { clientNit = it },
                        placeholder = { Text("NIT / CC") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = clientAddress,
                        onValueChange = { clientAddress = it },
                        placeholder = { Text("Dirección") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.5f)
                    )
                }
            }

            SectionCard(title = "Agregar producto") {
                AutocompleteTextField(
                    value = itemDescription,
                    onValueChange = { text ->
                        itemDescription = text
                        if (text.length >= 2) {
                            coroutineScope.launch {
                                productSuggestions = container.searchProducts(text)
                            }
                        } else {
                            productSuggestions = emptyList()
                        }
                    },
                    suggestions = productSuggestions,
                    suggestionLabel = { "${it.description} ${if (it.brand.isNotBlank()) "- ${it.brand}" else ""}" },
                    onSuggestionSelected = { selected ->
                        itemDescription = selected.description
                        itemBrand = selected.brand
                        productSuggestions = emptyList()
                    },
                    placeholder = "Descripción del producto *",
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = itemBrand,
                    onValueChange = { itemBrand = it },
                    placeholder = { Text("Marca (opcional)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = itemQuantity,
                        onValueChange = { itemQuantity = it },
                        placeholder = { Text("Cant.") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = itemPrice,
                        onValueChange = { itemPrice = it },
                        placeholder = { Text("Valor unitario") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.5f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val quantity = itemQuantity.toIntOrNull() ?: 1
                        val price = itemPrice.toDoubleOrNull() ?: 0.0
                        if (itemDescription.isNotBlank() && price > 0) {
                            items.add(QuoteItem(itemDescription, itemBrand, quantity, price))
                            container.resolveOrCreateProduct(itemDescription, itemBrand)
                            itemDescription = ""
                            itemBrand = ""
                            itemQuantity = "1"
                            itemPrice = ""
                        } else {
                            errorMessage = "Ingresa descripción y valor unitario"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Agregar producto") }
            }

            SectionCard(title = "Impuestos y Descuentos") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Descuento", modifier = Modifier.weight(1f))
                    Switch(checked = discountApplies, onCheckedChange = { discountApplies = it })
                }
                if (discountApplies) {
                    OutlinedTextField(
                        value = discountValue,
                        onValueChange = { discountValue = it },
                        placeholder = { Text("% Descuento") },
                        suffix = { Text("%") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("IVA", modifier = Modifier.weight(1f))
                    Switch(checked = ivaApplies, onCheckedChange = { ivaApplies = it })
                }
                if (ivaApplies) {
                    OutlinedTextField(
                        value = ivaPercentage,
                        onValueChange = { ivaPercentage = it },
                        placeholder = { Text("% IVA") },
                        suffix = { Text("%") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rte Fuente", modifier = Modifier.weight(1f))
                    Switch(
                        checked = withholdingApplies,
                        onCheckedChange = { withholdingApplies = it })
                }
                if (withholdingApplies) {
                    OutlinedTextField(
                        value = withholdingPercentage,
                        onValueChange = { withholdingPercentage = it },
                        placeholder = { Text("% Retención") },
                        suffix = { Text("%") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }

            if (items.isNotEmpty()) {
                SectionCard(title = "Productos agregados (${items.size})") {
                    AddedItemsList(items = items, onRemove = { index -> items.removeAt(index) })
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}