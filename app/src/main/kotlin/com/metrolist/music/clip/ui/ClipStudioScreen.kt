package com.metrolist.music.clip.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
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
    var isFullScreenPreview by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(currentMetadata?.id) {
        viewModel.bindSong(currentMetadata, playerConnection)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.pausePreview(playerConnection)
        }
    }

    BackHandler(enabled = !isFullScreenPreview) {
        viewModel.pausePreview(playerConnection)
        navController.popBackStack()
    }

    val headerArt = remember(uiState.coverArt) { uiState.coverArt?.asImageBitmap() }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (uiState.hasSong) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(36.dp),
                            ) {
                                if (headerArt != null) {
                                    Image(
                                        bitmap = headerArt,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_clip_cut),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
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
                    AnimatedVisibility(
                        visible = uiState.hasSong && selectedTab != ClipStudioTab.RENDER,
                        enter = fadeIn(tween(180)) + slideInHorizontally { it / 2 },
                        exit = fadeOut(tween(150)),
                    ) {
                        FilledTonalButton(
                            onClick = { selectedTab = ClipStudioTab.RENDER },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .testTag("clip_top_export_button"),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.upload),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.clip_export_button),
                                fontWeight = FontWeight.SemiBold,
                            )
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
            var stageVisible by remember { mutableStateOf(false) }
            LaunchedEffect(uiState.songId) {
                stageVisible = true
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.surfaceContainerLowest,
                            ),
                        ),
                    )
                    .padding(innerPadding),
            ) {
                val isWideLayout = maxWidth >= 720.dp
                if (isWideLayout) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.45f)
                                .fillMaxHeight()
                                .padding(bottom = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            AnimatedVisibility(
                                visible = stageVisible,
                                enter = fadeIn(tween(260)) + slideInVertically { -it / 10 },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                ClipPreviewStage(
                                    renderInput = renderInput,
                                    previewTimeMs = uiState.previewPositionMs,
                                    isPlaying = uiState.isPreviewPlaying,
                                    onTogglePlay = { viewModel.togglePreviewPlayback(playerConnection) },
                                    onReplayFromStart = { viewModel.replayFromClipStart(playerConnection) },
                                    onEnterFullScreen = { isFullScreenPreview = true },
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            ClipAspectRatioRow(
                                selectedRatio = uiState.aspectRatio,
                                onSelectRatio = viewModel::setAspectRatio,
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            ),
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .weight(0.55f)
                                .fillMaxHeight()
                                .padding(bottom = 8.dp),
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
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
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AnimatedVisibility(
                            visible = stageVisible,
                            enter = fadeIn(tween(260)) + slideInVertically { -it / 10 },
                            modifier = Modifier
                                .weight(0.41f)
                                .fillMaxWidth(),
                        ) {
                            ClipPreviewStage(
                                renderInput = renderInput,
                                previewTimeMs = uiState.previewPositionMs,
                                isPlaying = uiState.isPreviewPlaying,
                                onTogglePlay = { viewModel.togglePreviewPlayback(playerConnection) },
                                onReplayFromStart = { viewModel.replayFromClipStart(playerConnection) },
                                onEnterFullScreen = { isFullScreenPreview = true },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        ClipAspectRatioRow(
                            selectedRatio = uiState.aspectRatio,
                            onSelectRatio = viewModel::setAspectRatio,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )

                        // Bottom elevated Studio Editing Deck
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            ),
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .weight(0.59f)
                                .fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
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
                    }
                }
            }
        }
    }

        AnimatedVisibility(
            visible = isFullScreenPreview && uiState.hasSong,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(180)),
            modifier = Modifier.fillMaxSize(),
        ) {
            ClipFullScreenPreviewOverlay(
                renderInput = uiState.toRenderInput(),
                previewTimeMs = uiState.previewPositionMs,
                isPlaying = uiState.isPreviewPlaying,
                qualityLabel = uiState.quality.label,
                onTogglePlay = { viewModel.togglePreviewPlayback(playerConnection) },
                onReplayFromStart = { viewModel.replayFromClipStart(playerConnection) },
                onScrubPlayhead = { posMs, isDragging ->
                    viewModel.scrubPlayhead(posMs, isDragging, playerConnection)
                },
                onSelectAspectRatio = viewModel::setAspectRatio,
                onExit = { isFullScreenPreview = false },
            )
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
    AnimatedContent(
        targetState = selectedTab,
        transitionSpec = {
            val forward = targetState.ordinal >= initialState.ordinal
            val offsetFraction = 8
            val enter = slideInHorizontally(animationSpec = tween(220)) { width ->
                if (forward) width / offsetFraction else -width / offsetFraction
            } + fadeIn(animationSpec = tween(220))
            val exit = slideOutHorizontally(animationSpec = tween(160)) { width ->
                if (forward) -width / offsetFraction else width / offsetFraction
            } + fadeOut(animationSpec = tween(160))
            enter togetherWith exit
        },
        modifier = modifier,
        label = "studio_tab_content",
    ) { tab ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (tab) {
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
                    creationMode = uiState.customization.creationMode,
                    onCreationModeChange = viewModel::setCreationMode,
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
                    onAudioReactivityChange = viewModel::setAudioReactivity,
                    onVisualizerPatternChange = viewModel::setVisualizerPattern,
                    onReset = viewModel::resetCustomization,
                )

                ClipStudioTab.BRAND -> ClipBrandSection(
                    branding = uiState.branding,
                    onChannelNameChange = viewModel::setChannelName,
                    onHandleChange = viewModel::setBrandHandle,
                    onPlatformChange = viewModel::setBrandPlatform,
                    onPickLogoUri = viewModel::setBrandLogoUri,
                    onClearLogo = viewModel::clearBrandLogo,
                )

                ClipStudioTab.DETAILS -> ClipDetailsSection(
                    uiState = uiState,
                    onTitleChange = viewModel::updateTrackTitle,
                    onArtistChange = viewModel::updateArtistName,
                    onAlbumChange = viewModel::updateAlbumTitle,
                    onChannelNameChange = viewModel::setChannelName,
                    onYouTubeTitleChange = viewModel::setCustomYouTubeVideoTitle,
                    onResetYouTubeTitle = viewModel::resetYouTubeVideoTitle,
                    onYouTubeDescriptionChange = viewModel::setCustomYouTubeDescription,
                    onResetYouTubeDescription = viewModel::resetYouTubeDescription,
                )

                ClipStudioTab.RENDER -> ClipExportSection(
                    renderInput = uiState.toRenderInput(),
                    previewTimeMs = uiState.previewPositionMs,
                    aspectRatio = uiState.aspectRatio,
                    quality = uiState.quality,
                    fps = uiState.fps,
                    bitrateTier = uiState.videoBitrateTier,
                    clipDurationMs = uiState.clipDurationMs,
                    exportState = uiState.exportState,
                    thumbnailState = uiState.thumbnailState,
                    onQualityChange = viewModel::setQuality,
                    onFpsChange = viewModel::setFps,
                    onBitrateTierChange = viewModel::setVideoBitrateTier,
                    onStartRender = viewModel::startExport,
                    onCancelRender = viewModel::cancelExport,
                    onShare = onShareUri,
                    onSaveThumbnail = viewModel::saveThumbnail,
                    onShareThumbnail = onShareThumbnailUri,
                    onThumbnailStyleChange = viewModel::setThumbnailStyle,
                    onThumbnailModeLabelChange = viewModel::setThumbnailModeLabel,
                    onThumbnailPaletteModeChange = viewModel::setThumbnailPaletteMode,
                    onThumbnailLightingStyleChange = viewModel::setThumbnailLightingStyle,
                    onThumbnailShowPlayCtaChange = viewModel::setThumbnailShowPlayCta,
                    onThumbnailShowSpectrumChange = viewModel::setThumbnailShowSpectrum,
                    onThumbnailKickerTextChange = viewModel::setThumbnailKickerText,
                    onResetStatus = viewModel::dismissExportStatus,
                )
            }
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
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.size(84.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_clip_cut),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                )
            }
        }
        Spacer(Modifier.height(20.dp))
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
        Button(
            onClick = onGoBack,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.clip_back_to_player),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
