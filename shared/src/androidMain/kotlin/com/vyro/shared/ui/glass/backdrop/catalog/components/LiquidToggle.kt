/*
 * Vendored from Kyant0/AndroidLiquidGlass (kmp branch)
 * https://github.com/Kyant0/AndroidLiquidGlass — Copyright 2025 Kyant0, Apache License 2.0
 * app/src/commonMain/kotlin/com/kyant/backdrop/catalog/components/LiquidToggle.kt
 *
 * Hardened for VYRO:
 * - Eliminated the snapshotFlow(fraction) -> updateValue() race that cancelled
 *   animateToValue() mid-flight and left the thumb permanently enlarged at 1.5x scale.
 * - Direct drag updates during pointer gestures; smooth spring settle on release & row taps.
 * - Guaranteed animation reset on disposal and safe scale clamping to prevent distortion.
 */
package com.vyro.shared.ui.glass.backdrop.catalog.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.lerp
import com.vyro.shared.ui.glass.backdrop.Backdrop
import com.vyro.shared.ui.glass.backdrop.backdrops.layerBackdrop
import com.vyro.shared.ui.glass.backdrop.backdrops.rememberBackdrop
import com.vyro.shared.ui.glass.backdrop.backdrops.rememberCombinedBackdrop
import com.vyro.shared.ui.glass.backdrop.backdrops.rememberLayerBackdrop
import com.vyro.shared.ui.glass.backdrop.catalog.utils.DampedDragAnimation
import com.vyro.shared.ui.glass.backdrop.drawBackdrop
import com.vyro.shared.ui.glass.backdrop.effects.blur
import com.vyro.shared.ui.glass.backdrop.effects.lens
import com.vyro.shared.ui.glass.backdrop.highlight.Highlight
import com.vyro.shared.ui.glass.backdrop.shadow.InnerShadow
import com.vyro.shared.ui.glass.backdrop.shadow.Shadow
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs

@Composable
fun LiquidToggle(
    selected: () -> Boolean,
    onSelect: (Boolean) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val isLightTheme = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val accentColor =
        if (isLightTheme) Color(0xFF34C759)
        else Color(0xFF30D158)
    val trackColor =
        if (isLightTheme) Color(0xFF787878).copy(0.22f)
        else Color(0xFF787880).copy(0.38f)

    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val dragWidth = with(density) { 20f.dp.toPx() }
    val animationScope = rememberCoroutineScope()
    val currentSelected by rememberUpdatedState(selected)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentIsLtr by rememberUpdatedState(isLtr)
    val currentDragWidth by rememberUpdatedState(dragWidth)
    val currentEnabled by rememberUpdatedState(enabled)

    var didDrag by remember { mutableStateOf(false) }
    var fraction by remember { mutableFloatStateOf(if (selected()) 1f else 0f) }

    val dampedDragAnimation = remember(animationScope) {
        DampedDragAnimation(
            animationScope = animationScope,
            initialValue = if (currentSelected()) 1f else 0f,
            valueRange = 0f..1f,
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            // Tasteful liquid glass expansion while pressed; always springs back to 1f.
            pressedScale = 1.28f,
            onDragStarted = {
                didDrag = false
                fraction = value.fastCoerceIn(0f, 1f)
            },
            onDragStopped = {
                if (!currentEnabled) {
                    didDrag = false
                    deflate()
                    return@DampedDragAnimation
                }
                val newSelected = if (didDrag) {
                    value >= 0.5f
                } else {
                    !currentSelected()
                }
                val target = if (newSelected) 1f else 0f
                didDrag = false
                fraction = target
                animateToValue(target, animatePress = false)
                currentOnSelect(newSelected)
            },
            onDrag = { _, dragAmount ->
                if (!currentEnabled) return@DampedDragAnimation
                if (!didDrag && abs(dragAmount.x) > 0.5f) {
                    didDrag = true
                }
                val delta = dragAmount.x / currentDragWidth.coerceAtLeast(1f)
                val next = if (currentIsLtr) (fraction + delta).fastCoerceIn(0f, 1f)
                else (fraction - delta).fastCoerceIn(0f, 1f)
                fraction = next
                // Snap directly on the drag path only — never fights animateToValue().
                updateValue(next)
            }
        )
    }

    // Guarantee clean reset if the toggle leaves composition during a press/drag.
    DisposableEffect(dampedDragAnimation) {
        onDispose { dampedDragAnimation.reset() }
    }

    // React cleanly to external state changes (e.g. tapping the owning Settings row).
    // Uses animatePress = false so row taps slide smoothly without leaving the thumb enlarged
    // or flashing transparent; pointer drags/presses on the thumb still get the full lens bloom.
    LaunchedEffect(dampedDragAnimation) {
        snapshotFlow { currentSelected() }
            .collectLatest { isSelected ->
                val target = if (isSelected) 1f else 0f
                if (!dampedDragAnimation.isDragging) {
                    fraction = target
                    if (abs(dampedDragAnimation.targetValue - target) > 0.001f ||
                        abs(dampedDragAnimation.value - target) > 0.001f
                    ) {
                        dampedDragAnimation.animateToValue(target, animatePress = false)
                    } else if (dampedDragAnimation.pressProgress > 0f ||
                        abs(dampedDragAnimation.scaleX - 1f) > 0.001f ||
                        abs(dampedDragAnimation.scaleY - 1f) > 0.001f
                    ) {
                        dampedDragAnimation.deflate()
                    }
                }
            }
    }

    val trackBackdrop = rememberLayerBackdrop()

    Box(
        modifier = modifier.size(64f.dp, 28f.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .layerBackdrop(trackBackdrop)
                .clip(RoundedCornerShape(percent = 50))
                .drawBehind {
                    val value = dampedDragAnimation.value.fastCoerceIn(0f, 1f)
                    drawRect(lerp(trackColor, accentColor, value))
                }
                .size(64f.dp, 28f.dp)
        )

        Box(
            Modifier
                .graphicsLayer {
                    val value = dampedDragAnimation.value.fastCoerceIn(0f, 1f)
                    val padding = 2f.dp.toPx()
                    translationX =
                        if (isLtr) lerp(padding, padding + dragWidth, value)
                        else lerp(-padding, -(padding + dragWidth), value)
                }
                .semantics {
                    role = Role.Switch
                }
                .then(if (enabled) dampedDragAnimation.modifier else Modifier)
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(
                        backdrop,
                        rememberBackdrop(trackBackdrop) { drawBackdrop ->
                            val progress = dampedDragAnimation.pressProgress
                            val scaleX = lerp(2f / 3f, 0.78f, progress)
                            val scaleY = lerp(0f, 0.78f, progress)
                            scale(scaleX, scaleY) {
                                drawBackdrop()
                            }
                        }
                    ),
                    shape = { RoundedCornerShape(percent = 50) },
                    effects = {
                        val progress = dampedDragAnimation.pressProgress
                        blur(8f.dp.toPx() * (1f - progress))
                        lens(
                            5f.dp.toPx() * progress,
                            10f.dp.toPx() * progress,
                            chromaticAberration = true
                        )
                    },
                    highlight = {
                        val progress = dampedDragAnimation.pressProgress
                        Highlight.Ambient.copy(
                            width = Highlight.Ambient.width / 1.5f,
                            blurRadius = Highlight.Ambient.blurRadius / 1.5f,
                            alpha = progress
                        )
                    },
                    shadow = {
                        Shadow(
                            radius = 4f.dp,
                            color = Color.Black.copy(alpha = 0.08f)
                        )
                    },
                    innerShadow = {
                        val progress = dampedDragAnimation.pressProgress
                        InnerShadow(
                            radius = 4f.dp * progress,
                            alpha = progress
                        )
                    },
                    layerBlock = {
                        val velocity = (dampedDragAnimation.velocity / 50f).fastCoerceIn(-0.4f, 0.4f)
                        scaleX = (dampedDragAnimation.scaleX / (1f - (velocity * 0.65f).fastCoerceIn(-0.18f, 0.18f)))
                            .fastCoerceIn(0.85f, 1.38f)
                        scaleY = (dampedDragAnimation.scaleY * (1f - (velocity * 0.25f).fastCoerceIn(-0.15f, 0.15f)))
                            .fastCoerceIn(0.85f, 1.38f)
                    },
                    onDrawSurface = {
                        val progress = dampedDragAnimation.pressProgress
                        drawRect(Color.White.copy(alpha = (1f - progress * 0.85f).fastCoerceIn(0.15f, 1f)))
                    }
                )
                .size(40f.dp, 24f.dp)
        )
    }
}
