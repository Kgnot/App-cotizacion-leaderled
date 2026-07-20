package com.leaderled.cotizacionesapp

import android.app.Application
import com.leaderled.cotizacionesapp.infrastructure.di.EventBusInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class CotizacionesApp : Application() {
    @Inject
    lateinit var eventBusInitializer: EventBusInitializer

    override fun onCreate() {
        super.onCreate()
        eventBusInitializer.start()
    }
}