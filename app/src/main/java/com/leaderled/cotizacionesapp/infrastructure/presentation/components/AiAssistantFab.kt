package com.leaderled.cotizacionesapp.infrastructure.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.BrandGreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.SurfaceOffWhite

@Composable
fun AiAssistantFab(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = BrandGreen,
        contentColor = SurfaceOffWhite,
    ) {
        Icon(Icons.Default.AutoAwesome, contentDescription = "Preguntar a la IA")
    }
}