package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.leaderled.cotizacionesapp.application.port.`in`.ProductRepository
import com.leaderled.cotizacionesapp.domain.model.PriceHistory
import com.leaderled.cotizacionesapp.domain.model.Product
import com.leaderled.cotizacionesapp.infrastructure.storage.LocalImageStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateProductViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    val imageStorage: LocalImageStorage,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val productId: String? = savedStateHandle["productId"]

    val isEditing: Boolean = productId != null

    private val existingProduct: Product? = productId?.let { productRepository.findById(it) }

    var priceHistory by mutableStateOf<List<PriceHistory>>(existingProduct?.priceHistory ?: emptyList())
        private set

    val currentId: String = existingProduct?.id ?: "prod_${UUID.randomUUID()}"

    var description by mutableStateOf(existingProduct?.description ?: "")
    var brand by mutableStateOf(existingProduct?.brand ?: "")
    var photoUrl by mutableStateOf(existingProduct?.photoUrl ?: "")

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

    fun save(): Boolean {
        if (description.isBlank()) {
            errorMessage = "La descripción es obligatoria"
            return false
        }
        val product = Product(
            id = currentId,
            description = description,
            brand = brand,
            photoUrl = photoUrl,
            embedding = existingProduct?.embedding ?: emptyList(),
            timesQuoted = existingProduct?.timesQuoted ?: 0,
            averagePrice = existingProduct?.averagePrice ?: 0.0,
            priceHistory = existingProduct?.priceHistory ?: emptyList()
        )
        productRepository.save(product)
        return true
    }
}