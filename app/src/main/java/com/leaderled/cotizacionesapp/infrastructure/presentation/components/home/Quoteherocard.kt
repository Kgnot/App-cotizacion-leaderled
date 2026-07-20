package com.leaderled.cotizacionesapp.infrastructure.presentation.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas

enum class TrendRange(val label: String) {
    WEEK("Semana"),
    MONTH("Mes"),
    YEAR("Año"),
}

@Composable
fun QuoteHeroCard(
    monthlyLabel: String,
    monthlyTotal: String,
    trendData: List<Float>,
    selectedRange: TrendRange,
    onRangeSelected: (TrendRange) -> Unit,
    onNewQuoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = monthlyLabel,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = monthlyTotal,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Medium,
                )
            }
            NewQuoteButton(onClick = onNewQuoteClick)
        }

        Spacer(Modifier.height(12.dp))

        AreaTrendChart(
            data = trendData,
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
        )

        Spacer(Modifier.height(12.dp))

        RangeSelectorChips(
            selected = selectedRange,
            onSelected = onRangeSelected,
        )
    }
}

@Composable
fun NewQuoteButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text("+ Nueva")
    }
}

// Gráfico de línea con relleno degradado. Recibe una lista genérica de valores
// para poder reutilizarse luego con otras métricas (p.ej. ventas vs cotizado).
@Composable
fun AreaTrendChart(
    data: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
) {
    if (data.size < 2) return

    Canvas(modifier = modifier) {
        val maxValue = data.max()
        val minValue = data.min()
        val range = (maxValue - minValue).coerceAtLeast(1f)
        val stepX = size.width / (data.size - 1)

        fun pointFor(index: Int): Offset {
            val normalized = (data[index] - minValue) / range
            val y = size.height - (normalized * size.height)
            return Offset(index * stepX, y)
        }

        val linePath = Path().apply {
            moveTo(pointFor(0).x, pointFor(0).y)
            for (i in 1 until data.size) lineTo(pointFor(i).x, pointFor(i).y)
        }

        val areaPath = Path().apply {
            addPath(linePath)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }

        drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.35f), lineColor.copy(alpha = 0f)),
            ),
            style = Fill,
        )

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 5f),
        )
    }
}

@Composable
fun RangeSelectorChips(
    selected: TrendRange,
    onSelected: (TrendRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TrendRange.entries.forEach { range ->
            val isSelected = range == selected
            Text(
                text = range.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                    )
                    .clickable { onSelected(range) }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}