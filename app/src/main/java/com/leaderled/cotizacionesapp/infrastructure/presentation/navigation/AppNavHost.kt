package com.leaderled.cotizacionesapp.infrastructure.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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


private val screensWithChrome = setOf(Screen.Home.route, Screen.Quotes.route, Screen.Clients.route, Screen.Products.route)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var isAiChatOpen by remember { mutableStateOf(false) }
    val showChrome = currentRoute in screensWithChrome

    Scaffold(
        bottomBar = { if (showChrome) AppBottomNavBar(navController, currentRoute) },
        floatingActionButton = { if (showChrome) AiAssistantFab(onClick = { isAiChatOpen = true }) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = androidx.compose.ui.Modifier.padding(innerPadding),
        ) {
            composable(Screen.Splash.route) { SplashScreen(onFinished = { navigateAndClearSplash(navController) }) }
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Quotes.route) { QuotesScreen(navController) }
            composable(Screen.Clients.route) { ClientsScreen(navController) }
            composable(Screen.Products.route) { ProductsScreen(navController) }
//            Create
            composable(Screen.CreateQuote.route) { CreateQuoteScreen(navController) }
            composable(Screen.CreateClient.route) { CreateClientScreen(navController) }
            composable(Screen.CreateProduct.route) { CreateProductScreen(navController) }
            composable(Screen.Settings.route) { SettingsScreen(navController) }
            //
            composable(
                route = Screen.CreateQuote.route + "?quoteId={quoteId}",
                arguments = listOf(navArgument("quoteId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { backStackEntry ->
                val quoteId = backStackEntry.arguments?.getString("quoteId")
                CreateQuoteScreen(navController = navController, quoteId = quoteId)
            }
            composable(
                route = Screen.CreateClient.route + "?clientId={clientId}",
                arguments = listOf(navArgument("clientId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { backStackEntry ->
                val clientId = backStackEntry.arguments?.getString("clientId")
                CreateClientScreen(navController = navController, clientId = clientId)
            }
            composable(
                route = Screen.CreateProduct.route + "?productId={productId}",
                arguments = listOf(navArgument("productId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId")
                CreateProductScreen(navController = navController, productId = productId)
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