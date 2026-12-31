package com.example.di

import android.content.Context
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.Esp32SyncRepositoryStub
import com.example.data.repository.LifelogRepository
import com.example.data.repository.LocketSyncRepository

class AppContainer(context: Context) {
    val settingsDataStore: SettingsDataStore = SettingsDataStore(context.applicationContext)
    val locketSyncRepository: LocketSyncRepository = Esp32SyncRepositoryStub()
    val lifelogRepository: LifelogRepository = LifelogRepository()
}
