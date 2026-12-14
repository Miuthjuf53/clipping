package com.metrolist.music.clip.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.music.R
import com.metrolist.music.clip.model.AspectRatioOption
import com.metrolist.music.clip.model.ClipRenderInput
import com.metrolist.music.clip.render.ClipFrameRenderer
import com.metrolist.music.clip.render.ClipTypefaceCache
import kotlin.math.roundToLong

@Composable
fun ClipFullScreenPreviewOverlay(
    renderInput: ClipRenderInput,
    previewTimeMs: Long,
    isPlaying: Boolean,
    qualityLabel: String,
    onTogglePlay: () -> Unit,
    onReplayFromStart: () -> Unit,
    onScrubPlayhead: (Long, Boolean) -> Unit,
    onSelectAspectRatio: (AspectRatioOption) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onExit() }

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val typefaceCache = remember(context) { ClipTypefaceCache(context) }

    var controlsVisible by remember { mutableStateOf(true) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }

    val accentGlow by animateColorAsState(
        targetValue = Color(renderInput.effectiveAccentColor).copy(alpha = 0.22f),
        animationSpec = tween(durationMillis = 360),
        label = "fullscreen_accent_glow",
    )
    val playBg by animateColorAsState(
        targetValue = if (isPlaying) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        animationSpec = tween(200),
        label = "fullscreen_play_bg",
    )
    val playFg by animateColorAsState(
        targetValue = if (isPlaying) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        },
        animationSpec = tween(200),
        label = "fullscreen_play_fg",
    )

    val clipSpanMs = (renderInput.clipEndMs - renderInput.clipStartMs).coerceAtLeast(1_000L)
    val liveFraction = ((previewTimeMs - renderInput.clipStartMs).toFloat() / clipSpanMs.toFloat())
        .coerceIn(0f, 1f)
    val sliderFraction = if (isScrubbing) scrubFraction else liveFraction
    val displayElapsedMs = if (isScrubbing) {
        (sliderFraction * clipSpanMs).roundToLong()
    } else {
        (previewTimeMs - renderInput.clipStartMs).coerceIn(0L, clipSpanMs)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF04060B))
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentGlow, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.maxDimension * 0.62f,
                    ),
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { controlsVisible = !controlsVisible },
                    onDoubleTap = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onExit()
                    },
                )
            }
            .testTag("clip_fullscreen_overlay"),
    ) {
        // Maximum-size aspect-locked live canvas stage
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            val ratio = renderInput.aspectRatio.aspectFloat
            val containerAspect = if (maxHeight > 0.dp) maxWidth / maxHeight else 1f
            val stageSizeModifier = if (ratio >= containerAspect) {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(ratio)
            } else {
                Modifier
                    .fillMaxHeight()
                    .aspectRatio(ratio)
            }

            Box(
                modifier = stageSizeModifier
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(14.dp),
                        ambientColor = accentGlow,
                        spotColor = accentGlow,
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                    )
                    .background(Color.Black),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("clip_fullscreen_canvas"),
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
            }
        }

        // Top floating header bar (title, theme/output specs, Exit Full-Screen)
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(200)) + slideInVertically { -it / 2 },
            exit = fadeOut(tween(180)) + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color(0xCC0D1017),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isPlaying) Color(0xFF4ADE80) else Color(renderInput.effectiveAccentColor),
                                ),
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.clip_preview_fullscreen_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(renderInput.effectiveAccentColor),
                                )
                                Text(
                                    text = "• ${renderInput.aspectRatio.label} · $qualityLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                )
                            }
                            Text(
                                text = "${renderInput.title.ifBlank { "Untitled Track" }} — ${renderInput.theme.name}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(Modifier.width(10.dp))

                Surface(
                    color = Color(0xD80D1017),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onExit()
                        }
                        .testTag("clip_fullscreen_exit_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.fullscreen_exit),
                            contentDescription = stringResource(R.string.clip_preview_fullscreen_exit),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.clip_preview_fullscreen_exit),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Bottom floating transport, live playhead scrubber, and quick aspect ratio dock
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(200)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(180)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = Color(0xD90D1017),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            // Consume taps inside the dock so tapping near buttons doesn't hide HUD
                            detectTapGestures { }
                        },
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = formatSecondsTenths(displayElapsedMs),
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                            Slider(
                                value = sliderFraction,
                                onValueChange = { frac ->
                                    isScrubbing = true
                                    scrubFraction = frac.coerceIn(0f, 1f)
                                    val targetMs = renderInput.clipStartMs +
                                        (scrubFraction * clipSpanMs).roundToLong()
                                    onScrubPlayhead(targetMs, true)
                                },
                                onValueChangeFinished = {
                                    val targetMs = renderInput.clipStartMs +
                                        (scrubFraction * clipSpanMs).roundToLong()
                                    isScrubbing = false
                                    onScrubPlayhead(targetMs, false)
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(renderInput.effectiveAccentColor),
                                    activeTrackColor = Color(renderInput.effectiveAccentColor),
                                    inactiveTrackColor = Color.White.copy(alpha = 0.24f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("clip_fullscreen_scrubber"),
                            )
                            Text(
                                text = formatSecondsCompact(clipSpanMs),
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = Color.White.copy(alpha = 0.78f),
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilledTonalIconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onTogglePlay()
                                    },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = playBg,
                                        contentColor = playFg,
                                    ),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .testTag("clip_fullscreen_play_button"),
                                ) {
                                    AnimatedContent(
                                        targetState = isPlaying,
                                        transitionSpec = {
                                            (scaleIn(initialScale = 0.75f) + fadeIn(tween(140))) togetherWith
                                                (scaleOut(targetScale = 0.75f) + fadeOut(tween(120)))
                                        },
                                        label = "fullscreen_play_icon",
                                    ) { playing ->
                                        Icon(
                                            painter = painterResource(
                                                if (playing) R.drawable.pause else R.drawable.play,
                                            ),
                                            contentDescription = stringResource(
                                                if (playing) R.string.clip_preview_pause else R.string.clip_preview_play,
                                            ),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onReplayFromStart()
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("clip_fullscreen_replay_button"),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.replay),
                                        contentDescription = stringResource(R.string.clip_replay_start),
                                        tint = Color.White.copy(alpha = 0.92f),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                modifier = Modifier.weight(1f, fill = false),
                            ) {
                                items(AspectRatioOption.entries, key = { it.name }) { option ->
                                    val selected = option == renderInput.aspectRatio
                                    val interactionSource = remember { MutableInteractionSource() }
                                    Surface(
                                        color = if (selected) {
                                            Color(renderInput.effectiveAccentColor).copy(alpha = 0.28f)
                                        } else {
                                            Color.White.copy(alpha = 0.08f)
                                        },
                                        contentColor = Color.White,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (selected) {
                                                Color(renderInput.effectiveAccentColor)
                                            } else {
                                                Color.White.copy(alpha = 0.16f)
                                            },
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .height(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(interactionSource = interactionSource) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectAspectRatio(option)
                                            }
                                            .testTag("clip_fullscreen_ratio_${option.name.lowercase()}"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                        ) {
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = Color.White,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = stringResource(R.string.clip_preview_tap_hide_hud),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.56f),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}
