package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.PopularityTier
import com.leaderled.cotizacionesapp.domain.model.popularity
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.ProductsViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.products.BentoProductCard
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

            val destacados = viewModel.filteredProducts.count {
                val tier = it.popularity().tier
                tier == PopularityTier.HIGHLY || tier == PopularityTier.STAR
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductsSummaryChip(label = "Productos", value = "${viewModel.filteredProducts.size}", modifier = Modifier.weight(1f))
                ProductsSummaryChip(label = "Destacados", value = "$destacados", modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))

            ProductSearchField(
                query = viewModel.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
            )
            Spacer(Modifier.height(12.dp))

            if (viewModel.filteredProducts.isEmpty()) {
                Text("Aún no hay productos registrados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(viewModel.filteredProducts, key = { it.id }) { product ->
                        BentoProductCard(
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