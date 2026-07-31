package com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote

import androidx.compose.runtime.Composable
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.CreateQuoteViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AddedItemsList
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.SectionCard

@Composable
fun AddedItemsSection(vm: CreateQuoteViewModel) {
    if (vm.form.items.isNotEmpty()) {
        SectionCard(title = "Productos agregados (${vm.form.items.size})") {
            AddedItemsList(
                items = vm.form.items,
                onRemove = vm::removeItem,
            )
        }
    }
}