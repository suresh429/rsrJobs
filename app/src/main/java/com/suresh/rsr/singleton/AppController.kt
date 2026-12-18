package com.suresh.rsr.singleton

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.suresh.rsr.receiver.ConnectivityReceiver

class AppController : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        createNotificationChannel()
    }

    /**
     * Creates the rsr_jobs notification channel (required on API 26+).
     * Must be created before any notification is posted; safe to call on every launch.
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "RSR Jobs",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Job applications, interview scheduling, and status updates"
                enableVibration(true)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun setConnectivityListener(listener: ConnectivityReceiver.ConnectivityReceiverListener) {
        ConnectivityReceiver.connectivityReceiverListener = listener
    }

    companion object {
        const val TAG = "AppController"
        const val NOTIFICATION_CHANNEL_ID = "rsr_jobs"

        const val TYPE_WIFI = 1
        const val TYPE_MOBILE = 2
        const val TYPE_NOT_CONNECTED = 0

        @Volatile
        private var instance: AppController? = null

        @Synchronized
        fun getInstance(): AppController {
            return instance ?: throw IllegalStateException("AppController not initialized")
        }
    }
}
