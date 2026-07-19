package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.di.AppSettings
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val settings = container.appSettings

    // Leer la preferencia guardada
    var selectedTemplate by remember { mutableStateOf(settings.getSelectedTemplate()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Plantilla de PDF",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                "Selecciona el diseño visual que se utilizará para generar las cotizaciones en PDF.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Column(Modifier.selectableGroup()) {
                // Opción Corporativa
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = (selectedTemplate == AppSettings.TEMPLATE_CORPORATE),
                            onClick = {
                                selectedTemplate = AppSettings.TEMPLATE_CORPORATE
                                settings.setSelectedTemplate(AppSettings.TEMPLATE_CORPORATE)
                            },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = (selectedTemplate == AppSettings.TEMPLATE_CORPORATE),
                        onClick = null // Null porque el click lo maneja el Row
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Corporativa", style = MaterialTheme.typography.bodyLarge)
                        Text("Diseño formal con tablas, bordes y colores corporativos.", style = MaterialTheme.typography.bodySmall)
                    }
                }

                HorizontalDivider()

                // Opción Minimalista
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = (selectedTemplate == AppSettings.TEMPLATE_MINIMALIST),
                            onClick = {
                                selectedTemplate = AppSettings.TEMPLATE_MINIMALIST
                                settings.setSelectedTemplate(AppSettings.TEMPLATE_MINIMALIST)
                            },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = (selectedTemplate == AppSettings.TEMPLATE_MINIMALIST),
                        onClick = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Minimalista", style = MaterialTheme.typography.bodyLarge)
                        Text("Diseño limpio, moderno y sin bordes pesados.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}