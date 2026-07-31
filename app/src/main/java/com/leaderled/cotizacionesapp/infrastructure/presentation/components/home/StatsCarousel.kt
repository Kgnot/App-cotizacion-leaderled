package com.leaderled.cotizacionesapp.infrastructure.presentation.components.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leaderled.cotizacionesapp.domain.model.stats.MonthlyTrend
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.AccentAmber
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.SuccessGreen
import java.text.NumberFormat
import java.util.Locale

private val pageLabels = listOf("Resumen", "Tendencia", "Estado", "Conversión", "Productos", "Cartera")

@Composable
fun StatsCarousel(
    totalClients: Int,
    totalProducts: Int,
    totalQuotes: Int,
    totalRevenue: Double,
    trendData: List<MonthlyTrend>,
    approvedQuotes: Int,
    cancelledQuotes: Int,
    pendingQuotes: Int,
    conversionRate: Int,
    avgQuoteValue: Double,
    currencyFormat: NumberFormat,
) {
    val pagerState = rememberPagerState(pageCount = { pageLabels.size })
    val currentLabel by remember { derivedStateOf { pageLabels.getOrElse(pagerState.currentPage) { "" } } }

    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Estadísticas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(currentLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))

        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            when (page) {
                0 -> NumericStatsCard(
                    totalClients, totalProducts, totalQuotes, totalRevenue,
                    conversionRate, avgQuoteValue, currencyFormat,
                )
                1 -> ChartCard { TrendBarChart(trendData, currencyFormat) }
                2 -> ChartCard { StatusDonutChart(approvedQuotes, cancelledQuotes, pendingQuotes, currencyFormat) }
                3 -> ChartCard { ConversionFunnel(totalQuotes, pendingQuotes, approvedQuotes, cancelledQuotes, currencyFormat) }
                4 -> ChartCard { ProductsStatsCard(totalProducts, currencyFormat) }
                5 -> ChartCard { ComingSoonCard() }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Indicadores de página
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(pagerState.pageCount) { iteration ->
                val selected = pagerState.currentPage == iteration
                val width by animateDpAsState(
                    targetValue = if (selected) 22.dp else 8.dp,
                    animationSpec = tween(250),
                    label = "dotWidth",
                )
                val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(CircleShape)
                        .background(color)
                        .height(8.dp)
                        .width(width),
                )
            }
        }
    }
}

// ── Página 0: Resumen ──────────────────────────────────────

@Composable
private fun NumericStatsCard(
    totalClients: Int,
    totalProducts: Int,
    totalQuotes: Int,
    totalRevenue: Double,
    conversionRate: Int,
    avgQuoteValue: Double,
    currencyFormat: NumberFormat,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp,
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("Resumen General", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatBadgeItem(Icons.Rounded.Groups, "Clientes", "$totalClients", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                StatBadgeItem(Icons.Rounded.Inventory2, "Productos", "$totalProducts", AccentAmber, Modifier.weight(1f))
                StatBadgeItem(Icons.Rounded.ReceiptLong, "Cotizaciones", "$totalQuotes", SuccessGreen, Modifier.weight(1f))
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(18.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatBadgeItem(Icons.Rounded.CheckCircle, "Conversión", "$conversionRate%", SuccessGreen, Modifier.weight(1f))
                StatBadgeItem(Icons.Rounded.TrendingUp, "Promedio", formatShortCurrency(avgQuoteValue), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(18.dp))

            RevenueHighlight(totalRevenue, currencyFormat)
        }
    }
}

@Composable
private fun StatBadgeItem(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RevenueHighlight(totalRevenue: Double, currencyFormat: NumberFormat) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(colors = listOf(primary.copy(alpha = 0.16f), primary.copy(alpha = 0.04f))))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text("Ingresos Totales", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(currencyFormat.format(totalRevenue), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = primary)
        }
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Payments, contentDescription = null, tint = primary, modifier = Modifier.size(22.dp))
        }
    }
}

// ── Página 1: Tendencia ────────────────────────────────────

@Composable
private fun TrendBarChart(
    data: List<MonthlyTrend>,
    currencyFormat: NumberFormat,
) {
    if (data.isEmpty()) {
        EmptyChartMessage("Sin datos de tendencia")
        return
    }

    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    val valueStyle = TextStyle(fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    val primary = MaterialTheme.colorScheme.primary
    val barColor = MaterialTheme.colorScheme.primaryContainer

    Column(Modifier.padding(18.dp)) {
        Text("Ingresos por mes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Canvas(
            modifier = Modifier.fillMaxWidth().height(160.dp),
        ) {
            val maxRevenue = data.maxOf { it.revenue }.toFloat().coerceAtLeast(1f)
            val barWidth = (size.width - 40f) / data.size * 0.6f
            val gap = (size.width - 40f) / data.size
            val chartHeight = size.height - 30f // espacio para labels

            data.forEachIndexed { index, trend ->
                val barHeight = (trend.revenue.toFloat() / maxRevenue) * chartHeight * 0.85f
                val x = 20f + index * gap + (gap - barWidth) / 2f
                val y = chartHeight - barHeight

                // Barra
                drawRoundRect(
                    color = if (index == data.size - 1) primary else barColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
                )

                // Valor arriba de la barra
                if (trend.revenue > 0) {
                    drawText(
                        textMeasurer = textMeasurer,
                        text = formatShortCurrency(trend.revenue),
                        topLeft = Offset(x - 8f, y - 14f),
                        style = valueStyle,
                    )
                }

                // Label del mes
                drawText(
                    textMeasurer = textMeasurer,
                    text = trend.monthLabel,
                    topLeft = Offset(x - 4f, chartHeight + 4f),
                    style = labelStyle,
                )
            }
        }
    }
}

// ── Página 2: Estado (Donut) ───────────────────────────────

@Composable
private fun StatusDonutChart(
    approved: Int,
    cancelled: Int,
    pending: Int,
    currencyFormat: NumberFormat,
) {
    val total = approved + cancelled + pending
    if (total == 0) {
        EmptyChartMessage("Sin cotizaciones")
        return
    }

    val textMeasurer = rememberTextMeasurer()
    val approvedColor = SuccessGreen
    val pendingColor = AccentAmber
    val cancelledColor = MaterialTheme.colorScheme.error

    Column(Modifier.padding(18.dp)) {
        Text("Estado de cotizaciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier.fillMaxWidth().height(160.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(160.dp)) {
                val strokeWidth = 28f
                val radius = (size.minDimension - strokeWidth) / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val totalAngle = 360f

                val segments = listOf(
                    approved to approvedColor,
                    pending to pendingColor,
                    cancelled to cancelledColor,
                )

                var startAngle = -90f // empezar arriba
                segments.forEach { (count, color) ->
                    if (count > 0) {
                        val sweepAngle = (count.toFloat() / total) * totalAngle
                        drawArc(
                            color = color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(radius * 2, radius * 2),
                            style = Stroke(width = strokeWidth),
                        )
                        startAngle += sweepAngle
                    }
                }

                // Texto central
                drawText(
                    textMeasurer = textMeasurer,
                    text = "$total",
                    style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black),
                    topLeft = Offset(center.x - 18f, center.y - 16f),
                )
                drawText(
                    textMeasurer = textMeasurer,
                    text = "total",
                    style = TextStyle(fontSize = 10.sp, color = Color.Gray),
                    topLeft = Offset(center.x - 14f, center.y + 8f),
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Leyenda
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            LegendItem("Aprobadas", approved, approvedColor)
            LegendItem("Pendientes", pending, pendingColor)
            LegendItem("Canceladas", cancelled, cancelledColor)
        }
    }
}

@Composable
private fun LegendItem(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text("$label: $count", style = MaterialTheme.typography.labelSmall)
    }
}

// ── Página 3: Conversión (Funnel) ──────────────────────────

@Composable
private fun ConversionFunnel(
    total: Int,
    pending: Int,
    approved: Int,
    cancelled: Int,
    currencyFormat: NumberFormat,
) {
    if (total == 0) {
        EmptyChartMessage("Sin datos de conversión")
        return
    }

    val approvedRate = if (total > 0) (approved * 100 / total) else 0
    val cancelledRate = if (total > 0) (cancelled * 100 / total) else 0
    val pendingRate = if (total > 0) (pending * 100 / total) else 0

    Column(Modifier.padding(18.dp)) {
        Text("Embudo de conversión", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        FunnelStep("Cotizaciones", total, 1.0f, MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        FunnelStep("Pendientes", pending, pendingRate / 100f, AccentAmber)
        Spacer(Modifier.height(6.dp))
        FunnelStep("Aprobadas", approved, approvedRate / 100f, SuccessGreen)
        Spacer(Modifier.height(6.dp))
        FunnelStep("Canceladas", cancelled, cancelledRate / 100f, MaterialTheme.colorScheme.error)

        Spacer(Modifier.height(16.dp))

        // Indicador principal
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SuccessGreen.copy(alpha = 0.1f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$approvedRate%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
                Text("Tasa de conversión", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun FunnelStep(label: String, count: Int, fraction: Float, color: Color) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text("$count", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(color.copy(alpha = 0.15f))) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(6.dp))
                    .background(color),
            )
        }
    }
}

// ── Página 4: Productos ────────────────────────────────────

@Composable
private fun ProductsStatsCard(
    totalProducts: Int,
    currencyFormat: NumberFormat,
) {
    Column(Modifier.padding(18.dp)) {
        Text("Inventario", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AccentAmber.copy(alpha = 0.1f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$totalProducts", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = AccentAmber)
                Text("Productos registrados", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Los productos más cotizados aparecerán aquí cuando tengas suficientes datos.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ── Página 5: Cartera (Próximamente) ──────────────────────

@Composable
private fun ComingSoonCard() {
    Column(
        Modifier.padding(18.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Text("📊", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(12.dp))
        Text("Cartera", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "El módulo de cartera estará disponible próximamente. Podrás ver facturas por cobrar, antigüedad de saldos y recordatorios.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
    }
}

// ── Utilidades ─────────────────────────────────────────────

@Composable
private fun ChartCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp,
    ) {
        Box(Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun EmptyChartMessage(message: String) {
    Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun formatShortCurrency(value: Double): String {
    return when {
        value >= 1_000_000 -> String.format(Locale.US, "$%.1fM", value / 1_000_000)
        value >= 1_000 -> String.format(Locale.US, "$%.0fK", value / 1_000)
        else -> String.format(Locale.US, "$%.0f", value)
    }
}