package com.metrolist.music.clip.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.music.R
import com.metrolist.music.clip.model.ClipCreationMode
import com.metrolist.music.clip.model.ClipLyricLine
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

private val MAX_DURATION_PRESETS_MS = listOf(
    30_000L to "30s",
    40_000L to "40s",
    60_000L to "1m",
    120_000L to "2m",
    180_000L to "3m",
)

@Composable
fun ClipTimelineSection(
    songId: String,
    songDurationMs: Long,
    clipStartMs: Long,
    clipEndMs: Long,
    maxClipDurationMs: Long,
    isFullMusic: Boolean,
    previewPositionMs: Long,
    lyrics: List<ClipLyricLine>,
    isLoadingLyrics: Boolean,
    creationMode: ClipCreationMode,
    onCreationModeChange: (ClipCreationMode) -> Unit,
    onRangeChange: (Long, Long, Boolean) -> Unit,
    onRangeCommit: () -> Unit,
    onPlayheadScrub: (Long, Boolean) -> Unit,
    onReplayFromStart: () -> Unit,
    onMaxDurationChange: (Long) -> Unit,
    onSelectFullMusic: () -> Unit,
    onSelectLyricLine: (ClipLyricLine) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current

    val lyricViewState = when {
        creationMode == ClipCreationMode.VISUALIZER_ONLY -> 3
        isLoadingLyrics -> 0
        lyrics.isEmpty() -> 1
        else -> 2
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("clip_timeline_scroll_list"),
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "creation_mode") {
            StudioSectionCard {
                Text(
                    text = stringResource(R.string.clip_creation_mode_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ClipCreationMode.entries.forEach { mode ->
                        val selected = mode == creationMode
                        val interactionSource = remember { MutableInteractionSource() }
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            animationSpec = tween(180),
                            label = "creation_mode_bg",
                        )
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(180),
                            label = "creation_mode_fg",
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            },
                            animationSpec = tween(180),
                            label = "creation_mode_border",
                        )
                        val iconRes = if (mode == ClipCreationMode.LYRICS_VIDEO) {
                            R.drawable.lyrics
                        } else {
                            R.drawable.graphic_eq
                        }
                        val labelRes = if (mode == ClipCreationMode.LYRICS_VIDEO) {
                            R.string.clip_creation_mode_lyrics
                        } else {
                            R.string.clip_creation_mode_visualizer
                        }

                        Surface(
                            color = bgColor,
                            contentColor = contentColor,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .clipPressScale(interactionSource)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(interactionSource = interactionSource) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCreationModeChange(mode)
                                }
                                .testTag("clip_creation_mode_${mode.name.lowercase()}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                modifier = Modifier.padding(horizontal = 12.dp),
                            ) {
                                Icon(
                                    painter = painterResource(iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Unified Timeline Control Deck Card
        item(key = "timeline_controls") {
            StudioSectionCard {
                // Time range readout + From Start + Length pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${formatSecondsTenths(clipStartMs)}  →  ${formatSecondsTenths(clipEndMs)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary),
                            )
                            Text(
                                text = "Playhead ${formatSecondsTenths(previewPositionMs.coerceIn(clipStartMs, clipEndMs))}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val replayInteraction = remember { MutableInteractionSource() }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(36.dp)
                                .clipPressScale(replayInteraction)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(interactionSource = replayInteraction) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onReplayFromStart()
                                }
                                .testTag("clip_timeline_replay_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.replay),
                                    contentDescription = stringResource(R.string.clip_replay_start),
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = "From Start",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .animateContentSize(),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp),
                            ) {
                                val clipLenMs = (clipEndMs - clipStartMs).coerceAtLeast(1_000L)
                                val lengthBadgeText = when {
                                    isFullMusic -> "Full • ${formatSecondsCompact(clipLenMs)}"
                                    clipLenMs >= 60_000L -> formatSecondsCompact(clipLenMs)
                                    else -> "%.1fs".format(clipLenMs / 1000f)
                                }
                                Text(
                                    text = lengthBadgeText,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }
                }

                // Dual-handle timeline with draggable & tappable playhead
                DualHandleClipTimeline(
                    seed = songId,
                    songDurationMs = songDurationMs,
                    clipStartMs = clipStartMs,
                    clipEndMs = clipEndMs,
                    previewPositionMs = previewPositionMs,
                    onRangeChange = onRangeChange,
                    onRangeCommit = onRangeCommit,
                    onPlayheadScrub = onPlayheadScrub,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .testTag("clip_dual_handle_timeline"),
                )

                // Fine-tune +/- 0.5s precision nudge row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrimNudgePair(
                        label = stringResource(R.string.clip_trim_start_label),
                        onMinus = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val nextStart = (clipStartMs - 500L).coerceAtLeast(0L)
                            onRangeChange(nextStart, clipEndMs, false)
                        },
                        onPlus = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val nextStart = (clipStartMs + 500L).coerceAtMost(clipEndMs - 3_000L)
                            onRangeChange(nextStart, clipEndMs, false)
                        },
                        tagPrefix = "start",
                    )
                    TrimNudgePair(
                        label = stringResource(R.string.clip_trim_end_label),
                        onMinus = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val nextEnd = (clipEndMs - 500L).coerceAtLeast(clipStartMs + 3_000L)
                            onRangeChange(clipStartMs, nextEnd, false)
                        },
                        onPlus = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val nextEnd = (clipEndMs + 500L).coerceAtMost(songDurationMs)
                            onRangeChange(clipStartMs, nextEnd, false)
                        },
                        tagPrefix = "end",
                    )
                }

                Text(
                    text = stringResource(R.string.clip_timeline_gesture_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Adjustable max duration row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.clip_max_duration_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        item(key = "full_music") {
                            StudioSelectablePill(
                                label = stringResource(R.string.clip_duration_full_music),
                                selected = isFullMusic,
                                leadingIconRes = R.drawable.music_note,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectFullMusic()
                                },
                                modifier = Modifier.testTag("clip_duration_full_music"),
                            )
                        }
                        items(MAX_DURATION_PRESETS_MS, key = { it.second }) { (presetMs, label) ->
                            val selected = !isFullMusic && abs(maxClipDurationMs - presetMs) < 1000L
                            StudioSelectablePill(
                                label = label,
                                selected = selected,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onMaxDurationChange(presetMs)
                                },
                                modifier = Modifier.testTag("clip_maxlen_$label"),
                            )
                        }
                    }
                }
            }
        }

        // Lyrics line selector or fallback notice rendered directly inside the unified scrollable LazyColumn
        when (lyricViewState) {
            0 -> {
                item(key = "lyrics_loading") {
                    StudioSectionCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.clip_loading_lyrics),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            1 -> {
                item(key = "lyrics_empty") {
                    StudioSectionCard(
                        iconRes = R.drawable.music_note,
                        title = stringResource(R.string.clip_duration_full_music),
                    ) {
                        Text(
                            text = stringResource(R.string.clip_no_lyrics_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            3 -> {
                item(key = "visualizer_mode_notice") {
                    StudioSectionCard(
                        iconRes = R.drawable.graphic_eq,
                        title = stringResource(R.string.clip_creation_mode_visualizer),
                    ) {
                        Text(
                            text = stringResource(R.string.clip_creation_mode_visualizer_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (lyrics.isNotEmpty()) {
                            StudioSelectablePill(
                                label = stringResource(R.string.clip_creation_mode_switch_to_lyrics),
                                selected = false,
                                leadingIconRes = R.drawable.lyrics,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCreationModeChange(ClipCreationMode.LYRICS_VIDEO)
                                },
                                modifier = Modifier.testTag("clip_switch_to_lyrics_pill"),
                            )
                        }
                    }
                }
            }

            else -> {
                item(key = "lyrics_hint") {
                    Text(
                        text = stringResource(R.string.clip_tap_lyric_hint),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }

                items(lyrics, key = { it.index }) { line ->
                    val inClip = line.endMs > clipStartMs && line.startMs < clipEndMs
                    val isActive = previewPositionMs in line.startMs..line.endMs

                    val rowBg by animateColorAsState(
                        targetValue = when {
                            isActive -> MaterialTheme.colorScheme.primaryContainer
                            inClip -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        animationSpec = tween(180),
                        label = "lyric_row_bg",
                    )
                    val rowBorder by animateColorAsState(
                        targetValue = if (isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f)
                        },
                        animationSpec = tween(180),
                        label = "lyric_row_border",
                    )

                    Surface(
                        color = rowBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, rowBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectLyricLine(line)
                            }
                            .testTag("clip_lyric_line_${line.index}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.primary
                                } else if (inClip) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                contentColor = if (isActive) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else if (inClip) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                shape = RoundedCornerShape(7.dp),
                            ) {
                                Text(
                                    text = formatSecondsCompact(line.startMs),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                )
                            }
                            Text(
                                text = line.text,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isActive || inClip) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrimNudgePair(
    label: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    tagPrefix: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 2.dp),
        )
        NudgeChip(text = "-0.5s", onClick = onMinus, tag = "clip_nudge_${tagPrefix}_minus")
        NudgeChip(text = "+0.5s", onClick = onPlus, tag = "clip_nudge_${tagPrefix}_plus")
    }
}

@Composable
private fun NudgeChip(
    text: String,
    onClick: () -> Unit,
    tag: String,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(34.dp)
            .clipPressScale(interactionSource)
            .clip(RoundedCornerShape(10.dp))
            .clickable(interactionSource = interactionSource, onClick = onClick)
            .testTag(tag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private enum class DragTarget {
    NONE,
    START_HANDLE,
    END_HANDLE,
    PLAYHEAD,
    WINDOW,
}

@Composable
private fun DualHandleClipTimeline(
    seed: String,
    songDurationMs: Long,
    clipStartMs: Long,
    clipEndMs: Long,
    previewPositionMs: Long,
    onRangeChange: (Long, Long, Boolean) -> Unit,
    onRangeCommit: () -> Unit,
    onPlayheadScrub: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val handleWidthPx = with(density) { 16.dp.toPx() }
    val touchSlopPx = with(density) { 28.dp.toPx() }
    val topRailPx = with(density) { 13.dp.toPx() }

    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val trackBgColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val mutedBarColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
    val selectedBarColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
    val dimMaskColor = Color.Black.copy(alpha = 0.42f)
    val playheadColor = MaterialTheme.colorScheme.tertiary
    val onPlayheadColor = MaterialTheme.colorScheme.onTertiary

    val latestStart by rememberUpdatedState(clipStartMs)
    val latestEnd by rememberUpdatedState(clipEndMs)
    val latestPreviewPos by rememberUpdatedState(previewPositionMs)
    val latestDuration by rememberUpdatedState(songDurationMs.coerceAtLeast(15_000L))
    val latestOnRangeChange by rememberUpdatedState(onRangeChange)
    val latestOnRangeCommit by rememberUpdatedState(onRangeCommit)
    val latestOnPlayheadScrub by rememberUpdatedState(onPlayheadScrub)

    var widthPx by remember { mutableFloatStateOf(1f) }
    var heightPx by remember { mutableFloatStateOf(1f) }
    var dragTarget by remember { mutableStateOf(DragTarget.NONE) }
    var initialDragStartMs by remember { mutableLongStateOf(0L) }
    var initialDragEndMs by remember { mutableLongStateOf(0L) }
    var initialPlayheadMs by remember { mutableLongStateOf(0L) }
    var latestScrubbedMs by remember { mutableLongStateOf(0L) }
    var accumulatedDeltaPx by remember { mutableFloatStateOf(0f) }

    val thumbScale by animateFloatAsState(
        targetValue = if (dragTarget == DragTarget.PLAYHEAD) 1.28f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "playhead_thumb_scale",
    )

    val waveformHeights = remember(seed) {
        val hashBase = seed.hashCode()
        FloatArray(64) { i ->
            val v = abs(sin((i + 1) * 0.50f + (hashBase % 19)))
            0.26f + 0.74f * v
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(trackBgColor)
            .onSizeChanged {
                widthPx = it.width.toFloat().coerceAtLeast(1f)
                heightPx = it.height.toFloat().coerceAtLeast(1f)
            }
            .pointerInput(songDurationMs) {
                detectTapGestures { offset ->
                    val usableW = (widthPx - 2 * handleWidthPx).coerceAtLeast(1f)
                    val startX = handleWidthPx + (latestStart.toFloat() / latestDuration) * usableW
                    val endX = handleWidthPx + (latestEnd.toFloat() / latestDuration) * usableW
                    if (offset.x in (startX - 4f)..(endX + 4f)) {
                        val tappedFraction = ((offset.x - handleWidthPx) / usableW).coerceIn(0f, 1f)
                        val tappedMs = (tappedFraction * latestDuration).toLong()
                            .coerceIn(latestStart, latestEnd)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnPlayheadScrub(tappedMs, false)
                    }
                }
            }
            .pointerInput(songDurationMs) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val usableW = (widthPx - 2 * handleWidthPx).coerceAtLeast(1f)
                        val startX = handleWidthPx + (latestStart.toFloat() / latestDuration) * usableW
                        val endX = handleWidthPx + (latestEnd.toFloat() / latestDuration) * usableW
                        val clampedPreview = latestPreviewPos.coerceIn(latestStart, latestEnd)
                        val playheadX = handleWidthPx + (clampedPreview.toFloat() / latestDuration) * usableW

                        val distStart = abs(offset.x - (startX - handleWidthPx * 0.4f))
                        val distEnd = abs(offset.x - (endX + handleWidthPx * 0.4f))
                        val distPlayhead = abs(offset.x - playheadX)
                        val inTopScrubZone = offset.y <= heightPx * 0.48f

                        dragTarget = when {
                            distPlayhead <= touchSlopPx &&
                                (inTopScrubZone || (offset.x > startX + handleWidthPx * 0.45f && offset.x < endX - handleWidthPx * 0.45f)) ->
                                DragTarget.PLAYHEAD
                            distStart <= touchSlopPx && distStart <= distEnd -> DragTarget.START_HANDLE
                            distEnd <= touchSlopPx -> DragTarget.END_HANDLE
                            offset.x in startX..endX && inTopScrubZone -> DragTarget.PLAYHEAD
                            offset.x in startX..endX -> DragTarget.WINDOW
                            distStart < distEnd -> DragTarget.START_HANDLE
                            else -> DragTarget.END_HANDLE
                        }
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        initialDragStartMs = latestStart
                        initialDragEndMs = latestEnd
                        initialPlayheadMs = clampedPreview
                        latestScrubbedMs = clampedPreview
                        accumulatedDeltaPx = 0f
                    },
                    onDragEnd = {
                        when (dragTarget) {
                            DragTarget.START_HANDLE,
                            DragTarget.END_HANDLE,
                            DragTarget.WINDOW -> latestOnRangeCommit()
                            DragTarget.PLAYHEAD -> latestOnPlayheadScrub(latestScrubbedMs, false)
                            DragTarget.NONE -> Unit
                        }
                        dragTarget = DragTarget.NONE
                    },
                    onDragCancel = {
                        when (dragTarget) {
                            DragTarget.START_HANDLE,
                            DragTarget.END_HANDLE,
                            DragTarget.WINDOW -> latestOnRangeCommit()
                            DragTarget.PLAYHEAD -> latestOnPlayheadScrub(latestScrubbedMs, false)
                            DragTarget.NONE -> Unit
                        }
                        dragTarget = DragTarget.NONE
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        accumulatedDeltaPx += dragAmount
                        val usableW = (widthPx - 2 * handleWidthPx).coerceAtLeast(1f)
                        val deltaMs = ((accumulatedDeltaPx / usableW) * latestDuration).toLong()

                        when (dragTarget) {
                            DragTarget.START_HANDLE -> {
                                val newStart = (initialDragStartMs + deltaMs).coerceIn(0L, latestEnd - 3_000L)
                                latestOnRangeChange(newStart, latestEnd, true)
                            }
                            DragTarget.END_HANDLE -> {
                                val newEnd = (initialDragEndMs + deltaMs).coerceIn(latestStart + 3_000L, latestDuration)
                                latestOnRangeChange(latestStart, newEnd, true)
                            }
                            DragTarget.WINDOW -> {
                                val windowLen = initialDragEndMs - initialDragStartMs
                                val clampedStart = (initialDragStartMs + deltaMs)
                                    .coerceIn(0L, max(0L, latestDuration - windowLen))
                                latestOnRangeChange(clampedStart, clampedStart + windowLen, true)
                            }
                            DragTarget.PLAYHEAD -> {
                                val newPos = (initialPlayheadMs + deltaMs).coerceIn(latestStart, latestEnd)
                                latestScrubbedMs = newPos
                                latestOnPlayheadScrub(newPos, true)
                            }
                            DragTarget.NONE -> Unit
                        }
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val usableW = (size.width - 2 * handleWidthPx).coerceAtLeast(1f)
            val safeDur = songDurationMs.coerceAtLeast(15_000L)
            val startX = handleWidthPx + (clipStartMs.toFloat() / safeDur) * usableW
            val endX = handleWidthPx + (clipEndMs.toFloat() / safeDur) * usableW
            val clampedPlayhead = previewPositionMs.coerceIn(clipStartMs, clipEndMs)
            val playheadX = handleWidthPx + (clampedPlayhead.toFloat() / safeDur) * usableW

            val waveTop = topRailPx
            val waveH = (size.height - topRailPx - 4.dp.toPx()).coerceAtLeast(12f)
            val waveCenterY = waveTop + waveH * 0.5f

            // Subtle selected-range backdrop tint
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        primaryColor.copy(alpha = 0.14f),
                        primaryColor.copy(alpha = 0.06f),
                    ),
                ),
                topLeft = Offset(startX, 0f),
                size = Size((endX - startX).coerceAtLeast(1f), size.height),
            )

            // Draw stylized waveform bars
            val barCount = waveformHeights.size
            val step = usableW / barCount
            val barW = (step * 0.54f).coerceAtLeast(2f)
            val maxBarH = waveH * 0.74f
            for (i in 0 until barCount) {
                val cx = handleWidthPx + i * step + step * 0.5f
                val h = maxBarH * waveformHeights[i]
                val inside = cx in startX..endX
                val played = inside && cx <= playheadX
                drawRoundRect(
                    color = when {
                        played -> playheadColor.copy(alpha = 0.90f)
                        inside -> selectedBarColor
                        else -> mutedBarColor
                    },
                    topLeft = Offset(cx - barW / 2f, waveCenterY - h / 2f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                )
            }

            // Shade outside selected range
            if (startX > 0f) {
                drawRect(color = dimMaskColor, topLeft = Offset.Zero, size = Size(startX, size.height))
            }
            if (endX < size.width) {
                drawRect(
                    color = dimMaskColor,
                    topLeft = Offset(endX, 0f),
                    size = Size(size.width - endX, size.height),
                )
            }

            // Top and bottom bracket bars
            drawRect(
                color = primaryColor,
                topLeft = Offset(startX, waveTop - 3.dp.toPx()),
                size = Size((endX - startX).coerceAtLeast(1f), 3.dp.toPx()),
            )
            drawRect(
                color = primaryColor,
                topLeft = Offset(startX, size.height - 4.dp.toPx()),
                size = Size((endX - startX).coerceAtLeast(1f), 4.dp.toPx()),
            )

            // Subtle bottom window grip pill
            val winW = (endX - startX)
            if (winW > 36.dp.toPx()) {
                val gripW = (winW * 0.28f).coerceIn(18.dp.toPx(), 48.dp.toPx())
                drawRoundRect(
                    color = onPrimaryColor.copy(alpha = 0.85f),
                    topLeft = Offset((startX + endX - gripW) * 0.5f, size.height - 3.dp.toPx()),
                    size = Size(gripW, 2.dp.toPx()),
                    cornerRadius = CornerRadius(2f, 2f),
                )
            }

            // Left handle
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(startX - handleWidthPx, 0f),
                size = Size(handleWidthPx, size.height),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            )
            drawRoundRect(
                color = onPrimaryColor,
                topLeft = Offset(startX - handleWidthPx * 0.58f, size.height * 0.28f),
                size = Size(2.5.dp.toPx(), size.height * 0.44f),
                cornerRadius = CornerRadius(2f, 2f),
            )

            // Right handle
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(endX, 0f),
                size = Size(handleWidthPx, size.height),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            )
            drawRoundRect(
                color = onPrimaryColor,
                topLeft = Offset(endX + handleWidthPx * 0.42f, size.height * 0.28f),
                size = Size(2.5.dp.toPx(), size.height * 0.44f),
                cornerRadius = CornerRadius(2f, 2f),
            )

            // Playhead needle + animated draggable thumb
            val px = playheadX.coerceIn(startX, endX)
            val thumbRadius = 6.5.dp.toPx() * thumbScale
            drawRect(
                color = playheadColor,
                topLeft = Offset(px - 1.5.dp.toPx(), topRailPx * 0.5f),
                size = Size(3.dp.toPx(), size.height - topRailPx * 0.5f - 2.dp.toPx()),
            )
            if (dragTarget == DragTarget.PLAYHEAD) {
                drawCircle(
                    color = playheadColor.copy(alpha = 0.28f),
                    radius = thumbRadius * 1.55f,
                    center = Offset(px, topRailPx * 0.65f),
                )
            }
            drawCircle(
                color = playheadColor,
                radius = thumbRadius,
                center = Offset(px, topRailPx * 0.65f),
            )
            drawCircle(
                color = onPlayheadColor,
                radius = thumbRadius * 0.42f,
                center = Offset(px, topRailPx * 0.65f),
            )
        }
    }
}
