package com.leaderled.cotizacionesapp.infrastructure.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Generic "type and pick a suggestion" field, used for both client and product lookup. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AutocompleteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<T>,
    suggestionLabel: (T) -> String,
    onSuggestionSelected: (T) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = isExpanded && suggestions.isNotEmpty(),
        onExpandedChange = { isExpanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                isExpanded = true
            },
            placeholder = { Text(placeholder) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().menuAnchor(),
        )
        ExposedDropdownMenu(expanded = isExpanded && suggestions.isNotEmpty(), onDismissRequest = { isExpanded = false }) {
            suggestions.forEach { suggestion ->
                DropdownMenuItem(
                    text = { Text(suggestionLabel(suggestion)) },
                    onClick = {
                        onSuggestionSelected(suggestion)
                        isExpanded = false
                    },
                )
            }
        }
    }
}