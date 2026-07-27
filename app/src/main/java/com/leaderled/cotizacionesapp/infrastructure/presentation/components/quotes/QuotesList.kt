package com.leaderled.cotizacionesapp.infrastructure.presentation.components.quotes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.Quote
import java.text.NumberFormat

/**
 * Lista reutilizable de cotizaciones con acciones estándar (ver, compartir, editar, eliminar).
 * Usada tanto en QuotesScreen (todas las cotizaciones) como en ClientDetailScreen
 * (cotizaciones de un cliente en particular).
 */
@Composable
fun QuotesList(
    quotes: List<Quote>,
    currencyFormat: NumberFormat,
    onQuoteClick: (Quote) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    emptyMessage: String = "Aún no hay cotizaciones.",
    onPreview: (Quote) -> Unit = {},
    onShare: (Quote) -> Unit = {},
    onEdit: (Quote) -> Unit = {},
    onDelete: (Quote) -> Unit = {},
) {
    if (quotes.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(emptyMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(quotes, key = { it.id }) { quote ->
            QuoteListCard(
                quote = quote,
                totalFormatted = currencyFormat.format(quote.total),
                relativeDate = quote.issuedAt.toString(),
                onClick = { onQuoteClick(quote) },
                onPreview = { onPreview(quote) },
                onShare = { onShare(quote) },
                onEdit = { onEdit(quote) },
                onDelete = { onDelete(quote) },
            )
        }
    }
}