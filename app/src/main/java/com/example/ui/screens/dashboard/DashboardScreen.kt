package com.example.ui.screens.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Battery5Bar
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ConnectionState
import com.example.data.model.LocketStatus
import com.example.data.model.RecordingState
import com.example.ui.components.ElasticPullContainer
import com.example.ui.components.LiquidHeartPulse
import com.example.ui.components.SyncMorphButton
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    needsRuntimePermissions: Boolean,
    onRequestPermissions: () -> Unit,
    onRefresh: () -> Unit,
    onSyncNow: () -> Unit,
    onSelectDemoRecordingState: (RecordingState) -> Unit,
    onSelectDemoConnectionState: (ConnectionState) -> Unit,
    onAcknowledgeSos: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = uiState.status

    ElasticPullContainer(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_list"),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.dashboard_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.dashboard_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "ON-DEVICE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }

            // Runtime Permissions Banner (only shown if missing BLE/Notification access)
            item {
                AnimatedVisibility(
                    visible = needsRuntimePermissions,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bluetooth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.permissions_required_banner),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = onRequestPermissions,
                                modifier = Modifier.testTag("grant_permissions_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.permissions_grant_action),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            // Hero Locket Card with Studio Product Render + Liquid Heart Telemetry
            item {
                LocketHeroCard(status = status)
            }

            // Recording State Card (Active / Kill Switch / SOS Alert)
            item {
                RecordingStateCard(
                    recordingState = status.recordingState,
                    onAcknowledgeSos = onAcknowledgeSos,
                )
            }

            // SD Sync Queue Card with Morphing Button-to-Progress
            item {
                SdSyncQueueCard(
                    status = status,
                    syncState = uiState.syncState,
                    onSyncNow = onSyncNow,
                )
            }

            // Today Recorded & Local Storage Bento Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MetricCard(
                        title = stringResource(R.string.today_recorded_label),
                        value = "${status.todayRecordedMinutes} min",
                        subtitle = "${uiState.settings.sampleRate.khz} kHz · INMP441",
                        progress = (status.todayRecordedMinutes / 120f).coerceIn(0f, 1f),
                        accent = MaterialTheme.colorScheme.primary,
                        icon = Icons.Rounded.Schedule,
                        modifier = Modifier.weight(1f),
                    )
                    val limitMb = uiState.settings.storageLimitGb * 1024f
                    val usedFraction = (status.localStorageUsedMb / limitMb).coerceIn(0f, 1f)
                    MetricCard(
                        title = stringResource(R.string.local_storage_label),
                        value = String.format(Locale.US, "%.0f MB", status.localStorageUsedMb),
                        subtitle = "of ${uiState.settings.storageLimitGb} GB cap",
                        progress = usedFraction,
                        accent = MaterialTheme.colorScheme.secondary,
                        icon = Icons.Rounded.Storage,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Expo Live Demo Controls (for showcasing hardware states without flashing live events)
            item {
                ExpoStateSimulatorCard(
                    currentRecording = status.recordingState,
                    currentConnection = status.connectionState,
                    onSelectRecording = onSelectDemoRecordingState,
                    onSelectConnection = onSelectDemoConnectionState,
                )
            }
        }
    }
}

@Composable
private fun LocketHeroCard(status: LocketStatus) {
    val connColor = when (status.connectionState) {
        ConnectionState.CONNECTED -> MaterialTheme.colorScheme.secondary
        ConnectionState.RECONNECTING -> MaterialTheme.colorScheme.primary
        ConnectionState.DISCONNECTED -> MaterialTheme.colorScheme.error
    }
    val connIcon = when (status.connectionState) {
        ConnectionState.CONNECTED -> Icons.Rounded.BluetoothConnected
        ConnectionState.RECONNECTING -> Icons.Rounded.Bluetooth
        ConnectionState.DISCONNECTED -> Icons.Rounded.BluetoothDisabled
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("locket_hero_card"),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 4.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9.2f),
        ) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_locket_hero_1798716384476)
            } else {
                null
            }
            AsyncImage(
                model = R.drawable.img_locket_hero_1798716384476,
                contentDescription = stringResource(R.string.locket_hero_desc),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // Subtle directional obsidian scrim for crisp typography contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.56f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Connection badge with Liquid Heart Pulse
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, connColor.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LiquidHeartPulse(
                            color = connColor,
                            isPulsing = status.connectionState != ConnectionState.DISCONNECTED,
                            size = 14.dp,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = connIcon,
                            contentDescription = null,
                            tint = connColor,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = status.connectionState.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Column {
                    Text(
                        text = status.deviceName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "FW ${status.firmwareVersion} · ${status.rssiDbm} dBm",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.88f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Battery5Bar,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${status.batteryPercent}%",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.88f),
                        ) {
                            Text(
                                text = "Synced ${status.lastSyncedLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordingStateCard(
    recordingState: RecordingState,
    onAcknowledgeSos: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = when (recordingState) {
            RecordingState.ACTIVE -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            RecordingState.KILL_SWITCH_ENGAGED -> MaterialTheme.colorScheme.surfaceContainerHigh
            RecordingState.SOS_ALERT -> MaterialTheme.colorScheme.errorContainer
        },
        animationSpec = tween(280),
        label = "rec_bg",
    )
    val accentColor by animateColorAsState(
        targetValue = when (recordingState) {
            RecordingState.ACTIVE -> MaterialTheme.colorScheme.primary
            RecordingState.KILL_SWITCH_ENGAGED -> MaterialTheme.colorScheme.tertiary
            RecordingState.SOS_ALERT -> MaterialTheme.colorScheme.error
        },
        animationSpec = tween(260),
        label = "rec_accent",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recording_state_card"),
        shape = RoundedCornerShape(26.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
    ) {
        AnimatedContent(
            targetState = recordingState,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
            label = "recording_state_content",
        ) { state ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    LiquidHeartPulse(
                        color = accentColor,
                        isPulsing = state != RecordingState.KILL_SWITCH_ENGAGED,
                        size = 46.dp,
                    )
                    Icon(
                        imageVector = when (state) {
                            RecordingState.ACTIVE -> Icons.Rounded.GraphicEq
                            RecordingState.KILL_SWITCH_ENGAGED -> Icons.Rounded.MicOff
                            RecordingState.SOS_ALERT -> Icons.Rounded.Emergency
                        },
                        contentDescription = stringResource(R.string.cd_hardware_status),
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (state) {
                            RecordingState.ACTIVE -> stringResource(R.string.recording_active)
                            RecordingState.KILL_SWITCH_ENGAGED -> stringResource(R.string.recording_kill_switch)
                            RecordingState.SOS_ALERT -> stringResource(R.string.recording_sos_alert)
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = when (state) {
                            RecordingState.ACTIVE -> "INMP441 streaming to microSD ring buffer · Voice trigger armed"
                            RecordingState.KILL_SWITCH_ENGAGED -> "Hardware power rail cut — microphone physically disconnected"
                            RecordingState.SOS_ALERT -> "Priority audio chunk locked & ready for emergency contact"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (state == RecordingState.SOS_ALERT) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onAcknowledgeSos,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("ack_sos_button"),
                    ) {
                        Text(
                            text = "ACK",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SdSyncQueueCard(
    status: LocketStatus,
    syncState: com.example.data.model.SyncProgressState,
    onSyncNow: () -> Unit,
) {
    val sdUsedFraction = ((status.sdTotalGb - status.sdFreeGb) / status.sdTotalGb).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sd_sync_card"),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SdStorage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.pending_files_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (status.pendingSdFiles > 0) {
                                "${status.pendingSdFiles} WAV chunks · ${String.format(Locale.US, "%.1f", status.pendingSdSizeMb)} MB waiting"
                            } else {
                                "All chunks mirrored privately to phone"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = "${String.format(Locale.US, "%.1f", status.sdFreeGb)} GB free",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { sdUsedFraction.coerceAtLeast(0.06f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
            )

            Spacer(modifier = Modifier.height(16.dp))

            SyncMorphButton(
                syncState = syncState,
                pendingCount = status.pendingSdFiles,
                onClick = onSyncNow,
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0.05f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun ExpoStateSimulatorCard(
    currentRecording: RecordingState,
    currentConnection: ConnectionState,
    onSelectRecording: (RecordingState) -> Unit,
    onSelectConnection: (ConnectionState) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.simulate_state_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DemoPill("Active", currentRecording == RecordingState.ACTIVE) {
                    onSelectRecording(RecordingState.ACTIVE)
                }
                DemoPill("Kill Switch", currentRecording == RecordingState.KILL_SWITCH_ENGAGED) {
                    onSelectRecording(RecordingState.KILL_SWITCH_ENGAGED)
                }
                DemoPill("SOS Alert", currentRecording == RecordingState.SOS_ALERT, isAlert = true) {
                    onSelectRecording(RecordingState.SOS_ALERT)
                }
                DemoPill("Offline", currentConnection == ConnectionState.DISCONNECTED) {
                    onSelectConnection(
                        if (currentConnection == ConnectionState.DISCONNECTED) ConnectionState.CONNECTED
                        else ConnectionState.DISCONNECTED,
                    )
                }
            }
        }
    }
}

@Composable
private fun DemoPill(
    label: String,
    selected: Boolean,
    isAlert: Boolean = false,
    onClick: () -> Unit,
) {
    val activeColor = if (isAlert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val bg = if (selected) activeColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer
    val border = if (selected) activeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    val fg = if (selected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = Modifier
            .height(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("demo_pill_${label.lowercase().replace(" ", "_")}"),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
            )
        }
    }
}
