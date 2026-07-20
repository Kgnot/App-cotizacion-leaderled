package com.leaderled.cotizacionesapp.infrastructure.storage

import android.content.Context
import android.net.Uri
import com.leaderled.cotizacionesapp.application.port.out.ImagePort
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

class LocalImageStorage @Inject constructor(
    @ApplicationContext
    private val context: Context
) : ImagePort {

    // Directorio privado de la app para guardar imágenes
    private val imageDir = File(context.filesDir, "images").apply { mkdirs() }

    override fun store(uri: Uri, ownerId: String): String {
        // Generamos un nombre de archivo único basado en el ID del cliente/producto
        val fileName = "${ownerId}.jpg"
        val destinationFile = File(imageDir, fileName)

        try {
            // Copiar el contenido del Uri al almacenamiento local de la app
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(destinationFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: return ""
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }

        // Devolvemos la ruta absoluta del archivo guardado (Ej: /data/user/0/.../files/images/client_x.jpg)
        return destinationFile.absolutePath
    }

    override fun load(path: String): Uri? {
        // Convertimos la ruta guardada en Couchbase de vuelta a un Uri para Coil/Compose
        val file = File(path)
        return if (file.exists()) Uri.fromFile(file) else null
    }
}