package com.vyro.shared.ui.theme

import androidx.compose.foundation.background
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.vyro.shared.ui.glass.glassAuroraBackdrop

/**
 * App-wide "glass" look: cards, rows, chips and sheets get a translucent, accent-tinted
 * frosted fill instead of a flat opaque one. Pair with an animated backdrop
 * ([glassBackdrop]) so the translucency has something to refract.
 */
fun ColorScheme.glass(): ColorScheme {
    fun tinted(base: Color, accent: Color, amount: Float): Color =
        accent.copy(alpha = amount).compositeOver(base)

    return copy(
        surfaceContainerLowest = tinted(surfaceContainerLowest, primary, 0.03f).copy(alpha = 0.42f),
        surfaceContainerLow = tinted(surfaceContainerLow, primary, 0.05f).copy(alpha = 0.52f),
        surfaceContainer = tinted(surfaceContainer, primary, 0.06f).copy(alpha = 0.56f),
        surfaceContainerHigh = tinted(surfaceContainerHigh, primary, 0.07f).copy(alpha = 0.66f),
        surfaceContainerHighest = tinted(surfaceContainerHighest, tertiary, 0.07f).copy(alpha = 0.64f),
    )
}

/**
 * Opaque base (the normal surface colour) plus drifting accent aurora, an iridescent
 * ribbon and a soft vignette taken from the theme. Draws behind the content, so live
 * glass surfaces above it have moving colour to blur, refract and brighten.
 */
@Composable
fun Modifier.glassBackdrop(animated: Boolean = true): Modifier {
    val scheme = MaterialTheme.colorScheme
    val isPureBlack = scheme.surface == Color.Black && scheme.background == Color.Black
    if (isPureBlack) return background(Color.Black)
    val isDark = scheme.surface.luminance() < 0.5f
    return glassAuroraBackdrop(
        isDark = isDark,
        base = scheme.surface,
        accent = scheme.primary,
        secondary = scheme.tertiary,
        tertiary = scheme.secondary,
        shadeColor = scheme.background,
        animated = animated,
    )
}
