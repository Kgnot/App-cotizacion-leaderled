package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.clickable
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
import com.leaderled.cotizacionesapp.domain.services.FidelityTier
import com.leaderled.cotizacionesapp.domain.services.fidelity
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.ClientsViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.clients.ClientCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.clients.ClientSearchField
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.clients.ClientsSummaryChip
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen

@Composable
fun ClientsScreen(
    navController: NavHostController,
    viewModel: ClientsViewModel = hiltViewModel(),
) {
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
                title = "Clientes",
                onAddClick = { navController.navigate(Screen.CreateClient.createRoute()) },
                addContentDescription = "Nuevo cliente",
            )
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                Column(Modifier.fillMaxSize()) {
                    // Header con buscador y chips
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                        val confiables = viewModel.filteredClients.count {
                            val tier = it.fidelity().tier
                            tier == FidelityTier.GOOD || tier == FidelityTier.EXCELLENT
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ClientsSummaryChip(
                                label = "Clientes",
                                value = "${viewModel.filteredClients.size}",
                                modifier = Modifier.weight(1f)
                            )
                            ClientsSummaryChip(
                                label = "Confiables",
                                value = "$confiables",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        ClientSearchField(
                            query = viewModel.searchQuery,
                            onQueryChange = viewModel::onSearchQueryChange,
                        )
                    }

                    if (viewModel.filteredClients.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "Aún no hay clientes registrados.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(viewModel.filteredClients, key = { it.id }) { client ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            navController.navigate(
                                                Screen.ClientDetail.createRoute(client.id)
                                            )
                                        }
                                ) {
                                    ClientCard(
                                        client = client,
                                        onEdit = {
                                            navController.navigate(
                                                Screen.CreateClient.createRoute(client.id)
                                            )
                                        },
                                        onDelete = { viewModel.deleteClient(client.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}