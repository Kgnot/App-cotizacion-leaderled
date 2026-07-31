package com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.services.tax.Operation
import com.leaderled.cotizacionesapp.domain.services.tax.TaxResult
import java.io.File
import java.text.NumberFormat

@Composable
fun SummaryBottomBar(
    taxResult: TaxResult,
    currencyFormat: NumberFormat,
    isSaving: Boolean,
    isEditing: Boolean,
    generatedPdfFile: File?,
    onDraft: () -> Unit,
    onGenerate: () -> Unit,
    onPreview: (File) -> Unit,
    onShare: (File) -> Unit,
    onBack: () -> Unit,
    statusMessage: String?,
    errorMessage: String?,
) {
    Surface(tonalElevation = 3.dp) {
        Column(Modifier.padding(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Subtotal
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("Subtotal:", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        currencyFormat.format(taxResult.subtotal),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                // 🔄 Todas las líneas de impuesto se renderizan dinámicamente
                taxResult.taxLines.forEach { line ->
                    val prefix = when (line.operation) {
                        Operation.ADD -> ""
                        Operation.SUBTRACT -> "- "
                    }
                    val color = when (line.operation) {
                        Operation.ADD -> Color.Unspecified
                        Operation.SUBTRACT -> MaterialTheme.colorScheme.error
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("${line.label} (${line.rateLabel}):", color = color, style = MaterialTheme.typography.bodyMedium)
                        Text("$prefix${currencyFormat.format(line.amount)}", color = color, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("Total:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        currencyFormat.format(taxResult.grandTotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Botones (sin cambios)
            if (generatedPdfFile == null) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        enabled = !isSaving,
                        onClick = onDraft,
                        modifier = Modifier.weight(1f),
                    ) { Text(if (isEditing) "Actualizar borrador" else "Borrador") }

                    Button(
                        enabled = !isSaving,
                        onClick = onGenerate,
                        modifier = Modifier.weight(1f),
                    ) { Text(if (isSaving) "Generando..." else "Generar") }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { onPreview(generatedPdfFile) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Visibility, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ver PDF")
                    }
                    Button(
                        onClick = { onShare(generatedPdfFile) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Share, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Compartir")
                    }
                }
                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Volver a cotizaciones")
                }
            }

            statusMessage?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
            }
            errorMessage?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

