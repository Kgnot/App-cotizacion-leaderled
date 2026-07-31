package com.leaderled.cotizacionesapp.infrastructure.presentation.components.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leaderled.cotizacionesapp.domain.model.stats.MonthlyTrend
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RevenueTrendChart(
    data: List<MonthlyTrend>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
) {
    if (data.size < 2) {
        Box(modifier.height(120.dp), contentAlignment = Alignment.Center) {
            Text("Datos insuficientes", style = MaterialTheme.typography.bodySmall)
        }
        return
    }

    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    val valueStyle = TextStyle(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

    val currencyFormat = NumberFormat.getCurrencyInstance(
        Locale.Builder().setLanguage("es").setRegion("CO").build()
    )

    // Formato corto: $1.2M, $800K, etc.
    fun formatShort(value: Double): String {
        return when {
            value >= 1_000_000 -> String.format(Locale.US, "$%.1fM", value / 1_000_000)
            value >= 1_000 -> String.format(Locale.US, "$%.0fK", value / 1_000)
            else -> currencyFormat.format(value)
        }
    }

    Column(modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        ) {
            val revenues = data.map { it.revenue.toFloat() }
            val maxRevenue = revenues.max().coerceAtLeast(1f)
            val bottomPadding = 20f // espacio para labels
            val chartHeight = size.height - bottomPadding
            val stepX = size.width / (data.size - 1)

            fun pointFor(index: Int): Offset {
                val normalized = revenues[index] / maxRevenue
                val y = chartHeight - (normalized * chartHeight * 0.9f) // 10% top margin
                return Offset(index * stepX, y)
            }

            // Línea + área
            val linePath = Path().apply {
                moveTo(pointFor(0).x, pointFor(0).y)
                for (i in 1 until data.size) lineTo(pointFor(i).x, pointFor(i).y)
            }

            val areaPath = Path().apply {
                addPath(linePath)
                lineTo(pointFor(data.size - 1).x, chartHeight)
                lineTo(pointFor(0).x, chartHeight)
                close()
            }

            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.3f), lineColor.copy(alpha = 0.02f)),
                ),
                style = Fill,
            )

            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3f),
            )

            // Puntos
            data.forEachIndexed { index, _ ->
                val point = pointFor(index)
                drawCircle(
                    color = lineColor,
                    radius = 4f,
                    center = point,
                )
                drawCircle(
                    color = Color.White,
                    radius = 2f,
                    center = point,
                )
            }

            // Labels de meses en el eje X
            data.forEachIndexed { index, trend ->
                val x = index * stepX
                drawText(
                    textMeasurer = textMeasurer,
                    text = trend.monthLabel,
                    topLeft = Offset(x - 12f, chartHeight + 4f),
                    style = labelStyle,
                )
            }

            // Valor máximo en el eje Y
            drawText(
                textMeasurer = textMeasurer,
                text = formatShort(maxRevenue.toDouble()),
                topLeft = Offset(0f, 0f),
                style = valueStyle,
            )
        }

        // Labels de cantidad debajo del chart
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            data.forEach { trend ->
                Text(
                    text = "${trend.quoteCount}",
                    style = TextStyle(fontSize = 9.sp, textAlign = TextAlign.Center),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}