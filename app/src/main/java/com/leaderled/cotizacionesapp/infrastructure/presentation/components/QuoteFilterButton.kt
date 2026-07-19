package com.leaderled.cotizacionesapp.infrastructure.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

enum class QuoteFilter(val label: String) {
    ALL("Todas"),
    CREATED("Creadas"),
    DRAFT("Plantilla o draft"),
}

@Composable
fun QuoteFilterButton(
    selected: QuoteFilter,
    onSelect: (QuoteFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isMenuOpen by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        ExtendedFloatingActionButton(
            onClick = { isMenuOpen = true },
            icon = { Icon(Icons.Default.FilterList, contentDescription = "Filtrar cotizaciones") },
            text = { Text(selected.label) },
        )
        DropdownMenu(expanded = isMenuOpen, onDismissRequest = { isMenuOpen = false }) {
            QuoteFilter.entries.forEach { filter ->
                DropdownMenuItem(
                    text = { Text(filter.label) },
                    onClick = {
                        onSelect(filter)
                        isMenuOpen = false
                    },
                )
            }
        }
    }
}