package com.leaderled.cotizacionesapp.infrastructure.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Quotes : Screen("quotes")
    data object Clients : Screen("clients")
    data object Products : Screen("products")

    data object Settings : Screen("settings")

    //    extra
    data object CreateClient : Screen("create_client") {
        fun createRoute(clientId: String? = null) = if (clientId != null) "create_client?clientId=$clientId" else "create_client"
    }
    data object CreateProduct : Screen("create_product") {
        fun createRoute(productId: String? = null) = if (productId != null) "create_product?productId=$productId" else "create_product"
    }

    data object CreateQuote : Screen("create_quote") {
        fun createRoute(quoteId: String? = null) =
            if (quoteId != null) "create_quote?quoteId=$quoteId" else "create_quote"
    }


}