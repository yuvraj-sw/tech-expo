package com.example.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BlackBoxSettings
import com.example.data.model.ConnectionState
import com.example.data.model.LocketStatus
import com.example.data.model.RecordingState
import com.example.data.model.SyncProgressState
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.LocketSyncRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val status: LocketStatus = LocketStatus(),
    val syncState: SyncProgressState = SyncProgressState.Idle,
    val settings: BlackBoxSettings = BlackBoxSettings(),
    val isRefreshing: Boolean = false,
)

class DashboardViewModel(
    private val syncRepository: LocketSyncRepository,
    settingsDataStore: SettingsDataStore,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)

    val uiState: StateFlow<DashboardUiState> = combine(
        syncRepository.status,
        syncRepository.syncState,
        settingsDataStore.settingsFlow,
        isRefreshing,
    ) { status, syncState, settings, refreshing ->
        DashboardUiState(
            status = status,
            syncState = syncState,
            settings = settings,
            isRefreshing = refreshing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )

    fun onRefresh() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                syncRepository.refreshTelemetry()
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun onSyncNow() {
        if (uiState.value.syncState is SyncProgressState.Syncing) return
        viewModelScope.launch {
            syncRepository.syncPendingSdFiles()
        }
    }

    fun onSelectDemoRecordingState(state: RecordingState) {
        syncRepository.setSimulatedRecordingState(state)
    }

    fun onSelectDemoConnectionState(state: ConnectionState) {
        syncRepository.setSimulatedConnectionState(state)
    }

    fun onAcknowledgeSos() {
        syncRepository.acknowledgeSosAlert()
    }

    class Factory(
        private val syncRepository: LocketSyncRepository,
        private val settingsDataStore: SettingsDataStore,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(syncRepository, settingsDataStore) as T
        }
    }
}
