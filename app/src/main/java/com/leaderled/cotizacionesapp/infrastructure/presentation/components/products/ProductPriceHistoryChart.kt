package com.leaderled.cotizacionesapp.infrastructure.presentation.components.products

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.PriceHistory
import java.text.SimpleDateFormat
import java.util.Locale


@Composable
fun ProductPriceHistoryChart(
    history: List<PriceHistory>,
    modifier: Modifier = Modifier
) {
    if (history.isEmpty()) {
        Text(
            "Aún no hay historial de cotizaciones para este producto.",
            style = MaterialTheme.typography.bodySmall
        )
        return
    }

    val lineColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    val dateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())
    val maxPrice = history.maxOf { it.price }.coerceAtLeast(1.0)

    Column(modifier = modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp)) {
        Text(
            "Historial de Precios",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val padding = 20f

            val stepX =
                if (history.size > 1) (canvasWidth - padding * 2) / (history.size - 1) else 0f

            val path = Path()
            val points = mutableListOf<Offset>()

            history.forEachIndexed { index, item ->
                val x = if (history.size > 1) padding + (index * stepX) else canvasWidth / 2f
                val y =
                    canvasHeight - padding - ((item.price / maxPrice).toFloat() * (canvasHeight - padding * 2))
                points.add(Offset(x, y))
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }

            // Dibujar la línea (si hay más de 1)
            if (history.size > 1) {
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 4f)
                )
            }

            // Dibujar los puntos
            points.forEach { point ->
                drawCircle(
                    color = lineColor,
                    radius = 6f,
                    center = point
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                dateFormat.format(history.first().timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = textColor
            )
            if (history.size > 1) {
                Text(
                    dateFormat.format(history.last().timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor
                )
            }
        }
    }
}