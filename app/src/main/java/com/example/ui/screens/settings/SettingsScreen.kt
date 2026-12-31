package com.example.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LocalModelOption
import com.example.data.model.SampleRateOption
import com.example.data.model.SosActionOption
import com.example.data.model.TriggerSensitivity
import com.example.ui.components.LiquidHeartPulse
import com.example.ui.components.SquashSwitch
import java.util.Locale

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBleAddressSave: (String) -> Unit,
    onWifiIpSave: (String) -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit,
    onSampleRateSelect: (SampleRateOption) -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onStorageLimitChange: (Int) -> Unit,
    onClearCache: () -> Unit,
    onSosContactSave: (String) -> Unit,
    onSosActionSelect: (SosActionOption) -> Unit,
    onVoiceTriggerEnabledChange: (Boolean) -> Unit,
    onVoiceTriggerKeywordSave: (String) -> Unit,
    onTriggerSensitivitySelect: (TriggerSensitivity) -> Unit,
    onOnDeviceTranscriptionChange: (Boolean) -> Unit,
    onAutoSummarizeChange: (Boolean) -> Unit,
    onLocalModelSelect: (LocalModelOption) -> Unit,
    onCustomAiEndpointSave: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = uiState.settings
    val status = uiState.status

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_list"),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 12.dp,
            bottom = 112.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header
        item {
            Column {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Persisted locally with Jetpack DataStore",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 1. Connection Section
        item {
            SettingsGroupCard(
                title = stringResource(R.string.section_connection),
                icon = Icons.Rounded.Bluetooth,
                accent = MaterialTheme.colorScheme.secondary,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiquidHeartPulse(
                            color = MaterialTheme.colorScheme.secondary,
                            isPulsing = true,
                            size = 14.dp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${status.deviceName} · ${status.connectionState.label}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = "Last ${status.lastSyncedLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                SettingsEditableField(
                    label = stringResource(R.string.setting_ble_pair),
                    savedValue = settings.bleDeviceAddress,
                    onSave = onBleAddressSave,
                    testTag = "input_ble_address",
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingsEditableField(
                    label = stringResource(R.string.setting_wifi_ip),
                    savedValue = settings.wifiTransferIp,
                    onSave = onWifiIpSave,
                    testTag = "input_wifi_ip",
                )
                SettingsDivider()
                SettingsToggleRow(
                    title = stringResource(R.string.setting_auto_reconnect),
                    subtitle = "Resume BLE GATT telemetry when in range",
                    checked = settings.autoReconnect,
                    onCheckedChange = onAutoReconnectChange,
                    testTag = "switch_auto_reconnect",
                )
            }
        }

        // 2. Audio & Storage Section
        item {
            SettingsGroupCard(
                title = stringResource(R.string.section_audio_storage),
                icon = Icons.Rounded.GraphicEq,
                accent = MaterialTheme.colorScheme.primary,
            ) {
                Text(
                    text = stringResource(R.string.setting_sample_rate),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SampleRateOption.entries.forEach { option ->
                        SelectionPill(
                            label = option.label,
                            selected = settings.sampleRate == option,
                            onClick = { onSampleRateSelect(option) },
                            testTag = "sample_rate_${option.khz}",
                        )
                    }
                }
                SettingsDivider()
                SettingsToggleRow(
                    title = stringResource(R.string.setting_auto_sync),
                    subtitle = "Flush microSD ring buffer automatically over Wi-Fi",
                    checked = settings.autoSyncOnConnect,
                    onCheckedChange = onAutoSyncChange,
                    testTag = "switch_auto_sync",
                )
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.setting_storage_limit),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${settings.storageLimitGb} GB cap · ${String.format(Locale.US, "%.0f", status.localStorageUsedMb)} MB used",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = settings.storageLimitGb.toFloat(),
                    onValueChange = { onStorageLimitChange(it.toInt()) },
                    valueRange = 1f..32f,
                    steps = 30,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.testTag("slider_storage_limit"),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onClearCache,
                    enabled = !uiState.isClearingCache,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("clear_cache_button"),
                ) {
                    if (uiState.isClearingCache) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.setting_clear_cache),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        // 3. Privacy & Triggers Section
        item {
            SettingsGroupCard(
                title = stringResource(R.string.section_privacy_triggers),
                icon = Icons.Rounded.Security,
                accent = MaterialTheme.colorScheme.error,
            ) {
                // Read-only hardware kill switch indicator
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (status.isPhysicalKillSwitchOn) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    border = BorderStroke(
                        1.dp,
                        if (status.isPhysicalKillSwitchOn) MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (status.isPhysicalKillSwitchOn) Icons.Rounded.MicOff else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (status.isPhysicalKillSwitchOn) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.setting_kill_switch),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (status.isPhysicalKillSwitchOn) {
                                    "ENGAGED · Hardware mic power cut (read-only)"
                                } else {
                                    "DISENGAGED · Controlled strictly by brass slide switch"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ) {
                            Text(
                                text = "HW",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                SettingsEditableField(
                    label = stringResource(R.string.setting_sos_contact),
                    savedValue = settings.sosContact,
                    onSave = onSosContactSave,
                    testTag = "input_sos_contact",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.setting_sos_action),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SosActionOption.entries.forEach { option ->
                        SelectionPill(
                            label = option.label,
                            selected = settings.sosAction == option,
                            onClick = { onSosActionSelect(option) },
                            testTag = "sos_action_${option.name.lowercase()}",
                        )
                    }
                }

                SettingsDivider()
                SettingsToggleRow(
                    title = stringResource(R.string.setting_voice_trigger),
                    subtitle = "Tag buffer chunk when phrase is repeated twice",
                    checked = settings.voiceTriggerEnabled,
                    onCheckedChange = onVoiceTriggerEnabledChange,
                    testTag = "switch_voice_trigger",
                )
                AnimatedVisibility(
                    visible = settings.voiceTriggerEnabled,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        SettingsEditableField(
                            label = stringResource(R.string.setting_trigger_keyword),
                            savedValue = settings.voiceTriggerKeyword,
                            onSave = onVoiceTriggerKeywordSave,
                            testTag = "input_trigger_keyword",
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.setting_trigger_sensitivity),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TriggerSensitivity.entries.forEach { level ->
                                SelectionPill(
                                    label = level.label,
                                    selected = settings.triggerSensitivity == level,
                                    onClick = { onTriggerSensitivitySelect(level) },
                                    testTag = "sensitivity_${level.name.lowercase()}",
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Local AI Section
        item {
            SettingsGroupCard(
                title = stringResource(R.string.section_local_ai),
                icon = Icons.Rounded.Memory,
                accent = MaterialTheme.colorScheme.secondary,
            ) {
                SettingsToggleRow(
                    title = stringResource(R.string.setting_on_device_ai),
                    subtitle = "Zero cloud upload · Runs privately on vivo Y300 5G",
                    checked = settings.onDeviceTranscription,
                    onCheckedChange = onOnDeviceTranscriptionChange,
                    activeColor = MaterialTheme.colorScheme.secondary,
                    testTag = "switch_on_device_ai",
                )
                SettingsDivider()
                SettingsToggleRow(
                    title = stringResource(R.string.setting_ai_summarization),
                    subtitle = "Generate bullet summary after each SD card sync",
                    checked = settings.autoSummarize,
                    onCheckedChange = onAutoSummarizeChange,
                    activeColor = MaterialTheme.colorScheme.secondary,
                    testTag = "switch_auto_summarize",
                )
                SettingsDivider()
                Text(
                    text = stringResource(R.string.setting_ai_model),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LocalModelOption.entries.forEach { model ->
                        val selected = settings.localModel == model
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onLocalModelSelect(model) }
                                .testTag("local_model_${model.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = model.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = model.runtime,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary),
                                    )
                                }
                            }
                        }
                    }
                }
                AnimatedVisibility(visible = settings.localModel == LocalModelOption.LOCAL_LAN_SERVER) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        SettingsEditableField(
                            label = stringResource(R.string.setting_ai_endpoint),
                            savedValue = settings.customAiEndpoint,
                            onSave = onCustomAiEndpointSave,
                            testTag = "input_custom_endpoint",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    icon: ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.62f)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    activeColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        SquashSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            activeColor = activeColor,
            contentDescriptionText = title,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsEditableField(
    label: String,
    savedValue: String,
    onSave: (String) -> Unit,
    testTag: String,
) {
    var draft by remember(savedValue) { mutableStateOf(savedValue) }
    val isDirty = draft.trim() != savedValue.trim()

    LaunchedEffect(savedValue) {
        draft = savedValue
    }

    OutlinedTextField(
        value = draft,
        onValueChange = { draft = it },
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        textStyle = MaterialTheme.typography.labelMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
        ),
        trailingIcon = {
            if (isDirty) {
                IconButton(onClick = { onSave(draft) }) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = "Save $label",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

@Composable
private fun SelectionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        ),
        modifier = Modifier
            .height(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 12.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}
