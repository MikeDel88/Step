package fr.app.step

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager

class StepApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        val notificationChannel = NotificationChannel(
            "channel_step",
            "Step counter",
            NotificationManager.IMPORTANCE_HIGH
        )
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(notificationChannel)
    }
}