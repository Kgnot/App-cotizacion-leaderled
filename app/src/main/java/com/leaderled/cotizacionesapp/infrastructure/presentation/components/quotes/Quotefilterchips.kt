package com.leaderled.cotizacionesapp.infrastructure.presentation.components.quotes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.QuoteFilter

// Colores de estado centralizados acá para que QuoteListCard y StatusPill
// usen siempre la misma paleta (accentColor = franja lateral, containerColor = fondo del pill).
data class QuoteStatusStyle(val accentColor: Color, val containerColor: Color, val label: String)

fun QuoteStatus.style(): QuoteStatusStyle = when (this) {
    QuoteStatus.APPROVED -> QuoteStatusStyle(
        accentColor = Color(0xFF4CAF50),
        containerColor = Color(0xFF4CAF50).copy(alpha = 0.12f),
        label = "Aprobada",
    )
    QuoteStatus.CANCELLED -> QuoteStatusStyle(
        accentColor = Color(0xFFF44336),
        containerColor = Color(0xFFF44336).copy(alpha = 0.12f),
        label = "Cancelada",
    )
    QuoteStatus.DRAFT -> QuoteStatusStyle(
        accentColor = Color.Transparent,
        containerColor = Color.Transparent,
        label = "Borrador",
    )
    else -> QuoteStatusStyle(
        accentColor = Color.Transparent,
        containerColor = Color.Transparent,
        label = "Final",
    )
}

@Composable
fun StatusPill(status: QuoteStatus, modifier: Modifier = Modifier) {
    val style = status.style()
    Text(
        text = style.label,
        style = MaterialTheme.typography.labelSmall,
        color = if (status == QuoteStatus.APPROVED || status == QuoteStatus.CANCELLED) {
            style.accentColor
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (status == QuoteStatus.APPROVED || status == QuoteStatus.CANCELLED) {
                    style.containerColor
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

data class QuoteFilterOption(val value: QuoteFilter, val label: String)

// Ojo: el filtro real del ViewModel no distingue Aprobada/Cancelada (eso vive
// en QuoteStatus y se ve en el StatusPill de cada card); solo filtra
// Todas / Creadas (FINAL) / Borrador, así que los chips reflejan justo eso.
val defaultQuoteFilterOptions = listOf(
    QuoteFilterOption(QuoteFilter.ALL, "Todas"),
    QuoteFilterOption(QuoteFilter.CREATED, "Generadas"),
    QuoteFilterOption(QuoteFilter.DRAFT, "Borrador"),
)

// Reemplaza al QuoteFilterButton flotante: fila de chips scrolleable, más
// visible y descubrible que un FAB en la esquina inferior izquierda.
@Composable
fun QuoteFilterChips(
    selected: QuoteFilter,
    onSelect: (QuoteFilter) -> Unit,
    modifier: Modifier = Modifier,
    options: List<QuoteFilterOption> = defaultQuoteFilterOptions,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option.value == selected
            Text(
                text = option.label,
                style = MaterialTheme.typography.labelMedium,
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
                    .clickable { onSelect(option.value) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}