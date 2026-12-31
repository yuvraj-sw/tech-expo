package com.example

import android.app.Application
import com.example.di.AppContainer
import com.example.service.LocketSyncService

class BlackBoxApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        LocketSyncService.ensureChannels(this)
        container = AppContainer(this)
    }
}
