package com.leaderled.cotizacionesapp.infrastructure.presentation.components.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.*
import kotlin.math.roundToInt

@Composable
fun BarChartCard(data: List<Float>, modifier: Modifier = Modifier) {
    val barColor = MaterialTheme.colorScheme.primary
    val highlightColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    val maxVal = (data.maxOrNull() ?: 1f).coerceAtLeast(1f)

    Column(modifier = modifier.padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tendencia Mensual", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Máx ${maxVal.roundToInt()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(20.dp))

        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
            // Línea base
            drawLine(
                color = gridColor,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2f
            )

            val barWidth = size.width / (data.size * 1.5f)
            data.forEachIndexed { index, value ->
                val isLast = index == data.lastIndex
                val barHeight = ((value / maxVal) * size.height).coerceAtLeast(4f)
                val x = index * (barWidth * 1.5f) + barWidth * 0.25f

                val brush = if (isLast) {
                    Brush.verticalGradient(
                        colors = listOf(highlightColor, highlightColor.copy(alpha = 0.55f))
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(barColor.copy(alpha = 0.85f), barColor.copy(alpha = 0.25f))
                    )
                }

                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(x, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(highlightColor)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "Mes actual",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DonutChartCard(
    approved: Int,
    cancelled: Int,
    pending: Int,
    modifier: Modifier = Modifier
) {
    val total = (approved + cancelled + pending).toFloat().coerceAtLeast(1f)
    val approvedColor = SuccessGreen
    val cancelledColor = ErrorRed
    val pendingColor = AccentAmber
    val gapDegrees = 6f

    Column(modifier = modifier.padding(16.dp)) {
        Text("Estado de Cotizaciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 22f
                    var startAngle = -90f

                    val segments = listOf(
                        approved to approvedColor,
                        cancelled to cancelledColor,
                        pending to pendingColor
                    ).filter { it.first > 0 }

                    segments.forEachIndexed { index, (value, color) ->
                        val rawSweep = (value / total) * 360f
                        val sweep = (rawSweep - gapDegrees).coerceAtLeast(2f)
                        drawArc(
                            color = color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        startAngle += rawSweep
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        total.roundToInt().toString(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.width(20.dp))

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LegendRow("Aprobadas", approved, total, approvedColor)
                LegendRow("Canceladas", cancelled, total, cancelledColor)
                LegendRow("Pendientes", pending, total, pendingColor)
            }
        }
    }
}

@Composable
private fun LegendRow(label: String, value: Int, total: Float, color: Color) {
    val percent = ((value / total) * 100).roundToInt()
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
        Text(
            "$value · $percent%",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}