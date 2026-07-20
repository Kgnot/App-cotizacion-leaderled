package com.leaderled.cotizacionesapp.infrastructure.di.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderled.cotizacionesapp.application.usecase.worker.ProcessPendingEmbeddingsUseCase
import com.leaderled.cotizacionesapp.infrastructure.di.AppSettings
import com.leaderled.cotizacionesapp.infrastructure.persitence.CouchbaseDatabaseProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    val appSettings: AppSettings,
    private val processPendingEmbeddings: ProcessPendingEmbeddingsUseCase,
) : ViewModel() {

    var selectedTemplate by mutableStateOf(appSettings.getSelectedTemplate())
        private set

    var isSyncing by mutableStateOf(false)
        private set

    fun selectTemplate(template: String) {
        selectedTemplate = template
        appSettings.setSelectedTemplate(template)
    }

    fun syncPendingVectors() {
        viewModelScope.launch {
            isSyncing = true
            processPendingEmbeddings.execute()
            isSyncing = false
        }
    }

    fun clearDatabase() {
        CouchbaseDatabaseProvider.resetDatabase()
    }

    fun clearPdfs(pdfsFolder: File) {
        if (pdfsFolder.exists() && pdfsFolder.isDirectory) {
            pdfsFolder.listFiles()?.forEach { it.delete() }
        }
    }
}