package com.example.ui.screens.logs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LifelogEntry
import com.example.data.model.TriggerType
import com.example.ui.components.AnchoredPopoutMenu
import com.example.ui.components.DragTiltContainer
import com.example.ui.components.ElasticPullContainer
import com.example.ui.components.HoldToDeleteButton
import com.example.ui.components.LiquidHeartBookmarkButton
import com.example.ui.components.PopoutMenuAction
import com.example.ui.components.SkeletonShimmerBlock
import java.util.Locale

@Composable
fun LogsScreen(
    uiState: LogsUiState,
    onToggleSearch: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (LogFilter) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onToggleExpand: (String) -> Unit,
    onTogglePlay: (LifelogEntry) -> Unit,
    onSummarizeLocally: (String) -> Unit,
    onActionFeedback: (String) -> Unit,
    onRefresh: () -> Unit,
    onRestoreSamples: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    ElasticPullContainer(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header with Search Unroll
            LogsHeaderWithSearchUnroll(
                isExpanded = uiState.isSearchExpanded,
                query = uiState.searchQuery,
                count = uiState.entries.size,
                onToggleExpanded = onToggleSearch,
                onQueryChange = onSearchQueryChange,
            )

            // Trigger Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LogFilter.entries.forEach { filter ->
                    val selected = filter == uiState.selectedFilter
                    val accent = when (filter) {
                        LogFilter.SOS -> MaterialTheme.colorScheme.error
                        LogFilter.VOICE -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (selected) accent.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) accent
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectFilter(filter) }
                            .testTag("filter_chip_${filter.name.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Skeleton Handoff -> Log List
            AnimatedContent(
                targetState = uiState.isInitialLoading,
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(220)) },
                label = "skeleton_handoff",
                modifier = Modifier.fillMaxSize(),
            ) { loading ->
                if (loading) {
                    LogsSkeletonList()
                } else if (uiState.entries.isEmpty()) {
                    LogsEmptyState(onRestoreSamples = onRestoreSamples)
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("logs_list"),
                        contentPadding = PaddingValues(
                            start = 18.dp,
                            end = 18.dp,
                            top = 10.dp,
                            bottom = 112.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(
                            items = uiState.entries,
                            key = { it.id },
                        ) { entry ->
                            DragTiltContainer(modifier = Modifier.animateItem()) {
                                LifelogEntryCard(
                                    entry = entry,
                                    isPlaying = uiState.playingEntryId == entry.id,
                                    playbackProgress = if (uiState.playingEntryId == entry.id) {
                                        uiState.playbackProgress
                                    } else {
                                        0f
                                    },
                                    isExpanded = uiState.expandedEntryId == entry.id,
                                    onToggleExpand = { onToggleExpand(entry.id) },
                                    onTogglePlay = { onTogglePlay(entry) },
                                    onToggleBookmark = { onToggleBookmark(entry.id) },
                                    onDeleteConfirmed = { onDeleteEntry(entry.id) },
                                    onSummarizeLocally = { onSummarizeLocally(entry.id) },
                                    onCopyTranscript = {
                                        copyToClipboard(context, entry.title, entry.transcriptPreview)
                                        onActionFeedback("Transcript copied to clipboard")
                                    },
                                    onExportWav = {
                                        onActionFeedback("Queued ${entry.fileSizeMb} MB WAV export (stub)")
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogsHeaderWithSearchUnroll(
    isExpanded: Boolean,
    query: String,
    count: Int,
    onToggleExpanded: (Boolean) -> Unit,
    onQueryChange: (String) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val searchHeight by animateDpAsState(
        targetValue = 50.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "search_height",
    )

    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            focusRequester.requestFocus()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = isExpanded,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
            label = "search_unroll",
            modifier = Modifier.fillMaxWidth(),
        ) { expanded ->
            if (expanded) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(searchHeight),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.logs_search_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = onQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                                    .testTag("logs_search_input"),
                            )
                        }
                        IconButton(
                            onClick = { onToggleExpanded(false) },
                            modifier = Modifier.testTag("logs_search_close"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close_search),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.logs_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "$count private entries · Swipe cards to tilt",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    ) {
                        IconButton(
                            onClick = { onToggleExpanded(true) },
                            modifier = Modifier.testTag("logs_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LifelogEntryCard(
    entry: LifelogEntry,
    isPlaying: Boolean,
    playbackProgress: Float,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onTogglePlay: () -> Unit,
    onToggleBookmark: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onSummarizeLocally: () -> Unit,
    onCopyTranscript: () -> Unit,
    onExportWav: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val triggerColor = when (entry.triggerType) {
        TriggerType.VOICE -> MaterialTheme.colorScheme.secondary
        TriggerType.MANUAL -> MaterialTheme.colorScheme.primary
        TriggerType.SOS -> MaterialTheme.colorScheme.error
    }
    val triggerIcon = when (entry.triggerType) {
        TriggerType.VOICE -> Icons.Rounded.Mic
        TriggerType.MANUAL -> Icons.Rounded.TouchApp
        TriggerType.SOS -> Icons.Rounded.Emergency
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("log_card_${entry.id}"),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (entry.triggerType == TriggerType.SOS) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.48f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.62f)
            },
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Meta Row: Trigger Chip + Bookmark Heart + Popout Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = triggerColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, triggerColor.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = triggerIcon,
                            contentDescription = null,
                            tint = triggerColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = entry.triggerType.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = triggerColor,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = entry.timestampLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                LiquidHeartBookmarkButton(
                    isBookmarked = entry.isBookmarked,
                    onToggle = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_${entry.id}"),
                )
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("menu_${entry.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = stringResource(R.string.cd_more_actions),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    AnchoredPopoutMenu(
                        expanded = menuExpanded,
                        onDismiss = { menuExpanded = false },
                        actions = listOf(
                            PopoutMenuAction(
                                label = stringResource(R.string.action_summarize),
                                icon = Icons.Rounded.AutoAwesome,
                                onClick = onSummarizeLocally,
                                tint = MaterialTheme.colorScheme.secondary,
                            ),
                            PopoutMenuAction(
                                label = stringResource(R.string.action_share_transcript),
                                icon = Icons.Rounded.ContentCopy,
                                onClick = onCopyTranscript,
                            ),
                            PopoutMenuAction(
                                label = stringResource(R.string.action_export),
                                icon = Icons.Rounded.FileDownload,
                                onClick = onExportWav,
                            ),
                        ),
                    )
                }
            }

            // Title
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = entry.transcriptPreview,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (isExpanded) 8 else 2,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Playback Pill Row with Live Waveform Bars
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier.testTag("play_${entry.id}"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(triggerColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    WaveformBarStrip(
                        bars = entry.waveformBars,
                        progress = if (isPlaying) playbackProgress else 0f,
                        activeColor = triggerColor,
                        inactiveColor = MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .weight(1f)
                            .height(26.dp),
                    )

                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = formatDuration(entry.durationSec),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Expandable AI summary + Hold-to-Delete Safety Control
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "LOCAL AI SUMMARY",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = entry.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${entry.sampleRateLabel} · ${String.format(Locale.US, "%.1f", entry.fileSizeMb)} MB",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        HoldToDeleteButton(
                            onConfirmedDelete = onDeleteConfirmed,
                            modifier = Modifier.width(172.dp),
                            testTag = "hold_delete_${entry.id}",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WaveformBarStrip(
    bars: List<Float>,
    progress: Float,
    activeColor: androidx.compose.ui.graphics.Color,
    inactiveColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (bars.isEmpty()) return@Canvas
        val count = bars.size
        val slotWidth = size.width / count
        val barWidth = (slotWidth * 0.56f).coerceAtLeast(3f)

        bars.forEachIndexed { idx, amp ->
            val barHeight = (size.height * amp.coerceIn(0.18f, 1f))
            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
            val top = (size.height - barHeight) / 2f
            val barFraction = (idx + 0.5f) / count
            drawRoundRect(
                color = if (barFraction <= progress && progress > 0f) activeColor else inactiveColor,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@Composable
private fun LogsSkeletonList() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        repeat(4) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SkeletonShimmerBlock(
                            modifier = Modifier
                                .width(72.dp)
                                .height(24.dp),
                            cornerRadius = 12.dp,
                        )
                        SkeletonShimmerBlock(
                            modifier = Modifier
                                .width(110.dp)
                                .height(24.dp),
                            cornerRadius = 12.dp,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SkeletonShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(20.dp),
                        cornerRadius = 10.dp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SkeletonShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp),
                        cornerRadius = 7.dp,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SkeletonShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        cornerRadius = 22.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun LogsEmptyState(onRestoreSamples: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.logs_empty_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.logs_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onRestoreSamples,
            shape = CircleShape,
            modifier = Modifier.testTag("restore_samples_button"),
        ) {
            Text("Restore expo samples")
        }
    }
}

private fun formatDuration(totalSec: Int): String {
    val mins = totalSec / 60
    val secs = totalSec % 60
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
