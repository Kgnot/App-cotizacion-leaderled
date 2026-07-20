package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.leaderled.cotizacionesapp.application.port.`in`.ClientRepository
import com.leaderled.cotizacionesapp.application.usecase.CreateClientUseCase
import com.leaderled.cotizacionesapp.domain.model.Client
import com.leaderled.cotizacionesapp.infrastructure.storage.LocalImageStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateClientViewModel @Inject constructor(
    private val clientRepository: ClientRepository,
    private val createClient: CreateClientUseCase,
    val imageStorage: LocalImageStorage,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val clientId: String? = savedStateHandle["clientId"]
    val isEditing: Boolean = clientId != null

    private val existingClient: Client? = clientId?.let { clientRepository.findById(it) }

    val currentId: String = existingClient?.id ?: "client_${UUID.randomUUID()}"

    var name by mutableStateOf(existingClient?.name ?: "")
    var contactPerson by mutableStateOf(existingClient?.contactPerson ?: "")
    var email by mutableStateOf(existingClient?.email ?: "")
    var taxId by mutableStateOf(existingClient?.taxId ?: "")
    var phone by mutableStateOf(existingClient?.phone ?: "")
    var address by mutableStateOf(existingClient?.address ?: "")
    var city by mutableStateOf(existingClient?.city ?: "")
    var photoUrl by mutableStateOf(existingClient?.photoUrl ?: "")

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onPhotoPicked(localPath: String?) {
        if (!localPath.isNullOrBlank()) {
            photoUrl = localPath
        } else {
            errorMessage = "Error al guardar la imagen localmente"
        }
    }

    fun clearPhoto() {
        photoUrl = ""
    }

    /** @return true si guardó correctamente y la pantalla debe navegar hacia atrás */
    fun save(): Boolean {
        if (name.isBlank()) {
            errorMessage = "El nombre es obligatorio"
            return false
        }
        val client = Client(
            id = currentId,
            name = name, contactPerson = contactPerson, email = email,
            taxId = taxId, phone = phone, address = address, city = city, photoUrl = photoUrl
        )
        if (isEditing) clientRepository.save(client) else createClient(client)
        return true
    }
}