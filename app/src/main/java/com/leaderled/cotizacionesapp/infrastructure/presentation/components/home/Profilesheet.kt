package com.leaderled.cotizacionesapp.infrastructure.presentation.components.home


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Colores disponibles para el avatar. Sin fotos ni login: es solo un identificador visual local.
val profileAvatarColors = listOf(
    Color(0xFF1565C0), Color(0xFF6A1B9A), Color(0xFF2E7D32),
    Color(0xFFEF6C00), Color(0xFFD84315), Color(0xFF00838F),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(
    name: String,
    selectedColor: Color,
    onNameChange: (String) -> Unit,
    onColorSelected: (Color) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text("Tu perfil")
            Spacer(Modifier.height(4.dp))
            Text("Solo se guarda en este dispositivo, sin cuenta ni inicio de sesión.")
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Spacer(Modifier.height(16.dp))
            Text("Color de avatar")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                profileAvatarColors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable { onColorSelected(color) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (color == selectedColor) {
                            Text("✓", color = Color.White)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text("Guardar")
            }
        }
    }


}