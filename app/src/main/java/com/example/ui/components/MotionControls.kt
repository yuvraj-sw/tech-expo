package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SyncProgressState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Toggle switch with tactile horizontal squash-and-stretch spring physics.
 */
@Composable
fun SquashSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    contentDescriptionText: String? = null,
) {
    val haptics = LocalHapticFeedback.current
    val squashScale = remember { Animatable(1f) }
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "squash_thumb_offset",
    )
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f)
            checked -> activeColor
            else -> MaterialTheme.colorScheme.surfaceContainerHighest
        },
        animationSpec = tween(200),
        label = "squash_track_color",
    )
    val thumbColor by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            checked -> MaterialTheme.colorScheme.onPrimary
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(180),
        label = "squash_thumb_color",
    )

    LaunchedEffect(checked) {
        squashScale.snapTo(1f)
        squashScale.animateTo(
            targetValue = 1.32f,
            animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing),
        )
        squashScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        )
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(
                if (contentDescriptionText != null) {
                    Modifier.semantics { contentDescription = contentDescriptionText }
                } else {
                    Modifier
                },
            )
            .clip(CircleShape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 26.dp),
                onValueChange = { next ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(next)
                },
            )
            .padding(horizontal = 4.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(32.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(
                    width = 1.dp,
                    color = if (checked && enabled) activeColor.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    shape = CircleShape,
                )
                .padding(4.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(24.dp)
                    .graphicsLayer {
                        scaleX = squashScale.value
                        scaleY = 1f / (1f + (squashScale.value - 1f) * 0.42f)
                    }
                    .clip(CircleShape)
                    .background(thumbColor),
            )
        }
    }
}

/**
 * Fluid double-wave organic pulse indicator ("liquid heart") for live locket
 * connection, active recording, or SOS state.
 */
@Composable
fun LiquidHeartPulse(
    color: Color,
    isPulsing: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_heart")
    val wave1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave1",
    )
    val wave2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1750, delayMillis = 420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave2",
    )
    val coreScale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 875, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "core_scale",
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Live indicator" },
    ) {
        val center = this.center
        val maxRadius = this.size.minDimension / 2f

        if (isPulsing) {
            drawCircle(
                color = color.copy(alpha = (1f - wave1) * 0.45f),
                radius = maxRadius * (0.35f + wave1 * 0.65f),
                center = center,
            )
            drawCircle(
                color = color.copy(alpha = (1f - wave2) * 0.30f),
                radius = maxRadius * (0.3f + wave2 * 0.7f),
                center = center,
            )
        }

        drawCircle(
            color = color,
            radius = maxRadius * if (isPulsing) 0.38f * coreScale else 0.34f,
            center = center,
        )
    }
}

/**
 * Interactive bookmark icon button with liquid heartbeat burst animation.
 */
@Composable
fun LiquidHeartBookmarkButton(
    isBookmarked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val pulseScale = remember { Animatable(1f) }
    val haloProgress = remember { Animatable(0f) }
    val tint by animateColorAsState(
        targetValue = if (isBookmarked) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220),
        label = "heart_tint",
    )

    LaunchedEffect(isBookmarked) {
        if (isBookmarked) {
            haloProgress.snapTo(0f)
            launch {
                haloProgress.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
            }
            pulseScale.animateTo(1.36f, animationSpec = tween(110))
            pulseScale.animateTo(0.88f, animationSpec = tween(90))
            pulseScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        } else {
            pulseScale.animateTo(0.82f, animationSpec = tween(80))
            pulseScale.animateTo(1f, animationSpec = spring(stiffness = Spring.StiffnessMedium))
        }
    }

    val cd = stringResource(R.string.cd_bookmark)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 24.dp),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggle()
                },
            )
            .semantics { contentDescription = cd },
        contentAlignment = Alignment.Center,
    ) {
        if (isBookmarked && haloProgress.value in 0.01f..0.99f) {
            val haloColor = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.size(38.dp)) {
                drawCircle(
                    color = haloColor.copy(alpha = (1f - haloProgress.value) * 0.48f),
                    radius = (size.minDimension / 2f) * (0.4f + haloProgress.value * 0.6f),
                )
            }
        }
        Icon(
            imageVector = if (isBookmarked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(21.dp)
                .graphicsLayer {
                    scaleX = pulseScale.value
                    scaleY = pulseScale.value
                },
        )
    }
}

/**
 * Morphing "Sync Now" pill button that transitions smoothly into a live
 * transfer progress capsule and completion badge during microSD syncs.
 */
@Composable
fun SyncMorphButton(
    syncState: SyncProgressState,
    pendingCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSyncing = syncState is SyncProgressState.Syncing
    val isCompleted = syncState is SyncProgressState.Completed
    val isError = syncState is SyncProgressState.Error

    val containerColor by animateColorAsState(
        targetValue = when {
            isError -> MaterialTheme.colorScheme.errorContainer
            isCompleted -> MaterialTheme.colorScheme.secondaryContainer
            isSyncing -> MaterialTheme.colorScheme.surfaceContainerHighest
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(260),
        label = "sync_btn_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isError -> MaterialTheme.colorScheme.onErrorContainer
            isCompleted -> MaterialTheme.colorScheme.onSecondaryContainer
            isSyncing -> MaterialTheme.colorScheme.onSurface
            else -> MaterialTheme.colorScheme.onPrimary
        },
        animationSpec = tween(240),
        label = "sync_btn_fg",
    )

    val animatedProgress by animateFloatAsState(
        targetValue = if (syncState is SyncProgressState.Syncing) syncState.progress else 0f,
        animationSpec = tween(durationMillis = 120, easing = LinearEasing),
        label = "sync_progress",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "sync_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spin_angle",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(containerColor)
            .then(
                if (isSyncing) {
                    Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        shape = CircleShape,
                    )
                } else {
                    Modifier
                },
            )
            .clickable(
                enabled = !isSyncing,
                role = Role.Button,
                onClick = onClick,
            )
            .testTag("sync_now_button"),
        contentAlignment = Alignment.Center,
    ) {
        if (isSyncing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceIn(0.04f, 1f))
                    .fillMaxHeight()
                    .align(Alignment.CenterStart)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f),
                            ),
                        ),
                    ),
            )
        }

        AnimatedContent(
            targetState = syncState,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.92f)) togetherWith
                    (fadeOut(tween(140)) + scaleOut(targetScale = 0.92f))
            },
            label = "sync_btn_content",
        ) { state ->
            when (state) {
                is SyncProgressState.Idle -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (pendingCount > 0) {
                                "${stringResource(R.string.sync_now)} ($pendingCount)"
                            } else {
                                stringResource(R.string.sync_now)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = contentColor,
                        )
                    }
                }

                is SyncProgressState.Syncing -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = spinAngle },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SD ${state.currentFileIndex}/${state.totalFiles} · ${state.fileName.takeLast(12)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        Text(
                            text = "${(animatedProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (animatedProgress > 0.85f) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                is SyncProgressState.Completed -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Synced ${state.filesTransferred} files · ${stringResource(R.string.sync_complete)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor,
                        )
                    }
                }

                is SyncProgressState.Error -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Safety-first press-and-hold delete pill with animated crimson fill bar.
 */
@Composable
fun HoldToDeleteButton(
    onConfirmedDelete: () -> Unit,
    modifier: Modifier = Modifier,
    holdDurationMillis: Int = 1050,
    testTag: String = "hold_to_delete_button",
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    var isHolding by remember { mutableStateOf(false) }

    val label = if (isHolding) stringResource(R.string.release_to_cancel)
    else stringResource(R.string.hold_to_delete_label)

    val cd = stringResource(R.string.cd_delete)

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f))
            .border(
                width = 1.dp,
                color = if (isHolding) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape = CircleShape,
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val fillJob = scope.launch {
                            progress.snapTo(0f)
                            progress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(
                                    durationMillis = holdDurationMillis,
                                    easing = LinearEasing,
                                ),
                            )
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            delay(60L)
                            onConfirmedDelete()
                        }
                        tryAwaitRelease()
                        isHolding = false
                        if (fillJob.isActive) {
                            fillJob.cancel()
                            scope.launch {
                                progress.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                )
                            }
                        }
                    },
                )
            }
            .semantics { contentDescription = cd }
            .testTag(testTag),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.85f)),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = null,
                tint = if (progress.value > 0.48f) MaterialTheme.colorScheme.onError
                else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (progress.value > 0.48f) MaterialTheme.colorScheme.onError
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
