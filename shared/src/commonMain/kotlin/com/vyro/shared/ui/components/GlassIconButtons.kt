@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.vyro.shared.ui.glass.GlassTokens
import com.vyro.shared.ui.glass.glassPressScale
import com.vyro.shared.ui.glass.outerDarkRim
import com.vyro.shared.ui.glass.rimLight
import androidx.compose.material3.FilledIconButton as M3FilledIconButton
import androidx.compose.material3.FilledTonalIconButton as M3FilledTonalIconButton
import androidx.compose.material3.IconButton as M3IconButton
import androidx.compose.material3.OutlinedIconButton as M3OutlinedIconButton

/**
 * CONVX-styled glass icon buttons for VYRO:
 * - Translucent frosted glass fill adapted cleanly to both dark and light themes.
 * - Specular top-light rim + subtle dual-diagonal dark outer rim.
 * - Smooth spring press bounce driven strictly by InteractionSource (never gets stuck).
 * - Signature-compatible with Material 3 icon buttons.
 */
private val GlassButtonSize = 40.dp

private fun IconButtonColors.isPlain(): Boolean =
    containerColor == Color.Unspecified || containerColor.alpha < 0.01f

@Composable
private fun glassIconFill(): Color {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    return GlassTokens.buttonFillColor(isDark)
}

@Composable
private fun GlassPlainIconButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    colors: IconButtonColors,
    interactionSource: MutableInteractionSource?,
    shapes: IconButtonShapes?,
    shape: Shape,
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val fill = GlassTokens.buttonFillColor(isDark)
    val neutral = colors.containerColor.isNeutralContainer
    val glassColors =
        if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else colors
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val buttonModifier =
        Modifier
            .size(GlassButtonSize)
            .glassPressScale(resolvedInteraction, enabled = enabled, pressedScale = GlassTokens.IconButtonPressedScale)
            .then(if (neutral) Modifier.navGlass(shape) else Modifier)
    Box(modifier.minimumInteractiveComponentSize(), contentAlignment = Alignment.Center) {
        if (shapes != null) {
            M3IconButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled,
                colors = glassColors,
                interactionSource = resolvedInteraction,
                shapes = shapes,
                content = { GlassRimContent(shape, isDark, content) },
            )
        } else {
            M3IconButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled,
                colors = glassColors,
                interactionSource = resolvedInteraction,
                shape = shape,
                content = { GlassRimContent(shape, isDark, content) },
            )
        }
    }
}

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes,
    content: @Composable () -> Unit,
) = GlassPlainIconButton(onClick, modifier, enabled, colors, interactionSource, shapes, shapes.shape, content)

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) = GlassPlainIconButton(onClick, modifier, enabled, colors, interactionSource, null, shape, content)

@Composable
private fun tonalGlassColors(colors: IconButtonColors): IconButtonColors {
    val default = IconButtonDefaults.filledTonalIconButtonColors().containerColor
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    return if (colors.containerColor == default || colors.isPlain()) {
        colors.copy(containerColor = GlassTokens.buttonFillColor(isDark))
    } else {
        colors
    }
}

/** Draws CONVX's specular rim + subtle dark edge inside the button outline. */
@Composable
private fun GlassRimContent(
    shape: Shape,
    isDark: Boolean = MaterialTheme.colorScheme.surface.luminance() <= 0.5f,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .glassRim(shape, isDark),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** CONVX-matched glass rim modifier for buttons, rows, cards, and pills. */
fun Modifier.glassRim(
    shape: Shape,
    isDark: Boolean = true,
): Modifier =
    rimLight(
        shape = shape,
        color = Color.White,
        strength = if (isDark) 0.36f else 0.58f,
        width = GlassTokens.EdgeHighlightWidth,
    ).outerDarkRim(
        shape = shape,
        width = 1.dp,
        alpha = if (isDark) 0.24f else 0.12f,
        insideOnly = true,
    ).border(0.75.dp, GlassTokens.rimBrush(isDark), shape)

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes,
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val neutral = colors.containerColor.isNeutralContainer || colors.containerColor == IconButtonDefaults.filledTonalIconButtonColors().containerColor
    Box(
        modifier
            .defaultMinSize(GlassButtonSize, GlassButtonSize)
            .glassPressScale(resolvedInteraction, enabled = enabled, pressedScale = GlassTokens.IconButtonPressedScale),
        contentAlignment = Alignment.Center,
    ) {
        M3FilledTonalIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize().then(if (neutral) Modifier.navGlass(shapes.shape) else Modifier),
            enabled = enabled,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else tonalGlassColors(colors),
            interactionSource = resolvedInteraction,
            shapes = shapes,
            content = { GlassRimContent(shapes.shape, isDark, content) },
        )
    }
}

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val neutral = colors.containerColor.isNeutralContainer || colors.containerColor == IconButtonDefaults.filledTonalIconButtonColors().containerColor
    Box(
        modifier
            .defaultMinSize(GlassButtonSize, GlassButtonSize)
            .glassPressScale(resolvedInteraction, enabled = enabled, pressedScale = GlassTokens.IconButtonPressedScale),
        contentAlignment = Alignment.Center,
    ) {
        M3FilledTonalIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize().then(if (neutral) Modifier.navGlass(shape) else Modifier),
            enabled = enabled,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else tonalGlassColors(colors),
            interactionSource = resolvedInteraction,
            shape = shape,
            content = { GlassRimContent(shape, isDark, content) },
        )
    }
}

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes,
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val neutral = colors.containerColor.isNeutralContainer
    Box(
        modifier
            .defaultMinSize(GlassButtonSize, GlassButtonSize)
            .glassPressScale(resolvedInteraction, enabled = enabled, pressedScale = GlassTokens.IconButtonPressedScale),
        contentAlignment = Alignment.Center,
    ) {
        M3FilledIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize().then(if (neutral) Modifier.navGlass(shapes.shape) else Modifier),
            enabled = enabled,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else colors,
            interactionSource = resolvedInteraction,
            shapes = shapes,
            content = { GlassRimContent(shapes.shape, isDark, content) },
        )
    }
}

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val neutral = colors.containerColor.isNeutralContainer
    Box(
        modifier
            .defaultMinSize(GlassButtonSize, GlassButtonSize)
            .glassPressScale(resolvedInteraction, enabled = enabled, pressedScale = GlassTokens.IconButtonPressedScale),
        contentAlignment = Alignment.Center,
    ) {
        M3FilledIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize().then(if (neutral) Modifier.navGlass(shape) else Modifier),
            enabled = enabled,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else colors,
            interactionSource = resolvedInteraction,
            shape = shape,
            content = { GlassRimContent(shape, isDark, content) },
        )
    }
}

@Composable
fun OutlinedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.outlinedIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes,
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val fill = glassIconFill()
    val glassColors = if (colors.isPlain()) colors.copy(containerColor = fill) else colors
    val neutral = colors.containerColor.isNeutralContainer
    Box(
        modifier
            .defaultMinSize(GlassButtonSize, GlassButtonSize)
            .glassPressScale(resolvedInteraction, enabled = enabled, pressedScale = GlassTokens.IconButtonPressedScale),
        contentAlignment = Alignment.Center,
    ) {
        M3OutlinedIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize().then(if (neutral) Modifier.navGlass(shapes.shape) else Modifier),
            enabled = enabled,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else glassColors,
            interactionSource = resolvedInteraction,
            shapes = shapes,
            border = null,
            content = { GlassRimContent(shapes.shape, isDark, content) },
        )
    }
}

@Composable
fun OutlinedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.outlinedIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val fill = glassIconFill()
    val glassColors = if (colors.isPlain()) colors.copy(containerColor = fill) else colors
    val neutral = colors.containerColor.isNeutralContainer
    Box(
        modifier
            .defaultMinSize(GlassButtonSize, GlassButtonSize)
            .glassPressScale(resolvedInteraction, enabled = enabled, pressedScale = GlassTokens.IconButtonPressedScale),
        contentAlignment = Alignment.Center,
    ) {
        M3OutlinedIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize().then(if (neutral) Modifier.navGlass(shape) else Modifier),
            enabled = enabled,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else glassColors,
            interactionSource = resolvedInteraction,
            shape = shape,
            border = null,
            content = { GlassRimContent(shape, isDark, content) },
        )
    }
}
