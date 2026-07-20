package com.leaderled.cotizacionesapp.infrastructure.presentation.components


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.R

@Composable
fun AppLogo(modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 40.dp) {
    Image(
        painter = painterResource(id = R.drawable.leaderled_logo_2),
        contentDescription = "Leader Led",
        modifier = modifier.size(size),
    )
}