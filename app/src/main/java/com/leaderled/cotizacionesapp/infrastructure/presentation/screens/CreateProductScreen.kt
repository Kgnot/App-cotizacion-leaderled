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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProductScreen(navController: NavHostController, productId: String? = null) {
    val container = LocalAppContainer.current
    val isEditing = productId != null
    val existingProduct = remember(productId) { productId?.let { container.getProductById(it) } }

    var currentId by remember { mutableStateOf(existingProduct?.id ?: "prod_${UUID.randomUUID()}") }
    var description by remember { mutableStateOf(existingProduct?.description ?: "") }
    var brand by remember { mutableStateOf(existingProduct?.brand ?: "") }
    var photoUrl by remember { mutableStateOf(existingProduct?.photoUrl ?: "") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val localPath = container.imageStorage.store(uri, currentId)
            if (localPath.isNotBlank()) {
                photoUrl = localPath
            } else {
                errorMessage = "Error al guardar la imagen localmente"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar Producto" else "Nuevo Producto") },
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
            // --- SECCIÓN DE FOTO ---
            Text("Imagen del Producto", style = MaterialTheme.typography.titleSmall)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Foto producto",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp))
                    )
                }
                Column(verticalArrangement = Arrangement.Center) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text(if (photoUrl.isNotBlank()) "Cambiar Imagen" else "Subir Imagen")
                    }
                    if (photoUrl.isNotBlank()) {
                        TextButton(onClick = { photoUrl = "" }) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // --- CAMPOS DE TEXTO ---
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Marca") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    if (description.isBlank()) {
                        errorMessage = "La descripción es obligatoria"
                        return@Button
                    }
                    val product = Product(
                        id = currentId,
                        description = description,
                        brand = brand,
                        photoUrl = photoUrl,
                        embedding = existingProduct?.embedding ?: emptyList()
                    )
                    container.updateProduct(product)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isEditing) "Actualizar Producto" else "Guardar Producto") }
        }
    }
}