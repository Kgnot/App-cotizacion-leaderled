package com.leaderled.cotizacionesapp

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.leaderled.cotizacionesapp.application.usecase.worker.ReceivableReminderWorker
import com.leaderled.cotizacionesapp.infrastructure.di.EventBusInitializer
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class CotizacionesApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var eventBusInitializer: EventBusInitializer

    override fun onCreate() {
        super.onCreate()
        eventBusInitializer.start()
        // Programar el recordatorio diario
        scheduleDailyReminder()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun scheduleDailyReminder() {
        val dailyWorkRequest = PeriodicWorkRequestBuilder<ReceivableReminderWorker>(
            1, TimeUnit.DAYS
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_receivable_reminder",
            ExistingPeriodicWorkPolicy.KEEP, // Si ya existe, no lo duplica
            dailyWorkRequest
        )
    }
}