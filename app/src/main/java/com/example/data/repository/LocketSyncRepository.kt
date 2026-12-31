package com.example.data.repository

import com.example.data.model.ConnectionState
import com.example.data.model.LocketStatus
import com.example.data.model.RecordingState
import com.example.data.model.SyncProgressState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Clean hardware abstraction for the Black Box ESP32-S3 Mini locket.
 *
 * BLE GATT profile (suggested firmware constants):
 * - Service UUID:           0xBB01 -> 0000bb01-0000-1000-8000-00805f9b34fb
 * - Telemetry Characteristic (NOTIFY): 0000bb02-0000-1000-8000-00805f9b34fb
 *   Payload: [batteryPct, stateFlags, pendingCountHi, pendingCountLo, rssi]
 * - Control Characteristic (WRITE):    0000bb03-0000-1000-8000-00805f9b34fb
 *   Commands: 0x01 = start Wi-Fi AP, 0x02 = ACK SOS, 0x03 = trigger SD sync
 *
 * Wi-Fi SoftAP / LAN HTTP transfer stubs (ESP32-S3 microSD buffer):
 * - GET  http://{ip}/api/v1/status      -> JSON device telemetry
 * - GET  http://{ip}/api/v1/sd/list     -> JSON list of pending .wav chunks
 * - GET  http://{ip}/api/v1/sd/file/{n} -> raw INMP441 PCM/WAV stream
 * - POST http://{ip}/api/v1/sd/ack/{n}  -> mark transferred & rotate buffer
 */
object Esp32Protocol {
    val SERVICE_UUID: UUID = UUID.fromString("0000bb01-0000-1000-8000-00805f9b34fb")
    val TELEMETRY_CHAR_UUID: UUID = UUID.fromString("0000bb02-0000-1000-8000-00805f9b34fb")
    val CONTROL_CHAR_UUID: UUID = UUID.fromString("0000bb03-0000-1000-8000-00805f9b34fb")

    const val ENDPOINT_STATUS = "/api/v1/status"
    const val ENDPOINT_SD_LIST = "/api/v1/sd/list"
    const val ENDPOINT_SD_FILE = "/api/v1/sd/file/"
    const val ENDPOINT_SD_ACK = "/api/v1/sd/ack/"
}

interface LocketSyncRepository {
    val status: StateFlow<LocketStatus>
    val syncState: StateFlow<SyncProgressState>

    suspend fun refreshTelemetry()
    suspend fun syncPendingSdFiles()
    suspend fun clearLocalAudioCache()
    fun setSimulatedRecordingState(state: RecordingState)
    fun setSimulatedConnectionState(state: ConnectionState)
    fun acknowledgeSosAlert()
    fun resetSyncStateToIdle()
}

/**
 * Simulated ESP32-S3 BLE/Wi-Fi repository for tech-expo prototyping and UI testing.
 * Swap this implementation for a BluetoothGatt + OkHttp LAN client once firmware
 * endpoints are flashed onto the locket.
 */
class Esp32SyncRepositoryStub : LocketSyncRepository {

    private val _status = MutableStateFlow(LocketStatus())
    override val status: StateFlow<LocketStatus> = _status.asStateFlow()

    private val _syncState = MutableStateFlow<SyncProgressState>(SyncProgressState.Idle)
    override val syncState: StateFlow<SyncProgressState> = _syncState.asStateFlow()

    override suspend fun refreshTelemetry() {
        delay(650L)
        _status.update { current ->
            val updatedBattery = if (current.connectionState == ConnectionState.CONNECTED) {
                (current.batteryPercent - (0..1).random()).coerceAtLeast(18)
            } else {
                current.batteryPercent
            }
            val nextPending = if (current.pendingSdFiles == 0 && current.recordingState == RecordingState.ACTIVE) {
                2
            } else {
                current.pendingSdFiles
            }
            current.copy(
                batteryPercent = updatedBattery,
                rssiDbm = (-62..-48).random(),
                pendingSdFiles = nextPending,
                pendingSdSizeMb = if (nextPending > 0 && current.pendingSdSizeMb < 1f) 9.4f else current.pendingSdSizeMb,
            )
        }
    }

    override suspend fun syncPendingSdFiles() {
        val currentStatus = _status.value
        if (currentStatus.connectionState == ConnectionState.DISCONNECTED) {
            _syncState.value = SyncProgressState.Error("Locket offline — reconnect BLE first")
            delay(1600L)
            _syncState.value = SyncProgressState.Idle
            return
        }

        val totalFiles = currentStatus.pendingSdFiles.coerceAtLeast(1)
        val sampleFiles = listOf(
            "BB_20261231_0942_VOICE.wav",
            "BB_20261231_1015_MAN.wav",
            "BB_20261231_1108_VOICE.wav",
            "BB_20261231_1130_SOS.wav",
        )

        val steps = 24
        for (step in 1..steps) {
            val fraction = step / steps.toFloat()
            val fileIdx = ((fraction * totalFiles).toInt() + 1).coerceAtMost(totalFiles)
            _syncState.value = SyncProgressState.Syncing(
                currentFileIndex = fileIdx,
                totalFiles = totalFiles,
                fileName = sampleFiles[(fileIdx - 1) % sampleFiles.size],
                progress = fraction,
            )
            delay(95L)
        }

        val addedMb = currentStatus.pendingSdSizeMb
        _status.update {
            it.copy(
                pendingSdFiles = 0,
                pendingSdSizeMb = 0f,
                todayRecordedMinutes = it.todayRecordedMinutes + (totalFiles * 3),
                localStorageUsedMb = it.localStorageUsedMb + addedMb,
                lastSyncedLabel = "Just now",
            )
        }
        _syncState.value = SyncProgressState.Completed(filesTransferred = totalFiles)
        delay(2100L)
        _syncState.value = SyncProgressState.Idle
    }

    override suspend fun clearLocalAudioCache() {
        delay(350L)
        _status.update {
            it.copy(localStorageUsedMb = 24.8f) // Keep active metadata + bookmarks
        }
    }

    override fun setSimulatedRecordingState(state: RecordingState) {
        _status.update {
            it.copy(
                recordingState = state,
                isPhysicalKillSwitchOn = state == RecordingState.KILL_SWITCH_ENGAGED,
            )
        }
    }

    override fun setSimulatedConnectionState(state: ConnectionState) {
        _status.update { it.copy(connectionState = state) }
    }

    override fun acknowledgeSosAlert() {
        _status.update {
            if (it.recordingState == RecordingState.SOS_ALERT) {
                it.copy(recordingState = RecordingState.ACTIVE)
            } else {
                it
            }
        }
    }

    override fun resetSyncStateToIdle() {
        _syncState.value = SyncProgressState.Idle
    }
}
