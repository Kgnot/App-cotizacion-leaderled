package com.leaderled.cotizacionesapp.infrastructure.di

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class AppSettings @Inject constructor(
    @ApplicationContext
    context: Context
) {

    // Usamos SharedPreferences para persistir la configuración
    private val prefs: SharedPreferences =
        context.getSharedPreferences("cotizaciones_app_settings", Context.MODE_PRIVATE)

    companion object {
        const val KEY_TEMPLATE = "selected_template"
        const val TEMPLATE_CORPORATE = "corporate"
        const val TEMPLATE_MINIMALIST = "minimalist"
        const val TEMPLATE_MODERN = "modern"
    }

    // Obtener la plantilla actual (por defecto, la corporativa)
    fun getSelectedTemplate(): String {
        return prefs.getString(KEY_TEMPLATE, TEMPLATE_CORPORATE) ?: TEMPLATE_CORPORATE
    }

    // Guardar la plantilla seleccionada
    fun setSelectedTemplate(template: String) {
        prefs.edit().putString(KEY_TEMPLATE, template).apply()
    }
}