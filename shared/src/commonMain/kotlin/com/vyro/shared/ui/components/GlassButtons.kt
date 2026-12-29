@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vyro.shared.ui.glass.GlassTokens
import com.vyro.shared.ui.glass.LocalPageGlass
import com.vyro.shared.ui.glass.glassChromeShadow
import com.vyro.shared.ui.glass.glassPressGlow
import com.vyro.shared.ui.glass.glassPressScale
import com.vyro.shared.ui.glass.glassShimmerRim
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.ElevatedButton as M3ElevatedButton
import androidx.compose.material3.ExtendedFloatingActionButton as M3ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconToggleButton as M3FilledIconToggleButton
import androidx.compose.material3.FilledTonalButton as M3FilledTonalButton
import androidx.compose.material3.FilledTonalIconToggleButton as M3FilledTonalIconToggleButton
import androidx.compose.material3.FloatingActionButton as M3FloatingActionButton
import androidx.compose.material3.IconToggleButton as M3IconToggleButton
import androidx.compose.material3.OutlinedButton as M3OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton as M3SmallFloatingActionButton
import androidx.compose.material3.TextButton as M3TextButton
import androidx.compose.material3.ToggleButton as M3ToggleButton

/**
 * Unified CONVX-styled glass button suite for VYRO.
 *
 * Signature-compatible replacements for Material 3 button components so every screen,
 * dialog, sheet, toolbar, and player control across VYRO shares one cohesive glass
 * visual language with smooth, cancellation-safe spring press animations.
 */

@Composable
private fun isGlassDark(): Boolean = MaterialTheme.colorScheme.surface.luminance() <= 0.5f

@Composable
private fun glassRimStroke(isDark: Boolean = isGlassDark()): BorderStroke =
    BorderStroke(1.dp, GlassTokens.rimBrush(isDark))

@Composable
private fun Modifier.glassButtonMotion(
    interactionSource: MutableInteractionSource,
    shape: Shape,
    isDark: Boolean,
    accent: Color = Color.Unspecified,
    enabled: Boolean = true,
    pressedScale: Float = GlassTokens.ButtonPressedScale,
): Modifier =
    glassPressGlow(
        interactionSource = interactionSource,
        shape = shape,
        isDark = isDark,
        accent = if (accent.isSpecified && accent.alpha > 0.05f) accent else MaterialTheme.colorScheme.primary,
        enabled = enabled,
    ).glassPressScale(interactionSource, enabled = enabled, pressedScale = pressedScale)

@Composable
private fun glassProminentColors(colors: ButtonColors): ButtonColors {
    val defaultContainer = ButtonDefaults.buttonColors().containerColor
    val isDark = isGlassDark()
    return if (colors.containerColor == defaultContainer) {
        colors.copy(
            containerColor =
                colors.containerColor.copy(
                    alpha =
                        if (isDark) GlassTokens.FallbackProminentFillOpacityDark
                        else GlassTokens.FallbackProminentFillOpacityLight,
                ),
        )
    } else if (colors.containerColor != Color.Unspecified && colors.containerColor.alpha > 0.88f) {
        colors.copy(containerColor = colors.containerColor.copy(alpha = 0.86f))
    } else {
        colors
    }
}

@Composable
private fun glassTonalColors(colors: ButtonColors): ButtonColors {
    val defaultContainer = ButtonDefaults.filledTonalButtonColors().containerColor
    val isDark = isGlassDark()
    return if (colors.containerColor == defaultContainer) {
        colors.copy(containerColor = GlassTokens.buttonFillColor(isDark))
    } else {
        colors
    }
}

@Composable
private fun glassOutlinedColors(colors: ButtonColors): ButtonColors {
    val isDark = isGlassDark()
    return if (colors.containerColor == Color.Transparent || colors.containerColor == Color.Unspecified) {
        colors.copy(containerColor = GlassTokens.subtleButtonFillColor(isDark))
    } else {
        colors
    }
}

@Composable
private fun glassTextColors(colors: ButtonColors): ButtonColors {
    val isDark = isGlassDark()
    return if (colors.containerColor == Color.Transparent || colors.containerColor == Color.Unspecified) {
        colors.copy(containerColor = GlassTokens.subtleButtonFillColor(isDark).copy(alpha = if (isDark) 0.06f else 0.04f))
    } else {
        colors
    }
}

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    M3Button(
        onClick = onClick,
        modifier = modifier.glassButtonMotion(resolvedInteraction, shape, isDark, accent = colors.containerColor, enabled = enabled),
        enabled = enabled,
        shape = shape,
        colors = glassProminentColors(colors),
        elevation = elevation,
        border = border ?: glassRimStroke(isDark),
        contentPadding = contentPadding,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ButtonShapes,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    M3Button(
        onClick = onClick,
        modifier = modifier.glassButtonMotion(resolvedInteraction, shapes.shape, isDark, accent = colors.containerColor, enabled = enabled),
        enabled = enabled,
        shapes = shapes,
        colors = glassProminentColors(colors),
        elevation = elevation,
        border = border ?: glassRimStroke(isDark),
        contentPadding = contentPadding,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.filledTonalShape,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    M3FilledTonalButton(
        onClick = onClick,
        modifier = modifier.glassButtonMotion(resolvedInteraction, shape, isDark, accent = colors.containerColor, enabled = enabled),
        enabled = enabled,
        shape = shape,
        colors = glassTonalColors(colors),
        elevation = elevation,
        border = border ?: glassRimStroke(isDark),
        contentPadding = contentPadding,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ButtonShapes,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    M3FilledTonalButton(
        onClick = onClick,
        modifier = modifier.glassButtonMotion(resolvedInteraction, shapes.shape, isDark, accent = colors.containerColor, enabled = enabled),
        enabled = enabled,
        shapes = shapes,
        colors = glassTonalColors(colors),
        elevation = elevation,
        border = border ?: glassRimStroke(isDark),
        contentPadding = contentPadding,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.outlinedShape,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    M3OutlinedButton(
        onClick = onClick,
        modifier = modifier.glassButtonMotion(resolvedInteraction, shape, isDark, accent = colors.containerColor, enabled = enabled),
        enabled = enabled,
        shape = shape,
        colors = glassOutlinedColors(colors),
        elevation = elevation,
        border = border ?: glassRimStroke(isDark),
        contentPadding = contentPadding,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ButtonShapes,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    M3OutlinedButton(
        onClick = onClick,
        modifier = modifier.glassButtonMotion(resolvedInteraction, shapes.shape, isDark, accent = colors.containerColor, enabled = enabled),
        enabled = enabled,
        shapes = shapes,
        colors = glassOutlinedColors(colors),
        elevation = elevation,
        border = border ?: glassRimStroke(isDark),
        contentPadding = contentPadding,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.textShape,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    M3TextButton(
        onClick = onClick,
        modifier = modifier.glassPressScale(resolvedInteraction, enabled = enabled),
        enabled = enabled,
        shape = shape,
        colors = glassTextColors(colors),
        elevation = elevation,
        border = border,
        contentPadding = contentPadding,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ButtonShapes,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    M3TextButton(
        onClick = onClick,
        modifier = modifier.glassPressScale(resolvedInteraction, enabled = enabled),
        enabled = enabled,
        shapes = shapes,
        colors = glassTextColors(colors),
        elevation = elevation,
        border = border,
        contentPadding = contentPadding,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun ElevatedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.elevatedShape,
    colors: ButtonColors = ButtonDefaults.elevatedButtonColors(),
    elevation: ButtonElevation? = ButtonDefaults.elevatedButtonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    M3ElevatedButton(
        onClick = onClick,
        modifier =
            modifier
                .glassChromeShadow(shape, elevation = 6.dp, alpha = 0.16f)
                .glassButtonMotion(resolvedInteraction, shape, isDark, accent = colors.containerColor, enabled = enabled),
        enabled = enabled,
        shape = shape,
        colors = glassTonalColors(colors),
        elevation = elevation,
        border = border ?: glassRimStroke(isDark),
        contentPadding = contentPadding,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = FloatingActionButtonDefaults.shape,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val isDark = isGlassDark()
    val glass = LocalPageGlass.current
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val tinted =
        if (containerColor == FloatingActionButtonDefaults.containerColor) {
            containerColor.copy(alpha = if (isDark) 0.72f else 0.80f)
        } else {
            containerColor.copy(alpha = minOf(containerColor.alpha, 0.84f))
        }
    M3FloatingActionButton(
        onClick = onClick,
        modifier =
            modifier
                .glassButtonMotion(
                    interactionSource = resolvedInteraction,
                    shape = shape,
                    isDark = isDark,
                    pressedScale = GlassTokens.IconButtonPressedScale,
                ).navGlass(shape),
        shape = shape,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        elevation = elevation,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun SmallFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = FloatingActionButtonDefaults.smallShape,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val isDark = isGlassDark()
    val glass = LocalPageGlass.current
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val tinted = containerColor.copy(alpha = minOf(containerColor.alpha, if (isDark) 0.72f else 0.80f))
    M3SmallFloatingActionButton(
        onClick = onClick,
        modifier =
            modifier
                .glassButtonMotion(
                    interactionSource = resolvedInteraction,
                    shape = shape,
                    isDark = isDark,
                    pressedScale = GlassTokens.IconButtonPressedScale,
                ).navGlass(shape),
        shape = shape,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        elevation = elevation,
        interactionSource = resolvedInteraction,
        content = content,
    )
}

@Composable
fun ExtendedFloatingActionButton(
    text: @Composable () -> Unit,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    shape: Shape = FloatingActionButtonDefaults.extendedFabShape,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
    interactionSource: MutableInteractionSource? = null,
) {
    val isDark = isGlassDark()
    val glass = LocalPageGlass.current
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val tinted = containerColor.copy(alpha = minOf(containerColor.alpha, if (isDark) 0.74f else 0.82f))
    M3ExtendedFloatingActionButton(
        text = text,
        icon = icon,
        onClick = onClick,
        modifier =
            modifier
                .glassButtonMotion(
                    interactionSource = resolvedInteraction,
                    shape = shape,
                    isDark = isDark,
                    pressedScale = GlassTokens.ButtonPressedScale,
                ).navGlass(shape),
        expanded = expanded,
        shape = shape,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        elevation = elevation,
        interactionSource = resolvedInteraction,
    )
}

@Composable
fun IconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconToggleButtonColors = IconButtonDefaults.iconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconToggleButtonShapes = IconButtonDefaults.toggleableShapes(),
    content: @Composable () -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val glassColors =
        colors.copy(
            containerColor =
                if (colors.containerColor == Color.Transparent || colors.containerColor == Color.Unspecified) {
                    GlassTokens.buttonFillColor(isDark)
                } else {
                    colors.containerColor
                },
        )
    // A checked button draws its own solid shape, so the glass is only for the unchecked state.
    val neutral = !checked && glassColors.containerColor.isNeutralContainer
    val touchSize = LocalMinimumInteractiveComponentSize.current
    val glassModifier =
        if (neutral) Modifier.keepTouchSize(touchSize).navGlass(shapes.shape) else Modifier
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides if (neutral) Dp.Unspecified else touchSize) {
        M3IconToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier =
                modifier
                    .glassButtonMotion(
                        interactionSource = resolvedInteraction,
                        shape = shapes.shape,
                        isDark = isGlassDark(),
                        enabled = enabled,
                        pressedScale = GlassTokens.IconButtonPressedScale,
                    ).then(glassModifier),
            enabled = enabled,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else glassColors,
            interactionSource = resolvedInteraction,
            shapes = shapes,
            content = content,
        )
    }
}

@Composable
fun FilledTonalIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconToggleButtonColors = IconButtonDefaults.filledTonalIconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconToggleButtonShapes = IconButtonDefaults.toggleableShapes(),
    content: @Composable () -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val defaultContainer = IconButtonDefaults.filledTonalIconToggleButtonColors().containerColor
    val glassColors =
        if (colors.containerColor == defaultContainer) {
            colors.copy(containerColor = GlassTokens.buttonFillColor(isDark))
        } else {
            colors
        }
    // A checked button draws its own solid shape, so the glass is only for the unchecked state.
    val neutral = !checked && glassColors.containerColor.isNeutralContainer
    val touchSize = LocalMinimumInteractiveComponentSize.current
    val glassModifier =
        if (neutral) Modifier.keepTouchSize(touchSize).navGlass(shapes.shape) else Modifier
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides if (neutral) Dp.Unspecified else touchSize) {
        M3FilledTonalIconToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier =
                modifier
                    .glassButtonMotion(
                        interactionSource = resolvedInteraction,
                        shape = shapes.shape,
                        isDark = isGlassDark(),
                        enabled = enabled,
                        pressedScale = GlassTokens.IconButtonPressedScale,
                    ).then(glassModifier),
            enabled = enabled,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else glassColors,
            interactionSource = resolvedInteraction,
            shapes = shapes,
            content = content,
        )
    }
}

@Composable
fun FilledIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconToggleButtonColors = IconButtonDefaults.filledIconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconToggleButtonShapes = IconButtonDefaults.toggleableShapes(),
    content: @Composable () -> Unit,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    // A checked button draws its own solid shape, so the glass is only for the unchecked state.
    val neutral = !checked && colors.containerColor.isNeutralContainer
    val touchSize = LocalMinimumInteractiveComponentSize.current
    val glassModifier =
        if (neutral) Modifier.keepTouchSize(touchSize).navGlass(shapes.shape) else Modifier
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides if (neutral) Dp.Unspecified else touchSize) {
        M3FilledIconToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier =
                modifier
                    .glassButtonMotion(
                        interactionSource = resolvedInteraction,
                        shape = shapes.shape,
                        isDark = isGlassDark(),
                        enabled = enabled,
                        pressedScale = GlassTokens.IconButtonPressedScale,
                    ).then(glassModifier),
            enabled = enabled,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else colors,
            interactionSource = resolvedInteraction,
            shapes = shapes,
            content = content,
        )
    }
}

@Composable
fun ToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ToggleButtonShapes = ToggleButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
    colors: ToggleButtonColors = ToggleButtonDefaults.colors(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = isGlassDark()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val defaultContainer = ToggleButtonDefaults.colors().containerColor
    val glassColors =
        if (colors.containerColor == defaultContainer) {
            colors.copy(containerColor = GlassTokens.buttonFillColor(isDark))
        } else {
            colors
        }
    // A checked button draws its own solid shape, so the glass is only for the unchecked state.
    val neutral = !checked && glassColors.containerColor.isNeutralContainer
    val touchSize = LocalMinimumInteractiveComponentSize.current
    val glassModifier =
        if (neutral) {
            Modifier.keepTouchSize(touchSize).navGlass(shapes.shape)
        } else {
            Modifier.glassShimmerRim(
                shape = shapes.shape,
                isDark = isDark,
                accent =
                    if (glassColors.containerColor.isSpecified && glassColors.containerColor.alpha > 0.5f) {
                        glassColors.containerColor
                    } else {
                        Color.Unspecified
                    },
                width = GlassTokens.EdgeHighlightWidth,
                strength = 0.50f,
                includeBaseRim = false,
            )
        }
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides if (neutral) Dp.Unspecified else touchSize) {
        M3ToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier =
                modifier
                    .glassButtonMotion(
                        interactionSource = resolvedInteraction,
                        shape = shapes.shape,
                        isDark = isDark,
                        enabled = enabled,
                    ).then(glassModifier),
            enabled = enabled,
            shapes = shapes,
            colors = if (neutral) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else glassColors,
            border = if (neutral) null else border ?: glassRimStroke(isDark),
            contentPadding = contentPadding,
            interactionSource = resolvedInteraction,
            content = content,
        )
    }
}
