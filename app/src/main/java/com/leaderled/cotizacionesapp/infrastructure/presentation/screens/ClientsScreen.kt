package com.leaderled.cotizacionesapp.infrastructure.presentation.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ScreenTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    var clients by remember { mutableStateOf<List<Client>>(emptyList()) }

    LaunchedEffect(Unit) { clients = container.listClients() }

    Scaffold(
        topBar = {
            ScreenTopBar(
                title = "Clientes",
                onAddClick = { navController.navigate(Screen.CreateClient.route) },
                addContentDescription = "Nuevo cliente",
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            if (clients.isEmpty()) {
                Text("Aún no hay clientes registrados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(clients, key = { it.id }) { client ->
                        ListItem(
                            headlineContent = { Text(client.name) },
                            supportingContent = { Text(client.city) },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}