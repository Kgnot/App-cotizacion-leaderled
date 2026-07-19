package com.leaderled.cotizacionesapp.infrastructure.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.BrandGreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.BrandGreenSoft
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.SurfaceOffWhite
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.TextCharcoal

enum class HomeActionEmphasis { PRIMARY, SECONDARY }

/** Reusable big tappable action for the home screen. Primary = the standout "Cotizaciones" action. */
@Composable
fun HomeActionButton(
    label: String,
    icon: ImageVector,
    emphasis: HomeActionEmphasis,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (emphasis == HomeActionEmphasis.PRIMARY) BrandGreen else SurfaceOffWhite
    val contentColor = if (emphasis == HomeActionEmphasis.PRIMARY) SurfaceOffWhite else TextCharcoal
    val iconBackground = if (emphasis == HomeActionEmphasis.PRIMARY) SurfaceOffWhite.copy(alpha = 0.18f) else BrandGreenSoft

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 20.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = if (emphasis == HomeActionEmphasis.PRIMARY) SurfaceOffWhite else BrandGreen)
        }
        Spacer(Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = contentColor)
    }
}