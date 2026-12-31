package com.example.data.model

import androidx.compose.runtime.Immutable

enum class ConnectionState(val label: String) {
    CONNECTED("Connected"),
    RECONNECTING("Reconnecting"),
    DISCONNECTED("Offline"),
}

enum class RecordingState(val label: String) {
    ACTIVE("Recording Active"),
    KILL_SWITCH_ENGAGED("Kill Switch Engaged"),
    SOS_ALERT("SOS Alert"),
}

enum class TriggerType(val label: String) {
    VOICE("Voice"),
    MANUAL("Manual"),
    SOS("SOS"),
}

enum class SampleRateOption(val label: String, val khz: Int, val bitDepth: String) {
    RATE_16K("16 kHz · Voice", 16, "16-bit PCM"),
    RATE_24K("24 kHz · Balanced", 24, "16-bit PCM"),
    RATE_48K("48 kHz · Studio", 48, "24-bit PCM"),
}

enum class LocalModelOption(val label: String, val runtime: String) {
    WHISPER_TINY_INT8("Whisper Tiny (INT8)", "On-device · 74 MB"),
    WHISPER_BASE_INT8("Whisper Base (INT8)", "On-device · 142 MB"),
    LOCAL_LAN_SERVER("Local LAN Server", "Wi-Fi Endpoint"),
}

enum class SosActionOption(val label: String) {
    ALERT_AND_RECORD("Notify + Priority Buffer"),
    SMS_AND_RECORD("Draft SMS + Lock Clip"),
    SILENT_BEACON("Silent Beacon + Log"),
}

enum class TriggerSensitivity(val label: String, val level: Int) {
    LOW("Low · Quiet rooms", 1),
    BALANCED("Balanced", 2),
    HIGH("High · Expo floor", 3),
}

sealed interface SyncProgressState {
    data object Idle : SyncProgressState
    data class Syncing(
        val currentFileIndex: Int,
        val totalFiles: Int,
        val fileName: String,
        val progress: Float,
    ) : SyncProgressState
    data class Completed(val filesTransferred: Int) : SyncProgressState
    data class Error(val message: String) : SyncProgressState
}

@Immutable
data class LocketStatus(
    val deviceName: String = "BlackBox-S3-01",
    val firmwareVersion: String = "v1.4.2-expo",
    val connectionState: ConnectionState = ConnectionState.CONNECTED,
    val recordingState: RecordingState = RecordingState.ACTIVE,
    val batteryPercent: Int = 84,
    val rssiDbm: Int = -54,
    val pendingSdFiles: Int = 4,
    val pendingSdSizeMb: Float = 18.6f,
    val sdFreeGb: Float = 29.4f,
    val sdTotalGb: Float = 32.0f,
    val todayRecordedMinutes: Int = 47,
    val localStorageUsedMb: Float = 312.4f,
    val lastSyncedLabel: String = "2m ago",
    val isPhysicalKillSwitchOn: Boolean = false,
)

@Immutable
data class LifelogEntry(
    val id: String,
    val title: String,
    val timestampLabel: String,
    val durationSec: Int,
    val fileSizeMb: Float,
    val triggerType: TriggerType,
    val transcriptPreview: String,
    val summary: String,
    val tags: List<String>,
    val isBookmarked: Boolean = false,
    val isLocalSummarized: Boolean = true,
    val sampleRateLabel: String = "16 kHz · INMP441",
    val waveformBars: List<Float>,
)

@Immutable
data class BlackBoxSettings(
    val bleDeviceAddress: String = "A4:CF:12:9B:E4:72",
    val wifiTransferIp: String = "192.168.4.1",
    val autoReconnect: Boolean = true,
    val sampleRate: SampleRateOption = SampleRateOption.RATE_16K,
    val autoSyncOnConnect: Boolean = true,
    val storageLimitGb: Int = 4,
    val sosContact: String = "+91 98765 43210",
    val sosAction: SosActionOption = SosActionOption.ALERT_AND_RECORD,
    val voiceTriggerEnabled: Boolean = true,
    val voiceTriggerKeyword: String = "Note that, Note that",
    val triggerSensitivity: TriggerSensitivity = TriggerSensitivity.HIGH,
    val onDeviceTranscription: Boolean = true,
    val autoSummarize: Boolean = true,
    val localModel: LocalModelOption = LocalModelOption.WHISPER_TINY_INT8,
    val customAiEndpoint: String = "http://127.0.0.1:8080/v1/transcribe",
)
