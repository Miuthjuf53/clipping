package com.metrolist.music.clip.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.clip.viewmodel.ClipStudioUiState
import com.metrolist.music.clip.viewmodel.ClipViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClipStudioScreen(
    navController: NavController,
    viewModel: ClipViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val currentMetadata = playerConnection?.mediaMetadata?.collectAsState()?.value
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(ClipStudioTab.TIMING) }

    LaunchedEffect(currentMetadata?.id) {
        viewModel.bindSong(currentMetadata, playerConnection)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.pausePreview(playerConnection)
        }
    }

    BackHandler {
        viewModel.pausePreview(playerConnection)
        navController.popBackStack()
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.clip_studio_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (uiState.hasSong) {
                            Text(
                                text = "${uiState.title} • ${uiState.artist}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.pausePreview(playerConnection)
                            navController.popBackStack()
                        },
                        modifier = Modifier.testTag("clip_back_button"),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back),
                            contentDescription = stringResource(R.string.clip_back_to_player),
                        )
                    }
                },
                actions = {
                    if (uiState.hasSong && selectedTab != ClipStudioTab.RENDER) {
                        FilledTonalButton(
                            onClick = { selectedTab = ClipStudioTab.RENDER },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("clip_top_export_button"),
                        ) {
                            Text(stringResource(R.string.clip_export_button))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        if (!uiState.hasSong) {
            NoSongEmptyState(
                onGoBack = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        } else {
            val renderInput = uiState.toRenderInput()
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                val isWideLayout = maxWidth >= 720.dp
                if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.46f)
                                .fillMaxHeight()
                                .padding(bottom = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            ClipPreviewStage(
                                renderInput = renderInput,
                                previewTimeMs = uiState.previewPositionMs,
                                isPlaying = uiState.isPreviewPlaying,
                                onTogglePlay = { viewModel.togglePreviewPlayback(playerConnection) },
                                onReplayFromStart = { viewModel.replayFromClipStart(playerConnection) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            )
                            ClipAspectRatioRow(
                                selectedRatio = uiState.aspectRatio,
                                onSelectRatio = viewModel::setAspectRatio,
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight(),
                        ) {
                            ClipStudioTabBar(
                                selectedTab = selectedTab,
                                onSelectTab = { selectedTab = it },
                            )
                            StudioTabBody(
                                selectedTab = selectedTab,
                                uiState = uiState,
                                viewModel = viewModel,
                                playerConnection = playerConnection,
                                onShareUri = { uri ->
                                    context.startActivity(viewModel.createShareIntent(uri))
                                },
                                onShareThumbnailUri = { uri ->
                                    context.startActivity(viewModel.createShareThumbnailIntent(uri))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        ClipPreviewStage(
                            renderInput = renderInput,
                            previewTimeMs = uiState.previewPositionMs,
                            isPlaying = uiState.isPreviewPlaying,
                            onTogglePlay = { viewModel.togglePreviewPlayback(playerConnection) },
                            onReplayFromStart = { viewModel.replayFromClipStart(playerConnection) },
                            modifier = Modifier
                                .weight(0.43f)
                                .fillMaxWidth(),
                        )
                        ClipAspectRatioRow(
                            selectedRatio = uiState.aspectRatio,
                            onSelectRatio = viewModel::setAspectRatio,
                        )
                        ClipStudioTabBar(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it },
                        )
                        StudioTabBody(
                            selectedTab = selectedTab,
                            uiState = uiState,
                            viewModel = viewModel,
                            playerConnection = playerConnection,
                            onShareUri = { uri ->
                                context.startActivity(viewModel.createShareIntent(uri))
                            },
                            onShareThumbnailUri = { uri ->
                                context.startActivity(viewModel.createShareThumbnailIntent(uri))
                            },
                            modifier = Modifier
                                .weight(0.57f)
                                .fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioTabBody(
    selectedTab: ClipStudioTab,
    uiState: ClipStudioUiState,
    viewModel: ClipViewModel,
    playerConnection: com.metrolist.music.playback.PlayerConnection?,
    onShareUri: (android.net.Uri) -> Unit,
    onShareThumbnailUri: (android.net.Uri) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        when (selectedTab) {
            ClipStudioTab.TIMING -> ClipTimelineSection(
                songId = uiState.songId,
                songDurationMs = uiState.songDurationMs,
                clipStartMs = uiState.clipStartMs,
                clipEndMs = uiState.clipEndMs,
                maxClipDurationMs = uiState.maxClipDurationMs,
                isFullMusic = uiState.isFullMusic,
                previewPositionMs = uiState.previewPositionMs,
                lyrics = uiState.lyrics,
                isLoadingLyrics = uiState.isLoadingLyrics,
                onRangeChange = { startMs, endMs, isDragging ->
                    viewModel.setClipRange(startMs, endMs, isDragging, playerConnection)
                },
                onRangeCommit = { viewModel.commitTrimRange(playerConnection) },
                onPlayheadScrub = { posMs, isDragging ->
                    viewModel.scrubPlayhead(posMs, isDragging, playerConnection)
                },
                onReplayFromStart = { viewModel.replayFromClipStart(playerConnection) },
                onMaxDurationChange = { maxMs ->
                    viewModel.setMaxClipDuration(maxMs, playerConnection)
                },
                onSelectFullMusic = { viewModel.selectFullMusic(playerConnection) },
                onSelectLyricLine = { line ->
                    viewModel.jumpStartToLyricLine(line, playerConnection)
                },
            )

            ClipStudioTab.THEMES -> ClipThemePicker(
                selectedTheme = uiState.selectedTheme,
                onSelectTheme = viewModel::selectTheme,
            )

            ClipStudioTab.CUSTOMIZE -> ClipCustomizeSection(
                theme = uiState.selectedTheme,
                customization = uiState.customization,
                onBackgroundStyleChange = viewModel::setBackgroundStyle,
                onBgColorsChange = viewModel::setCustomBgColors,
                onFontChange = viewModel::setCustomFont,
                onPrimaryTextColorChange = viewModel::setCustomPrimaryTextColor,
                onHighlightTextColorChange = viewModel::setCustomHighlightTextColor,
                onAnimationChange = viewModel::setCustomAnimation,
                onLayoutChange = viewModel::setCustomLayout,
                onWordByWordChange = viewModel::setWordByWordOverride,
                onReset = viewModel::resetCustomization,
            )

            ClipStudioTab.BRAND -> ClipBrandSection(
                branding = uiState.branding,
                onHandleChange = viewModel::setBrandHandle,
                onPlatformChange = viewModel::setBrandPlatform,
                onPickLogoUri = viewModel::setBrandLogoUri,
                onClearLogo = viewModel::clearBrandLogo,
            )

            ClipStudioTab.RENDER -> ClipExportSection(
                renderInput = uiState.toRenderInput(),
                previewTimeMs = uiState.previewPositionMs,
                aspectRatio = uiState.aspectRatio,
                quality = uiState.quality,
                fps = uiState.fps,
                clipDurationMs = uiState.clipDurationMs,
                exportState = uiState.exportState,
                thumbnailState = uiState.thumbnailState,
                onQualityChange = viewModel::setQuality,
                onFpsChange = viewModel::setFps,
                onStartRender = viewModel::startExport,
                onCancelRender = viewModel::cancelExport,
                onShare = onShareUri,
                onSaveThumbnail = viewModel::saveThumbnail,
                onShareThumbnail = onShareThumbnailUri,
                onResetStatus = viewModel::dismissExportStatus,
            )
        }
    }
}

@Composable
private fun NoSongEmptyState(
    onGoBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_clip_cut),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.clip_no_song_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.clip_no_song_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onGoBack) {
            Text(stringResource(R.string.clip_back_to_player))
        }
    }
}
