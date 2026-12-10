package com.metrolist.music.clip.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.music.R
import com.metrolist.music.clip.model.ClipBackgroundStyle
import com.metrolist.music.clip.model.ClipBranding
import com.metrolist.music.clip.model.ClipCustomization
import com.metrolist.music.clip.model.ClipFontOption
import com.metrolist.music.clip.model.ClipLayoutStyle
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
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val effectiveFont = customization.customFont ?: theme.font
    val effectiveAnimation = customization.customAnimation ?: theme.defaultAnimation
    val effectiveLayout = customization.customLayout ?: theme.defaultLayout
    val effectiveWordMode = customization.wordByWordOverride ?: theme.wordByWordDefault

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (customization.isCustomized) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("clip_reset_customize_button"),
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

        // Background mode
        CustomizeLabel("Background style")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ClipBackgroundStyle.entries) { bgStyle ->
                SelectableOptionChip(
                    label = bgStyle.label,
                    selected = customization.backgroundStyle == bgStyle,
                    onClick = { onBackgroundStyleChange(bgStyle) },
                )
            }
        }

        if (customization.backgroundStyle == ClipBackgroundStyle.SOLID_CUSTOM ||
            customization.backgroundStyle == ClipBackgroundStyle.GRADIENT_CUSTOM
        ) {
            CustomizeLabel("Background palette")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(CURATED_BG_SWATCHES) { (primary, secondary) ->
                    val isSelected = customization.customBgColorPrimary == primary
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(primary))
                            .border(
                                width = if (isSelected) 3.dp else 1.5.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = CircleShape,
                            )
                            .clickable { onBgColorsChange(primary, secondary) },
                    )
                }
            }
        }

        // Typography
        CustomizeLabel("Font")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ClipFontOption.entries) { fontOption ->
                SelectableOptionChip(
                    label = fontOption.displayName,
                    selected = effectiveFont == fontOption,
                    onClick = {
                        onFontChange(if (fontOption == theme.font) null else fontOption)
                    },
                )
            }
        }

        // Lyric Mode & Animation
        CustomizeLabel("Lyric mode & animation")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectableOptionChip(
                label = "Word-by-word",
                selected = effectiveWordMode,
                onClick = {
                    val next = true
                    onWordByWordChange(if (next == theme.wordByWordDefault) null else next)
                },
            )
            SelectableOptionChip(
                label = "Line-by-line",
                selected = !effectiveWordMode,
                onClick = {
                    val next = false
                    onWordByWordChange(if (next == theme.wordByWordDefault) null else next)
                },
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(LyricAnimationStyle.entries) { anim ->
                SelectableOptionChip(
                    label = anim.label,
                    selected = effectiveAnimation == anim,
                    onClick = {
                        onAnimationChange(if (anim == theme.defaultAnimation) null else anim)
                    },
                )
            }
        }

        // Layout
        CustomizeLabel("Layout")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ClipLayoutStyle.entries) { layout ->
                SelectableOptionChip(
                    label = layout.label,
                    selected = effectiveLayout == layout,
                    onClick = {
                        onLayoutChange(if (layout == theme.defaultLayout) null else layout)
                    },
                )
            }
        }

        // Text colors
        CustomizeLabel("Text color")
        ColorSwatchRow(
            selectedColor = customization.customPrimaryTextColor ?: theme.primaryTextColor,
            onSelect = { color ->
                onPrimaryTextColorChange(if (color == theme.primaryTextColor) null else color)
            },
        )

        CustomizeLabel("Highlight color")
        ColorSwatchRow(
            selectedColor = customization.customHighlightTextColor ?: theme.highlightTextColor,
            onSelect = { color ->
                onHighlightTextColorChange(if (color == theme.highlightTextColor) null else color)
            },
        )

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
fun ClipBrandSection(
    branding: ClipBranding,
    onHandleChange: (String) -> Unit,
    onPlatformChange: (SocialPlatform) -> Unit,
    onPickLogoUri: (android.net.Uri?) -> Unit,
    onClearLogo: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Handle input
        OutlinedTextField(
            value = branding.handle,
            onValueChange = onHandleChange,
            label = { Text(stringResource(R.string.clip_brand_handle_label)) },
            placeholder = { Text(stringResource(R.string.clip_brand_handle_hint)) },
            singleLine = true,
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
                    Icon(
                        painter = painterResource(R.drawable.close),
                        contentDescription = null,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onHandleChange("") },
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("clip_brand_handle_input"),
        )

        // Social icon picker
        CustomizeLabel(stringResource(R.string.clip_brand_platform_label))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SocialPlatform.entries) { platform ->
                val chipText = if (platform.shortCode.isBlank()) {
                    platform.label
                } else {
                    "${platform.shortCode} · ${platform.label}"
                }
                SelectableOptionChip(
                    label = chipText,
                    selected = branding.platform == platform,
                    onClick = { onPlatformChange(platform) },
                )
            }
        }

        // Logo upload card
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    if (logoImageBitmap != null) {
                        Image(
                            bitmap = logoImageBitmap,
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

                Column(modifier = Modifier.weight(1f)) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("clip_upload_logo_button"),
                    ) {
                        Text(
                            text = stringResource(
                                if (logoImageBitmap == null) R.string.clip_brand_logo_add else R.string.clip_brand_logo_change,
                            ),
                        )
                    }
                }

                if (logoImageBitmap != null) {
                    OutlinedButton(
                        onClick = onClearLogo,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier.testTag("clip_remove_logo_button"),
                    ) {
                        Text(stringResource(R.string.clip_brand_logo_remove))
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.clip_brand_blend_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun CustomizeLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun SelectableOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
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
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun ColorSwatchRow(
    selectedColor: Int,
    onSelect: (Int) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(CURATED_COLOR_SWATCHES) { argb ->
            val selected = argb == selectedColor
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = if (selected) 3.dp else 1.5.dp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = CircleShape,
                    )
                    .clickable { onSelect(argb) },
            )
        }
    }
}
