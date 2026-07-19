package com.leaderled.cotizacionesapp.infrastructure.presentation.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.presentation.core.LocalAppContainer
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.ImagePickerField

@Composable
fun CreateClientScreen(navController: NavHostController) {
    val container = LocalAppContainer.current

    var name by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var taxId by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(20.dp)
        ) {
            Text("Nuevo cliente", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(20.dp))

            ImagePickerField(imageUri = imageUri, onImagePicked = { imageUri = it })

            Spacer(Modifier.height(20.dp))
            OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Nombre / razón social") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = contactPerson, onValueChange = { contactPerson = it }, placeholder = { Text("Persona de contacto") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, placeholder = { Text("E-mail") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = taxId, onValueChange = { taxId = it }, placeholder = { Text("NIT") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = phone, onValueChange = { phone = it }, placeholder = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = address, onValueChange = { address = it }, placeholder = { Text("Dirección") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = city, onValueChange = { city = it }, placeholder = { Text("Ciudad") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "El nombre es obligatorio"
                        return@Button
                    }
                    // TODO: CreateClientUseCase only takes `name` today — extend it
                    // to accept the rest of these fields (contactPerson, email, taxId,
                    // phone, address, city) so this data actually gets saved.
                    container.createClient(name)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Guardar cliente") }

            errorMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}