package com.leaderled.cotizacionesapp.infrastructure.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.MoreSheet
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.ClientDetailScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.ClientsScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.CreateClientScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.CreateProductScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.CreateQuoteScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.CreateReceivableScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.HomeScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.ProductsScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.QuoteDetailScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.QuotesScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.ReceivablesScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.SettingsScreen
import com.leaderled.cotizacionesapp.infrastructure.presentation.screens.SplashScreen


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
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it / 3 }, animationSpec = tween(280)) +
                        fadeIn(animationSpec = tween(280))
            },
            exitTransition = {
                slideOutHorizontally(targetOffsetX = { -it / 4 }, animationSpec = tween(280)) +
                        fadeOut(animationSpec = tween(200))
            },
            popEnterTransition = {
                slideInHorizontally(initialOffsetX = { -it / 4 }, animationSpec = tween(280)) +
                        fadeIn(animationSpec = tween(280))
            },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it / 3 }, animationSpec = tween(280)) +
                        fadeOut(animationSpec = tween(200))
            },
        ) {
            // rutas de navegacion
            composable(Screen.Splash.route) { SplashScreen(navController = navController) }
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Quotes.route) { QuotesScreen(navController) }
            composable(Screen.Clients.route) { ClientsScreen(navController) }
            composable(Screen.Products.route) { ProductsScreen(navController) }
            composable(Screen.Receivables.route) { ReceivablesScreen(navController) }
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

            composable(
                route = Screen.QuoteDetail.route + "?quoteId={quoteId}",
                arguments = listOf(navArgument("quoteId") { type = NavType.StringType })
            ) {
                QuoteDetailScreen(navController = navController)
            }
            composable(
                route = Screen.ClientDetail.route + "?clientId={clientId}",
                arguments = listOf(navArgument("clientId") { type = NavType.StringType })
            ) {
                ClientDetailScreen(navController = navController)
            }
            //cuentas por cobrar
            composable(
                route = Screen.CreateReceivable.route + "?id={id}&quoteId={quoteId}",
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("quoteId") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) {
                CreateReceivableScreen(navController = navController)
            }


        }

        if (showMoreSheet) {
            MoreSheet(
                onDismiss = { showMoreSheet = false },
                onNavigateToReceivables = { navController.navigate(Screen.Receivables.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        if (isAiChatOpen) {
            AiChatSheet(onDismiss = { isAiChatOpen = false })
        }
    }
}