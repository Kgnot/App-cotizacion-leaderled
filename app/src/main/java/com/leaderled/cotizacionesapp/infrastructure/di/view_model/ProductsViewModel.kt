package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.leaderled.cotizacionesapp.application.usecase.DeleteProductUseCase
import com.leaderled.cotizacionesapp.application.usecase.ListProductsUseCase
import com.leaderled.cotizacionesapp.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val listProducts: ListProductsUseCase,
    private val deleteProduct: DeleteProductUseCase,
) : ViewModel() {

    var products by mutableStateOf(listProducts())
        private set

    var searchQuery by mutableStateOf("")
        private set
    var isLoading by mutableStateOf(false) // Estado de carga de la UI - cambiar a true
        private set

    init {
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun refresh() {

        products = listProducts()

    }

    fun deleteProduct(id: String) {
        val result = deleteProduct.invoke(id)
        if (result.isSuccess) refresh()
    }

    // Derivado — la pantalla no filtra, solo lee esto
    val filteredProducts: List<Product>
        get() = if (searchQuery.isBlank()) products
        else products.filter { it.description.contains(searchQuery, ignoreCase = true) }

}