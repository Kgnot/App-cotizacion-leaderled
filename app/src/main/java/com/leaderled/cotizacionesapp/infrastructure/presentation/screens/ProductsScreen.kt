package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    var products by remember { mutableStateOf(container.listProducts()) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredProducts = if (searchQuery.isBlank()) products else products.filter {
        it.description.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            ScreenTopBar(
                title = "Productos",
                onAddClick = { navController.navigate(Screen.CreateProduct.createRoute()) },
                addContentDescription = "Nuevo producto",
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery, onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar producto...") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            if (filteredProducts.isEmpty()) {
                Text("Aún no hay productos registrados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2), // 2 columnas estilo Bento/Pinterest
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts, key = { it.id }) { product ->
                        BentoProductCard(
                            product = product,
                            onEdit = { navController.navigate(Screen.CreateProduct.createRoute(product.id)) },
                            onDelete = {
                                val result = container.deleteProduct(product.id)
                                if (result.isSuccess) products = container.listProducts()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BentoProductCard(product: Product, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column {
            if (product.photoUrl.isNotBlank()) {
                AsyncImage(model = product.photoUrl, contentDescription = product.description, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(120.dp))
            } else {
                Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                    Text("Sin Imagen", style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(Modifier.padding(12.dp)) {
                Text(product.description, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                if (product.brand.isNotBlank()) Text(product.brand, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp)) }
                    Spacer(Modifier.width(4.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}