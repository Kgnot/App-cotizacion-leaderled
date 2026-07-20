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
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateClientScreen(navController: NavHostController, clientId: String? = null) {
    val container = LocalAppContainer.current
    val isEditing = clientId != null
    val existingClient = remember(clientId) { clientId?.let { container.getClientById(it) } }

    // Pre-generamos el ID si es nuevo, o usamos el existente si estamos editando.
    // No cambia después de la primera composición, así que no necesita ser mutableStateOf.
    val currentId = remember(clientId) { existingClient?.id ?: "client_${UUID.randomUUID()}" }

    var name by remember { mutableStateOf(existingClient?.name ?: "") }
    var contactPerson by remember { mutableStateOf(existingClient?.contactPerson ?: "") }
    var email by remember { mutableStateOf(existingClient?.email ?: "") }
    var taxId by remember { mutableStateOf(existingClient?.taxId ?: "") }
    var phone by remember { mutableStateOf(existingClient?.phone ?: "") }
    var address by remember { mutableStateOf(existingClient?.address ?: "") }
    var city by remember { mutableStateOf(existingClient?.city ?: "") }
    var photoUrl by remember { mutableStateOf(existingClient?.photoUrl ?: "") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Selector de imágenes moderno de Android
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
                title = { Text(if (isEditing) "Editar Cliente" else "Nuevo Cliente") },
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
            Text("Logo / Foto del Cliente", style = MaterialTheme.typography.titleSmall)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Foto cliente",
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
                        Text(if (photoUrl.isNotBlank()) "Cambiar Foto" else "Subir Foto")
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
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre / Razón Social *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = taxId, onValueChange = { taxId = it }, label = { Text("NIT / CC") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = contactPerson, onValueChange = { contactPerson = it }, label = { Text("Persona de contacto") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Ciudad") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "El nombre es obligatorio"
                        return@Button
                    }
                    val client = Client(
                        id = currentId,
                        name = name, contactPerson = contactPerson, email = email,
                        taxId = taxId, phone = phone, address = address, city = city, photoUrl = photoUrl
                    )
                    if (isEditing) container.updateClient(client) else container.createClient(client)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isEditing) "Actualizar Cliente" else "Guardar Cliente") }
        }
    }
}