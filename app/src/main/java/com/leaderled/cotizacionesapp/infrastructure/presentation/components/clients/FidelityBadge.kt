package com.leaderled.cotizacionesapp.infrastructure.presentation.components.clients

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.domain.services.FidelityTier

@Composable
fun fidelityColor(tier: FidelityTier): Color = when (tier) {
    FidelityTier.EXCELLENT -> Color(0xFF1BA122)
    FidelityTier.GOOD -> Color(0xFF548334)
    FidelityTier.REGULAR -> Color(0xFFEAA637)
    FidelityTier.LOW -> Color(0xFFBD3535)
    FidelityTier.NEW -> Color(0xFF7E7E7E)
}

@Composable
fun FidelityBadge(tier: FidelityTier, modifier: Modifier = Modifier) {
    val color = fidelityColor(tier)
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.85f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(tier.label, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}