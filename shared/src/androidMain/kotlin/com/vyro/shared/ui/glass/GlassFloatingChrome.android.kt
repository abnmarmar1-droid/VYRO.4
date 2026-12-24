package com.vyro.shared.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.vyro.shared.ui.glass.backdrop.catalog.utils.DampedDragAnimation
import com.vyro.shared.ui.glass.backdrop.catalog.utils.InteractiveHighlight
import com.vyro.shared.ui.glass.backdrop.drawBackdrop
import com.vyro.shared.ui.glass.backdrop.effects.blur
import com.vyro.shared.ui.glass.backdrop.effects.lens
import com.vyro.shared.ui.glass.backdrop.effects.vibrancy
import com.vyro.shared.ui.glass.backdrop.highlight.Highlight
import com.vyro.shared.ui.glass.backdrop.isRenderEffectSupported
import com.vyro.shared.ui.glass.backdrop.isRuntimeShaderSupported
import com.vyro.shared.ui.glass.backdrop.shadow.InnerShadow
import com.vyro.shared.ui.glass.backdrop.shadow.Shadow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.tanh

internal fun elasticStretchLayerBlock(
    interactiveHighlight: InteractiveHighlight,
    magnitude: Float = 1f,
): GraphicsLayerScope.() -> Unit = {
    val width = size.width.coerceAtLeast(1f)
    val height = size.height.coerceAtLeast(1f)
    val minDim = size.minDimension.coerceAtLeast(1f)
    val maxDim = size.maxDimension.coerceAtLeast(1f)

    val progress = interactiveHighlight.pressProgress
    val scale = lerp(1f, 1f + magnitude * 3.5f.dp.toPx() / height, progress)

    val initialDerivative = 0.045f
    val offset = interactiveHighlight.offset
    translationX = magnitude * minDim * tanh(initialDerivative * offset.x / minDim)
    translationY = magnitude * minDim * tanh(initialDerivative * offset.y / minDim)

    val maxDragScale = magnitude * 3.5f.dp.toPx() / height
    val offsetAngle = atan2(offset.y, offset.x)
    scaleX = (
        scale +
            maxDragScale * abs(cos(offsetAngle) * offset.x / maxDim) *
            (width / height).fastCoerceIn(0f, 1f)
        ).fastCoerceIn(0.92f, 1.08f)
    scaleY = (
        scale +
            maxDragScale * abs(sin(offsetAngle) * offset.y / maxDim) *
            (height / width).fastCoerceIn(0f, 1f)
        ).fastCoerceIn(0.92f, 1.08f)
}

@Composable
actual fun Modifier.glassElasticHighlight(
    enabled: Boolean,
    magnitude: Float,
    shape: Shape,
): Modifier {
    if (!enabled) return this
    val scope = rememberCoroutineScope()
    val highlight = remember(scope) { InteractiveHighlight(animationScope = scope) }
    DisposableEffect(highlight) {
        onDispose { highlight.reset() }
    }
    return this
        .graphicsLayer(elasticStretchLayerBlock(highlight, magnitude = magnitude))
        .clip(shape)
        .then(highlight.gestureModifier)
        .then(highlight.modifier)
}

@Composable
actual fun GlassFloatingTabsContainer(
    tabsCount: Int,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    source: GlassSource?,
    isDark: Boolean,
    accentColor: Color,
    modifier: Modifier,
    height: Dp,
    content: @Composable RowScope.() -> Unit,
) {
    val safeCount = tabsCount.coerceAtLeast(1)
    val safeIndex = selectedIndex.coerceIn(0, safeCount - 1)
    val onSelected by rememberUpdatedState(onTabSelected)
    val currentSelectedIndex by rememberUpdatedState(safeIndex)
    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val animationScope = rememberCoroutineScope()
    val widthPx = remember { mutableFloatStateOf(0f) }

    val tabWidth: () -> Float = remember(density, safeCount) {
        { with(density) { ((widthPx.floatValue - 8.dp.toPx()).coerceAtLeast(0f)) / safeCount } }
    }

    val offsetAnimation = remember { Animatable(0f) }
    val panelOffset by remember(density) {
        derivedStateOf {
            val width = widthPx.floatValue
            val fraction = if (width > 0f) (offsetAnimation.value / width).fastCoerceIn(-1f, 1f) else 0f
            with(density) { 4.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction)) }
        }
    }

    val dampedDragAnimation = remember(animationScope, safeCount) {
        DampedDragAnimation(
            animationScope = animationScope,
            initialValue = currentSelectedIndex.toFloat(),
            valueRange = 0f..(safeCount - 1).toFloat(),
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            // CONVX-matched puck expansion with hardened guaranteed deflate.
            pressedScale = 1.24f,
            onDragStarted = {},
            onDragStopped = {
                val targetIndex = value.fastRoundToInt().fastCoerceIn(0, safeCount - 1)
                animateToValue(targetIndex.toFloat(), animatePress = false)
                animationScope.launch {
                    offsetAnimation.animateTo(0f, spring(1f, 340f, 0.5f))
                }
                if (targetIndex != currentSelectedIndex) {
                    onSelected(targetIndex)
                }
            },
            onDrag = { _, dragAmount ->
                val tw = tabWidth().coerceAtLeast(1f)
                val delta = dragAmount.x / tw * if (isLtr) 1f else -1f
                updateValue((value + delta).fastCoerceIn(0f, (safeCount - 1).toFloat()))
                animationScope.launch {
                    offsetAnimation.snapTo((offsetAnimation.value + dragAmount.x).fastCoerceIn(-tw, tw))
                }
            },
        )
    }

    val interactiveHighlight = remember(animationScope) {
        InteractiveHighlight(
            animationScope = animationScope,
            position = { size, _ ->
                val tw = tabWidth()
                Offset(
                    x =
                        if (isLtr) (dampedDragAnimation.value + 0.5f) * tw + panelOffset
                        else size.width - (dampedDragAnimation.value + 0.5f) * tw + panelOffset,
                    y = size.height / 2f,
                )
            },
        )
    }

    DisposableEffect(dampedDragAnimation, interactiveHighlight) {
        onDispose {
            dampedDragAnimation.reset()
            interactiveHighlight.reset()
        }
    }

    LaunchedEffect(dampedDragAnimation, safeCount) {
        snapshotFlow { currentSelectedIndex }
            .collectLatest { index ->
                val target = index.toFloat().fastCoerceIn(0f, (safeCount - 1).toFloat())
                if (!dampedDragAnimation.isDragging) {
                    if (abs(dampedDragAnimation.targetValue - target) > 0.001f ||
                        abs(dampedDragAnimation.value - target) > 0.001f
                    ) {
                        dampedDragAnimation.animateToValue(target, animatePress = false)
                    }
                }
            }
    }

    val innerHeight = (height - 8.dp).coerceAtLeast(40.dp)
    val useLiveGlass = source is AndroidGlassSource && isRenderEffectSupported()
    val puckBaseFill = GlassTokens.puckFillColor(isDark)
    val touchSlop = LocalViewConfiguration.current.touchSlop

    // Horizontal-only drag scrubbing: lets taps, long-presses, and TV focus reach tab items untouched.
    val barScrubModifier =
        Modifier.pointerInput(dampedDragAnimation, safeCount, isLtr, touchSlop) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val pid = down.id
                var totalX = 0f
                var totalY = 0f
                var dragging = false
                try {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pid } ?: break
                        if (!change.pressed) break
                        val dx = change.position.x - change.previousPosition.x
                        val dy = change.position.y - change.previousPosition.y
                        totalX += dx
                        totalY += dy
                        if (!dragging && abs(totalX) > touchSlop && abs(totalX) > abs(totalY) * 1.15f) {
                            dragging = true
                            dampedDragAnimation.press()
                        }
                        if (dragging) {
                            val tw = tabWidth().coerceAtLeast(1f)
                            val delta = dx / tw * if (isLtr) 1f else -1f
                            dampedDragAnimation.updateValue((dampedDragAnimation.value + delta).fastCoerceIn(0f, (safeCount - 1).toFloat()))
                            animationScope.launch {
                                offsetAnimation.snapTo((offsetAnimation.value + dx).fastCoerceIn(-tw, tw))
                            }
                            change.consume()
                        }
                    }
                } finally {
                    if (dragging) {
                        val targetIndex = dampedDragAnimation.value.fastRoundToInt().fastCoerceIn(0, safeCount - 1)
                        dampedDragAnimation.animateToValue(targetIndex.toFloat(), animatePress = false)
                        dampedDragAnimation.release()
                        animationScope.launch {
                            offsetAnimation.animateTo(0f, spring(1f, 340f, 0.5f))
                        }
                        if (targetIndex != currentSelectedIndex) {
                            onSelected(targetIndex)
                        }
                    }
                }
            }
        }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx.floatValue = it.width.toFloat() }
                .then(barScrubModifier),
        contentAlignment = Alignment.CenterStart,
    ) {
        // Outer floating liquid-glass capsule shell (CONVX Q16 material + rim + shadow).
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(height)
                    .graphicsLayer {
                        translationX = panelOffset
                        val progress = dampedDragAnimation.pressProgress
                        val maxW = size.width.coerceAtLeast(1f)
                        val grow = lerp(1f, 1f + 10.dp.toPx() / maxW, progress)
                        scaleX = grow
                        scaleY = lerp(1f, 1.03f, progress)
                    }.liquidGlassSurface(
                        source = source,
                        shape = GlassCapsuleShape,
                        isDark = isDark,
                        blurRadiusDp = GlassTokens.NavBlurDp,
                        lensHeightDp = GlassTokens.NavLensHeightDp,
                        lensAmountDp = GlassTokens.NavLensAmountDp,
                        outerShadow = true,
                    ).clip(GlassCapsuleShape)
                    .then(interactiveHighlight.modifier),
        )

        // Sliding / draggable glass selection puck beneath the active tab.
        val puckModifier =
            Modifier
                .padding(horizontal = 4.dp)
                .graphicsLayer {
                    val tw = tabWidth()
                    translationX =
                        if (isLtr) dampedDragAnimation.value * tw + panelOffset
                        else -dampedDragAnimation.value * tw + panelOffset
                }.then(interactiveHighlight.gestureModifier)
                .height(innerHeight)
                .fillMaxWidth(1f / safeCount)

        if (useLiveGlass) {
            Box(
                modifier =
                    puckModifier.drawBackdrop(
                        backdrop = source.backdrop,
                        shape = { GlassCapsuleShape },
                        effects = {
                            val progress = dampedDragAnimation.pressProgress
                            vibrancy()
                            blur(6.dp.toPx() * (1f - progress))
                            if (isRuntimeShaderSupported() && progress > 0f) {
                                lens(
                                    10.dp.toPx() * progress,
                                    14.dp.toPx() * progress,
                                    chromaticAberration = true,
                                )
                            }
                        },
                        highlight = {
                            val progress = dampedDragAnimation.pressProgress
                            Highlight.Default.copy(alpha = (0.35f + 0.65f * progress).fastCoerceIn(0f, 1f))
                        },
                        shadow = {
                            val progress = dampedDragAnimation.pressProgress
                            Shadow(radius = 8.dp, alpha = progress * 0.65f)
                        },
                        innerShadow = {
                            val progress = dampedDragAnimation.pressProgress
                            InnerShadow(radius = 6.dp * progress, alpha = progress * 0.7f)
                        },
                        layerBlock = {
                            val velocity = (dampedDragAnimation.velocity / 12f).fastCoerceIn(-0.4f, 0.4f)
                            scaleX = (dampedDragAnimation.scaleX / (1f - (velocity * 0.65f).fastCoerceIn(-0.18f, 0.18f)))
                                .fastCoerceIn(0.9f, 1.32f)
                            scaleY = (dampedDragAnimation.scaleY * (1f - (velocity * 0.25f).fastCoerceIn(-0.15f, 0.15f)))
                                .fastCoerceIn(0.9f, 1.32f)
                        },
                        onDrawSurface = {
                            val progress = dampedDragAnimation.pressProgress
                            drawRect(puckBaseFill, alpha = 1f - progress * 0.75f)
                            drawRect(accentColor.copy(alpha = if (isDark) 0.12f else 0.10f), alpha = 1f - progress * 0.5f)
                        },
                    ),
            )
        } else {
            Box(
                modifier =
                    puckModifier
                        .graphicsLayer {
                            val velocity = (dampedDragAnimation.velocity / 12f).fastCoerceIn(-0.4f, 0.4f)
                            scaleX = (dampedDragAnimation.scaleX / (1f - (velocity * 0.65f).fastCoerceIn(-0.18f, 0.18f)))
                                .fastCoerceIn(0.9f, 1.32f)
                            scaleY = (dampedDragAnimation.scaleY * (1f - (velocity * 0.25f).fastCoerceIn(-0.15f, 0.15f)))
                                .fastCoerceIn(0.9f, 1.32f)
                        }.frostedGlassFill(
                            shape = GlassCapsuleShape,
                            fillColor = puckBaseFill,
                            isDark = isDark,
                            withDarkRim = false,
                            rimStrength = if (isDark) 0.36f else 0.58f,
                        ).background(accentColor.copy(alpha = if (isDark) 0.10f else 0.08f), GlassCapsuleShape),
            )
        }

        // Foreground tab row (icons + labels).
        Row(
            modifier =
                Modifier
                    .graphicsLayer { translationX = panelOffset }
                    .height(height)
                    .fillMaxWidth()
                    .padding(GlassTokens.NavBarInnerPadding),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
