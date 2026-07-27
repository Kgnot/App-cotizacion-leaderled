package com.leaderled.cotizacionesapp.application.usecase.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.leaderled.cotizacionesapp.R
import com.leaderled.cotizacionesapp.application.usecase.GetPendingReceivablesUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ReceivableReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val getPendingReceivables: GetPendingReceivablesUseCase
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val pending = getPendingReceivables()

        if (pending.isNotEmpty()) {
            createNotificationChannel()
            showNotification("Tienes ${pending.size} cuenta(s) por cobrar vencida(s).")
        }

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "receivables_channel",
                "Recordatorios de Cobro",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones diarias sobre cuentas vencidas"
            }
            val notificationManager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(message: String) {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            return
        }

        val notification = NotificationCompat.Builder(applicationContext, "receivables_channel")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Cuentas por Cobrar")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(1001, notification)
    }
}