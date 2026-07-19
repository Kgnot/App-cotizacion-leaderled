package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(navController: NavHostController) {
    val container = LocalAppContainer.current

    // Cargamos TODOS los productos una sola vez al entrar a la pantalla
    val allProducts = remember { container.listProducts() }
    var searchQuery by remember { mutableStateOf("") }

    // Filtramos en memoria basados en lo que el usuario escriba
    val filteredProducts = if (searchQuery.isBlank()) {
        allProducts
    } else {
        allProducts.filter { product ->
            product.description.contains(searchQuery, ignoreCase = true) ||
                    product.brand.contains(searchQuery, ignoreCase = true)
        }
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

            // Barra de búsqueda (No usamos AutocompleteTextField aquí porque
            // no queremos que se cierre al escribir, queremos que filtre la lista)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar producto o marca...") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            if (filteredProducts.isEmpty()) {
                Text(
                    text = if (searchQuery.isBlank()) "Aún no hay productos registrados." else "No se encontraron resultados para '$searchQuery'.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn {
                    items(filteredProducts, key = { it.id }) { product ->
                        ListItem(
                            headlineContent = { Text(product.description) },
                            supportingContent = {
                                if (product.brand.isNotBlank()) {
                                    Text(product.brand)
                                }
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}