package com.vyro.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * App-wide "glass" look: cards, rows, chips and sheets get a translucent (frosted) fill instead of a flat opaque one.
 * Used together with a soft coloured backdrop ([glassBackdrop]) so the translucency has something to show.
 */
internal fun ColorScheme.glass(): ColorScheme =
    copy(
        surfaceContainerLow = surfaceContainerLow.copy(alpha = 0.55f),
        surfaceContainer = surfaceContainer.copy(alpha = 0.58f),
        surfaceContainerHigh = surfaceContainerHigh.copy(alpha = 0.76f),
        surfaceContainerHighest = surfaceContainerHighest.copy(alpha = 0.70f),
    )

/**
 * Opaque base (the normal surface colour) plus soft blurred-looking colour glows taken from the theme.
 * Draws behind the content, so it is exactly as opaque as the flat surface it replaces.
 */
@Composable
internal fun Modifier.glassBackdrop(): Modifier {
    val scheme = MaterialTheme.colorScheme
    val base = scheme.surface
    val a = scheme.primary
    val b = scheme.tertiary
    val c = scheme.secondary
    return drawBehind {
        drawRect(base)
        val w = size.width
        val h = size.height
        val r = maxOf(w, h)
        drawRect(
            Brush.radialGradient(
                listOf(a.copy(alpha = 0.30f), Color.Transparent),
                center = Offset(w * 0.1f, h * 0.12f),
                radius = r * 0.75f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                listOf(b.copy(alpha = 0.24f), Color.Transparent),
                center = Offset(w * 0.95f, h * 0.85f),
                radius = r * 0.80f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                listOf(c.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.9f, h * 0.30f),
                radius = r * 0.55f,
            ),
        )
    }
}
