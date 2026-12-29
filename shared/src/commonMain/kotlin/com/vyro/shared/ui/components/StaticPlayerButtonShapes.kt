@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vyro.shared.ui.player.asStaticShape

internal fun ToggleButtonShapes.withStaticCorners(): ToggleButtonShapes =
    copy(
        shape = shape.asStaticShape(),
        pressedShape = pressedShape.asStaticShape(),
        checkedShape = checkedShape.asStaticShape(),
    )

/** Every player group button is a separate, fully round (circular) button that keeps its shape when pressed or checked. */
@Composable
@Suppress("UNUSED_PARAMETER")
internal fun playerGroupButtonShapes(
    leading: Boolean,
    trailing: Boolean,
): ToggleButtonShapes =
    ButtonGroupDefaults
        .connectedLeadingButtonShapes(shape = CircleShape)
        .let { it.copy(pressedShape = CircleShape, checkedShape = CircleShape) }
        .withStaticCorners()

/** Width of an icon-only button in a player group of the given height: equal to the height, so the button is a circle. */
internal fun playerGroupButtonWidth(height: Dp): Dp = height

val GlassRimBrush =
    Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.54f),
            Color(0xFF8FD8FF).copy(alpha = 0.26f),
            Color(0xFFB39DFF).copy(alpha = 0.20f),
            Color.White.copy(alpha = 0.08f),
        ),
    )

/** Thin light rim that gives the translucent player controls their glass edge (for plain surfaces and icon buttons). */
internal fun Modifier.playerGlassBorder(shape: Shape): Modifier = border(width = 1.dp, brush = GlassRimBrush, shape = shape)

/** The same rim as a [BorderStroke], for buttons that draw it inside their own container so it always matches the fill. */
internal fun playerGlassBorderStroke(): BorderStroke = BorderStroke(1.dp, GlassRimBrush)

/**
 * One button of the player's connected button groups (queue, lyrics, like, more and so on). Android and desktop both
 * use it so every group in the player has the same shape and tonal colours.
 */
@Composable
fun PlayerGroupToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    leading: Boolean,
    trailing: Boolean,
    height: Dp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable RowScope.() -> Unit,
) {
    ToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        // A fixed height: the button's 40dp minimum would overflow a shorter group and be clipped by the blend layer.
        modifier = modifier.height(height),
        enabled = enabled,
        shapes = playerGroupButtonShapes(leading, trailing),
        colors =
            ToggleButtonDefaults.colors(
                containerColor = playerInactiveControlContainerColor(),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                checkedContainerColor = MaterialTheme.colorScheme.secondary,
                checkedContentColor = MaterialTheme.colorScheme.onSecondary,
            ),
        border = playerGlassBorderStroke(),
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}
