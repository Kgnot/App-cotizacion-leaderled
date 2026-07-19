package com.leaderled.cotizacionesapp.infrastructure.presentation.components




import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen


private data class NavEntry(val screen: Screen, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val bottomNavEntries = listOf(
    NavEntry(Screen.Home, "Inicio", Icons.Default.Home),
    NavEntry(Screen.Quotes, "Cotizaciones", Icons.AutoMirrored.Filled.ReceiptLong),
    NavEntry(Screen.Clients, "Clientes", Icons.Default.People),
    NavEntry(Screen.Products, "Productos", Icons.Default.Inventory2),
)

@Composable
fun AppBottomNavBar(navController: NavHostController, currentRoute: String?) {
    NavigationBar {
        bottomNavEntries.forEach { entry ->
            NavigationBarItem(
                selected = currentRoute == entry.screen.route,
                onClick = {
                    navController.navigate(entry.screen.route) {
                        popUpTo(Screen.Home.route)
                        launchSingleTop = true
                    }
                },
                icon = { Icon(entry.icon, contentDescription = entry.label) },
                label = { Text(entry.label) },
            )
        }
    }
}