package com.metrolist.music.clip.ui

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.music.R
import com.metrolist.music.clip.export.ClipThumbnailGenerator
import com.metrolist.music.clip.model.AspectRatioOption
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ClipThumbnailLightingStyle
import com.metrolist.music.clip.model.ClipThumbnailModeLabel
import com.metrolist.music.clip.model.ClipThumbnailPaletteMode
import com.metrolist.music.clip.model.ClipThumbnailStyle
import com.metrolist.music.clip.model.ExportState
import com.metrolist.music.clip.model.ThumbnailState
import com.metrolist.music.clip.model.VideoBitrateTier
import com.metrolist.music.clip.model.VideoFps
import com.metrolist.music.clip.model.VideoQuality
import com.metrolist.music.clip.render.ClipTypefaceCache

@Composable
fun ClipExportSection(
    renderInput: ClipRenderInput,
    previewTimeMs: Long,
    aspectRatio: AspectRatioOption,
    quality: VideoQuality,
    fps: VideoFps,
    bitrateTier: VideoBitrateTier,
    clipDurationMs: Long,
    exportState: ExportState,
    thumbnailState: ThumbnailState,
    onQualityChange: (VideoQuality) -> Unit,
    onFpsChange: (VideoFps) -> Unit,
    onBitrateTierChange: (VideoBitrateTier) -> Unit,
    onStartRender: () -> Unit,
    onCancelRender: () -> Unit,
    onShare: (Uri) -> Unit,
    onSaveThumbnail: () -> Unit,
    onShareThumbnail: (Uri) -> Unit,
    onThumbnailStyleChange: (ClipThumbnailStyle) -> Unit,
    onThumbnailModeLabelChange: (ClipThumbnailModeLabel) -> Unit,
    onThumbnailPaletteModeChange: (ClipThumbnailPaletteMode) -> Unit,
    onThumbnailLightingStyleChange: (ClipThumbnailLightingStyle) -> Unit,
    onThumbnailShowPlayCtaChange: (Boolean) -> Unit,
    onThumbnailShowSpectrumChange: (Boolean) -> Unit,
    onThumbnailKickerTextChange: (String) -> Unit,
    onResetStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val isRendering = exportState is ExportState.Rendering
    val (outW, outH) = aspectRatio.dimensions(quality)

    val durFormatted = if (clipDurationMs >= 60_000L) {
        formatSecondsCompact(clipDurationMs)
    } else {
        "${(clipDurationMs / 1000L).coerceAtLeast(1)}s"
    }
    val formatTag = if (aspectRatio.isYouTubeFormat) "YouTube 16:9 · " else ""

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Card 1: Video Render Settings & Action
        StudioSectionCard(
            title = "Video Render Settings",
            subtitle = "Output: $formatTag${outW}×${outH} MP4 · ${fps.fps}fps · ${bitrateTier.label} · $durFormatted",
            iconRes = R.drawable.upload,
            trailingHeader = if (renderInput.customization.audioReactivity != com.metrolist.music.clip.model.AudioReactivityLevel.OFF) {
                {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("clip_audio_sync_badge"),
                    ) {
                        Text(
                            text = "Audio Sync: ${renderInput.customization.audioReactivity.label}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        )
                    }
                }
            } else {
                null
            },
        ) {
            // Video quality
            Text(
                text = stringResource(R.string.clip_export_quality),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                VideoQuality.entries.forEach { option ->
                    val selected = option == quality
                    ExportSegmentedOption(
                        label = if (option == VideoQuality.HD_720) "720p HD" else "1080p Full HD",
                        selected = selected,
                        enabled = !isRendering,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQualityChange(option)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clip_quality_${option.label}"),
                    )
                }
            }

            // Frame rate
            Text(
                text = stringResource(R.string.clip_export_fps),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                VideoFps.entries.forEach { option ->
                    val selected = option == fps
                    ExportSegmentedOption(
                        label = "${option.fps} FPS",
                        selected = selected,
                        enabled = !isRendering,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFpsChange(option)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clip_fps_${option.fps}"),
                    )
                }
            }

            // Encoding detail / bitrate tier
            Text(
                text = stringResource(R.string.clip_export_bitrate_tier),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                VideoBitrateTier.entries.forEach { option ->
                    val selected = option == bitrateTier
                    ExportSegmentedOption(
                        label = option.label,
                        selected = selected,
                        enabled = !isRendering,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBitrateTierChange(option)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clip_bitrate_${option.name.lowercase()}"),
                    )
                }
            }

            AnimatedContent(
                targetState = exportState,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                },
                contentKey = { it::class },
                label = "export_state_transition",
            ) { state ->
                when (state) {
                    is ExportState.Idle -> {
                        val renderInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartRender()
                            },
                            shape = RoundedCornerShape(16.dp),
                            interactionSource = renderInteraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clipPressScale(renderInteraction)
                                .testTag("clip_render_button"),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.upload),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.clip_render_start),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    is ExportState.Rendering -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = state.stage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${(state.progress * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { state.progress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                )

                                OutlinedButton(
                                    onClick = onCancelRender,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .height(48.dp)
                                        .testTag("clip_cancel_render_button"),
                                ) {
                                    Text(stringResource(R.string.clip_render_cancel))
                                }
                            }
                        }
                    }

                    is ExportState.Completed -> {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.check),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column {
                                        Text(
                                            text = stringResource(R.string.clip_render_done_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = state.displayPath,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (state.thumbnailDisplayPath != null) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "${stringResource(R.string.clip_thumbnail_auto_saved_note)} ${state.thumbnailDisplayPath}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = { onShare(state.outputUri) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("clip_share_button"),
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.share),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(R.string.clip_share_video))
                                    }
                                    if (state.thumbnailUri != null) {
                                        OutlinedButton(
                                            onClick = { onShareThumbnail(state.thumbnailUri) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("clip_completed_share_thumb_button"),
                                        ) {
                                            Text(stringResource(R.string.clip_thumbnail_share))
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = onResetStatus,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text(stringResource(R.string.clip_render_another))
                                        }
                                    }
                                }
                                if (state.thumbnailUri != null) {
                                    TextButton(
                                        onClick = onResetStatus,
                                        modifier = Modifier.align(Alignment.End),
                                    ) {
                                        Text(stringResource(R.string.clip_render_another))
                                    }
                                }
                            }
                        }
                    }

                    is ExportState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.error),
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onStartRender,
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Text(stringResource(R.string.clip_retry))
                                    }
                                    TextButton(
                                        onClick = onResetStatus,
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Text(stringResource(R.string.clip_render_cancel))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Theme-matched YouTube Thumbnail Generator Card (16:9 · 1280×720)
        YouTubeThumbnailCard(
            renderInput = renderInput,
            previewTimeMs = previewTimeMs,
            thumbnailState = thumbnailState,
            onThumbnailStyleChange = onThumbnailStyleChange,
            onThumbnailModeLabelChange = onThumbnailModeLabelChange,
            onThumbnailPaletteModeChange = onThumbnailPaletteModeChange,
            onThumbnailLightingStyleChange = onThumbnailLightingStyleChange,
            onThumbnailShowPlayCtaChange = onThumbnailShowPlayCtaChange,
            onThumbnailShowSpectrumChange = onThumbnailShowSpectrumChange,
            onThumbnailKickerTextChange = onThumbnailKickerTextChange,
            onSaveThumbnail = onSaveThumbnail,
            onShareThumbnail = onShareThumbnail,
        )

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ExportSegmentedOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(180),
        label = "export_opt_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(180),
        label = "export_opt_fg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        },
        animationSpec = tween(180),
        label = "export_opt_border",
    )

    Surface(
        color = bgColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .height(48.dp)
            .clipPressScale(interactionSource)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, interactionSource = interactionSource, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun YouTubeThumbnailCard(
    renderInput: ClipRenderInput,
    previewTimeMs: Long,
    thumbnailState: ThumbnailState,
    onThumbnailStyleChange: (ClipThumbnailStyle) -> Unit,
    onThumbnailModeLabelChange: (ClipThumbnailModeLabel) -> Unit,
    onThumbnailPaletteModeChange: (ClipThumbnailPaletteMode) -> Unit,
    onThumbnailLightingStyleChange: (ClipThumbnailLightingStyle) -> Unit,
    onThumbnailShowPlayCtaChange: (Boolean) -> Unit,
    onThumbnailShowSpectrumChange: (Boolean) -> Unit,
    onThumbnailKickerTextChange: (String) -> Unit,
    onSaveThumbnail: () -> Unit,
    onShareThumbnail: (Uri) -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val typefaceCache = remember(context) { ClipTypefaceCache(context.applicationContext) }
    val channelLabel = renderInput.branding.effectiveChannelLabel.ifBlank { "Metrolist Music" }
    val selectedThumbStyle = renderInput.customization.thumbnailStyle
    val selectedModeLabel = renderInput.customization.thumbnailModeLabel
    val selectedPaletteMode = renderInput.customization.thumbnailPaletteMode
    val selectedLightingStyle = renderInput.customization.thumbnailLightingStyle
    val showPlayCta = renderInput.customization.thumbnailShowPlayCta
    val showSpectrum = renderInput.customization.thumbnailShowSpectrum
    val kickerText = renderInput.customization.thumbnailKickerText
    val styleListState = rememberLazyListState()
    val badgeModeListState = rememberLazyListState()

    LaunchedEffect(selectedThumbStyle) {
        val idx = ClipThumbnailStyle.entries.indexOf(selectedThumbStyle).coerceAtLeast(0)
        styleListState.animateScrollToItem(idx)
    }
    LaunchedEffect(selectedModeLabel) {
        val idx = ClipThumbnailModeLabel.entries.indexOf(selectedModeLabel).coerceAtLeast(0)
        badgeModeListState.animateScrollToItem(idx)
    }

    StudioSectionCard(
        title = stringResource(R.string.clip_thumbnail_section_title),
        subtitle = "${renderInput.theme.name} • $channelLabel",
        iconRes = R.drawable.insert_photo,
        trailingHeader = {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.clip_thumbnail_auto_badge),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
        },
        modifier = Modifier.testTag("clip_thumbnail_card"),
    ) {
        // Live 16:9 promotional YouTube thumbnail preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(14.dp),
                )
                .clip(RoundedCornerShape(14.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                ClipThumbnailGenerator.drawThumbnailToCanvas(
                    canvas = drawContext.canvas.nativeCanvas,
                    width = size.width.toInt().coerceAtLeast(1),
                    height = size.height.toInt().coerceAtLeast(1),
                    input = renderInput,
                    previewTimeMs = previewTimeMs,
                    typefaceCache = typefaceCache,
                )
            }
        }

        Text(
            text = stringResource(R.string.clip_thumbnail_layout_label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(
            state = styleListState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(ClipThumbnailStyle.entries, key = { _, styleOption -> styleOption.name }) { _, styleOption ->
                val isSelected = selectedThumbStyle == styleOption
                val interactionSource = remember { MutableInteractionSource() }
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onThumbnailStyleChange(styleOption)
                    },
                    label = {
                        Text(
                            text = styleOption.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    ),
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clipPressScale(interactionSource)
                        .testTag("clip_thumb_style_${styleOption.name.lowercase()}"),
                )
            }
        }

        Text(
            text = stringResource(R.string.clip_thumbnail_badge_mode_label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(
            state = badgeModeListState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(ClipThumbnailModeLabel.entries, key = { _, modeOption -> modeOption.name }) { _, modeOption ->
                val isSelected = selectedModeLabel == modeOption
                val interactionSource = remember { MutableInteractionSource() }
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onThumbnailModeLabelChange(modeOption)
                    },
                    label = {
                        Text(
                            text = modeOption.optionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        selectedBorderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                    ),
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clipPressScale(interactionSource)
                        .testTag("clip_thumb_mode_${modeOption.name.lowercase()}"),
                )
            }
        }

        Text(
            text = stringResource(R.string.clip_thumbnail_palette_mode_label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(ClipThumbnailPaletteMode.entries, key = { _, mode -> mode.name }) { _, mode ->
                val isSelected = selectedPaletteMode == mode
                val interactionSource = remember { MutableInteractionSource() }
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onThumbnailPaletteModeChange(mode)
                    },
                    label = {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        selectedBorderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f),
                    ),
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clipPressScale(interactionSource)
                        .testTag("clip_thumb_palette_${mode.name.lowercase()}"),
                )
            }
        }

        Text(
            text = stringResource(R.string.clip_thumbnail_lighting_label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(ClipThumbnailLightingStyle.entries, key = { _, lighting -> lighting.name }) { _, lighting ->
                val isSelected = selectedLightingStyle == lighting
                val interactionSource = remember { MutableInteractionSource() }
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onThumbnailLightingStyleChange(lighting)
                    },
                    label = {
                        Text(
                            text = lighting.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    ),
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clipPressScale(interactionSource)
                        .testTag("clip_thumb_lighting_${lighting.name.lowercase()}"),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val playInteraction = remember { MutableInteractionSource() }
            FilterChip(
                selected = showPlayCta,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onThumbnailShowPlayCtaChange(!showPlayCta)
                },
                label = {
                    Text(
                        text = stringResource(R.string.clip_thumbnail_play_cta_toggle),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (showPlayCta) FontWeight.Bold else FontWeight.Medium,
                    )
                },
                interactionSource = playInteraction,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clipPressScale(playInteraction)
                    .testTag("clip_thumb_toggle_play_cta"),
            )
            val waveInteraction = remember { MutableInteractionSource() }
            FilterChip(
                selected = showSpectrum,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onThumbnailShowSpectrumChange(!showSpectrum)
                },
                label = {
                    Text(
                        text = stringResource(R.string.clip_thumbnail_spectrum_toggle),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (showSpectrum) FontWeight.Bold else FontWeight.Medium,
                    )
                },
                interactionSource = waveInteraction,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clipPressScale(waveInteraction)
                    .testTag("clip_thumb_toggle_spectrum"),
            )
        }

        OutlinedTextField(
            value = kickerText,
            onValueChange = { onThumbnailKickerTextChange(it) },
            label = { Text(stringResource(R.string.clip_thumbnail_kicker_label)) },
            placeholder = { Text(stringResource(R.string.clip_thumbnail_kicker_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            trailingIcon = if (kickerText.isNotEmpty()) {
                {
                    IconButton(onClick = { onThumbnailKickerTextChange("") }) {
                        Icon(
                            painter = painterResource(R.drawable.close),
                            contentDescription = stringResource(R.string.clip_render_cancel),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("clip_thumb_kicker_input"),
        )

        AnimatedContent(
            targetState = thumbnailState,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
            },
            contentKey = { it::class },
            label = "thumbnail_state_transition",
        ) { state ->
            when (state) {
                is ThumbnailState.Idle -> {
                    val saveInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSaveThumbnail()
                        },
                        shape = RoundedCornerShape(14.dp),
                        interactionSource = saveInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clipPressScale(saveInteraction)
                            .testTag("clip_save_thumbnail_button"),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.upload),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.clip_thumbnail_save),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                is ThumbnailState.Saving -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.clip_thumbnail_saving),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                is ThumbnailState.Saved -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = state.displayPath,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onShareThumbnail(state.outputUri) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("clip_share_thumbnail_button"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.share),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.clip_thumbnail_share))
                            }
                            OutlinedButton(
                                onClick = onSaveThumbnail,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text(stringResource(R.string.clip_thumbnail_save_again))
                            }
                        }
                    }
                }

                is ThumbnailState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        OutlinedButton(
                            onClick = onSaveThumbnail,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text(stringResource(R.string.clip_retry))
                        }
                    }
                }
            }
        }
    }
}
