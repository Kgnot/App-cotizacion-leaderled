package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.infrastructure.data.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    // Exponemos el estado directamente de DataStore a la UI
    val profileName: StateFlow<String> = userPreferences.profileName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val profileColorIndex: StateFlow<Int> = userPreferences.profileColorIndex
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Función para guardar desde la UI
    fun saveProfile(name: String, colorIndex: Int) {
        viewModelScope.launch {
            userPreferences.saveProfile(name, colorIndex)
        }
    }
}