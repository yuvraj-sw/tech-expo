package com.example.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BlackBoxSettings
import com.example.data.model.LocalModelOption
import com.example.data.model.LocketStatus
import com.example.data.model.SampleRateOption
import com.example.data.model.SosActionOption
import com.example.data.model.TriggerSensitivity
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.LocketSyncRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: BlackBoxSettings = BlackBoxSettings(),
    val status: LocketStatus = LocketStatus(),
    val isClearingCache: Boolean = false,
    val feedbackMessage: String? = null,
)

class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore,
    private val syncRepository: LocketSyncRepository,
) : ViewModel() {

    private val isClearingCache = MutableStateFlow(false)
    private val feedbackMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsDataStore.settingsFlow,
        syncRepository.status,
        isClearingCache,
        feedbackMessage,
    ) { settings, status, clearing, message ->
        SettingsUiState(
            settings = settings,
            status = status,
            isClearingCache = clearing,
            feedbackMessage = message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun onBleAddressSave(value: String) {
        viewModelScope.launch {
            settingsDataStore.setBleAddress(value)
            feedbackMessage.value = "BLE address saved to DataStore"
        }
    }

    fun onWifiIpSave(value: String) {
        viewModelScope.launch {
            settingsDataStore.setWifiIp(value)
            feedbackMessage.value = "Wi-Fi transfer IP updated"
        }
    }

    fun onAutoReconnectChange(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setAutoReconnect(enabled) }
    }

    fun onSampleRateSelect(option: SampleRateOption) {
        viewModelScope.launch { settingsDataStore.setSampleRate(option) }
    }

    fun onAutoSyncChange(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setAutoSync(enabled) }
    }

    fun onStorageLimitChange(limitGb: Int) {
        viewModelScope.launch { settingsDataStore.setStorageLimitGb(limitGb) }
    }

    fun onClearCache() {
        if (isClearingCache.value) return
        viewModelScope.launch {
            isClearingCache.value = true
            try {
                syncRepository.clearLocalAudioCache()
                feedbackMessage.value = "Temporary audio cache cleared (bookmarks kept)"
            } finally {
                isClearingCache.value = false
            }
        }
    }

    fun onSosContactSave(value: String) {
        viewModelScope.launch {
            settingsDataStore.setSosContact(value)
            feedbackMessage.value = "SOS emergency contact saved"
        }
    }

    fun onSosActionSelect(option: SosActionOption) {
        viewModelScope.launch { settingsDataStore.setSosAction(option) }
    }

    fun onVoiceTriggerEnabledChange(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setVoiceTriggerEnabled(enabled) }
    }

    fun onVoiceTriggerKeywordSave(value: String) {
        viewModelScope.launch {
            settingsDataStore.setVoiceTriggerKeyword(value)
            feedbackMessage.value = "Repeated voice trigger phrase saved"
        }
    }

    fun onTriggerSensitivitySelect(option: TriggerSensitivity) {
        viewModelScope.launch { settingsDataStore.setTriggerSensitivity(option) }
    }

    fun onOnDeviceTranscriptionChange(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setOnDeviceTranscription(enabled) }
    }

    fun onAutoSummarizeChange(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setAutoSummarize(enabled) }
    }

    fun onLocalModelSelect(option: LocalModelOption) {
        viewModelScope.launch { settingsDataStore.setLocalModel(option) }
    }

    fun onCustomAiEndpointSave(value: String) {
        viewModelScope.launch {
            settingsDataStore.setCustomAiEndpoint(value)
            feedbackMessage.value = "Local AI endpoint saved"
        }
    }

    fun onClearFeedback() {
        feedbackMessage.value = null
    }

    class Factory(
        private val settingsDataStore: SettingsDataStore,
        private val syncRepository: LocketSyncRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(settingsDataStore, syncRepository) as T
        }
    }
}
