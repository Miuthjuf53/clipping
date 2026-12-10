package com.metrolist.music.clip.ui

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.music.R
import com.metrolist.music.clip.model.ClipThemeMood
import com.metrolist.music.clip.theme.ClipThemeConfig
import com.metrolist.music.clip.theme.ClipThemes

@Composable
fun ClipThemePicker(
    selectedTheme: ClipThemeConfig,
    onSelectTheme: (ClipThemeConfig) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedMood by rememberSaveable { mutableStateOf(ClipThemeMood.ALL) }
    val filteredThemes = remember(selectedMood) {
        if (selectedMood == ClipThemeMood.ALL) {
            ClipThemes.all
        } else {
            ClipThemes.all.filter { it.mood == selectedMood }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(ClipThemeMood.entries, key = { it.name }) { mood ->
                val count = remember(mood) {
                    if (mood == ClipThemeMood.ALL) ClipThemes.all.size
                    else ClipThemes.all.count { it.mood == mood }
                }
                val isSelected = selectedMood == mood
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedMood = mood },
                    label = {
                        Text(
                            text = "${mood.label} ($count)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("clip_mood_${mood.name.lowercase()}"),
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(filteredThemes, key = { it.id }) { theme ->
                val selected = theme.id == selectedTheme.id
                ClipThemeCard(
                    theme = theme,
                    selected = selected,
                    onClick = { onSelectTheme(theme) },
                )
            }
        }
    }
}

@Composable
private fun ClipThemeCard(
    theme: ClipThemeConfig,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bgPrimary = Color(theme.backgroundColorPrimary)
    val bgSecondary = Color(theme.backgroundColorSecondary)
    val accent = Color(theme.accentColor)
    val textColor = Color(theme.primaryTextColor)
    val highlight = Color(theme.highlightTextColor)
    val border = Color(theme.borderColor)

    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = if (selected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(108.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .testTag("clip_theme_${theme.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(bgPrimary, bgSecondary)))
                .padding(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.dp, border.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(8.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(highlight),
                            )
                            Text(
                                text = theme.mood.label.uppercase(),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accent.copy(alpha = 0.9f),
                                maxLines = 1,
                            )
                        }

                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.check),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        } else {
                            Text(
                                text = if (theme.wordByWordDefault) "WORD" else "LINE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                            )
                        }
                    }

                    Column {
                        Text(
                            text = theme.name,
                            fontFamily = FontFamily(Font(theme.font.fontRes)),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = theme.tagline,
                            fontSize = 11.sp,
                            color = Color(theme.secondaryTextColor),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
