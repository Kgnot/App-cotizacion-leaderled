package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.services.PopularityTier
import com.leaderled.cotizacionesapp.domain.services.popularity
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.ProductsViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.products.ProductCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.products.ProductSearchField
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.products.ProductsSummaryChip
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProductsScreen(
    navController: NavHostController,
    viewModel: ProductsViewModel = hiltViewModel(),
) {
    val locale = remember { Locale.Builder().setLanguage("es").setRegion("CO").build() }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(locale) }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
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
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Si está cargando de la nube, muestra la rueda aquí
            if (viewModel.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                Column(Modifier.fillMaxSize()) {
                    // Header con buscador y chips
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                        val destacados = viewModel.filteredProducts.count {
                            val tier = it.popularity().tier
                            tier == PopularityTier.HIGHLY || tier == PopularityTier.STAR
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ProductsSummaryChip(label = "Productos", value = "${viewModel.filteredProducts.size}", modifier = Modifier.weight(1f))
                            ProductsSummaryChip(label = "Destacados", value = "$destacados", modifier = Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(16.dp))

                        ProductSearchField(
                            query = viewModel.searchQuery,
                            onQueryChange = viewModel::onSearchQueryChange,
                        )
                    }

                    if (viewModel.filteredProducts.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Aún no hay productos registrados.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(viewModel.filteredProducts, key = { it.id }) { product ->
                                ProductCard(
                                    product = product,
                                    currencyFormat = currencyFormat,
                                    onEdit = { navController.navigate(Screen.CreateProduct.createRoute(product.id)) },
                                    onDelete = { viewModel.deleteProduct(product.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}