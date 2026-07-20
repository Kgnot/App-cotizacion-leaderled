package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.CreateProductViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.products.ProductPriceHistoryChart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProductScreen(
    navController: NavHostController,
    viewModel: CreateProductViewModel = hiltViewModel(),
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val localPath = viewModel.imageStorage.store(uri, viewModel.currentId)
            viewModel.onPhotoPicked(localPath)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Editar Producto" else "Nuevo Producto") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Imagen del Producto
            Text("Imagen del Producto", style = MaterialTheme.typography.titleSmall)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (viewModel.photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = viewModel.photoUrl,
                        contentDescription = "Foto producto",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp))
                    )
                }
                Column(verticalArrangement = Arrangement.Center) {
                    Button(onClick = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Text(if (viewModel.photoUrl.isNotBlank()) "Cambiar Imagen" else "Subir Imagen")
                    }
                    if (viewModel.photoUrl.isNotBlank()) {
                        TextButton(onClick = viewModel::clearPhoto) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // 2. Datos del Producto
            OutlinedTextField(value = viewModel.description, onValueChange = { viewModel.description = it }, label = { Text("Descripción *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = viewModel.brand, onValueChange = { viewModel.brand = it }, label = { Text("Marca") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            viewModel.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            // AQUÍ INTEGRAMOS LA GRÁFICA (Solo si está editando y tiene historial)
            if (viewModel.isEditing && viewModel.priceHistory.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                // Llamamos a la gráfica que dibuja el Canvas
                ProductPriceHistoryChart(history = viewModel.priceHistory)

                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))
            }

            Spacer(Modifier.weight(1f))

            // 4. Botón de Guardar
            Button(
                onClick = { if (viewModel.save()) navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (viewModel.isEditing) "Actualizar Producto" else "Guardar Producto") }
        }
    }
}