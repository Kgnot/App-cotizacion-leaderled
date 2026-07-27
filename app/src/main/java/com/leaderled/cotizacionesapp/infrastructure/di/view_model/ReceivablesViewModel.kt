package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.leaderled.cotizacionesapp.application.port.`in`.ReceivableRepository
import com.leaderled.cotizacionesapp.domain.model.Receivable
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ReceivablesViewModel @Inject constructor(
    private val receivableRepository: ReceivableRepository
) : ViewModel() {

    var receivables by mutableStateOf<List<Receivable>>(emptyList())
        private set

    init { loadReceivables() }

    fun loadReceivables() {
        receivables = receivableRepository.findAll()
    }
}