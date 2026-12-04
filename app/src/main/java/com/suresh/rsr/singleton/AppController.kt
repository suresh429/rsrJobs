package com.suresh.rsr.singleton

import android.app.Application
import com.suresh.rsr.receiver.ConnectivityReceiver

class AppController : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    fun setConnectivityListener(listener: ConnectivityReceiver.ConnectivityReceiverListener) {
        ConnectivityReceiver.connectivityReceiverListener = listener
    }

    companion object {
        const val TAG = "AppController"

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
