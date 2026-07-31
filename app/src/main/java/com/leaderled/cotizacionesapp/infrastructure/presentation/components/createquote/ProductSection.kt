package com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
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
fun ProductSection(vm: CreateQuoteViewModel) {
    SectionCard(title = "Agregar producto") {
        AutocompleteTextField(
            value = vm.form.itemDescription,
            onValueChange = vm::onItemDescriptionChange,
            suggestions = vm.productSuggestions,
            suggestionLabel = {
                "${it.description} ${if (it.brand.isNotBlank()) "- ${it.brand}" else ""}"
            },
            onSuggestionSelected = vm::onProductSuggestionSelected,
            placeholder = "Descripción del producto *",
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = vm.form.itemBrand,
            onValueChange = { vm.form.itemBrand = it },
            placeholder = { Text("Marca (opcional)") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = vm.form.itemQuantity,
                onValueChange = { vm.form.itemQuantity = it },
                placeholder = { Text("Cant.") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            OutlinedTextField(
                value = vm.form.itemPrice,
                onValueChange = { vm.form.itemPrice = it },
                placeholder = { Text("Valor unitario") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1.5f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = vm::addItem,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Agregar producto")
        }
    }
}