package com.example.data.repository

import com.example.data.model.LifelogEntry
import com.example.data.model.TriggerType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LifelogRepository {

    private val _entries = MutableStateFlow(seedExpoLogs())
    val entries: StateFlow<List<LifelogEntry>> = _entries.asStateFlow()

    fun toggleBookmark(id: String) {
        _entries.update { list ->
            list.map { item ->
                if (item.id == id) item.copy(isBookmarked = !item.isBookmarked) else item
            }
        }
    }

    fun deleteEntry(id: String) {
        _entries.update { list -> list.filterNot { it.id == id } }
    }

    suspend fun summarizeLocally(id: String) {
        delay(550L)
        _entries.update { list ->
            list.map { item ->
                if (item.id == id) {
                    item.copy(
                        isLocalSummarized = true,
                        summary = "On-device Whisper summary refreshed: ${item.transcriptPreview.take(92)}…",
                    )
                } else {
                    item
                }
            }
        }
    }

    suspend fun refreshLogs() {
        delay(600L)
        // Keeps current entries intact; real impl would reload from local storage after SD sync.
    }

    fun resetSampleLogs() {
        _entries.value = seedExpoLogs()
    }

    private fun seedExpoLogs(): List<LifelogEntry> = listOf(
        LifelogEntry(
            id = "log_01",
            title = "Tech Expo Pitch Rehearsal",
            timestampLabel = "Today · 11:30 AM",
            durationSec = 214,
            fileSizeMb = 6.5f,
            triggerType = TriggerType.VOICE,
            transcriptPreview = "Note that, note that — lead with the hardware privacy kill switch before diving into the INMP441 I2S buffer pipeline. Judges immediately grasp zero-cloud processing.",
            summary = "Open the 3-minute expo pitch by physically flipping the brass kill switch, then explain ESP32-S3 microSD offline buffering and vivo Y300 local Whisper inference.",
            tags = listOf("Expo", "Pitch", "Hardware"),
            isBookmarked = true,
            waveformBars = listOf(0.25f, 0.62f, 0.88f, 0.54f, 0.92f, 0.7f, 0.35f, 0.78f, 0.66f, 0.95f, 0.48f, 0.72f, 0.58f, 0.84f, 0.42f, 0.6f, 0.3f, 0.52f),
        ),
        LifelogEntry(
            id = "log_02",
            title = "SOS Corridor Test Ping",
            timestampLabel = "Today · 10:48 AM",
            durationSec = 38,
            fileSizeMb = 1.2f,
            triggerType = TriggerType.SOS,
            transcriptPreview = "Hardware SOS trigger verified from 3rd floor hallway. Latency from button press to phone priority notification measured under 420 ms via BLE notify.",
            summary = "SOS button interrupt test passed (420 ms BLE notify latency). Priority WAV chunk locked against circular buffer overwrite.",
            tags = listOf("SOS", "BLE", "Latency"),
            isBookmarked = true,
            waveformBars = listOf(0.9f, 0.95f, 0.72f, 0.84f, 0.4f, 0.68f, 0.86f, 0.55f, 0.74f, 0.32f, 0.46f, 0.64f, 0.52f, 0.78f, 0.6f, 0.38f, 0.28f, 0.44f),
        ),
        LifelogEntry(
            id = "log_03",
            title = "ESP32-S3 Power Budget Notes",
            timestampLabel = "Today · 09:15 AM",
            durationSec = 148,
            fileSizeMb = 4.6f,
            triggerType = TriggerType.MANUAL,
            transcriptPreview = "With Wi-Fi off during passive listening and BLE advertising at 250 ms intervals, the 650 mAh LiPo cell projects around 11.4 hours of continuous buffered capture.",
            summary = "Estimated 11.4 hr runtime on 650 mAh LiPo with Wi-Fi gated only for batch microSD transfers.",
            tags = listOf("Battery", "ESP32-S3", "Power"),
            isBookmarked = false,
            waveformBars = listOf(0.32f, 0.44f, 0.58f, 0.76f, 0.5f, 0.62f, 0.48f, 0.82f, 0.7f, 0.54f, 0.38f, 0.66f, 0.74f, 0.42f, 0.56f, 0.4f, 0.26f, 0.34f),
        ),
        LifelogEntry(
            id = "log_04",
            title = "Mentor Feedback on Enclosure",
            timestampLabel = "Yesterday · 05:22 PM",
            durationSec = 186,
            fileSizeMb = 5.7f,
            triggerType = TriggerType.VOICE,
            transcriptPreview = "Note that, note that — round off the matte PLA chamfer near the lanyard loop and recess the tactile SOS button slightly so jackets don't cause false triggers.",
            summary = "Action item: deepen SOS bezel by 1.2 mm and smooth lanyard chamfer before final expo resin print.",
            tags = listOf("CAD", "Enclosure", "Feedback"),
            isBookmarked = false,
            waveformBars = listOf(0.45f, 0.6f, 0.42f, 0.78f, 0.84f, 0.62f, 0.5f, 0.72f, 0.88f, 0.64f, 0.52f, 0.36f, 0.68f, 0.76f, 0.58f, 0.44f, 0.3f, 0.48f),
        ),
        LifelogEntry(
            id = "log_05",
            title = "INMP441 Noise Floor Check",
            timestampLabel = "Yesterday · 02:05 PM",
            durationSec = 94,
            fileSizeMb = 2.9f,
            triggerType = TriggerType.MANUAL,
            transcriptPreview = "Running 16 kHz high-pass filter at 120 Hz trims fabric rustle against cotton hoodies while keeping spoken consonants crystal clear for local Whisper Tiny.",
            summary = "120 Hz high-pass DSP filter reduced shirt-rubbing artifacts without degrading word error rate.",
            tags = listOf("Audio", "DSP", "INMP441"),
            isBookmarked = false,
            waveformBars = listOf(0.22f, 0.34f, 0.28f, 0.46f, 0.62f, 0.54f, 0.4f, 0.58f, 0.72f, 0.5f, 0.44f, 0.68f, 0.6f, 0.38f, 0.48f, 0.32f, 0.24f, 0.3f),
        ),
        LifelogEntry(
            id = "log_06",
            title = "Wi-Fi SoftAP Throughput Benchmark",
            timestampLabel = "Yesterday · 11:12 AM",
            durationSec = 122,
            fileSizeMb = 3.8f,
            triggerType = TriggerType.VOICE,
            transcriptPreview = "Note that, note that — microSD to vivo Y300 HTTP chunk transfer averaged 1.8 MB/s on channel 6, syncing 15 minutes of 16 kHz mono WAV in under 16 seconds.",
            summary = "Sustained 1.8 MB/s transfer speed over ESP32-S3 SoftAP for fast batch SD card offloading.",
            tags = listOf("Wi-Fi", "SD Card", "Benchmark"),
            isBookmarked = true,
            waveformBars = listOf(0.38f, 0.56f, 0.72f, 0.68f, 0.85f, 0.9f, 0.74f, 0.58f, 0.64f, 0.8f, 0.76f, 0.52f, 0.68f, 0.78f, 0.62f, 0.46f, 0.34f, 0.42f),
        ),
    )
}
