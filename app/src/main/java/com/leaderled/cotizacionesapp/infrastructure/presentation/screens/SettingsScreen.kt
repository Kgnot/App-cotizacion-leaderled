package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.di.AppSettings
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.SettingsViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavHostController,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    var showClearDbDialog by remember { mutableStateOf(false) }
    var showClearPdfDialog by remember { mutableStateOf(false) }

    if (showClearDbDialog) {
        ConfirmationDialog(
            title = "Eliminar Base de Datos",
            message = "¿Estás seguro? Esto borrará todos los clientes, productos y cotizaciones de forma permanente.",
            onConfirm = { viewModel.clearDatabase(); showClearDbDialog = false },
            onDismiss = { showClearDbDialog = false }
        )
    }

    if (showClearPdfDialog) {
        ConfirmationDialog(
            title = "Eliminar PDFs",
            message = "¿Estás seguro? Esto borrará todos los archivos PDF de cotizaciones generados en el dispositivo.",
            onConfirm = {
                viewModel.clearPdfs(File(context.getExternalFilesDir(null), "pdfs"))
                showClearPdfDialog = false
            },
            onDismiss = { showClearPdfDialog = false }
        )
    }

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
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SettingsSectionHeader(title = "Plantilla de PDF")
            Column(Modifier.selectableGroup()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = (viewModel.selectedTemplate == AppSettings.TEMPLATE_CORPORATE),
                            onClick = { viewModel.selectTemplate(AppSettings.TEMPLATE_CORPORATE) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = (viewModel.selectedTemplate == AppSettings.TEMPLATE_CORPORATE),
                        onClick = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Corporativa",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Diseño formal con tablas, bordes verdes y firma.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = (viewModel.selectedTemplate == AppSettings.TEMPLATE_MINIMALIST),
                            onClick = { viewModel.selectTemplate(AppSettings.TEMPLATE_MINIMALIST) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = (viewModel.selectedTemplate == AppSettings.TEMPLATE_MINIMALIST),
                        onClick = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Minimalista",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Diseño limpio, moderno, sin bordes pesados.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = (viewModel.selectedTemplate == AppSettings.TEMPLATE_MODERN),
                            onClick = { viewModel.selectTemplate(AppSettings.TEMPLATE_MODERN) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = (viewModel.selectedTemplate == AppSettings.TEMPLATE_MODERN),
                        onClick = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Moderna",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Una plantilla con proposito de verse de hoy, moderna, y gran actitud.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            SettingsSectionHeader(title = "Sincronización e Inteligencia Artificial")

            Button(
                onClick = viewModel::syncPendingVectors,
                enabled = !viewModel.isSyncing,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                if (viewModel.isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Procesando con IA...")
                } else {
                    Text("Sincronizar Vectores (IA)")
                }
            }
            Text(
                "Busca productos que no fueron procesados por la IA y genera sus embeddings para búsquedas semánticas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { viewModel.syncWhitCloud() },
                enabled = !viewModel.isCloudSyncing,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.CloudUpload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Sincronizar con la Nube")
            }
            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { viewModel.recalculateStats() },
                enabled = !viewModel.isRecalculating,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                if (viewModel.isRecalculating) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Recalculando...")
                } else {
                    Text("Recalcular Estadísticas")
                }
            }
            Text(
                "Útil si tus cuentas o ingresos en el Home no cuadran con el historial.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SettingsSectionHeader(title = "Zona de Peligro")

            OutlinedButton(
                onClick = { showClearPdfDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Eliminar todos los PDFs generados")
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { showClearDbDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.DeleteForever,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Eliminar Toda la Base de Datos")
            }
            Text(
                "Esto eliminará clientes, productos y cotizaciones de forma permanente.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    HorizontalDivider()
}

@Composable
private fun ConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        title = { Text(title) },
        text = { Text(message) },
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Sí, Eliminar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}