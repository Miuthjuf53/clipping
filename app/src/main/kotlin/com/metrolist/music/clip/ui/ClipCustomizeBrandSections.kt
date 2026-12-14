package com.metrolist.music.clip.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.music.R
import com.metrolist.music.clip.model.AudioReactivityLevel
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipBranding
import com.metrolist.music.clip.model.ClipCustomization
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipLayoutStyle
import com.metrolist.music.clip.model.ClipVisualizerPattern
import com.metrolist.music.clip.model.LyricAnimationStyle
import com.metrolist.music.clip.model.SocialPlatform
import com.metrolist.music.clip.theme.ClipThemeConfig

private val CURATED_BG_SWATCHES: List<Pair<Int, Int>> = listOf(
    0xFF0A0A12.toInt() to 0xFF1A1030.toInt(),
    0xFF0F2027.toInt() to 0xFF2C5364.toInt(),
    0xFF1E1212.toInt() to 0xFF4D1E2E.toInt(),
    0xFF0B1F16.toInt() to 0xFF1A4331.toInt(),
    0xFFF7F4EA.toInt() to 0xFFEAE3D1.toInt(),
    0xFFFFF8E8.toInt() to 0xFFFDE3B4.toInt(),
    0xFF101322.toInt() to 0xFF2D1654.toInt(),
)

private val CURATED_COLOR_SWATCHES: List<Int> = listOf(
    0xFFFFFFFF.toInt(),
    0xFF18181B.toInt(),
    0xFFFFE066.toInt(),
    0xFFFF4D9D.toInt(),
    0xFF00F0FF.toInt(),
    0xFF4ADE80.toInt(),
    0xFFFF8C42.toInt(),
    0xFFC084FC.toInt(),
)

@Composable
fun ClipCustomizeSection(
    theme: ClipThemeConfig,
    customization: ClipCustomization,
    onBackgroundStyleChange: (ClipBackgroundStyle) -> Unit,
    onBgColorsChange: (Int?, Int?) -> Unit,
    onFontChange: (ClipFontOption?) -> Unit,
    onPrimaryTextColorChange: (Int?) -> Unit,
    onHighlightTextColorChange: (Int?) -> Unit,
    onAnimationChange: (LyricAnimationStyle?) -> Unit,
    onLayoutChange: (ClipLayoutStyle?) -> Unit,
    onWordByWordChange: (Boolean?) -> Unit,
    onAudioReactivityChange: (AudioReactivityLevel) -> Unit,
    onVisualizerPatternChange: (ClipVisualizerPattern) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val effectiveFont = customization.customFont ?: theme.font
    val effectiveAnimation = customization.customAnimation ?: theme.defaultAnimation
    val effectiveLayout = customization.customLayout ?: theme.defaultLayout
    val effectiveWordMode = customization.wordByWordOverride ?: theme.wordByWordDefault

    val showBgPalette = customization.backgroundStyle == ClipBackgroundStyle.SOLID_CUSTOM ||
        customization.backgroundStyle == ClipBackgroundStyle.GRADIENT_CUSTOM

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedVisibility(
            visible = customization.isCustomized,
            enter = expandVertically() + fadeIn(tween(180)),
            exit = shrinkVertically() + fadeOut(tween(140)),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = theme.name,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    FilledTonalButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onReset()
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clip_reset_customize_button"),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.refresh),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.clip_customize_reset))
                    }
                }
            }
        }

        // Card 1: Backdrop & Colors
        StudioSectionCard(
            title = "Backdrop",
            iconRes = R.drawable.palette,
        ) {
            CustomizeLabel("Background style")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClipBackgroundStyle.entries, key = { it.name }) { bgStyle ->
                    StudioSelectablePill(
                        label = bgStyle.label,
                        selected = customization.backgroundStyle == bgStyle,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBackgroundStyleChange(bgStyle)
                        },
                    )
                }
            }

            AnimatedVisibility(
                visible = showBgPalette,
                enter = expandVertically() + fadeIn(tween(180)),
                exit = shrinkVertically() + fadeOut(tween(140)),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomizeLabel("Background palette")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                    ) {
                        items(CURATED_BG_SWATCHES) { (primary, secondary) ->
                            val isSelected = customization.customBgColorPrimary == primary
                            DualGradientSwatch(
                                primary = primary,
                                secondary = secondary,
                                selected = isSelected,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onBgColorsChange(primary, secondary)
                                },
                            )
                        }
                    }
                }
            }
        }

        // Card 2: Typography & Lyric Text Colors
        StudioSectionCard(
            title = "Typography & Colors",
            iconRes = R.drawable.edit,
        ) {
            CustomizeLabel("Font")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClipFontOption.entries, key = { it.name }) { fontOption ->
                    StudioSelectablePill(
                        label = fontOption.displayName,
                        selected = effectiveFont == fontOption,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFontChange(if (fontOption == theme.font) null else fontOption)
                        },
                    )
                }
            }

            CustomizeLabel("Text color")
            ColorSwatchRow(
                selectedColor = customization.customPrimaryTextColor ?: theme.primaryTextColor,
                onSelect = { color ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPrimaryTextColorChange(if (color == theme.primaryTextColor) null else color)
                },
            )

            CustomizeLabel("Highlight color")
            ColorSwatchRow(
                selectedColor = customization.customHighlightTextColor ?: theme.highlightTextColor,
                onSelect = { color ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onHighlightTextColorChange(if (color == theme.highlightTextColor) null else color)
                },
            )
        }

        // Card 3: Lyric Motion & Composition
        StudioSectionCard(
            title = "Lyric Motion & Layout",
            iconRes = R.drawable.tune,
        ) {
            CustomizeLabel("Lyric mode & animation")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioSelectablePill(
                    label = "Word-by-word",
                    selected = effectiveWordMode,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val next = true
                        onWordByWordChange(if (next == theme.wordByWordDefault) null else next)
                    },
                    modifier = Modifier.weight(1f),
                )
                StudioSelectablePill(
                    label = "Line-by-line",
                    selected = !effectiveWordMode,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val next = false
                        onWordByWordChange(if (next == theme.wordByWordDefault) null else next)
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LyricAnimationStyle.entries, key = { it.name }) { anim ->
                    StudioSelectablePill(
                        label = anim.label,
                        selected = effectiveAnimation == anim,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAnimationChange(if (anim == theme.defaultAnimation) null else anim)
                        },
                    )
                }
            }

            CustomizeLabel("Layout")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClipLayoutStyle.entries, key = { it.name }) { layout ->
                    StudioSelectablePill(
                        label = layout.label,
                        selected = effectiveLayout == layout,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onLayoutChange(if (layout == theme.defaultLayout) null else layout)
                        },
                    )
                }
            }

            CustomizeLabel(stringResource(R.string.clip_audio_reactivity_label))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AudioReactivityLevel.entries, key = { it.name }) { level ->
                    StudioSelectablePill(
                        label = level.label,
                        selected = customization.audioReactivity == level,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAudioReactivityChange(level)
                        },
                        modifier = Modifier.testTag("clip_audio_reactivity_${level.name.lowercase()}"),
                    )
                }
            }

            CustomizeLabel(stringResource(R.string.clip_visualizer_pattern_label))
            Text(
                text = stringResource(R.string.clip_visualizer_pattern_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClipVisualizerPattern.entries, key = { it.name }) { pattern ->
                    StudioSelectablePill(
                        label = pattern.label,
                        selected = customization.visualizerPattern == pattern,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onVisualizerPatternChange(pattern)
                        },
                        modifier = Modifier.testTag("visualizer_pattern_${pattern.name.lowercase()}"),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun ClipBrandSection(
    branding: ClipBranding,
    onChannelNameChange: (String) -> Unit,
    onHandleChange: (String) -> Unit,
    onPlatformChange: (SocialPlatform) -> Unit,
    onPickLogoUri: (android.net.Uri?) -> Unit,
    onClearLogo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    // Zero-permission Photo Picker compliant with Google Play policy
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickLogoUri(uri)
        }
    }

    val logoImageBitmap = remember(branding.logoBitmap) {
        branding.logoBitmap?.asImageBitmap()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("clip_brand_persisted_banner"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.clip_brand_persisted_hint),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }

        StudioSectionCard(
            title = "Channel & Social Handle",
            iconRes = R.drawable.person,
        ) {
            // YouTube Channel Name input (displayed prominently on generated thumbnails & clips)
            OutlinedTextField(
                value = branding.channelName,
                onValueChange = onChannelNameChange,
                label = { Text(stringResource(R.string.clip_brand_channel_label)) },
                placeholder = { Text(stringResource(R.string.clip_brand_channel_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.music_note),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    if (branding.channelName.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChannelNameChange("")
                            },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.close),
                                contentDescription = stringResource(R.string.clip_brand_logo_remove),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clip_brand_channel_input"),
            )

            // Handle input
            OutlinedTextField(
                value = branding.handle,
                onValueChange = onHandleChange,
                label = { Text(stringResource(R.string.clip_brand_handle_label)) },
                placeholder = { Text(stringResource(R.string.clip_brand_handle_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = {
                    Icon(
                        painter = painterResource(
                            if (branding.platform == SocialPlatform.INSTAGRAM) R.drawable.instagram else R.drawable.person,
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    if (branding.handle.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onHandleChange("")
                            },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.close),
                                contentDescription = stringResource(R.string.clip_brand_logo_remove),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clip_brand_handle_input"),
            )

            // Social icon picker
            CustomizeLabel(stringResource(R.string.clip_brand_platform_label))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SocialPlatform.entries, key = { it.name }) { platform ->
                    val chipText = if (platform.shortCode.isBlank()) {
                        platform.label
                    } else {
                        "${platform.shortCode} · ${platform.label}"
                    }
                    StudioSelectablePill(
                        label = chipText,
                        selected = branding.platform == platform,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPlatformChange(platform)
                        },
                    )
                }
            }
        }

        // Logo upload card
        StudioSectionCard(
            title = "Channel Logo",
            subtitle = stringResource(R.string.clip_brand_blend_hint),
            iconRes = R.drawable.insert_photo,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AnimatedContent(
                            targetState = logoImageBitmap,
                            transitionSpec = {
                                (scaleIn(initialScale = 0.85f) + fadeIn(tween(180))) togetherWith
                                    (scaleOut(targetScale = 0.85f) + fadeOut(tween(140)))
                            },
                            label = "brand_logo_preview",
                        ) { bmp ->
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "Brand logo preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.insert_photo),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("clip_upload_logo_button"),
                        ) {
                            Text(
                                text = stringResource(
                                    if (logoImageBitmap == null) R.string.clip_brand_logo_add else R.string.clip_brand_logo_change,
                                ),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        if (logoImageBitmap != null) {
                            OutlinedButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onClearLogo()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("clip_remove_logo_button"),
                            ) {
                                Text(stringResource(R.string.clip_brand_logo_remove))
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun CustomizeLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun DualGradientSwatch(
    primary: Int,
    secondary: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bg_swatch_scale",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 3.dp else 1.5.dp,
        animationSpec = tween(160),
        label = "bg_swatch_bw",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        },
        animationSpec = tween(160),
        label = "bg_swatch_bc",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clipPressScale(interactionSource)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(primary), Color(secondary))))
            .border(width = borderWidth, color = borderColor, shape = CircleShape)
            .clickable(interactionSource = interactionSource, onClick = onClick),
    ) {
        androidx.compose.animation.AnimatedVisibility(
            visible = selected,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
        ) {
            val isLightBg = Color(primary).run { (red + green + blue) / 3f > 0.65f }
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = null,
                tint = if (isLightBg) Color(0xFF18181B) else Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun ColorSwatchRow(
    selectedColor: Int,
    onSelect: (Int) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
    ) {
        items(CURATED_COLOR_SWATCHES) { argb ->
            val selected = argb == selectedColor
            val interactionSource = remember { MutableInteractionSource() }
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.08f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "color_swatch_scale",
            )
            val borderWidth by animateDpAsState(
                targetValue = if (selected) 3.dp else 1.5.dp,
                animationSpec = tween(160),
                label = "color_swatch_bw",
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                },
                animationSpec = tween(160),
                label = "color_swatch_bc",
            )
            val swatchColor = Color(argb)
            val isLight = (swatchColor.red + swatchColor.green + swatchColor.blue) / 3f > 0.65f

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clipPressScale(interactionSource)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(width = borderWidth, color = borderColor, shape = CircleShape)
                    .clickable(interactionSource = interactionSource) { onSelect(argb) },
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.check),
                        contentDescription = null,
                        tint = if (isLight) Color(0xFF18181B) else Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
