package de.anyapp.arbeitszeit.data

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import de.anyapp.arbeitszeit.R

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        if (ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return Result.success()
        }
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.notify(
            1001,
            NotificationCompat.Builder(applicationContext, "reminders")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Arbeitszeit-Erinnerung")
                .setContentText("Bitte Arbeitsbeginn, Pause oder Arbeitsende erfassen.")
                .setAutoCancel(true)
                .build()
        )
        return Result.success()
    }
}
