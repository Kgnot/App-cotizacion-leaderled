package com.leaderled.cotizacionesapp.infrastructure.presentation.components.products

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.model.PopularityTier

@Composable
fun popularityColor(tier: PopularityTier): Color = when (tier) {
    PopularityTier.STAR -> Color(0xFFEF6C00)
    PopularityTier.HIGHLY -> Color(0xFF2E7D32)
    PopularityTier.POPULAR -> Color(0xFF558B2F)
    PopularityTier.UNDERRATED -> Color(0xFF757575)
    PopularityTier.NEW -> Color(0xFF1565C0)
}

@Composable
fun PopularityBadge(tier: PopularityTier, modifier: Modifier = Modifier) {
    val color = popularityColor(tier)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.85f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(tier.label, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}