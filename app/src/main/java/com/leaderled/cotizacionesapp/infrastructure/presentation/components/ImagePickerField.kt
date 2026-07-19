package com.leaderled.cotizacionesapp.infrastructure.presentation.components


import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.leaderled.cotizacionesapp.infrastructure.presentation.theme.BrandGreenSoft

/**
 * Lets the user pick an image and preview it. Persisting it to local
 * storage is intentionally out of scope today — see domain.port.ImagePort
 * for where that adapter will plug in once we wire the backend.
 */
@Composable
fun ImagePickerField(imageUri: Uri?, onImagePicked: (Uri?) -> Unit, modifier: Modifier = Modifier) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        onImagePicked(uri)
    }

    Box(
        modifier = modifier
            .size(96.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(BrandGreenSoft)
            .clickable { launcher.launch(ActivityResultContracts.PickVisualMedia.ImageOnly.let { androidx.activity.result.PickVisualMediaRequest(it) }) },
        contentAlignment = Alignment.Center,
    ) {
        if (imageUri != null) {
            AsyncImage(model = imageUri, contentDescription = "Imagen seleccionada", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.AddAPhoto, contentDescription = "Agregar imagen")
                Text("Imagen", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}