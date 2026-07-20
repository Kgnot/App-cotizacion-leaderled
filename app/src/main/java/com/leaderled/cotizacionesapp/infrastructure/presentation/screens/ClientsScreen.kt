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
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    var clients by remember { mutableStateOf(container.listClients()) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredClients = if (searchQuery.isBlank()) clients else clients.filter {
        it.name.contains(searchQuery, ignoreCase = true)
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
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery, onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar cliente...") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            if (filteredClients.isEmpty()) {
                Text("Aún no hay clientes registrados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredClients, key = { it.id }) { client ->
                        BentoClientCard(
                            client = client,
                            onEdit = { navController.navigate(Screen.CreateClient.createRoute(client.id)) },
                            onDelete = {
                                val result = container.deleteClient(client.id)
                                if (result.isSuccess) clients = container.listClients()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BentoClientCard(client: Client, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column {
            if (client.photoUrl.isNotBlank()) {
                AsyncImage(model = client.photoUrl, contentDescription = client.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(100.dp))
            } else {
                Box(Modifier.fillMaxWidth().height(60.dp), contentAlignment = Alignment.Center) {
                    Text("Sin Logo", style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(Modifier.padding(12.dp)) {
                Text(client.name, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                if (client.city.isNotBlank()) Text(client.city, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp)) }
                    Spacer(Modifier.width(4.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}