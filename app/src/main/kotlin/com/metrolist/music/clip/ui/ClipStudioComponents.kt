package com.metrolist.music.clip.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.music.R
import com.metrolist.music.clip.model.AspectRatioOption
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.render.ClipFrameRenderer
import com.metrolist.music.clip.render.ClipTypefaceCache

enum class ClipStudioTab(val titleRes: Int, val iconRes: Int, val testTag: String) {
    TIMING(R.string.clip_tab_timing, R.drawable.tune, "clip_tab_timing"),
    THEMES(R.string.clip_tab_themes, R.drawable.palette, "clip_tab_themes"),
    CUSTOMIZE(R.string.clip_tab_customize, R.drawable.edit, "clip_tab_customize"),
    BRAND(R.string.clip_tab_brand, R.drawable.insert_photo, "clip_tab_brand"),
    RENDER(R.string.clip_tab_export, R.drawable.upload, "clip_tab_export"),
}

@Composable
fun ClipPreviewStage(
    renderInput: ClipRenderInput,
    previewTimeMs: Long,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier,
    onReplayFromStart: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val typefaceCache = remember(context) { ClipTypefaceCache(context) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        val ratio = renderInput.aspectRatio.aspectFloat
        val containerAspect = if (maxHeight > 0.dp) maxWidth / maxHeight else 1f

        val sizeModifier = if (ratio >= containerAspect) {
            Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
        } else {
            Modifier
                .fillMaxHeight()
                .aspectRatio(ratio)
        }

        Box(
            modifier = sizeModifier
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(16.dp),
                )
                .background(Color.Black),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("clip_preview_canvas"),
            ) {
                drawIntoCanvas { canvas ->
                    ClipFrameRenderer.drawFrame(
                        canvas = canvas.nativeCanvas,
                        width = size.width.toInt(),
                        height = size.height.toInt(),
                        input = renderInput,
                        timeMs = previewTimeMs,
                        typefaceCache = typefaceCache,
                    )
                }
            }

            // Floating preview play/pause, replay & clip time pill
            Surface(
                color = Color.Black.copy(alpha = 0.66f),
                contentColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 4.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = onTogglePlay,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .testTag("clip_preview_play_button"),
                    ) {
                        Icon(
                            painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                            contentDescription = stringResource(
                                if (isPlaying) R.string.clip_preview_pause else R.string.clip_preview_play,
                            ),
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    if (onReplayFromStart != null) {
                        androidx.compose.material3.IconButton(
                            onClick = onReplayFromStart,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("clip_preview_replay_button"),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.replay),
                                contentDescription = stringResource(R.string.clip_replay_start),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        Spacer(Modifier.width(6.dp))
                    }

                    val elapsed = (previewTimeMs - renderInput.clipStartMs)
                        .coerceIn(0L, renderInput.clipEndMs - renderInput.clipStartMs)
                    val total = (renderInput.clipEndMs - renderInput.clipStartMs).coerceAtLeast(1_000L)
                    Text(
                        text = "${formatSecondsTenths(elapsed)} / ${formatSecondsCompact(total)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
fun ClipAspectRatioRow(
    selectedRatio: AspectRatioOption,
    onSelectRatio: (AspectRatioOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(AspectRatioOption.entries) { option ->
            val selected = option == selectedRatio
            val isYouTube = option.isYouTubeFormat
            Surface(
                color = when {
                    selected && isYouTube -> MaterialTheme.colorScheme.primaryContainer
                    selected -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectRatio(option) }
                    .testTag("clip_ratio_${option.name.lowercase()}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp),
                ) {
                    val glyphW = when (option) {
                        AspectRatioOption.SQUARE -> 12.dp
                        AspectRatioOption.PORTRAIT_4_5 -> 10.dp
                        AspectRatioOption.REELS_9_16 -> 8.dp
                        AspectRatioOption.LANDSCAPE_16_9 -> 17.dp
                    }
                    val glyphH = when (option) {
                        AspectRatioOption.SQUARE -> 12.dp
                        AspectRatioOption.PORTRAIT_4_5 -> 13.dp
                        AspectRatioOption.REELS_9_16 -> 14.dp
                        AspectRatioOption.LANDSCAPE_16_9 -> 11.dp
                    }
                    val strokeColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(width = glyphW, height = glyphH)
                            .border(
                                width = 1.5.dp,
                                color = strokeColor,
                                shape = RoundedCornerShape(if (isYouTube) 3.dp else 2.dp),
                            ),
                    ) {
                        if (isYouTube) {
                            Icon(
                                painter = painterResource(R.drawable.play),
                                contentDescription = null,
                                tint = strokeColor,
                                modifier = Modifier.size(7.dp),
                            )
                        }
                    }
                    Text(
                        text = if (isYouTube) "YouTube 16:9" else option.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
fun ClipStudioTabBar(
    selectedTab: ClipStudioTab,
    onSelectTab: (ClipStudioTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
    ) {
        items(ClipStudioTab.entries) { tab ->
            val selected = tab == selectedTab
            Surface(
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                contentColor = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectTab(tab) }
                    .testTag(tab.testTag),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp),
                ) {
                    Icon(
                        painter = painterResource(tab.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(tab.titleRes),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

fun formatSecondsCompact(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}

fun formatSecondsTenths(ms: Long): String {
    val clamped = ms.coerceAtLeast(0L)
    val totalTenths = clamped / 100L
    val mins = totalTenths / 600L
    val secs = (totalTenths % 600L) / 10L
    val tenths = totalTenths % 10L
    return "%d:%02d.%d".format(mins, secs, tenths)
}
