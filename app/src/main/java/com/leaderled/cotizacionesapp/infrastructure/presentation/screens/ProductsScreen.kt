package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.infrastructure.presentation.LocalAppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }

    LaunchedEffect(Unit) {
        products = container.searchProducts("")
    }

    Scaffold(
        topBar = {
            ScreenTopBar(
                title = "Productos",
                onAddClick = { navController.navigate(Screen.CreateProduct.route) },
                addContentDescription = "Nuevo producto",
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            if (products.isEmpty()) {
                Text("Aún no hay productos registrados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(products, key = { it.id }) { product -> // Cambié a objetos Product
                        ListItem(
                            headlineContent = { Text(product.description) },
                            supportingContent = { Text(product.brand) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}