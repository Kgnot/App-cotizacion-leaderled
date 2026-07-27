package com.leaderled.cotizacionesapp.infrastructure.presentation.components.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.domain.model.Receivable
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.*
import java.text.NumberFormat

// ─────────────────────────────────────────────────────────────
// 1. DISPERSIÓN DE CLIENTES: frecuencia (cotizaciones) vs valor (ingresos)
// ─────────────────────────────────────────────────────────────

@Composable
fun ClientScatterChartCard(clients: List<Client>, modifier: Modifier = Modifier) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val points = remember(clients) { clients.filter { it.totalQuotes > 0 } }
    val maxQuotes = (points.maxOfOrNull { it.totalQuotes } ?: 1).coerceAtLeast(1)
    val maxRevenue = (points.maxOfOrNull { it.totalRevenue } ?: 1.0).coerceAtLeast(1.0)

    Column(modifier = modifier.padding(16.dp)) {
        Text("Clientes: Valor vs Frecuencia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Cada punto es un cliente. Arriba a la derecha = tus mejores cuentas.",
            style = MaterialTheme.typography.labelSmall,
            color = onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        if (points.isEmpty()) {
            EmptyState("Aún no hay suficientes cotizaciones para comparar clientes")
        } else {
            Canvas(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                val plotWidth = size.width
                val plotHeight = size.height
                val midX = plotWidth / 2f
                val midY = plotHeight / 2f
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))

                // Ejes
                drawLine(gridColor, Offset(0f, plotHeight), Offset(plotWidth, plotHeight), strokeWidth = 2f)
                drawLine(gridColor, Offset(0f, 0f), Offset(0f, plotHeight), strokeWidth = 2f)
                // Líneas de cuadrante (punteadas)
                drawLine(gridColor, Offset(midX, 0f), Offset(midX, plotHeight), strokeWidth = 1.5f, pathEffect = dashEffect)
                drawLine(gridColor, Offset(0f, midY), Offset(plotWidth, midY), strokeWidth = 1.5f, pathEffect = dashEffect)

                points.forEach { client ->
                    val xRatio = client.totalQuotes / maxQuotes.toFloat()
                    val yRatio = (client.totalRevenue / maxRevenue).toFloat()
                    val x = (xRatio * plotWidth).coerceIn(6f, plotWidth - 6f)
                    val y = (plotHeight - yRatio * plotHeight).coerceIn(6f, plotHeight - 6f)

                    val approvalRate = if (client.totalQuotes > 0) {
                        client.approvedQuotes.toFloat() / client.totalQuotes
                    } else 0f

                    val color = when {
                        approvalRate >= 0.66f -> SuccessGreen
                        approvalRate >= 0.33f -> AccentAmber
                        else -> ErrorRed
                    }

                    drawCircle(color.copy(alpha = 0.25f), radius = 12f, center = Offset(x, y))
                    drawCircle(color, radius = 6f, center = Offset(x, y))
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Cotizaciones →", style = MaterialTheme.typography.labelSmall, color = onSurfaceVariant)
                Text("↑ Ingresos", style = MaterialTheme.typography.labelSmall, color = onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendChip("Alta aprobación", SuccessGreen)
                LegendChip("Media", AccentAmber)
                LegendChip("Baja", ErrorRed)
            }
        }
    }
}

@Composable
private fun LegendChip(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ─────────────────────────────────────────────────────────────
// 2. PRODUCTOS MÁS COTIZADOS
// ─────────────────────────────────────────────────────────────

@Composable
fun TopProductsChartCard(
    products: List<Product>,
    currencyFormat: NumberFormat,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val top = remember(products) { products.sortedByDescending { it.timesQuoted }.take(5) }
    val maxTimes = (top.maxOfOrNull { it.timesQuoted } ?: 1).coerceAtLeast(1)

    Column(modifier = modifier.padding(16.dp)) {
        Text("Productos Más Cotizados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        if (top.isEmpty()) {
            EmptyState("Aún no hay productos cotizados")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                top.forEachIndexed { index, product ->
                    TopProductRow(
                        rank = index + 1,
                        description = product.description.ifBlank { "Producto sin nombre" },
                        timesQuoted = product.timesQuoted,
                        averagePrice = product.averagePrice,
                        ratio = product.timesQuoted / maxTimes.toFloat(),
                        currencyFormat = currencyFormat,
                        color = primary
                    )
                }
            }
        }
    }
}

@Composable
private fun TopProductRow(
    rank: Int,
    description: String,
    timesQuoted: Int,
    averagePrice: Double,
    ratio: Float,
    currencyFormat: NumberFormat,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(26.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text("$rank", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color.copy(alpha = 0.12f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(ratio.coerceIn(0.04f, 1f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(color)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text("${timesQuoted}×", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(
                currencyFormat.format(averagePrice),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. CARTERA POR VENCER (aging de cuentas por cobrar)
// ─────────────────────────────────────────────────────────────

private data class AgingBucket(val label: String, val amount: Double, val color: Color)

@Composable
fun ReceivablesAgingChartCard(
    receivables: List<Receivable>,
    currencyFormat: NumberFormat,
    modifier: Modifier = Modifier,
    now: Long = System.currentTimeMillis()
) {
    val primary = MaterialTheme.colorScheme.primary
    val overdueOrange = Color(0xFFFF8A34)
    val dayMs = 24L * 60 * 60 * 1000

    val pendingBalances = remember(receivables) {
        receivables.mapNotNull { r ->
            val balance = r.totalAmount - r.amountPaid
            if (balance > 0.01) r to balance else null
        }
    }

    val buckets = remember(pendingBalances, now) {
        var current = 0.0
        var d30 = 0.0
        var d60 = 0.0
        var d60plus = 0.0
        pendingBalances.forEach { (r, balance) ->
            val diffDays = (now - r.dueDate) / dayMs
            when {
                diffDays <= 0 -> current += balance
                diffDays <= 30 -> d30 += balance
                diffDays <= 60 -> d60 += balance
                else -> d60plus += balance
            }
        }
        listOf(
            AgingBucket("Al día", current, SuccessGreen),
            AgingBucket("1–30 días vencido", d30, AccentAmber),
            AgingBucket("31–60 días vencido", d60, overdueOrange),
            AgingBucket("+60 días vencido", d60plus, ErrorRed)
        )
    }

    val totalPending = buckets.sumOf { it.amount }
    val maxBucket = (buckets.maxOfOrNull { it.amount } ?: 1.0).coerceAtLeast(1.0)

    Column(modifier = modifier.padding(16.dp)) {
        Text("Cartera por Vencer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Pendiente: ${currencyFormat.format(totalPending)}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = primary
        )
        Spacer(Modifier.height(16.dp))

        if (pendingBalances.isEmpty()) {
            EmptyState("Sin cartera pendiente 🎉")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                buckets.forEach { bucket -> AgingBarRow(bucket, maxBucket, currencyFormat) }
            }
        }
    }
}

@Composable
private fun AgingBarRow(bucket: AgingBucket, maxAmount: Double, currencyFormat: NumberFormat) {
    val ratio = (bucket.amount / maxAmount).toFloat().coerceIn(0f, 1f)
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(bucket.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(currencyFormat.format(bucket.amount), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(bucket.color.copy(alpha = 0.15f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(ratio.coerceAtLeast(0.02f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(bucket.color)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Compartido
// ─────────────────────────────────────────────────────────────

@Composable
private fun EmptyState(message: String) {
    Box(
        Modifier.fillMaxWidth().height(140.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            message,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}