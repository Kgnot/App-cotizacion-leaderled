package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.CreateReceivableViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReceivableScreen(
    navController: NavHostController,
    viewModel: CreateReceivableViewModel = hiltViewModel(),
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build()) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = viewModel.dueDate)
    var showDatePicker by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = {
                datePickerState.selectedDateMillis?.let { viewModel.onDueDateSelected(it) }
                showDatePicker = false
            }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = datePickerState) }
    }

    if (showPaymentDialog) {
        var paymentText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            title = { Text("Registrar Abono") },
            text = {
                OutlinedTextField(
                    value = paymentText,
                    onValueChange = { paymentText = it },
                    label = { Text("Monto del abono") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            },
            confirmButton = { TextButton(onClick = {
                viewModel.registerPayment(paymentText.toDoubleOrNull() ?: 0.0)
                paymentText = ""
                showPaymentDialog = false
            }) { Text("Registrar") } },
            dismissButton = { TextButton(onClick = { showPaymentDialog = false }) { Text("Cancelar") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Detalle Cuenta" else "Nueva Cuenta") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Datos del cliente y fecha
            OutlinedTextField(value = viewModel.clientName, onValueChange = { viewModel.clientName = it }, label = { Text("Cliente *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = viewModel.formattedDueDate,
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha de vencimiento") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = { TextButton(onClick = { showDatePicker = true }) { Text("Cambiar") } }
            )

            HorizontalDivider()

            // Items
            Text("Productos/Servicios", style = MaterialTheme.typography.titleMedium)
            viewModel.items.forEachIndexed { index, item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = item.description, onValueChange = { viewModel.onItemChange(index, it, item.amount) }, label = { Text("Descripción") }, modifier = Modifier.weight(2f))
                    OutlinedTextField(value = if (item.amount == 0.0) "" else item.amount.toString(), onValueChange = { viewModel.onItemChange(index, item.description, it.toDoubleOrNull() ?: 0.0) }, label = { Text("Monto") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
            }
            Button(onClick = viewModel::addItem, modifier = Modifier.fillMaxWidth()) { Text("Agregar item") }

            HorizontalDivider()

            // Totales y Abonos
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total:", style = MaterialTheme.typography.titleMedium)
                Text(currencyFormat.format(viewModel.totalAmount), style = MaterialTheme.typography.titleMedium)
            }

            if (viewModel.isEditing) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Abonado:", color = MaterialTheme.colorScheme.primary)
                    Text(currencyFormat.format(viewModel.amountPaid), color = MaterialTheme.colorScheme.primary)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Pendiente:", color = MaterialTheme.colorScheme.error)
                    Text(currencyFormat.format(viewModel.pendingAmount), color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(8.dp))
                if (!viewModel.isFullyPaid) {
                    OutlinedButton(onClick = { showPaymentDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Registrar Abono")
                    }
                } else {
                    Text("✅ CUENTA SALDADA", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }

            Button(onClick = { if (viewModel.save()) navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
                Text(if (viewModel.isEditing) "Actualizar" else "Crear Cuenta")
            }
        }
    }
}