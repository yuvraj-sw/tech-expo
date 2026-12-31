package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BlackBoxSettings
import com.example.data.model.LocalModelOption
import com.example.data.model.SampleRateOption
import com.example.data.model.SosActionOption
import com.example.data.model.TriggerSensitivity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.blackBoxDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "black_box_preferences",
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val BLE_ADDRESS = stringPreferencesKey("ble_device_address")
        val WIFI_IP = stringPreferencesKey("wifi_transfer_ip")
        val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
        val SAMPLE_RATE = stringPreferencesKey("sample_rate")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync_on_connect")
        val STORAGE_LIMIT_GB = intPreferencesKey("storage_limit_gb")
        val SOS_CONTACT = stringPreferencesKey("sos_contact")
        val SOS_ACTION = stringPreferencesKey("sos_action")
        val VOICE_TRIGGER_ENABLED = booleanPreferencesKey("voice_trigger_enabled")
        val VOICE_TRIGGER_KEYWORD = stringPreferencesKey("voice_trigger_keyword")
        val TRIGGER_SENSITIVITY = stringPreferencesKey("trigger_sensitivity")
        val ON_DEVICE_AI = booleanPreferencesKey("on_device_transcription")
        val AUTO_SUMMARIZE = booleanPreferencesKey("auto_summarize")
        val LOCAL_MODEL = stringPreferencesKey("local_model")
        val CUSTOM_AI_ENDPOINT = stringPreferencesKey("custom_ai_endpoint")
    }

    val settingsFlow: Flow<BlackBoxSettings> = context.blackBoxDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            BlackBoxSettings(
                bleDeviceAddress = prefs[Keys.BLE_ADDRESS] ?: "A4:CF:12:9B:E4:72",
                wifiTransferIp = prefs[Keys.WIFI_IP] ?: "192.168.4.1",
                autoReconnect = prefs[Keys.AUTO_RECONNECT] ?: true,
                sampleRate = enumOrDefault(prefs[Keys.SAMPLE_RATE], SampleRateOption.RATE_16K),
                autoSyncOnConnect = prefs[Keys.AUTO_SYNC] ?: true,
                storageLimitGb = prefs[Keys.STORAGE_LIMIT_GB] ?: 4,
                sosContact = prefs[Keys.SOS_CONTACT] ?: "+91 98765 43210",
                sosAction = enumOrDefault(prefs[Keys.SOS_ACTION], SosActionOption.ALERT_AND_RECORD),
                voiceTriggerEnabled = prefs[Keys.VOICE_TRIGGER_ENABLED] ?: true,
                voiceTriggerKeyword = prefs[Keys.VOICE_TRIGGER_KEYWORD] ?: "Note that, Note that",
                triggerSensitivity = enumOrDefault(prefs[Keys.TRIGGER_SENSITIVITY], TriggerSensitivity.HIGH),
                onDeviceTranscription = prefs[Keys.ON_DEVICE_AI] ?: true,
                autoSummarize = prefs[Keys.AUTO_SUMMARIZE] ?: true,
                localModel = enumOrDefault(prefs[Keys.LOCAL_MODEL], LocalModelOption.WHISPER_TINY_INT8),
                customAiEndpoint = prefs[Keys.CUSTOM_AI_ENDPOINT] ?: "http://127.0.0.1:8080/v1/transcribe",
            )
        }

    suspend fun setBleAddress(value: String) {
        context.blackBoxDataStore.edit { it[Keys.BLE_ADDRESS] = value.trim() }
    }

    suspend fun setWifiIp(value: String) {
        context.blackBoxDataStore.edit { it[Keys.WIFI_IP] = value.trim() }
    }

    suspend fun setAutoReconnect(enabled: Boolean) {
        context.blackBoxDataStore.edit { it[Keys.AUTO_RECONNECT] = enabled }
    }

    suspend fun setSampleRate(option: SampleRateOption) {
        context.blackBoxDataStore.edit { it[Keys.SAMPLE_RATE] = option.name }
    }

    suspend fun setAutoSync(enabled: Boolean) {
        context.blackBoxDataStore.edit { it[Keys.AUTO_SYNC] = enabled }
    }

    suspend fun setStorageLimitGb(limitGb: Int) {
        context.blackBoxDataStore.edit { it[Keys.STORAGE_LIMIT_GB] = limitGb.coerceIn(1, 32) }
    }

    suspend fun setSosContact(value: String) {
        context.blackBoxDataStore.edit { it[Keys.SOS_CONTACT] = value.trim() }
    }

    suspend fun setSosAction(option: SosActionOption) {
        context.blackBoxDataStore.edit { it[Keys.SOS_ACTION] = option.name }
    }

    suspend fun setVoiceTriggerEnabled(enabled: Boolean) {
        context.blackBoxDataStore.edit { it[Keys.VOICE_TRIGGER_ENABLED] = enabled }
    }

    suspend fun setVoiceTriggerKeyword(value: String) {
        context.blackBoxDataStore.edit { it[Keys.VOICE_TRIGGER_KEYWORD] = value.trim() }
    }

    suspend fun setTriggerSensitivity(option: TriggerSensitivity) {
        context.blackBoxDataStore.edit { it[Keys.TRIGGER_SENSITIVITY] = option.name }
    }

    suspend fun setOnDeviceTranscription(enabled: Boolean) {
        context.blackBoxDataStore.edit { it[Keys.ON_DEVICE_AI] = enabled }
    }

    suspend fun setAutoSummarize(enabled: Boolean) {
        context.blackBoxDataStore.edit { it[Keys.AUTO_SUMMARIZE] = enabled }
    }

    suspend fun setLocalModel(option: LocalModelOption) {
        context.blackBoxDataStore.edit { it[Keys.LOCAL_MODEL] = option.name }
    }

    suspend fun setCustomAiEndpoint(value: String) {
        context.blackBoxDataStore.edit { it[Keys.CUSTOM_AI_ENDPOINT] = value.trim() }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
