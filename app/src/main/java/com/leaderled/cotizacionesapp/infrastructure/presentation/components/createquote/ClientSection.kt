package com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.CreateQuoteViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AutocompleteTextField
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.SectionCard

@Composable
fun ClientSection(vm: CreateQuoteViewModel) {
    SectionCard(title = "Cliente") {
        AutocompleteTextField(
            value = vm.form.clientName,
            onValueChange = vm::onClientNameChange,
            suggestions = vm.clientSuggestions,
            suggestionLabel = { it.name },
            onSuggestionSelected = vm::onClientSuggestionSelected,
            placeholder = "Nombre del cliente *",
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = vm.form.clientNit,
                onValueChange = { vm.form.clientNit = it },
                placeholder = { Text("NIT / CC") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            OutlinedTextField(
                value = vm.form.clientAddress,
                onValueChange = { vm.form.clientAddress = it },
                placeholder = { Text("Dirección") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1.5f),
            )
        }
    }
}