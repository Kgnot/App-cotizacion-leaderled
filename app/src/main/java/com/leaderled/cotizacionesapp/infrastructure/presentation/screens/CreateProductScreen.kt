package com.leaderled.cotizacionesapp.infrastructure.presentation.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ImagePickerField

/**
 * TODO: There's no Product domain model / repository yet (see ProductsScreen).
 * This form is UI-only for now — nothing is persisted on save.
 */
@Composable
fun CreateProductScreen(navController: NavHostController) {
    var description by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text("Nuevo producto", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(20.dp))

            ImagePickerField(imageUri = imageUri, onImagePicked = { imageUri = it })

            Spacer(Modifier.height(20.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, placeholder = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = brand, onValueChange = { brand = it }, placeholder = { Text("Marca") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = {
                    if (description.isBlank()) {
                        errorMessage = "La descripción es obligatoria"
                        return@Button
                    }
                    // TODO: wire to a real ProductRepository once it exists.
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Guardar producto") }

            errorMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}