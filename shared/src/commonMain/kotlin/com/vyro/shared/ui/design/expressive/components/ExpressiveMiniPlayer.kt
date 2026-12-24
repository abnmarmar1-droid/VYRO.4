/**
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Expressive design: ported from Expressive's MiniPlayerContentInternal.
 */

package com.vyro.shared.ui.design.expressive.components

import com.vyro.shared.ui.components.isNeutralContainer
import com.vyro.shared.ui.components.navGlass
import com.vyro.shared.ui.glass.GlassCapsuleShape
import com.vyro.shared.ui.glass.GlassTokens
import com.vyro.shared.ui.glass.LocalPageGlass
import com.vyro.shared.ui.glass.frostedGlassFill
import com.vyro.shared.ui.glass.glassElasticHighlight
import com.vyro.shared.ui.glass.glassPressScale
import com.vyro.shared.ui.glass.liquidGlassSurface
import com.vyro.shared.ui.glass.marqueeEdgeFade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vyro.shared.generated.resources.Res
import com.vyro.shared.generated.resources.add_to_favorites
import com.vyro.shared.generated.resources.add_to_playlist
import com.vyro.shared.generated.resources.loading
import com.vyro.shared.generated.resources.mini_player_subscribe_artist
import com.vyro.shared.generated.resources.mini_player_unsubscribe_artist
import com.vyro.shared.generated.resources.next
import com.vyro.shared.generated.resources.pause
import com.vyro.shared.generated.resources.play
import com.vyro.shared.generated.resources.previous
import com.vyro.shared.generated.resources.remove_from_favorites
import com.vyro.shared.model.SongItem
import com.vyro.shared.model.previewThumbnailUrl
import com.vyro.shared.settings.ExpressiveMiniPlayerButton
import com.vyro.shared.settings.Settings
import com.vyro.shared.settings.displayName
import com.vyro.shared.settings.expressiveMiniPlayerButtons
import com.vyro.shared.ui.components.PlayerSheetSurface
import com.vyro.shared.ui.components.WavyCircularProgressIndicator
import com.vyro.shared.ui.components.currentSongArtworkShape
import com.vyro.shared.ui.components.images.AsyncImage
import com.vyro.shared.ui.components.rememberArtworkShapeRotation
import com.vyro.shared.ui.components.rememberTrackMarquee
import com.vyro.shared.ui.haptics.HapticEvent
import com.vyro.shared.ui.haptics.rememberVyroHaptics
import com.vyro.shared.ui.icons.VyroIcons
import com.vyro.shared.ui.theme.rememberReducedMotion
import com.vyro.shared.ui.tv.tvFocusHighlight
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

val ExpressiveMiniPlayerHeight = 64.dp
private val ExpressiveMiniPlayerCornerRadius = 32.dp
private val ExpressiveMiniPlayerRingedArtworkSize = 38.dp
private val ExpressiveMiniPlayerProgressRingSize = 54.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveMiniPlayer(
    song: SongItem,
    isPlaying: Boolean,
    isLoading: Boolean,
    active: Boolean,
    onTogglePlay: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onExpand: () -> Unit,
    canSkipNext: Boolean,
    canSkipPrevious: Boolean,
    playbackEnabled: Boolean,
    swipeThresholdPx: Float,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    swipeEnabled: Boolean = true,
    progress: () -> Float,
    progressAvailable: Boolean,
    isLiked: Boolean,
    isArtistSubscribed: Boolean,
    onLike: (() -> Unit)?,
    onSubscribeToggle: (() -> Unit)?,
    onAddToPlaylist: (() -> Unit)?,
    onDpadExpand: () -> Unit = onExpand,
    playbackActionLabel: String? = null,
    playbackActionIcon: ImageVector? = null,
    isCompact: Boolean = false,
) {
    val settings = Settings.shared
    val buttons = settings.expressiveMiniPlayerButtons
    val haptics = rememberVyroHaptics()
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() <= 0.5f
    val glass = LocalPageGlass.current
    val compactProgress by animateFloatAsState(
        targetValue = if (isCompact) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "expressiveMiniCompact",
    )
    val animatedHeight by animateDpAsState(
        targetValue = if (isCompact) GlassTokens.MiniPlayerCompactHeight else ExpressiveMiniPlayerHeight,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "expressiveMiniHeight",
    )
    val containerColor =
        if (isDark) scheme.surfaceContainerHigh.copy(alpha = 0.42f)
        else scheme.surfaceContainerLowest.copy(alpha = 0.62f)
    val onContainer = scheme.onSurface
    val artworkShape = if (settings.expressiveMiniPlayerCookieArtwork) currentSongArtworkShape() else androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
    val marquee = rememberTrackMarquee(song.id, active, 3_000L)
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val artworkMotionScale = scope.coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val artworkMotionEnabled =
        settings.expressiveMiniPlayerCookieArtwork && settings.expressiveMiniPlayerShapeMotion &&
            artworkMotionScale > 0f && !rememberReducedMotion()
    val artworkShapeRotation by rememberArtworkShapeRotation(
        spinning = active && isPlaying,
        motionEnabled = artworkMotionEnabled,
    )
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    val playLabel = playbackActionLabel ?: stringResource(if (isPlaying) Res.string.pause else Res.string.play)
    var isFocused by remember { mutableStateOf(false) }

    val animatedCorner = (animatedHeight / 2).coerceAtLeast(24.dp)
    PlayerSheetSurface(
        modifier =
            modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
                .onPreviewKeyEvent { event ->
                    if (isFocused && event.type == KeyEventType.KeyUp && (event.key == Key.Enter || event.key == Key.DirectionCenter)) {
                        onDpadExpand()
                        true
                    } else {
                        false
                    }
                }.height(animatedHeight)
                .graphicsLayer {
                    translationX = dragOffsetX
                    alpha = if (isVisible) 1f else 0f
                }.then(
                    if (swipeEnabled) {
                        Modifier.pointerInput(canSkipNext, canSkipPrevious, layoutDirection, swipeThresholdPx) {
                            detectHorizontalDragGestures(
                                onDragStart = { dragOffsetX = 0f },
                                onDragEnd = {
                                    val logical = if (layoutDirection == LayoutDirection.Rtl) -dragOffsetX else dragOffsetX
                                    if (logical < -swipeThresholdPx && canSkipNext) {
                                        onSkipNext()
                                    } else if (logical > swipeThresholdPx && canSkipPrevious) {
                                        onSkipPrevious()
                                    }
                                    val from = dragOffsetX
                                    scope.launch {
                                        Animatable(from).animateTo(
                                            targetValue = 0f,
                                            animationSpec =
                                                spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessLow,
                                                ),
                                        ) { dragOffsetX = value }
                                    }
                                },
                                onDragCancel = { dragOffsetX = 0f },
                                onHorizontalDrag = { change, amount ->
                                    dragOffsetX += amount
                                    change.consume()
                                },
                            )
                        }
                    } else {
                        Modifier
                    },
                ).glassElasticHighlight(enabled = isVisible, magnitude = if (isCompact) 0.35f else 0.55f, shape = GlassCapsuleShape)
                .liquidGlassSurface(
                    source = glass,
                    shape = GlassCapsuleShape,
                    isDark = isDark,
                    tintColor = if (glass != null) Color.Unspecified else containerColor,
                    blurRadiusDp = GlassTokens.NavBlurDp,
                    lensHeightDp = GlassTokens.NavLensHeightDp,
                    lensAmountDp = GlassTokens.NavLensAmountDp,
                    outerShadow = true,
                ),
        onClick = onExpand,
        cornerRadius = animatedCorner,
        expressive = true,
        color = Color.Transparent,
        elevation = 0.dp,
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .padding(
                    start = lerpDp(10.dp, 8.dp, compactProgress),
                    end = lerpDp(12.dp, 8.dp, compactProgress),
                ),
        ) {
            val controlsMaxWidth = maxWidth * (0.52f - 0.14f * compactProgress)
            Row(
                modifier = Modifier.fillMaxWidth().height(animatedHeight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val showProgress = settings.showExpressiveMiniPlayerProgress && progressAvailable
                val baseArt = if (showProgress) ExpressiveMiniPlayerRingedArtworkSize else 44.dp
                val artworkSize = lerpDp(baseArt, 32.dp, compactProgress)
                val ringSize = lerpDp(ExpressiveMiniPlayerProgressRingSize, 42.dp, compactProgress)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(lerpDp(44.dp, 36.dp, compactProgress)),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier =
                            Modifier
                                .size(artworkSize)
                                .graphicsLayer { rotationZ = artworkShapeRotation }
                                .clip(artworkShape)
                                .then(
                                    if (settings.expressiveMiniPlayerArtworkPlayback) {
                                        Modifier
                                            .tvFocusHighlight(artworkShape, scale = 1f)
                                            .clickable(
                                                enabled = playbackEnabled,
                                                role = Role.Button,
                                                onClickLabel = playLabel,
                                                onClick = onTogglePlay,
                                            ).semantics { contentDescription = playLabel }
                                    } else {
                                        Modifier
                                    },
                                ),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { rotationZ = -artworkShapeRotation },
                        ) {
                            AsyncImage(
                                url = song.previewThumbnailUrl,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                            // Darkens the artwork only behind the white loading indicator.
                            if (showProgress && isLoading && active) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.45f)),
                                )
                            }
                            if (isLoading && active) {
                                val loadingText = stringResource(Res.string.loading)
                                LoadingIndicator(
                                    modifier = Modifier.size(24.dp).semantics { contentDescription = loadingText },
                                    color = if (showProgress) Color.White else onContainer,
                                )
                            }
                        }
                    }
                    if (showProgress) {
                        WavyCircularProgressIndicator(
                            progress = progress,
                            modifier = Modifier.requiredSize(ringSize),
                            color = onContainer,
                            trackColor = onContainer.copy(alpha = 0.25f),
                            animate = active && isPlaying && !isLoading,
                        )
                    }
                }
                Spacer(Modifier.width(lerpDp(12.dp, 8.dp, compactProgress)))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Box(Modifier.marqueeEdgeFade(10.dp)) {
                        Text(
                            text = song.title,
                            style =
                                MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.2).sp,
                                ),
                            color = onContainer,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = marquee.padding(start = 10.dp),
                        )
                    }
                    Text(
                        text = song.artists.joinToString { it.displayName },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, letterSpacing = 0.sp),
                        color = onContainer.copy(alpha = 0.72f),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = marquee.padding(start = 10.dp),
                    )
                }
                if (buttons.isNotEmpty()) {
                    val buttonSize = lerpDp(36.dp, 32.dp, compactProgress)
                    val iconSize = lerpDp(20.dp, 18.dp, compactProgress)
                    val visibleButtons =
                        if (compactProgress > 0.6f && buttons.size > 2) {
                            buttons.filter { it == ExpressiveMiniPlayerButton.PLAY_PAUSE || it == ExpressiveMiniPlayerButton.NEXT }.ifEmpty { buttons.take(1) }
                        } else {
                            buttons
                        }
                    Spacer(Modifier.width(lerpDp(8.dp, 4.dp, compactProgress)))
                    Row(
                        modifier = Modifier.widthIn(max = controlsMaxWidth).height(44.dp).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(lerpDp(6.dp, 4.dp, compactProgress)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        visibleButtons.forEach { button ->
                            when (button) {
                                ExpressiveMiniPlayerButton.PREVIOUS -> {
                                    ExpressiveMiniButton(
                                        icon = VyroIcons.Rounded.SkipPrevious,
                                        description = stringResource(Res.string.previous),
                                        background = GlassTokens.buttonFillColor(isDark),
                                        tint = onContainer,
                                        enabled = canSkipPrevious,
                                        onClick = onSkipPrevious,
                                        size = buttonSize,
                                        iconSize = iconSize,
                                    )
                                }

                                ExpressiveMiniPlayerButton.PLAY_PAUSE -> {
                                    ExpressiveMiniButton(
                                        icon =
                                            playbackActionIcon
                                                ?: if (isPlaying) VyroIcons.Rounded.Pause else VyroIcons.Rounded.PlayArrow,
                                        description = playLabel,
                                        background = scheme.primary.copy(alpha = 0.88f),
                                        tint = scheme.onPrimary,
                                        enabled = playbackEnabled,
                                        onClick = onTogglePlay,
                                        size = buttonSize,
                                        iconSize = iconSize,
                                    )
                                }

                                ExpressiveMiniPlayerButton.NEXT -> {
                                    ExpressiveMiniButton(
                                        icon = VyroIcons.Rounded.SkipNext,
                                        description = stringResource(Res.string.next),
                                        background = GlassTokens.buttonFillColor(isDark),
                                        tint = onContainer,
                                        enabled = canSkipNext,
                                        onClick = onSkipNext,
                                        size = buttonSize,
                                        iconSize = iconSize,
                                    )
                                }

                                ExpressiveMiniPlayerButton.PLAYLIST -> {
                                    ExpressiveMiniButton(
                                        icon = VyroIcons.AutoMirrored.Outlined.PlaylistAdd,
                                        description = stringResource(Res.string.add_to_playlist),
                                        background = GlassTokens.buttonFillColor(isDark),
                                        tint = onContainer,
                                        enabled = onAddToPlaylist != null,
                                        onClick = {
                                            haptics.perform(HapticEvent.PRESS)
                                            onAddToPlaylist?.invoke()
                                        },
                                        size = buttonSize,
                                        iconSize = iconSize,
                                    )
                                }

                                ExpressiveMiniPlayerButton.SUBSCRIBE -> {
                                    ExpressiveMiniButton(
                                        icon =
                                            if (isArtistSubscribed) {
                                                VyroIcons.Filled.PersonRemove
                                            } else {
                                                VyroIcons.Filled.PersonAdd
                                            },
                                        description =
                                            stringResource(
                                                if (isArtistSubscribed) {
                                                    Res.string.mini_player_unsubscribe_artist
                                                } else {
                                                    Res.string.mini_player_subscribe_artist
                                                },
                                            ),
                                        background = GlassTokens.buttonFillColor(isDark),
                                        tint = if (isArtistSubscribed) scheme.primary else onContainer,
                                        enabled = onSubscribeToggle != null,
                                        onClick = {
                                            haptics.toggle(!isArtistSubscribed)
                                            onSubscribeToggle?.invoke()
                                        },
                                        size = buttonSize,
                                        iconSize = iconSize,
                                    )
                                }

                                ExpressiveMiniPlayerButton.LIKE -> {
                                    ExpressiveMiniButton(
                                        icon = if (isLiked) VyroIcons.Filled.Favorite else VyroIcons.Outlined.FavoriteBorder,
                                        description =
                                            stringResource(
                                                if (isLiked) Res.string.remove_from_favorites else Res.string.add_to_favorites,
                                            ),
                                        background = GlassTokens.buttonFillColor(isDark),
                                        tint = if (isLiked) scheme.error else onContainer,
                                        enabled = onLike != null,
                                        onClick = {
                                            haptics.toggle(!isLiked)
                                            onLike?.invoke()
                                        },
                                        size = buttonSize,
                                        iconSize = iconSize,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveMiniButton(
    icon: ImageVector,
    description: String,
    background: Color,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp = 36.dp,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    Box(
        modifier =
            Modifier
                .size(size)
                .glassPressScale(interactionSource, enabled = enabled, pressedScale = GlassTokens.IconButtonPressedScale)
                .tvFocusHighlight(CircleShape, scale = 1f)
                .then(
                    if (background.isNeutralContainer) {
                        Modifier.navGlass(CircleShape)
                    } else {
                        Modifier
                            .frostedGlassFill(
                    shape = CircleShape,
                    fillColor = background,
                    isDark = isDark,
                    withDarkRim = true,
                    rimStrength = if (isDark) 0.36f else 0.52f,
                )
                    },
                ).clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (enabled) tint else tint.copy(alpha = 0.38f),
            modifier = Modifier.size(iconSize),
        )
    }
}
