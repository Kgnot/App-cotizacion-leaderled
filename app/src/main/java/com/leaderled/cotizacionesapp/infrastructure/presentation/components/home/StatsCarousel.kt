package com.leaderled.cotizacionesapp.infrastructure.presentation.components.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.domain.model.Receivable
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.AccentAmber
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.SuccessGreen
import java.text.NumberFormat

// NOTA: los íconos Rounded.Inventory2 / ReceiptLong / Payments / Groups requieren la
// dependencia "androidx.compose.material:material-icons-extended". Si no la tienes:
// implementation("androidx.compose.material:material-icons-extended:<version>")

private val pageLabels = listOf("Resumen", "Tendencia", "Estado", "Clientes", "Productos", "Cartera")

@Composable
fun StatsCarousel(
    totalClients: Int,
    totalProducts: Int,
    totalQuotes: Int,
    totalRevenue: Double,
    trendData: List<Float>,
    approvedQuotes: Int,
    cancelledQuotes: Int,
    pendingQuotes: Int,
    currencyFormat: NumberFormat,
    clients: List<Client> = emptyList(),
    products: List<Product> = emptyList(),
    receivables: List<Receivable> = emptyList()
) {
    val pagerState = rememberPagerState(pageCount = { pageLabels.size })
    val currentLabel by remember { derivedStateOf { pageLabels.getOrElse(pagerState.currentPage) { "" } } }

    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Estadísticas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                currentLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(10.dp))

        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> NumericStatsCard(totalClients, totalProducts, totalQuotes, totalRevenue, currencyFormat)
                1 -> ChartCard { BarChartCard(trendData) }
                2 -> ChartCard { DonutChartCard(approvedQuotes, cancelledQuotes, pendingQuotes) }
                3 -> ChartCard { ClientScatterChartCard(clients) }
                4 -> ChartCard { TopProductsChartCard(products, currencyFormat) }
                5 -> ChartCard { ReceivablesAgingChartCard(receivables, currencyFormat) }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pagerState.pageCount) { iteration ->
                val selected = pagerState.currentPage == iteration
                val width by animateDpAsState(
                    targetValue = if (selected) 22.dp else 8.dp,
                    animationSpec = tween(250),
                    label = "dotWidth"
                )
                val color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(CircleShape)
                        .background(color)
                        .height(8.dp)
                        .width(width)
                )
            }
        }
    }
}

@Composable
private fun ChartCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp
    ) {
        Box(Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun NumericStatsCard(
    totalClients: Int,
    totalProducts: Int,
    totalQuotes: Int,
    totalRevenue: Double,
    currencyFormat: NumberFormat
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("Resumen General", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatBadgeItem(
                    icon = Icons.Rounded.Groups,
                    label = "Clientes",
                    value = "$totalClients",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeItem(
                    icon = Icons.Rounded.Inventory2,
                    label = "Productos",
                    value = "$totalProducts",
                    accent = AccentAmber,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeItem(
                    icon = Icons.Rounded.ReceiptLong,
                    label = "Cotizaciones",
                    value = "$totalQuotes",
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RevenueHighlight(totalRevenue: Double, currencyFormat: NumberFormat) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(primary.copy(alpha = 0.16f), primary.copy(alpha = 0.04f))
                )
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "Ingresos Totales",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(
                currencyFormat.format(totalRevenue),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = primary
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Payments, contentDescription = null, tint = primary, modifier = Modifier.size(22.dp))
        }
    }
}