/**
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.player

import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vyro.shared.api.lyrics.LyricsUtils
import com.vyro.shared.generated.resources.Res
import com.vyro.shared.generated.resources.action_like
import com.vyro.shared.generated.resources.album_art
import com.vyro.shared.generated.resources.cast
import com.vyro.shared.generated.resources.close
import com.vyro.shared.generated.resources.fullscreen_mode_colorful_vinyl
import com.vyro.shared.generated.resources.fullscreen_mode_focus_clock
import com.vyro.shared.generated.resources.fullscreen_mode_minimalist_album
import com.vyro.shared.generated.resources.fullscreen_mode_standard
import com.vyro.shared.generated.resources.fullscreen_mode_wave_lyrics
import com.vyro.shared.generated.resources.fullscreen_switch_mode
import com.vyro.shared.generated.resources.more_options
import com.vyro.shared.generated.resources.next
import com.vyro.shared.generated.resources.no_lyrics_for_this_track
import com.vyro.shared.generated.resources.pause
import com.vyro.shared.generated.resources.play
import com.vyro.shared.generated.resources.previous
import com.vyro.shared.generated.resources.unknown
import com.vyro.shared.model.LyricsEntry
import com.vyro.shared.playback.LocalPlayerSession
import com.vyro.shared.playback.interpolatePlaybackPosition
import com.vyro.shared.settings.FullscreenPlayerMode
import com.vyro.shared.settings.Settings
import com.vyro.shared.ui.components.BlurredArtworkBackground
import com.vyro.shared.ui.components.IconButton
import com.vyro.shared.ui.components.LiquidBackground
import com.vyro.shared.ui.components.images.AsyncImage
import com.vyro.shared.ui.icons.VyroIcons
import com.vyro.shared.ui.navigation.navigationPopupSource
import com.vyro.shared.utils.formatDuration
import com.vyro.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun FullscreenModeCarouselOverlay(
    currentMode: FullscreenPlayerMode,
    onSelectMode: (FullscreenPlayerMode) -> Unit,
    onDismiss: () -> Unit,
    renderModePreview: @Composable (FullscreenPlayerMode) -> Unit,
) {
    val modes = FullscreenPlayerMode.entries
    val initialIndex = modes.indexOf(currentMode).coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = initialIndex) { modes.size }
    val scope = rememberCoroutineScope()

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
    ) {
        val systemBarsPadding = WindowInsets.systemBars.asPaddingValues()
        val topPadding = systemBarsPadding.calculateTopPadding()
        val bottomPadding = systemBarsPadding.calculateBottomPadding()

        val activeMode = modes.getOrElse(pagerState.currentPage) { currentMode }

        Text(
            text = fullscreenModeTitle(activeMode),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = topPadding + 14.dp),
        )

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 96.dp),
            pageSpacing = 20.dp,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(top = topPadding + 48.dp, bottom = bottomPadding + 48.dp),
        ) { page ->
            val mode = modes[page]
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
            val scale = 1f - 0.08f * abs(pageOffset)
            val alpha = 1f - 0.35f * abs(pageOffset)
            val isCentered = page == pagerState.currentPage

            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }.clip(RoundedCornerShape(28.dp))
                        .border(
                            width = if (isCentered) 2.dp else 1.dp,
                            color = Color.White.copy(alpha = if (isCentered) 0.45f else 0.16f),
                            shape = RoundedCornerShape(28.dp),
                        ).clickable {
                            if (isCentered) {
                                onSelectMode(mode)
                            } else {
                                scope.launch { pagerState.animateScrollToPage(page) }
                            }
                        },
            ) {
                renderModePreview(mode)
            }
        }

        Row(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomPadding + 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            modes.forEachIndexed { index, _ ->
                val selected = index == pagerState.currentPage
                Box(
                    modifier =
                        Modifier
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (selected) 1f else 0.35f)),
                )
            }
        }
    }
}

@Composable
private fun fullscreenModeTitle(mode: FullscreenPlayerMode): String =
    when (mode) {
        FullscreenPlayerMode.STANDARD -> stringResource(Res.string.fullscreen_mode_standard)
        FullscreenPlayerMode.WAVE_LYRICS -> stringResource(Res.string.fullscreen_mode_wave_lyrics)
        FullscreenPlayerMode.NEON_CONTOURS -> "Neon Lines"
        FullscreenPlayerMode.ELECTRIC_LIQUID -> "Electric Liquid"
        FullscreenPlayerMode.SILK_SWIRL -> "Silk Swirl"
        FullscreenPlayerMode.FLOW_STRANDS -> "Flow Strands"
        FullscreenPlayerMode.CHROME_BLOBS -> "Chrome Drops"
        FullscreenPlayerMode.LYRIC_EDIT -> "Lyric Edit"
        FullscreenPlayerMode.DISC_LYRIC -> "Disc Lyric"
        FullscreenPlayerMode.FOCUS_CLOCK -> stringResource(Res.string.fullscreen_mode_focus_clock)
        FullscreenPlayerMode.COLORFUL_VINYL -> stringResource(Res.string.fullscreen_mode_colorful_vinyl)
        FullscreenPlayerMode.MINIMALIST_ALBUM -> stringResource(Res.string.fullscreen_mode_minimalist_album)
    }

@Composable
internal fun StandbyModePlayer(
    mode: FullscreenPlayerMode,
    viewModel: PlayerViewModel,
    currentSong: PlayerViewModel.SongUiModel?,
    isPlaying: Boolean,
    duration: Long,
    isLiked: Boolean,
    uiState: PlayerViewModel.PlayerUiState,
    canControlPlayback: Boolean,
    isCasting: Boolean,
    isBuffering: Boolean,
    onToggleLike: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onShowPlayerMenu: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenModeSwitcher: () -> Unit,
    isPreview: Boolean = false,
) {
    val paletteColors = rememberStandbyPalette(uiState.dominantColor, uiState.gradientColors)
    var chromeVisible by remember { mutableStateOf(true) }
    val contentActive = LocalPlayerContentActive.current
    val livePositionMs by rememberLivePlaybackPositionMs(
        viewModel = viewModel,
        songId = currentSong?.id,
        duration = duration,
        isPlaying = isPlaying,
        isCasting = isCasting,
        isBuffering = isBuffering,
        active = contentActive && !isPreview,
    )

    LaunchedEffect(isPlaying, chromeVisible, contentActive, isPreview) {
        if (!isPreview && isPlaying && chromeVisible && contentActive) {
            delay(4500.milliseconds)
            chromeVisible = false
        }
    }

    val gestureModifier =
        if (isPreview) {
            Modifier
        } else {
            Modifier
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { chromeVisible = !chromeVisible },
                    )
                }.pointerInput(Unit) {
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            totalDrag += dragAmount
                            if (abs(totalDrag) > 90f) {
                                onOpenModeSwitcher()
                                totalDrag = 0f
                            }
                        },
                    )
                }
        }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .then(gestureModifier),
    ) {
        StandbyAlbumBackdrop(
            thumbnailUrl = currentSong?.displayThumbnail,
            palette = paletteColors,
            animate = !isPreview,
        )

        when (mode) {
            FullscreenPlayerMode.WAVE_LYRICS -> {
                WaveLyricsStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    chromeVisible = chromeVisible || isPreview,
                    onToggleLike = onToggleLike,
                )
            }

            FullscreenPlayerMode.LYRIC_EDIT -> {
                WaveLyricsStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    chromeVisible = chromeVisible || isPreview,
                    onToggleLike = onToggleLike,
                    lyricEdit = true,
                )
            }

            FullscreenPlayerMode.DISC_LYRIC -> {
                WaveLyricsStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    chromeVisible = chromeVisible || isPreview,
                    onToggleLike = onToggleLike,
                    lyricEdit = true,
                    discLyric = true,
                )
            }

            FullscreenPlayerMode.NEON_CONTOURS -> {
                WaveLyricsStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    chromeVisible = chromeVisible || isPreview,
                    onToggleLike = onToggleLike,
                    flowStyle = FlowStyle.NEON_CONTOURS,
                    flowAnimate = !isPreview,
                )
            }
            FullscreenPlayerMode.ELECTRIC_LIQUID -> {
                WaveLyricsStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    chromeVisible = chromeVisible || isPreview,
                    onToggleLike = onToggleLike,
                    flowStyle = FlowStyle.ELECTRIC_LIQUID,
                    flowAnimate = !isPreview,
                )
            }
            FullscreenPlayerMode.SILK_SWIRL -> {
                WaveLyricsStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    chromeVisible = chromeVisible || isPreview,
                    onToggleLike = onToggleLike,
                    flowStyle = FlowStyle.SILK_SWIRL,
                    flowAnimate = !isPreview,
                )
            }
            FullscreenPlayerMode.FLOW_STRANDS -> {
                WaveLyricsStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    chromeVisible = chromeVisible || isPreview,
                    onToggleLike = onToggleLike,
                    flowStyle = FlowStyle.FLOW_STRANDS,
                    flowAnimate = !isPreview,
                )
            }
            FullscreenPlayerMode.CHROME_BLOBS -> {
                WaveLyricsStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    chromeVisible = chromeVisible || isPreview,
                    onToggleLike = onToggleLike,
                    flowStyle = FlowStyle.CHROME_BLOBS,
                    flowAnimate = !isPreview,
                )
            }

            FullscreenPlayerMode.FOCUS_CLOCK -> {
                FocusClockStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    canControlPlayback = canControlPlayback,
                    onToggleLike = onToggleLike,
                )
            }

            FullscreenPlayerMode.COLORFUL_VINYL -> {
                ColorfulVinylStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    onToggleLike = onToggleLike,
                )
            }

            FullscreenPlayerMode.MINIMALIST_ALBUM -> {
                MinimalistSquareAlbumStandbyMode(
                    palette = paletteColors,
                    viewModel = viewModel,
                    currentSong = currentSong,
                    livePositionMs = livePositionMs,
                    duration = duration,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    uiState = uiState,
                    canControlPlayback = canControlPlayback,
                    onToggleLike = onToggleLike,
                )
            }

            FullscreenPlayerMode.STANDARD -> Unit
        }

        if (!isPreview) {
            StandbyTopChrome(
                visible = chromeVisible,
                isCasting = isCasting,
                canControlPlayback = canControlPlayback,
                onToggleFullscreen = onToggleFullscreen,
                onOpenCast = onOpenCast,
                onOpenModeSwitcher = onOpenModeSwitcher,
                onShowPlayerMenu = onShowPlayerMenu,
            )
        }
    }
}

@Composable
private fun rememberLivePlaybackPositionMs(
    viewModel: PlayerViewModel,
    songId: String?,
    duration: Long,
    isPlaying: Boolean,
    isCasting: Boolean,
    isBuffering: Boolean,
    active: Boolean,
): State<Long> {
    val playerSession = LocalPlayerSession.current
    val sampledFlowPosition by key(songId) {
        viewModel.currentPosition.collectWhilePlayerActive(active)
    }
    val playbackSpeed by viewModel.playbackSpeed.collectWhilePlayerActive(active)
    val isPlaybackLoading by viewModel.isPlaybackLoading.collectWhilePlayerActive(active)
    val interpolationSpeed = if (isCasting) 1f else playbackSpeed
    val isAnimating = active && isPlaying && !isPlaybackLoading && !isBuffering

    val latestSampled by rememberUpdatedState(sampledFlowPosition.coerceAtLeast(0L))
    val latestSpeed by rememberUpdatedState(interpolationSpeed)
    val latestDuration by rememberUpdatedState(duration.coerceAtLeast(0L))

    return produceState(
        initialValue = sampledFlowPosition.coerceAtLeast(0L),
        songId,
        duration,
        interpolationSpeed,
        isAnimating,
        sampledFlowPosition.takeUnless { isAnimating },
    ) {
        value = (playerSession?.currentPositionMs() ?: latestSampled).coerceAtLeast(0L)
        if (isAnimating) {
            var lastSample = value
            var lastSampleNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    val sessionPos = playerSession?.currentPositionMs()?.coerceAtLeast(0L)
                    if (sessionPos != null) {
                        value = if (latestDuration > 0L) sessionPos.coerceAtMost(latestDuration) else sessionPos
                    } else {
                        val flowPos = latestSampled
                        if (flowPos != lastSample || lastSampleNanos == 0L) {
                            lastSample = flowPos
                            lastSampleNanos = frameNanos
                        }
                        value =
                            interpolatePlaybackPosition(
                                sampledPositionMs = lastSample,
                                elapsedRealtimeMs = (frameNanos - lastSampleNanos) / 1_000_000L,
                                playbackSpeed = latestSpeed,
                                durationMs = latestDuration,
                            )
                    }
                }
            }
        }
    }
}

private data class StandbyPalette(
    val primary: Color,
    val secondary: Color,
    val deepBackground: Color,
    val highlight: Color,
)

@Composable
private fun rememberStandbyPalette(
    dominantColor: Color,
    gradientColors: List<Color>,
): StandbyPalette {
    val targetPrimary = gradientColors.firstOrNull() ?: dominantColor
    val targetSecondary = gradientColors.getOrNull(1) ?: lerp(targetPrimary, Color.Black, 0.35f)

    val primary by animateColorAsState(
        targetValue = targetPrimary,
        animationSpec = tween(600),
        label = "standbyPrimary",
    )
    val secondary by animateColorAsState(
        targetValue = targetSecondary,
        animationSpec = tween(600),
        label = "standbySecondary",
    )
    val deepBackground by animateColorAsState(
        targetValue = lerp(primary, Color.Black, 0.58f),
        animationSpec = tween(600),
        label = "standbyDeepBg",
    )
    val highlight by animateColorAsState(
        targetValue = lerp(primary, Color.White, 0.28f),
        animationSpec = tween(600),
        label = "standbyHighlight",
    )
    return StandbyPalette(
        primary = primary,
        secondary = secondary,
        deepBackground = deepBackground,
        highlight = highlight,
    )
}

@Composable
private fun StandbyAlbumBackdrop(
    thumbnailUrl: String?,
    palette: StandbyPalette,
    animate: Boolean,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors =
                            listOf(
                                lerp(palette.primary, Color.Black, 0.32f),
                                palette.deepBackground,
                                lerp(palette.secondary, Color.Black, 0.42f),
                            ),
                    ),
                ),
    ) {
        if (!thumbnailUrl.isNullOrBlank()) {
            LiquidBackground(
                artworkUrl = thumbnailUrl,
                modifier = Modifier.fillMaxSize(),
                animate = animate,
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors =
                                    listOf(
                                        Color.Black.copy(alpha = 0.16f),
                                        Color.Black.copy(alpha = 0.30f),
                                    ),
                            ),
                        ),
            )
        }
    }
}

@Composable
private fun StandbyTopChrome(
    visible: Boolean,
    isCasting: Boolean,
    canControlPlayback: Boolean,
    onToggleFullscreen: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenModeSwitcher: () -> Unit,
    onShowPlayerMenu: () -> Unit,
) {
    val systemBarsPadding = WindowInsets.systemBars.asPaddingValues()
    val topPadding = systemBarsPadding.calculateTopPadding()
    val leftPadding = systemBarsPadding.calculateStartPadding(LayoutDirection.Ltr)
    val rightPadding = systemBarsPadding.calculateEndPadding(LayoutDirection.Ltr)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(220)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = topPadding + 12.dp, start = leftPadding + 20.dp, end = rightPadding + 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier.size(44.dp),
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    imageVector = VyroIcons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.close),
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (Settings.shared.isPlayerCastButtonVisible && canControlPlayback) {
                    IconButton(
                        onClick = onOpenCast,
                        modifier = Modifier.size(44.dp),
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            imageVector = VyroIcons.Outlined.Cast,
                            contentDescription = stringResource(Res.string.cast),
                            tint = if (isCasting) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                IconButton(
                    onClick = { FullscreenOrientation.portrait = !FullscreenOrientation.portrait },
                    modifier = Modifier.size(44.dp),
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = VyroIcons.Outlined.Refresh,
                        contentDescription = if (FullscreenOrientation.portrait) "Landscape" else "Portrait",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                IconButton(
                    onClick = onOpenModeSwitcher,
                    modifier = Modifier.size(44.dp),
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = VyroIcons.Outlined.GridView,
                        contentDescription = stringResource(Res.string.fullscreen_switch_mode),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                IconButton(
                    onClick = onShowPlayerMenu,
                    modifier = Modifier.size(44.dp).navigationPopupSource(),
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = VyroIcons.Default.MoreVert,
                        contentDescription = stringResource(Res.string.more_options),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WaveLyricsStandbyMode(
    palette: StandbyPalette,
    viewModel: PlayerViewModel,
    currentSong: PlayerViewModel.SongUiModel?,
    livePositionMs: Long,
    duration: Long,
    isPlaying: Boolean,
    isLiked: Boolean,
    uiState: PlayerViewModel.PlayerUiState,
    canControlPlayback: Boolean,
    chromeVisible: Boolean,
    onToggleLike: () -> Unit,
    flowStyle: FlowStyle? = null,
    flowAnimate: Boolean = true,
    lyricEdit: Boolean = false,
    discLyric: Boolean = false,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveRipple")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = if (isPlaying) 4200 else 9500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "wavePhase",
    )

    val spectrum = rememberPlayerAudioSpectrum(isPlaying)
    val beatPulse = if (isPlaying) (0.10f + 0.90f * audioReactivePulse(spectrum)) else 0.08f

    val lyrics = uiState.lyrics
    val effectivePositionMs = (livePositionMs + uiState.lyricsOffsetMs).coerceAtLeast(0L)
    val currentLineIndex =
        remember(lyrics, effectivePositionMs) {
            LyricsUtils.findCurrentLineIndex(lyrics, effectivePositionMs)
        }
    val currentLine = lyrics.getOrNull(currentLineIndex)
    val nextLine = lyrics.getOrNull(currentLineIndex + 1)?.takeIf { it.text.isNotBlank() && it.text != currentLine?.text }

    Box(modifier = Modifier.fillMaxSize()) {
        if (discLyric) {
            DiscLyricScene(
                lyrics = lyrics,
                lineIndex = currentLineIndex,
                positionMs = effectivePositionMs,
                artist = currentSong?.artists?.joinToString { it.name }.orEmpty(),
                thumbnail = currentSong?.thumbnail,
                isPlaying = isPlaying,
            )
        } else if (lyricEdit) {
            LyricEditScene(
                color = palette.primary,
                lyrics = lyrics,
                lineIndex = currentLineIndex,
                positionMs = effectivePositionMs,
                title = currentSong?.title.orEmpty(),
                artist = currentSong?.artists?.joinToString { it.name }.orEmpty(),
                isPlaying = isPlaying,
                thumbnail = currentSong?.thumbnail,
            )
        } else if (flowStyle != null) {
            FlowBackground(flowStyle, palette.primary, palette.secondary, beatPulse, flowAnimate)
        } else Canvas(modifier = Modifier.fillMaxSize()) {
            val waveTint = lerp(palette.primary, palette.highlight, 0.45f)
            drawRect(
                brush =
                    Brush.horizontalGradient(
                        0f to waveTint.copy(alpha = 0.30f),
                        0.5f to waveTint.copy(alpha = 0.50f),
                        1f to waveTint.copy(alpha = 0.72f),
                    ),
            )

            val ringCount = 5
            val maxRadius = size.width * 0.46f
            val centers =
                listOf(
                    Offset(x = -size.width * 0.02f, y = size.height * 0.5f),
                    Offset(x = size.width * 1.02f, y = size.height * 0.5f),
                )

            for (i in 0 until ringCount) {
                val progress = (phase + i.toFloat() / ringCount) % 1f
                val radius = maxRadius * (0.12f + 0.88f * progress) * (1f + 0.07f * beatPulse)
                val alpha = sin(progress * PI).toFloat().coerceIn(0f, 1f) * (0.70f + 0.30f * beatPulse)

                centers.forEach { center ->
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                0f to Color.Transparent,
                                0.62f to Color.Transparent,
                                0.78f to Color.Black.copy(alpha = 0.22f * alpha),
                                0.91f to Color.White.copy(alpha = 0.16f * alpha),
                                1f to Color.Transparent,
                                center = center,
                                radius = radius,
                            ),
                        radius = radius,
                        center = center,
                    )
                }
            }
        }

        if (!lyricEdit) Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 84.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (currentLine != null && currentLine.text.isNotBlank()) {
                val pairStart = currentLineIndex - currentLineIndex % 2
                AnimatedContent(
                    targetState = pairStart,
                    transitionSpec = { fadeIn(tween(200)).togetherWith(fadeOut(tween(320))) },
                    contentAlignment = Alignment.Center,
                    label = "waveLyricTransition",
                ) { start ->
                    val echo =
                        (lyrics.getOrNull(start + 1)?.text?.takeIf { it.isNotBlank() } ?: lyrics.getOrNull(start)?.text.orEmpty())
                            .trim()
                            .split(' ')
                            .takeLast(2)
                            .joinToString(" ")

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = echo,
                            fontSize = 58.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Black,
                            color = Color.Black.copy(alpha = 0.34f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.blur(3.dp, BlurredEdgeTreatment.Unbounded),
                        )
                        Column(
                            modifier = Modifier.animateContentSize(tween(300)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            for (index in start..minOf(start + 1, currentLineIndex)) {
                                val text = lyrics.getOrNull(index)?.text.orEmpty()
                                if (text.isNotBlank()) {
                                    key(index) { KineticLyricLine(text) }
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = currentSong?.title ?: stringResource(Res.string.unknown),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StandbySeekBar(
                    currentPositionMs = livePositionMs,
                    durationMs = duration,
                    enabled = canControlPlayback && duration > 0L,
                    onSeekMs = viewModel::seekToPosition,
                    accentColor = Color.White,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                )
                StandbyBottomMiniBar(
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    canControlPlayback = canControlPlayback,
                    onSkipPrevious = viewModel::previous,
                    onTogglePlay = viewModel::togglePlayPause,
                    onSkipNext = viewModel::next,
                    onToggleLike = onToggleLike,
                )
            }
        }
    }
}

@Composable
private fun KineticLyricLine(text: String) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
    }
    val remaining = 1f - progress.value
    // Letter spacing breaks joined scripts such as Arabic, and re-wraps long lines.
    val spreadLetters = text.length <= 28 && text.none { it.code in 0x0590..0x08FF || it.code in 0xFB1D..0xFEFF }

    Text(
        text = text,
        fontSize = (if (text.length > 60) 22 else if (text.length > 34) 26 else 31).sp,
        lineHeight = (if (text.length > 60) 30 else if (text.length > 34) 35 else 40).sp,
        style = TextStyle(textDirection = TextDirection.Content),
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        letterSpacing = if (spreadLetters) (0.38f * remaining).em else TextUnit.Unspecified,
        color = Color.White.copy(alpha = 0.95f),
        textAlign = TextAlign.Center,
        modifier =
            Modifier
                .graphicsLayer {
                    alpha = progress.value
                    scaleX = if (spreadLetters) 1f else 1f + 0.22f * (1f - progress.value)
                }.blur((10f * remaining).dp, BlurredEdgeTreatment.Unbounded),
    )
}

@Composable
private fun FocusClockStandbyMode(
    palette: StandbyPalette,
    viewModel: PlayerViewModel,
    currentSong: PlayerViewModel.SongUiModel?,
    livePositionMs: Long,
    duration: Long,
    isPlaying: Boolean,
    isLiked: Boolean,
    canControlPlayback: Boolean,
    onToggleLike: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.72f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = formatDuration(livePositionMs),
                fontSize = 84.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = Color.White,
                style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
            )

            StandbySeekBar(
                currentPositionMs = livePositionMs,
                durationMs = duration,
                enabled = canControlPlayback && duration > 0L,
                onSeekMs = viewModel::seekToPosition,
                accentColor = lerp(palette.highlight, Color.White, 0.5f),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            StandbyBottomMiniBar(
                currentSong = currentSong,
                isPlaying = isPlaying,
                isLiked = isLiked,
                canControlPlayback = canControlPlayback,
                onSkipPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlayPause,
                onSkipNext = viewModel::next,
                onToggleLike = onToggleLike,
            )
        }
    }
}

@Composable
private fun ColorfulVinylStandbyMode(
    palette: StandbyPalette,
    viewModel: PlayerViewModel,
    currentSong: PlayerViewModel.SongUiModel?,
    livePositionMs: Long,
    duration: Long,
    isPlaying: Boolean,
    isLiked: Boolean,
    uiState: PlayerViewModel.PlayerUiState,
    canControlPlayback: Boolean,
    onToggleLike: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vinylSpin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "vinylAngle",
    )
    var frozenAngle by remember { mutableFloatStateOf(0f) }
    val effectiveAngle =
        if (isPlaying) {
            frozenAngle = spinAngle
            spinAngle
        } else {
            frozenAngle
        }

    val systemBarsPadding = WindowInsets.systemBars.asPaddingValues()
    val startPad = systemBarsPadding.calculateStartPadding(LayoutDirection.Ltr)
    val endPad = systemBarsPadding.calculateEndPadding(LayoutDirection.Ltr)

    Row(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(start = startPad + 36.dp, end = endPad + 36.dp, top = 40.dp, bottom = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        Box(
            modifier = Modifier.weight(0.44f).fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxHeight(0.82f)
                        .aspectRatio(1f)
                        .graphicsLayer { rotationZ = effectiveAngle },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.minDimension / 2f
                    val ringColors =
                        listOf(
                            palette.highlight.copy(alpha = 0.55f),
                            palette.primary.copy(alpha = 0.45f),
                            palette.secondary.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.25f),
                        )
                    ringColors.forEachIndexed { idx, color ->
                        val r = outerRadius * (1f - idx * 0.14f)
                        drawCircle(
                            color = color,
                            radius = r,
                            center = center,
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.18f),
                            radius = r,
                            center = center,
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }

                if (currentSong?.displayThumbnail != null) {
                    AsyncImage(
                        url = currentSong.displayThumbnail,
                        contentDescription = stringResource(Res.string.album_art),
                        modifier =
                            Modifier
                                .fillMaxSize(0.44f)
                                .clip(CircleShape)
                                .border(3.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f))
                            .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                )
            }
        }

        Column(
            modifier = Modifier.weight(0.56f).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            StandbyTrackHeader(currentSong = currentSong)

            StandbySyncedLyricsList(
                viewModel = viewModel,
                lyrics = uiState.lyrics,
                livePositionMs = livePositionMs,
                timingOffsetMs = uiState.lyricsOffsetMs,
                accentColor = palette.primary,
                modifier = Modifier.weight(1f).padding(vertical = 8.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StandbySeekBar(
                    currentPositionMs = livePositionMs,
                    durationMs = duration,
                    enabled = canControlPlayback && duration > 0L,
                    onSeekMs = viewModel::seekToPosition,
                    accentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                )
                StandbyTransportRow(
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    canControlPlayback = canControlPlayback,
                    onSkipPrevious = viewModel::previous,
                    onTogglePlay = viewModel::togglePlayPause,
                    onSkipNext = viewModel::next,
                    onToggleLike = onToggleLike,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MinimalistSquareAlbumStandbyMode(
    palette: StandbyPalette,
    viewModel: PlayerViewModel,
    currentSong: PlayerViewModel.SongUiModel?,
    livePositionMs: Long,
    duration: Long,
    isPlaying: Boolean,
    isLiked: Boolean,
    uiState: PlayerViewModel.PlayerUiState,
    canControlPlayback: Boolean,
    onToggleLike: () -> Unit,
) {
    val progress =
        if (duration > 0L) {
            (livePositionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    val systemBarsPadding = WindowInsets.systemBars.asPaddingValues()
    val startPad = systemBarsPadding.calculateStartPadding(LayoutDirection.Ltr)
    val endPad = systemBarsPadding.calculateEndPadding(LayoutDirection.Ltr)

    Row(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(start = startPad + 40.dp, end = endPad + 40.dp, top = 36.dp, bottom = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(36.dp),
    ) {
        Column(
            modifier = Modifier.weight(0.42f).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth(0.8f)
                        .aspectRatio(1f)
                        .shadow(20.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                if (currentSong?.displayThumbnail != null) {
                    AsyncImage(
                        url = currentSong.displayThumbnail,
                        contentDescription = stringResource(Res.string.album_art),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(0.92f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = formatDuration(livePositionMs),
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = Color.White.copy(alpha = 0.85f),
                )

                WaveformProgressBar(
                    progress = progress,
                    enabled = canControlPlayback && duration > 0L,
                    isPlaying = isPlaying,
                    onSeekFraction = { fraction ->
                        if (duration > 0L) {
                            viewModel.seekToPosition((fraction * duration).toLong())
                        }
                    },
                    modifier = Modifier.weight(1f).height(26.dp),
                )

                Text(
                    text = formatDuration(duration),
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = Color.White.copy(alpha = 0.68f),
                )
            }
        }

        Column(
            modifier = Modifier.weight(0.58f).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            StandbyTrackHeader(currentSong = currentSong)

            StandbySyncedLyricsList(
                viewModel = viewModel,
                lyrics = uiState.lyrics,
                livePositionMs = livePositionMs,
                timingOffsetMs = uiState.lyricsOffsetMs,
                accentColor = palette.primary,
                highlightPill = true,
                modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            )

            StandbyTransportRow(
                isPlaying = isPlaying,
                isLiked = isLiked,
                canControlPlayback = canControlPlayback,
                onSkipPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlayPause,
                onSkipNext = viewModel::next,
                onToggleLike = onToggleLike,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StandbySeekBar(
    currentPositionMs: Long,
    durationMs: Long,
    enabled: Boolean,
    onSeekMs: (Long) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val progress =
        if (durationMs > 0L) {
            (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    var barSize by remember { mutableStateOf(IntSize.Zero) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = formatDuration(currentPositionMs),
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = Color.White.copy(alpha = 0.85f),
        )

        Canvas(
            modifier =
                Modifier
                    .weight(1f)
                    .height(22.dp)
                    .onSizeChanged { barSize = it }
                    .then(
                        if (enabled) {
                            Modifier
                                .pointerInput(barSize, durationMs) {
                                    detectTapGestures { offset ->
                                        if (barSize.width > 0 && durationMs > 0L) {
                                            val fraction = (offset.x / barSize.width.toFloat()).coerceIn(0f, 1f)
                                            onSeekMs((fraction * durationMs).toLong())
                                        }
                                    }
                                }.pointerInput(barSize, durationMs) {
                                    detectHorizontalDragGestures { change, _ ->
                                        change.consume()
                                        if (barSize.width > 0 && durationMs > 0L) {
                                            val fraction = (change.position.x / barSize.width.toFloat()).coerceIn(0f, 1f)
                                            onSeekMs((fraction * durationMs).toLong())
                                        }
                                    }
                                }
                        } else {
                            Modifier
                        },
                    ),
        ) {
            val trackHeight = 5.dp.toPx()
            val trackY = (size.height - trackHeight) / 2f
            val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(0f, trackY),
                size = Size(size.width, trackHeight),
                cornerRadius = corner,
            )

            val activeWidth = (size.width * progress).coerceIn(0f, size.width)
            if (activeWidth > 0f) {
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(0f, trackY),
                    size = Size(activeWidth, trackHeight),
                    cornerRadius = corner,
                )
            }

            drawCircle(
                color = accentColor,
                radius = 6.dp.toPx(),
                center = Offset(activeWidth, size.height / 2f),
            )
        }

        Text(
            text = formatDuration(durationMs),
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = Color.White.copy(alpha = 0.72f),
        )
    }
}

@Composable
private fun WaveformProgressBar(
    progress: Float,
    enabled: Boolean,
    isPlaying: Boolean,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barCount = 65
    val spectrum = rememberPlayerAudioSpectrum(isPlaying)
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    Canvas(
        modifier =
            modifier
                .onSizeChanged { boxSize = it }
                .then(
                    if (enabled) {
                        Modifier
                            .pointerInput(boxSize) {
                                detectTapGestures { offset ->
                                    if (boxSize.width > 0) {
                                        onSeekFraction((offset.x / boxSize.width.toFloat()).coerceIn(0f, 1f))
                                    }
                                }
                            }.pointerInput(boxSize) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    if (boxSize.width > 0) {
                                        onSeekFraction((change.position.x / boxSize.width.toFloat()).coerceIn(0f, 1f))
                                    }
                                }
                            }
                    } else {
                        Modifier
                    },
                ),
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas

        val baselineY = size.height - 1.dp.toPx()
        val progressX = (size.width * progress.coerceIn(0f, 1f)).coerceIn(0f, size.width)
        val step = size.width / barCount
        val barWidth = (step * 0.28f).coerceIn(1.dp.toPx(), 2.2.dp.toPx())
        val maxBarHeight = size.height * 0.78f

        // The thin baseline doubles as the seek-progress track; the bars remain live and beat-reactive.
        drawLine(
            color = Color.White.copy(alpha = 0.30f),
            start = Offset(0f, baselineY),
            end = Offset(size.width, baselineY),
            strokeWidth = 1.dp.toPx(),
        )
        if (progressX > 0f) {
            drawLine(
                color = Color.White.copy(alpha = 0.72f),
                start = Offset(0f, baselineY),
                end = Offset(progressX, baselineY),
                strokeWidth = 1.dp.toPx(),
            )
        }

        repeat(barCount) { index ->
            val amplitude = spectrumBarAmplitude(spectrum, index, barCount)
            val barHeight = (maxBarHeight * amplitude).coerceAtLeast(2.dp.toPx())
            val x = index * step + step / 2f
            drawLine(
                color = Color.White.copy(alpha = if (isPlaying) 0.90f else 0.55f),
                start = Offset(x, baselineY),
                end = Offset(x, baselineY - barHeight),
                strokeWidth = barWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun StandbyTrackHeader(currentSong: PlayerViewModel.SongUiModel?) {
    val artistText =
        currentSong?.artists
            ?.joinToString(", ") { it.name }
            ?.takeIf { it.isNotBlank() }
    val headerText =
        if (artistText != null) {
            "${currentSong?.title ?: stringResource(Res.string.unknown)} - $artistText"
        } else {
            currentSong?.title ?: stringResource(Res.string.unknown)
        }
    Text(
        text = headerText,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun StandbySyncedLyricsList(
    viewModel: PlayerViewModel,
    lyrics: List<LyricsEntry>,
    livePositionMs: Long,
    timingOffsetMs: Int,
    accentColor: Color,
    highlightPill: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (lyrics.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
            Text(
                text = stringResource(Res.string.no_lyrics_for_this_track),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.55f),
            )
        }
        return
    }

    val effectivePositionMs = (livePositionMs + timingOffsetMs).coerceAtLeast(0L)
    val currentLineIndex =
        remember(lyrics, effectivePositionMs) {
            LyricsUtils.findCurrentLineIndex(lyrics, effectivePositionMs)
        }

    val listState = rememberLazyListState()
    LaunchedEffect(currentLineIndex) {
        if (currentLineIndex >= 0) {
            listState.animateScrollToItem((currentLineIndex - 1).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemsIndexed(lyrics) { index, entry ->
            val isActive = index == currentLineIndex
            val scale by animateFloatAsState(
                targetValue = if (isActive) 1.04f else 1f,
                animationSpec = tween(200),
                label = "lyricScale",
            )

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.seekToPosition(entry.time) }
                        .then(
                            if (highlightPill && isActive) {
                                Modifier.background(accentColor.copy(alpha = 0.38f))
                            } else {
                                Modifier
                            },
                        ).padding(horizontal = if (highlightPill) 10.dp else 4.dp, vertical = 4.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        },
            ) {
                Text(
                    text = entry.text,
                    style = if (isActive) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = Color.White.copy(alpha = if (isActive) 1f else 0.5f),
                )
            }
        }
    }
}

@Composable
private fun StandbyBottomMiniBar(
    currentSong: PlayerViewModel.SongUiModel?,
    isPlaying: Boolean,
    isLiked: Boolean,
    canControlPlayback: Boolean,
    onSkipPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleLike: () -> Unit,
) {
    val systemBarsPadding = WindowInsets.systemBars.asPaddingValues()
    val bottomPadding = systemBarsPadding.calculateBottomPadding()
    val startPad = systemBarsPadding.calculateStartPadding(LayoutDirection.Ltr)
    val endPad = systemBarsPadding.calculateEndPadding(LayoutDirection.Ltr)

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = bottomPadding + 14.dp, start = startPad + 24.dp, end = endPad + 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (currentSong?.displayThumbnail != null) {
                AsyncImage(
                    url = currentSong.displayThumbnail,
                    contentDescription = stringResource(Res.string.album_art),
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = currentSong?.title ?: stringResource(Res.string.unknown),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val artistLine = currentSong?.artists?.joinToString(", ") { it.name }.orEmpty()
                if (artistLine.isNotBlank()) {
                    Text(
                        text = artistLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        StandbyTransportRow(
            isPlaying = isPlaying,
            isLiked = isLiked,
            canControlPlayback = canControlPlayback,
            onSkipPrevious = onSkipPrevious,
            onTogglePlay = onTogglePlay,
            onSkipNext = onSkipNext,
            onToggleLike = onToggleLike,
        )
    }
}

@Composable
private fun StandbyTransportRow(
    isPlaying: Boolean,
    isLiked: Boolean,
    canControlPlayback: Boolean,
    onSkipPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleLike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onSkipPrevious,
            enabled = canControlPlayback,
            modifier = Modifier.size(42.dp),
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                imageVector = VyroIcons.Rounded.SkipPrevious,
                contentDescription = stringResource(Res.string.previous),
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }

        Surface(
            onClick = onTogglePlay,
            enabled = canControlPlayback,
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.16f),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) VyroIcons.Rounded.Pause else VyroIcons.Rounded.PlayArrow,
                    contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        IconButton(
            onClick = onSkipNext,
            enabled = canControlPlayback,
            modifier = Modifier.size(42.dp),
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                imageVector = VyroIcons.Rounded.SkipNext,
                contentDescription = stringResource(Res.string.next),
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }

        IconButton(
            onClick = onToggleLike,
            modifier = Modifier.size(42.dp),
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                imageVector = if (isLiked) VyroIcons.Rounded.Favorite else VyroIcons.Rounded.FavoriteBorder,
                contentDescription = stringResource(Res.string.action_like),
                tint = if (isLiked) Color(0xFFFF5A8A) else Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
