package com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.SectionCard


@Composable
fun ConditionsSection(form: CreateQuoteFormState) {
    SectionCard(title = "Condiciones comerciales (opcional)") {
        OutlinedTextField(
            value = form.paymentConditions,
            onValueChange = { form.paymentConditions = it },
            placeholder = { Text("Condiciones de pago, ej: Crédito 30 días") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = form.offerValidity,
            onValueChange = { form.offerValidity = it },
            placeholder = { Text("Validez de la oferta, ej: 15 días") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = form.deliveryTime,
            onValueChange = { form.deliveryTime = it },
            placeholder = { Text("Tiempo de entrega, ej: Inmediata") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "Si dejas un campo vacío, esa línea no aparece en el PDF.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}