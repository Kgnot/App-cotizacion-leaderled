package com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.SectionCard

@Composable
fun TaxSection(form: CreateQuoteFormState) {
    SectionCard(title = "Impuestos y Descuentos") {

        // Descuento
        TaxSwitchRow("Descuento", form.discountApplies) { form.discountApplies = it }
        if (form.discountApplies) {
            TaxField(
                value = form.discountValue,
                onValueChange = { form.discountValue = it },
                placeholder = "% Descuento",
                suffix = "%",
            )
            Spacer(Modifier.height(8.dp))
        }

        // IVA
        TaxSwitchRow("IVA", form.ivaApplies) { form.ivaApplies = it }
        if (form.ivaApplies) {
            TaxField(
                value = form.ivaPercentage,
                onValueChange = { form.ivaPercentage = it },
                placeholder = "% IVA",
                suffix = "%",
            )
            Spacer(Modifier.height(8.dp))
        }

        // Rte Fuente
        TaxSwitchRow("Rte Fuente", form.withholdingApplies) { form.withholdingApplies = it }
        if (form.withholdingApplies) {
            TaxField(
                value = form.withholdingPercentage,
                onValueChange = { form.withholdingPercentage = it },
                placeholder = "% Retención",
                suffix = "%",
            )
            Spacer(Modifier.height(8.dp))
        }

        // ICA
        TaxSwitchRow("ICA", form.icaApplies) { form.icaApplies = it }
        if (form.icaApplies) {
            TaxField(
                value = form.icaRatePerThousand,
                onValueChange = { form.icaRatePerThousand = it },
                placeholder = "Tarifa ICA (x mil)",
                suffix = "x1000",
            )
        }
    }
}

@Composable
private fun TaxSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun TaxField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    suffix: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        suffix = { Text(suffix) },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}