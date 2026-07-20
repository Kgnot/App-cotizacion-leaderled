package com.leaderled.cotizacionesapp.infrastructure.presentation.components.products

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.PopularityTier
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.domain.model.popularity
import java.text.NumberFormat

// Estilo visual por tier: los productos con más peso (STAR/HIGHLY) usan color
// de marca y muestran descripción -> quedan más altos/llamativos en el grid
// bento. Los demás quedan compactos y neutros. Eso es lo que arma el "bento".
private data class BentoStyle(
    val containerColor: @Composable () -> Color,
    val contentColor: @Composable () -> Color,
    val badgeLabel: String?,
    val badgeContainerColor: @Composable () -> Color,
    val badgeContentColor: @Composable () -> Color,
    val showDescription: Boolean,
)

private fun PopularityTier.bentoStyle(): BentoStyle = when (this) {
    PopularityTier.STAR -> BentoStyle(
        containerColor = { MaterialTheme.colorScheme.primaryContainer },
        contentColor = { MaterialTheme.colorScheme.onPrimaryContainer },
        badgeLabel = "Estrella",
        badgeContainerColor = { MaterialTheme.colorScheme.primary },
        badgeContentColor = { MaterialTheme.colorScheme.onPrimary },
        showDescription = true,
    )
    PopularityTier.HIGHLY -> BentoStyle(
        containerColor = { MaterialTheme.colorScheme.tertiaryContainer },
        contentColor = { MaterialTheme.colorScheme.onTertiaryContainer },
        badgeLabel = "Popular",
        badgeContainerColor = { MaterialTheme.colorScheme.tertiary },
        badgeContentColor = { MaterialTheme.colorScheme.onTertiary },
        showDescription = true,
    )
    else -> BentoStyle(
        containerColor = { MaterialTheme.colorScheme.surface },
        contentColor = { MaterialTheme.colorScheme.onSurface },
        badgeLabel = null,
        badgeContainerColor = { Color.Transparent },
        badgeContentColor = { Color.Transparent },
        showDescription = false,
    )
}

@Composable
fun BentoProductCard(
    product: Product,
    currencyFormat: NumberFormat,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tier = product.popularity().tier
    val style = tier.bentoStyle()
    var showMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(style.containerColor())
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (style.badgeLabel != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(style.badgeContainerColor())
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = style.badgeContentColor(),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = style.badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = style.badgeContentColor(),
                    )
                }
            } else {
                Spacer(Modifier.size(1.dp))
            }

            Box {
                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Más acciones",
                        tint = style.contentColor().copy(alpha = 0.7f),
                    )
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = { showMenu = false; onEdit() },
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                            )
                        },
                        onClick = { showMenu = false; onDelete() },
                    )
                }
            }
        }

        Spacer(Modifier.height(if (style.badgeLabel != null) 10.dp else 4.dp))

        Text(
            text = product.description,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = style.contentColor(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        if (product.brand.isNotBlank()) {
            Text(
                text = product.brand,
                style = MaterialTheme.typography.bodySmall,
                color = style.contentColor().copy(alpha = 0.7f),
            )
        }

        if (style.showDescription && product.description.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = product.description,
                style = MaterialTheme.typography.bodySmall,
                color = style.contentColor().copy(alpha = 0.85f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = currencyFormat.format(product.averagePrice),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = style.contentColor(),
        )
    }
}