package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.leaderled.cotizacionesapp.application.usecase.GetTopClientsUseCase
import com.leaderled.cotizacionesapp.domain.model.ClientStats
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTopClients: GetTopClientsUseCase,
) : ViewModel() {

    var stats by mutableStateOf<List<ClientStats>>(emptyList())
        private set

    init {
        refresh()
    }

    fun refresh() {
        stats = getTopClients(5)
    }
}