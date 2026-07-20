package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.FidelityTier
import com.leaderled.cotizacionesapp.domain.model.fidelity
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.ClientsViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.clients.BentoClientCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.clients.ClientSearchField
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.clients.ClientsSummaryChip
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen

@Composable
fun ClientsScreen(
    navController: NavHostController,
    viewModel: ClientsViewModel = hiltViewModel(),
) {
    Scaffold(
        topBar = {
            ScreenTopBar(
                title = "Clientes",
                onAddClick = { navController.navigate(Screen.CreateClient.createRoute()) },
                addContentDescription = "Nuevo cliente",
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {

            val confiables = viewModel.filteredClients.count {
                val tier = it.fidelity().tier
                tier == FidelityTier.GOOD || tier == FidelityTier.EXCELLENT
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ClientsSummaryChip(label = "Clientes", value = "${viewModel.filteredClients.size}", modifier = Modifier.weight(1f))
                ClientsSummaryChip(label = "Confiables", value = "$confiables", modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))

            ClientSearchField(
                query = viewModel.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
            )
            Spacer(Modifier.height(12.dp))

            if (viewModel.filteredClients.isEmpty()) {
                Text("Aún no hay clientes registrados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(viewModel.filteredClients, key = { it.id }) { client ->
                        BentoClientCard(
                            client = client,
                            onEdit = { navController.navigate(Screen.CreateClient.createRoute(client.id)) },
                            onDelete = { viewModel.deleteClient(client.id) },
                        )
                    }
                }
            }
        }
    }
}