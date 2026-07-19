package com.leaderled.cotizacionesapp.infrastructure.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.Quote
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.BrandGreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.BrandGreenSoft
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * A single quote card. `isSelected` visually marks it (e.g. after the user
 * tapped "preview"), so when they come back to share, it's clear which one.
 */
@Composable
fun QuoteCard(
    quote: Quote,
    isSelected: Boolean,
    onPreview: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = Locale.Builder().setLanguage("es").setRegion("CO").build()
    val dateFormat = remember(quote.id) { SimpleDateFormat("d MMM yyyy", locale) }
    val currencyFormat = remember(quote.id) { NumberFormat.getCurrencyInstance(locale) }

    val containerColor = if (isSelected) BrandGreenSoft else MaterialTheme.colorScheme.surface
    val border = if (isSelected) BorderStroke(1.5.dp, BrandGreen) else BorderStroke(
        1.dp,
        MaterialTheme.colorScheme.outline
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("Cotización N° ${quote.number}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(quote.client.name, style = MaterialTheme.typography.bodyMedium)
            Text(
                dateFormat.format(Date(quote.issuedAt)),
                style = MaterialTheme.typography.labelMedium
            )

            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    currencyFormat.format(
                        com.leaderled.cotizacionesapp.domain.model.QuoteCalculator.calculate(
                            quote
                        ).total
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Row {
                    IconButton(onClick = onPreview) {
                        Icon(Icons.Default.Visibility, contentDescription = "Previsualizar")
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir")
                    }
                }
            }
        }
    }
}