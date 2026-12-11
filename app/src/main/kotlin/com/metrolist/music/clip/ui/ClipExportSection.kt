package com.metrolist.music.clip.ui

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.music.R
import com.metrolist.music.clip.export.ClipThumbnailGenerator
import com.metrolist.music.clip.model.AspectRatioOption
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.model.ExportState
import com.metrolist.music.clip.model.ThumbnailState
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
    clipDurationMs: Long,
    exportState: ExportState,
    thumbnailState: ThumbnailState,
    onQualityChange: (VideoQuality) -> Unit,
    onFpsChange: (VideoFps) -> Unit,
    onStartRender: () -> Unit,
    onCancelRender: () -> Unit,
    onShare: (Uri) -> Unit,
    onSaveThumbnail: () -> Unit,
    onShareThumbnail: (Uri) -> Unit,
    onResetStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRendering = exportState is ExportState.Rendering
    val (outW, outH) = aspectRatio.dimensions(quality)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Video quality
        Text(
            text = stringResource(R.string.clip_export_quality),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VideoQuality.entries.forEach { option ->
                val selected = option == quality
                Surface(
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !isRendering) { onQualityChange(option) }
                        .testTag("clip_quality_${option.label}"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (option == VideoQuality.HD_720) "720p HD" else "1080p Full HD",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }
        }

        // Frame rate
        Text(
            text = stringResource(R.string.clip_export_fps),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VideoFps.entries.forEach { option ->
                val selected = option == fps
                Surface(
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !isRendering) { onFpsChange(option) }
                        .testTag("clip_fps_${option.fps}"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${option.fps} FPS",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }
        }

        // Output spec summary
        val durFormatted = if (clipDurationMs >= 60_000L) {
            formatSecondsCompact(clipDurationMs)
        } else {
            "${(clipDurationMs / 1000L).coerceAtLeast(1)}s"
        }
        val formatTag = if (aspectRatio.isYouTubeFormat) "YouTube 16:9 · " else ""
        Text(
            text = "Output: $formatTag${outW}×${outH} MP4 · ${fps.fps}fps · $durFormatted",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        when (exportState) {
            is ExportState.Idle -> {
                Button(
                    onClick = onStartRender,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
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
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = exportState.stage,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${(exportState.progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        LinearProgressIndicator(
                            progress = { exportState.progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )

                        OutlinedButton(
                            onClick = onCancelRender,
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("clip_cancel_render_button"),
                        ) {
                            Text(stringResource(R.string.clip_render_cancel))
                        }
                    }
                }
            }

            is ExportState.Completed -> {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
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
                                    text = exportState.displayPath,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (exportState.thumbnailDisplayPath != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${stringResource(R.string.clip_thumbnail_auto_saved_note)} ${exportState.thumbnailDisplayPath}",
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
                                onClick = { onShare(exportState.outputUri) },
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
                            if (exportState.thumbnailUri != null) {
                                OutlinedButton(
                                    onClick = { onShareThumbnail(exportState.thumbnailUri) },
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
                        if (exportState.thumbnailUri != null) {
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
                        modifier = Modifier.padding(16.dp),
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
                                text = exportState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = onStartRender) {
                                Text(stringResource(R.string.clip_retry))
                            }
                            TextButton(onClick = onResetStatus) {
                                Text(stringResource(R.string.clip_render_cancel))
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
            onSaveThumbnail = onSaveThumbnail,
            onShareThumbnail = onShareThumbnail,
        )

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun YouTubeThumbnailCard(
    renderInput: ClipRenderInput,
    previewTimeMs: Long,
    thumbnailState: ThumbnailState,
    onSaveThumbnail: () -> Unit,
    onShareThumbnail: (Uri) -> Unit,
) {
    val context = LocalContext.current
    val typefaceCache = remember(context) { ClipTypefaceCache(context.applicationContext) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clip_thumbnail_card"),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.clip_thumbnail_section_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${renderInput.theme.name} • 16:9",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.clip_thumbnail_auto_badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            // Live auto-adapting 16:9 thumbnail preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp)),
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

            when (thumbnailState) {
                is ThumbnailState.Idle -> {
                    OutlinedButton(
                        onClick = onSaveThumbnail,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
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
                    Text(
                        text = thumbnailState.displayPath,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { onShareThumbnail(thumbnailState.outputUri) },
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

                is ThumbnailState.Error -> {
                    Text(
                        text = thumbnailState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                    OutlinedButton(
                        onClick = onSaveThumbnail,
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
