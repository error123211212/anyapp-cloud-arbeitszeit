package de.anyapp.arbeitszeit

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import de.anyapp.arbeitszeit.data.local.AppDatabase
import de.anyapp.arbeitszeit.data.Repository

class ArbeitszeitApplication : Application() {
    val database by lazy { AppDatabase.build(this) }
    val repository by lazy { Repository(database) }

    override fun onCreate() {
        super.onCreate()
        val channel = NotificationChannel(
            "reminders",
            "Arbeitszeit-Erinnerungen",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
