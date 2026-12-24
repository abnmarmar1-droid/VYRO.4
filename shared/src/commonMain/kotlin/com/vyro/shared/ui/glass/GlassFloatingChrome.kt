/**
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Cross-platform glass chrome primitives adapted from CONVX:
 * - Tanh-damped elastic press stretch + additive finger-tracking sheen
 * - Draggable liquid-glass navigation puck (full lens refraction on Android 12+/13+)
 * - Horizontal marquee edge fade for the floating mini music player
 */
package com.vyro.shared.ui.glass

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * CONVX's tanh-damped elastic press stretch + soft radial sheen on touch.
 * Draw-only transform: never alters layout bounds and resets cleanly on cancel/dispose.
 */
@Composable
expect fun Modifier.glassElasticHighlight(
    enabled: Boolean = true,
    magnitude: Float = 1f,
    shape: Shape = GlassCapsuleShape,
): Modifier

/**
 * CONVX's draggable liquid-glass navigation bar capsule with sliding refracting selection puck.
 * Preserves VYRO's tab order, badges, click/long-press handlers, and accessibility semantics.
 */
@Composable
expect fun GlassFloatingTabsContainer(
    tabsCount: Int,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    source: GlassSource?,
    isDark: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = GlassTokens.NavBarHeight,
    content: @Composable RowScope.() -> Unit,
)

/**
 * CONVX's soft horizontal fade applied to both edges of a scrolling marquee title
 * in the floating mini music player.
 */
fun Modifier.marqueeEdgeFade(fade: Dp = 10.dp): Modifier =
    this
        .layout { measurable, constraints ->
            val f = fade.roundToPx()
            val placeable =
                measurable.measure(
                    constraints.copy(
                        minWidth = constraints.minWidth + f,
                        maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + f else constraints.maxWidth,
                    ),
                )
            layout(placeable.width - f, placeable.height) { placeable.place(-f, 0) }
        }.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            if (size.width <= 0f) return@drawWithContent
            val f = (fade.toPx() / size.width).coerceIn(0f, 0.5f)
            drawRect(
                brush =
                    Brush.horizontalGradient(
                        0f to Color.Transparent,
                        f to Color.Black,
                        1f - f to Color.Black,
                        1f to Color.Transparent,
                    ),
                blendMode = BlendMode.DstIn,
            )
        }
