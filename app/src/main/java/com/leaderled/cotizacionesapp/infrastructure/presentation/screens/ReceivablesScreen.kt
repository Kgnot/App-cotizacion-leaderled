package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.Receivable
import com.leaderled.cotizacionesapp.domain.model.ReceivableStatus
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.ReceivablesViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceivablesScreen(
    navController: NavHostController,
    viewModel: ReceivablesViewModel = hiltViewModel(),
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build()) }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cuentas por Cobrar") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.CreateReceivable.route) }) {
                        Icon(Icons.Default.Add, contentDescription = "Nueva cuenta")
                    }
                }
            )
        }
    ) { padding ->
        if (viewModel.receivables.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay cuentas registradas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(1), // Lista de 1 columna para mejor lectura de montos
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.receivables, key = { it.id }) { receivable ->
                    ReceivableCard(
                        receivable = receivable,
                        currencyFormat = currencyFormat,
                        dateFormat = dateFormat,
                        onClick = { navController.navigate(Screen.CreateReceivable.createRoute(receivable.id)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceivableCard(
    receivable: Receivable,
    currencyFormat: NumberFormat,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit
) {
    val status = receivable.status

    val containerColor = when (status) {
        ReceivableStatus.PAID -> MaterialTheme.colorScheme.surface
        ReceivableStatus.SAFE -> MaterialTheme.colorScheme.surface
        ReceivableStatus.WARNING -> WarningYellowSoft
        ReceivableStatus.OVERDUE -> OverdueRedSoft
    }

    val borderColor = when (status) {
        ReceivableStatus.PAID -> MaterialTheme.colorScheme.outlineVariant
        ReceivableStatus.SAFE -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        ReceivableStatus.WARNING -> WarningYellow
        ReceivableStatus.OVERDUE -> OverdueRed
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(receivable.clientName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                if (status == ReceivableStatus.PAID) {
                    Text("PAGADA", color = SuccessGreen, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                } else {
                    val daysText = if (status == ReceivableStatus.OVERDUE) "Vencida hace ${-receivable.daysUntilDue}d" else "Vence en ${receivable.daysUntilDue}d"
                    val daysColor = if (status == ReceivableStatus.OVERDUE) OverdueRed else WarningYellow
                    Text(daysText, color = daysColor, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(Modifier.height(4.dp))
            Text("Vence: ${dateFormat.format(receivable.dueDate)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Total:", style = MaterialTheme.typography.bodyMedium)
                Text(currencyFormat.format(receivable.totalAmount), fontWeight = FontWeight.Bold)
            }

            if (!receivable.isFullyPaid && receivable.amountPaid > 0) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Pendiente:", style = MaterialTheme.typography.bodyMedium, color = OverdueRed)
                    Text(currencyFormat.format(receivable.pendingAmount), fontWeight = FontWeight.Bold, color = OverdueRed)
                }
            }
        }
    }
}