package com.leaderled.cotizacionesapp.infrastructure.presentation.components.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class MoreSheetItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
)

// Aquí van las secciones nuevas a futuro (ventas efectuadas, comparativas, etc.)
// sin necesidad de rediseñar el bottom bar cada vez que se agrega una.
val defaultMoreSheetItems = listOf(
    MoreSheetItem("sales", "Ventas efectuadas", Icons.Default.PointOfSale),
    MoreSheetItem("stats", "Estadísticas comparativas", Icons.Default.BarChart),
    MoreSheetItem("settings", "Configuración avanzada", Icons.Default.Settings),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreSheet(
    items: List<MoreSheetItem>,
    onItemClick: (MoreSheetItem) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            items.forEach { item ->
                ListItem(
                    headlineContent = { Text(item.label) },
                    leadingContent = { Icon(item.icon, contentDescription = null) },
                    modifier = Modifier.clickable { onItemClick(item) },
                )
            }
        }
    }
}