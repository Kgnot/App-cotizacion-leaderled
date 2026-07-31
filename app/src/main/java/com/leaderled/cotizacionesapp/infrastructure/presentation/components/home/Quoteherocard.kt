package com.leaderled.cotizacionesapp.infrastructure.presentation.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.stats.MonthlyTrend
import java.text.NumberFormat
import java.util.Locale

enum class TrendRange(val label: String) {
    WEEK("Semana"),
    MONTH("Mes"),
    YEAR("Año"),
}

@Composable
fun QuoteHeroCard(
    trendData: List<MonthlyTrend>,
    selectedRange: TrendRange,
    onRangeSelected: (TrendRange) -> Unit,
    onNewQuoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CO").build())
    }

    val currentMonthRevenue = trendData.lastOrNull()?.revenue ?: 0.0
    val previousMonthRevenue = trendData.dropLast(1).lastOrNull()?.revenue ?: 0.0
    val growthPercent = if (previousMonthRevenue > 0) {
        ((currentMonthRevenue - previousMonthRevenue) / previousMonthRevenue * 100).toInt()
    } else null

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
                    text = "Ingresos cotizados",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = currencyFormat.format(currentMonthRevenue),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Medium,
                )
                if (growthPercent != null) {
                    val isPositive = growthPercent >= 0
                    Text(
                        text = "${if (isPositive) "↑" else "↓"} ${kotlin.math.abs(growthPercent)}% vs mes anterior",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPositive) Color(0xFF1A7A3C) else MaterialTheme.colorScheme.error,
                    )
                }
            }
            NewQuoteButton(onClick = onNewQuoteClick)
        }

        Spacer(Modifier.height(12.dp))

        RevenueTrendChart(
            data = trendData,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(8.dp))

        // Mini leyenda
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Cotizaciones por mes",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(8.dp))

        RangeSelectorChips(
            selected = selectedRange,
            onSelected = onRangeSelected,
        )
    }
}

// TODO: EXTRA - cambiar locacion, posiblemente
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