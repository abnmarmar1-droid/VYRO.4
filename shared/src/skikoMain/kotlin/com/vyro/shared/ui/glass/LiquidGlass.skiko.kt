package com.vyro.shared.ui.glass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable actual fun rememberGlassSource(): GlassSource? = null

actual fun Modifier.glassSource(source: GlassSource?): Modifier = this

actual fun Modifier.liquidGlass(source: GlassSource?, shape: Shape): Modifier = this

@Composable
actual fun Modifier.liquidGlassSurface(
    source: GlassSource?,
    shape: Shape,
    isDark: Boolean,
    tintColor: Color,
    tintOpacity: Float,
    blurRadiusDp: Float,
    lensHeightDp: Float,
    lensAmountDp: Float,
    outerShadow: Boolean,
    highlightAlpha: Float,
): Modifier {
    val fallbackFill = if (tintColor != Color.Unspecified) {
        tintColor.copy(alpha = (tintColor.alpha * tintOpacity.coerceIn(0f, 1f)).coerceIn(0.45f, 0.92f))
    } else {
        GlassTokens.fallbackNavSurfaceColor(isDark)
    }
    return this
        .then(if (outerShadow) Modifier.glassChromeShadow(shape, elevation = 10.dp, alpha = 0.22f) else Modifier)
        .frostedGlassFill(
            shape = shape,
            fillColor = fallbackFill,
            isDark = isDark,
            withDarkRim = true,
            rimStrength = highlightAlpha.coerceIn(0.18f, 0.65f),
        )
}

@Composable
actual fun GlassToggle(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
): Boolean = false
