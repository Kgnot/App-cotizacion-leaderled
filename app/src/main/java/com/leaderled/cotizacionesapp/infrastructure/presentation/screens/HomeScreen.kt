package com.leaderled.cotizacionesapp.infrastructure.presentation.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AppLogo
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.HomeActionButton
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.HomeActionEmphasis
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen


@Composable
fun HomeScreen(navController: NavHostController) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Hola", style = MaterialTheme.typography.headlineSmall)
                    Text("¿Qué necesitas hacer hoy?", style = MaterialTheme.typography.bodyMedium)
                }
                AppLogo()
            }

            Spacer(Modifier.height(32.dp))

            HomeActionButton(
                label = "Cotizaciones",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                emphasis = HomeActionEmphasis.PRIMARY,
                onClick = { navController.navigate(Screen.Quotes.route) },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                HomeActionButton(
                    label = "Clientes",
                    icon = Icons.Default.People,
                    emphasis = HomeActionEmphasis.SECONDARY,
                    onClick = { navController.navigate(Screen.Clients.route) },
                    modifier = Modifier.weight(1f),
                )
                HomeActionButton(
                    label = "Productos",
                    icon = Icons.Default.Inventory2,
                    emphasis = HomeActionEmphasis.SECONDARY,
                    onClick = { navController.navigate(Screen.Products.route) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}