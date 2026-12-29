/**
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Glass-styled Material controls shared by every platform.
 */
package com.vyro.shared.ui.glass

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.isSpecified

/**
 * Glass slider palette: accent-filled active track and thumb, frosted translucent
 * inactive track, and soft ticks that fade out when [showTicks] is false.
 */
@Composable
fun glassSliderColors(
    showTicks: Boolean = true,
    accent: Color = Color.Unspecified,
): SliderColors {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    val resolvedAccent = if (accent.isSpecified) accent else scheme.primary
    val track =
        if (isDark) {
            scheme.surfaceContainerHighest.copy(alpha = 0.74f)
        } else {
            scheme.surfaceContainerHighest.copy(alpha = 0.64f)
        }
    val tickOnAccent = if (resolvedAccent.luminance() < 0.5f) Color.White else scheme.surface
    return SliderDefaults.colors(
        thumbColor = resolvedAccent,
        activeTrackColor = resolvedAccent,
        activeTickColor = if (showTicks) tickOnAccent.copy(alpha = 0.72f) else Color.Transparent,
        inactiveTrackColor = track,
        inactiveTickColor = if (showTicks) scheme.onSurfaceVariant.copy(alpha = 0.44f) else Color.Transparent,
        disabledThumbColor = scheme.onSurface.copy(alpha = 0.36f),
        disabledActiveTrackColor = scheme.onSurface.copy(alpha = 0.22f),
        disabledActiveTickColor = if (showTicks) scheme.surface.copy(alpha = 0.52f) else Color.Transparent,
        disabledInactiveTrackColor = scheme.onSurface.copy(alpha = 0.12f),
        disabledInactiveTickColor = if (showTicks) scheme.onSurface.copy(alpha = 0.26f) else Color.Transparent,
    )
}
