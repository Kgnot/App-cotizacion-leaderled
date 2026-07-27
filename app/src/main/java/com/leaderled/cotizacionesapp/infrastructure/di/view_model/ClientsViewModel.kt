package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.leaderled.cotizacionesapp.application.usecase.DeleteClientUseCase
import com.leaderled.cotizacionesapp.application.usecase.ListClientsUseCase
import com.leaderled.cotizacionesapp.domain.model.Client
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class ClientsViewModel @Inject constructor(
    private val listClients: ListClientsUseCase,
    private val deleteClient: DeleteClientUseCase,

    ) : ViewModel() {

    var clients by mutableStateOf<List<Client>>(emptyList())

    var searchQuery by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false) // Estado de carga de la UI
        private set

    init {
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun refresh() {
        clients = listClients()

    }

    fun deleteClient(id: String) {
        val result = deleteClient.invoke(id)
        if (result.isSuccess) refresh()
    }

    val filteredClients: List<Client>
        get() = if (searchQuery.isBlank()) clients
        else clients.filter { it.name.contains(searchQuery, ignoreCase = true) }
}