package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.HomeViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AppLogo
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.DashboardTopClients
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.HomeActionButton
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.HomeActionEmphasis
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.StatCarouselItem
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.StatsCarousel
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val locale = remember { Locale.Builder().setLanguage("es").setRegion("CO").build() }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(locale) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh() // Vuelve a leer la base de datos
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val carouselItems = remember(viewModel.stats) {
        listOf(
            StatCarouselItem(
                icon = Icons.Default.People,
                label = "Clientes",
                value = "${viewModel.stats.size}",
                subtitle = "Con cotizaciones registradas",
                accentColor = Color(0xFF1565C0),
            ),
            StatCarouselItem(
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                label = "Cotizaciones totales",
                value = "${viewModel.stats.sumOf { it.quoteCount }}",
                subtitle = "Todas las cotizadas",
                accentColor = Color(0xFF6A1B9A),
            ),
            StatCarouselItem(
                icon = Icons.Default.CheckCircle,
                label = "Total precio cotizaciones",
                value = currencyFormat.format(viewModel.stats.sumOf { it.totalRevenue }),
                subtitle = "Acumulado histórico",
                accentColor = Color(0xFF2E7D32),
            ),
        )
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Hola", style = MaterialTheme.typography.headlineSmall)
                    Text("¿Qué necesitas hacer hoy?", style = MaterialTheme.typography.bodyMedium)
                }
                AppLogo()
            }

            Spacer(Modifier.height(24.dp))

            StatsCarousel(items = carouselItems, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(24.dp))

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

            Spacer(Modifier.height(28.dp))

            DashboardTopClients(stats = viewModel.stats, currencyFormat = currencyFormat)

            Spacer(Modifier.height(40.dp))

            OutlinedButton(
                onClick = { navController.navigate(Screen.Settings.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Configuración Avanzada")
            }
        }
    }
}