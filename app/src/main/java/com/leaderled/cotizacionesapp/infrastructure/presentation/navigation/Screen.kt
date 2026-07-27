package com.leaderled.cotizacionesapp.infrastructure.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Quotes : Screen("quotes")
    data object Clients : Screen("clients")
    data object Products : Screen("products")
    data object Settings : Screen("settings")
    data object Receivables : Screen("receivables")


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
    data object CreateReceivable : Screen("create_receivable") {
        fun createRoute(id: String? = null, quoteId: String? = null): String {
            val params = mutableListOf<String>()
            id?.let { params.add("id=$it") }
            quoteId?.let { params.add("quoteId=$it") }
            return if (params.isEmpty()) "create_receivable" else "create_receivable?${params.joinToString("&")}"
        }
    }
    // details
    data object ClientDetail : Screen("client_detail") {
        fun createRoute(clientId: String) = "client_detail?clientId=$clientId"
    }
    data object QuoteDetail : Screen("quote_detail") {
        fun createRoute(quoteId: String) = "quote_detail?quoteId=$quoteId"
    }


}