package com.leaderled.cotizacionesapp.infrastructure.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AiAssistantFab
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AiChatSheet
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.AppBottomNavBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.ClientsScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.CreateClientScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.CreateProductScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.CreateQuoteScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.HomeScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.ProductsScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.QuotesScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.SettingsScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.SplashScreen

// ... (tus otros imports de pantallas)

private val screensWithChrome =
    setOf(Screen.Home.route, Screen.Quotes.route, Screen.Clients.route, Screen.Products.route)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var isAiChatOpen by remember { mutableStateOf(false) }
    val showChrome = currentRoute in screensWithChrome
    // para el menu de mas
    var showMoreSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showChrome) AppBottomNavBar(
                navController = navController,
                currentRoute = currentRoute,
                onMoreClick = { showMoreSheet = true } // Abrimos el sheet
            )
        },
        floatingActionButton = {
            if (showChrome) AiAssistantFab(onClick = { isAiChatOpen = true })
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            // ... (tus rutas se quedan exactamente igual)
            composable(Screen.Splash.route) { SplashScreen(onFinished = { navigateAndClearSplash(navController) }) }
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Quotes.route) { QuotesScreen(navController) }
            composable(Screen.Clients.route) { ClientsScreen(navController) }
            composable(Screen.Products.route) { ProductsScreen(navController) }
            composable(Screen.CreateQuote.route) { CreateQuoteScreen(navController) }
            composable(Screen.CreateClient.route) { CreateClientScreen(navController) }
            composable(Screen.CreateProduct.route) { CreateProductScreen(navController) }
            composable(Screen.Settings.route) { SettingsScreen(navController) }

            composable(
                route = Screen.CreateQuote.route + "?quoteId={quoteId}",
                arguments = listOf(navArgument("quoteId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { CreateQuoteScreen(navController = navController) }

            composable(
                route = Screen.CreateClient.route + "?clientId={clientId}",
                arguments = listOf(navArgument("clientId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { CreateClientScreen(navController = navController) }

            composable(
                route = Screen.CreateProduct.route + "?productId={productId}",
                arguments = listOf(navArgument("productId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { CreateProductScreen(navController = navController) }
        }

        if (showMoreSheet) {
            ModalBottomSheet(
                onDismissRequest = { showMoreSheet = false },
                sheetState = sheetState
            ) {
                Column(Modifier.padding(24.dp).fillMaxWidth()) {
                    Text("Más Opciones", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(16.dp))
                    // Aquí puedes poner los botones para ir a Configuración, etc.
                    Text("Configuración Avanzada", modifier = Modifier.padding(16.dp))
                    Text("Acerca de", modifier = Modifier.padding(16.dp))
                }
            }
        }

        if (isAiChatOpen) {
            AiChatSheet(onDismiss = { isAiChatOpen = false })
        }
    }
}

private fun navigateAndClearSplash(navController: NavHostController) {
    navController.navigate(Screen.Home.route) {
        popUpTo(Screen.Splash.route) { inclusive = true }
    }
}