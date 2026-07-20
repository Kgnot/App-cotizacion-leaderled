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
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.CreateClientViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateClientScreen(
    navController: NavHostController,
    viewModel: CreateClientViewModel = hiltViewModel(),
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
                title = { Text(if (viewModel.isEditing) "Editar Cliente" else "Nuevo Cliente") },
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
            Text("Logo / Foto del Cliente", style = MaterialTheme.typography.titleSmall)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (viewModel.photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = viewModel.photoUrl,
                        contentDescription = "Foto cliente",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp))
                    )
                }
                Column(verticalArrangement = Arrangement.Center) {
                    Button(onClick = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Text(if (viewModel.photoUrl.isNotBlank()) "Cambiar Foto" else "Subir Foto")
                    }
                    if (viewModel.photoUrl.isNotBlank()) {
                        TextButton(onClick = viewModel::clearPhoto) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(value = viewModel.name, onValueChange = { viewModel.name = it }, label = { Text("Nombre / Razón Social *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = viewModel.taxId, onValueChange = { viewModel.taxId = it }, label = { Text("NIT / CC") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = viewModel.contactPerson, onValueChange = { viewModel.contactPerson = it }, label = { Text("Persona de contacto") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = viewModel.email, onValueChange = { viewModel.email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = viewModel.phone, onValueChange = { viewModel.phone = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = viewModel.address, onValueChange = { viewModel.address = it }, label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = viewModel.city, onValueChange = { viewModel.city = it }, label = { Text("Ciudad") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            viewModel.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { if (viewModel.save()) navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (viewModel.isEditing) "Actualizar Cliente" else "Guardar Cliente") }
        }
    }
}