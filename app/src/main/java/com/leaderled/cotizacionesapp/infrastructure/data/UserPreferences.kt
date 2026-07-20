package com.leaderled.cotizacionesapp.infrastructure.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extensión para crear el DataStore fácilmente
private val Context.dataStore by preferencesDataStore(name = "user_settings")

class UserPreferences(private val context: Context) {
    private val NAME_KEY = stringPreferencesKey("profile_name")
    private val COLOR_KEY = intPreferencesKey("profile_color_index")

    val profileName: Flow<String> = context.dataStore.data.map { it[NAME_KEY] ?: "" }
    val profileColorIndex: Flow<Int> = context.dataStore.data.map { it[COLOR_KEY] ?: 0 }

    suspend fun saveProfile(name: String, colorIndex: Int) {
        context.dataStore.edit { preferences ->
            preferences[NAME_KEY] = name
            preferences[COLOR_KEY] = colorIndex
        }
    }
}