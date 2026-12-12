package com.metrolist.music.clip.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.music.R
import com.metrolist.music.clip.viewmodel.ClipStudioUiState
import kotlinx.coroutines.delay

@Composable
fun ClipDetailsSection(
    uiState: ClipStudioUiState,
    onTitleChange: (String) -> Unit,
    onArtistChange: (String) -> Unit,
    onAlbumChange: (String) -> Unit,
    onChannelNameChange: (String) -> Unit,
    onYouTubeTitleChange: (String) -> Unit,
    onResetYouTubeTitle: () -> Unit,
    onYouTubeDescriptionChange: (String) -> Unit,
    onResetYouTubeDescription: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var lastCopiedKey by remember { mutableStateOf<String?>(null) }
    var lastCopiedLabel by remember { mutableStateOf("") }

    LaunchedEffect(lastCopiedKey) {
        if (lastCopiedKey != null) {
            delay(1_800L)
            lastCopiedKey = null
        }
    }

    fun copyField(key: String, label: String, text: String) {
        if (text.isBlank()) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        copyTextToSystemClipboard(context, label, text)
        lastCopiedKey = key
        lastCopiedLabel = label
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedVisibility(
            visible = lastCopiedKey != null,
            enter = expandVertically() + fadeIn(tween(180)),
            exit = shrinkVertically() + fadeOut(tween(150)),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clip_copied_banner"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.check),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.clip_copied_toast_format, lastCopiedLabel),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Card 1: Live Track & Channel Metadata (edits update Video + Thumbnail immediately)
        StudioSectionCard(
            title = stringResource(R.string.clip_details_track_header),
            subtitle = stringResource(R.string.clip_details_track_hint),
            iconRes = R.drawable.music_note,
        ) {
            EditableCopyRow(
                value = uiState.title,
                onValueChange = onTitleChange,
                label = stringResource(R.string.clip_details_music_title),
                isCopied = lastCopiedKey == "title",
                onCopy = { copyField("title", "Music Title", uiState.title) },
                fieldTestTag = "clip_edit_title_input",
                copyTestTag = "clip_copy_title_button",
            )

            EditableCopyRow(
                value = uiState.artist,
                onValueChange = onArtistChange,
                label = stringResource(R.string.clip_details_artist_name),
                isCopied = lastCopiedKey == "artist",
                onCopy = { copyField("artist", "Artist Name", uiState.artist) },
                fieldTestTag = "clip_edit_artist_input",
                copyTestTag = "clip_copy_artist_button",
            )

            EditableCopyRow(
                value = uiState.albumTitle.orEmpty(),
                onValueChange = onAlbumChange,
                label = stringResource(R.string.clip_details_album),
                placeholder = stringResource(R.string.clip_details_album_hint),
                isCopied = lastCopiedKey == "album",
                onCopy = { copyField("album", "Album", uiState.albumTitle.orEmpty()) },
                copyEnabled = !uiState.albumTitle.isNullOrBlank(),
                fieldTestTag = "clip_edit_album_input",
                copyTestTag = "clip_copy_album_button",
            )

            EditableCopyRow(
                value = uiState.branding.channelName,
                onValueChange = onChannelNameChange,
                label = stringResource(R.string.clip_brand_channel_label),
                placeholder = stringResource(R.string.clip_brand_channel_hint),
                isCopied = lastCopiedKey == "channel",
                onCopy = { copyField("channel", "Channel Name", uiState.effectiveChannelName) },
                copyEnabled = uiState.effectiveChannelName.isNotBlank(),
                fieldTestTag = "clip_edit_channel_input",
                copyTestTag = "clip_copy_channel_button",
            )
        }

        // Card 2: YouTube Upload Title & Description Copy
        StudioSectionCard(
            title = stringResource(R.string.clip_details_youtube_header),
            iconRes = R.drawable.content_copy,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.clip_details_yt_title_label),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AnimatedVisibility(visible = uiState.customYouTubeVideoTitle != null) {
                        TextButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onResetYouTubeTitle()
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("clip_reset_yt_title_button"),
                        ) {
                            Text(stringResource(R.string.clip_details_reset_auto))
                        }
                    }
                }

                EditableCopyRow(
                    value = uiState.effectiveYouTubeVideoTitle,
                    onValueChange = onYouTubeTitleChange,
                    label = stringResource(R.string.clip_details_yt_title_label),
                    isCopied = lastCopiedKey == "yt_title",
                    onCopy = {
                        copyField("yt_title", "YouTube Title", uiState.effectiveYouTubeVideoTitle)
                    },
                    fieldTestTag = "clip_edit_yt_title_input",
                    copyTestTag = "clip_copy_yt_title_button",
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.clip_details_yt_desc_label),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AnimatedVisibility(visible = uiState.customYouTubeDescription != null) {
                        TextButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onResetYouTubeDescription()
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("clip_reset_yt_desc_button"),
                        ) {
                            Text(stringResource(R.string.clip_details_reset_auto))
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.effectiveYouTubeDescription,
                    onValueChange = onYouTubeDescriptionChange,
                    minLines = 4,
                    maxLines = 7,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clip_edit_yt_desc_input"),
                )

                val descCopied = lastCopiedKey == "yt_desc"
                val descInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = {
                        copyField("yt_desc", "YouTube Description", uiState.effectiveYouTubeDescription)
                    },
                    shape = RoundedCornerShape(14.dp),
                    interactionSource = descInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clipPressScale(descInteraction)
                        .testTag("clip_copy_yt_desc_button"),
                ) {
                    AnimatedContent(
                        targetState = descCopied,
                        transitionSpec = {
                            (scaleIn(initialScale = 0.78f) + fadeIn(tween(150))) togetherWith
                                (scaleOut(targetScale = 0.78f) + fadeOut(tween(120)))
                        },
                        label = "yt_desc_copy_icon",
                    ) { copied ->
                        Icon(
                            painter = painterResource(if (copied) R.drawable.check else R.drawable.content_copy),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (descCopied) {
                                R.string.clip_details_copied
                            } else {
                                R.string.clip_details_copy_yt_desc
                            },
                        ),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Quick One-Tap Copy Bundles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val allCopied = lastCopiedKey == "all"
            val allInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    copyField("all", "All Track Info", uiState.buildCopyAllSummary())
                },
                shape = RoundedCornerShape(14.dp),
                interactionSource = allInteraction,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clipPressScale(allInteraction)
                    .testTag("clip_copy_all_info_button"),
            ) {
                AnimatedContent(
                    targetState = allCopied,
                    transitionSpec = {
                        (scaleIn(initialScale = 0.78f) + fadeIn(tween(150))) togetherWith
                            (scaleOut(targetScale = 0.78f) + fadeOut(tween(120)))
                    },
                    label = "copy_all_icon",
                ) { copied ->
                    Icon(
                        painter = painterResource(if (copied) R.drawable.check else R.drawable.content_copy),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (allCopied) R.string.clip_details_copied else R.string.clip_details_copy_all,
                    ),
                    fontWeight = FontWeight.Bold,
                )
            }

            if (uiState.lyrics.isNotEmpty()) {
                val lyricsCopied = lastCopiedKey == "lyrics"
                val lyricsInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = {
                        copyField("lyrics", "Lyrics", uiState.buildPlainLyricsText())
                    },
                    shape = RoundedCornerShape(14.dp),
                    interactionSource = lyricsInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clipPressScale(lyricsInteraction)
                        .testTag("clip_copy_lyrics_button"),
                ) {
                    AnimatedContent(
                        targetState = lyricsCopied,
                        transitionSpec = {
                            (scaleIn(initialScale = 0.78f) + fadeIn(tween(150))) togetherWith
                                (scaleOut(targetScale = 0.78f) + fadeOut(tween(120)))
                        },
                        label = "copy_lyrics_icon",
                    ) { copied ->
                        Icon(
                            painter = painterResource(if (copied) R.drawable.check else R.drawable.music_note),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (lyricsCopied) R.string.clip_details_copied else R.string.clip_details_copy_lyrics,
                        ),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun EditableCopyRow(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isCopied: Boolean,
    onCopy: () -> Unit,
    fieldTestTag: String,
    copyTestTag: String,
    placeholder: String? = null,
    copyEnabled: Boolean = value.isNotBlank(),
) {
    val containerColor by animateColorAsState(
        targetValue = if (isCopied) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        animationSpec = tween(180),
        label = "copy_btn_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isCopied) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        },
        animationSpec = tween(180),
        label = "copy_btn_fg",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { hint -> { Text(hint) } },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .weight(1f)
                .testTag(fieldTestTag),
        )
        FilledTonalIconButton(
            onClick = onCopy,
            enabled = copyEnabled,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
            modifier = Modifier
                .size(48.dp)
                .testTag(copyTestTag),
        ) {
            AnimatedContent(
                targetState = isCopied,
                transitionSpec = {
                    (scaleIn(initialScale = 0.72f) + fadeIn(tween(150))) togetherWith
                        (scaleOut(targetScale = 0.72f) + fadeOut(tween(120)))
                },
                label = "copy_row_icon",
            ) { copied ->
                Icon(
                    painter = painterResource(if (copied) R.drawable.check else R.drawable.content_copy),
                    contentDescription = stringResource(R.string.clip_details_copy_field_cd, label),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

private fun copyTextToSystemClipboard(
    context: Context,
    label: String,
    text: String,
) {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    manager.setPrimaryClip(ClipData.newPlainText(label, text))
}
