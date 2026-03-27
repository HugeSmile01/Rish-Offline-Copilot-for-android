package com.rish.offlinecopilot

import android.app.Application
import com.rish.offlinecopilot.app.ServiceLocator

class RishApplication : Application() {
    lateinit var serviceLocator: ServiceLocator
        private set

    override fun onCreate() {
        super.onCreate()
        serviceLocator = ServiceLocator(this)
    }
}
