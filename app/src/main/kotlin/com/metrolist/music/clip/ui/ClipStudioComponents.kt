package com.metrolist.music.clip.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
    DETAILS(R.string.clip_tab_details, R.drawable.content_copy, "clip_tab_details"),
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
    onEnterFullScreen: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val typefaceCache = remember(context) { ClipTypefaceCache(context) }

    val themeAccentGlow by animateColorAsState(
        targetValue = Color(renderInput.effectiveAccentColor).copy(alpha = 0.24f),
        animationSpec = tween(durationMillis = 380),
        label = "preview_ambient_glow",
    )
    val playPillBg by animateColorAsState(
        targetValue = if (isPlaying) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        animationSpec = tween(durationMillis = 220),
        label = "preview_play_bg",
    )
    val playPillFg by animateColorAsState(
        targetValue = if (isPlaying) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        },
        animationSpec = tween(durationMillis = 220),
        label = "preview_play_fg",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(themeAccentGlow, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.48f),
                        radius = size.maxDimension * 0.56f,
                    ),
                )
            }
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
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = themeAccentGlow,
                    spotColor = themeAccentGlow,
                )
                .clip(RoundedCornerShape(18.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(18.dp),
                )
                .background(Color.Black),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(onEnterFullScreen, onTogglePlay) {
                        detectTapGestures(
                            onTap = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePlay()
                            },
                            onDoubleTap = if (onEnterFullScreen != null) {
                                {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onEnterFullScreen()
                                }
                            } else {
                                null
                            },
                        )
                    }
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

            // Sleek floating playback HUD pill
            Surface(
                color = Color(0xCC0D1017),
                contentColor = Color.White,
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                tonalElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 4.dp, end = 14.dp, top = 2.dp, bottom = 2.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlay()
                        },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = playPillBg,
                            contentColor = playPillFg,
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .padding(5.dp)
                            .clip(CircleShape)
                            .testTag("clip_preview_play_button"),
                    ) {
                        AnimatedContent(
                            targetState = isPlaying,
                            transitionSpec = {
                                (scaleIn(initialScale = 0.72f) + fadeIn(tween(150))) togetherWith
                                    (scaleOut(targetScale = 0.72f) + fadeOut(tween(120)))
                            },
                            label = "play_pause_icon",
                        ) { playing ->
                            Icon(
                                painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                                contentDescription = stringResource(
                                    if (playing) R.string.clip_preview_pause else R.string.clip_preview_play,
                                ),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }

                    if (onReplayFromStart != null) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onReplayFromStart()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("clip_preview_replay_button"),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.replay),
                                contentDescription = stringResource(R.string.clip_replay_start),
                                tint = Color.White.copy(alpha = 0.92f),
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
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.95f),
                    )
                }
            }
        }

        if (onEnterFullScreen != null) {
            Surface(
                color = Color(0xC40D1017),
                contentColor = Color.White,
                shape = CircleShape,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                tonalElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onEnterFullScreen()
                    }
                    .testTag("clip_preview_fullscreen_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.fullscreen),
                        contentDescription = stringResource(R.string.clip_preview_fullscreen_enter),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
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
    val haptics = LocalHapticFeedback.current
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        contentPadding = PaddingValues(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(AspectRatioOption.entries, key = { it.name }) { option ->
            val selected = option == selectedRatio
            val isYouTube = option.isYouTubeFormat
            val interactionSource = remember { MutableInteractionSource() }

            val bgColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                animationSpec = tween(180),
                label = "ratio_bg",
            )
            val fgColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(180),
                label = "ratio_fg",
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                },
                animationSpec = tween(180),
                label = "ratio_border",
            )

            Surface(
                color = bgColor,
                contentColor = fgColor,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(38.dp)
                    .clipPressScale(interactionSource)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(interactionSource = interactionSource) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectRatio(option)
                    }
                    .testTag("clip_ratio_${option.name.lowercase()}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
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
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(width = glyphW, height = glyphH)
                            .border(
                                width = 1.5.dp,
                                color = fgColor,
                                shape = RoundedCornerShape(if (isYouTube) 3.dp else 2.dp),
                            ),
                    ) {
                        if (isYouTube) {
                            Icon(
                                painter = painterResource(R.drawable.play),
                                contentDescription = null,
                                tint = fgColor,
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
    val listState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(selectedTab) {
        val targetIndex = ClipStudioTab.entries.indexOf(selectedTab).coerceAtLeast(0)
        listState.animateScrollToItem(targetIndex)
    }

    LazyRow(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        itemsIndexed(ClipStudioTab.entries, key = { _, tab -> tab.name }) { _, tab ->
            val selected = tab == selectedTab
            val interactionSource = remember { MutableInteractionSource() }

            val bgColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tab_bg",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tab_fg",
            )
            val elevation by animateDpAsState(
                targetValue = if (selected) 3.dp else 0.dp,
                animationSpec = tween(180),
                label = "tab_elev",
            )

            Surface(
                color = bgColor,
                contentColor = contentColor,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = elevation,
                border = if (selected) null else BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clipPressScale(interactionSource)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(interactionSource = interactionSource) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(tab)
                    }
                    .testTag(tab.testTag),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.padding(horizontal = 15.dp),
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
