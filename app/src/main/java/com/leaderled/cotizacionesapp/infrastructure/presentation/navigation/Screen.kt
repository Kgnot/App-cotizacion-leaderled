package com.leaderled.cotizacionesapp.infrastructure.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Quotes : Screen("quotes")
    data object Clients : Screen("clients")
    data object Products : Screen("products")

    data object Settings : Screen("settings")

    //    extra
    data object CreateQuote : Screen("create_quote")
    data object CreateClient : Screen("create_client")
    data object CreateProduct : Screen("create_product")
}