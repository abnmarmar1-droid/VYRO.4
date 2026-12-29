package com.vyro.shared.ui.components

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import com.vyro.shared.ui.glass.GlassTokens
import com.vyro.shared.ui.glass.LocalButtonGlass
import com.vyro.shared.ui.glass.glassChromeShadow
import com.vyro.shared.ui.glass.glassFrostedPanel
import com.vyro.shared.ui.glass.glassShimmerRim
import com.vyro.shared.ui.glass.liquidGlassSurface

/** Translucent (neutral) containers get the glass; solid accent buttons keep their colour. */
internal val Color.isNeutralContainer: Boolean get() = this == Color.Unspecified || alpha < 0.9f

/**
 * The navigation/control glass material. When a live backdrop is available it renders true
 * liquid glass (vibrancy, blur, AGSL lens refraction on API 33+); otherwise it falls back to a
 * rich frosted, accent-tinted glass panel. Both paths carry an animated iridescent rim.
 */
@Composable
fun Modifier.navGlass(
    shape: Shape,
    tint: Color = Color.Unspecified,
    tintOpacity: Float = if (tint.isSpecified) 0.34f else 1f,
    shadow: Boolean = true,
    animatedRim: Boolean = true,
): Modifier {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val source = LocalButtonGlass.current
    if (source != null) {
        // The lens shader only accepts corner based shapes.
        val lens = shape is CornerBasedShape
        return liquidGlassSurface(
            source = source,
            shape = shape,
            isDark = isDark,
            tintColor = tint,
            tintOpacity = tintOpacity.coerceIn(0f, 1f),
            blurRadiusDp = GlassTokens.NavBlurDp,
            lensHeightDp = if (lens) GlassTokens.NavLensHeightDp else 0f,
            lensAmountDp = if (lens) GlassTokens.NavLensAmountDp else 0f,
            outerShadow = shadow,
        ).then(
            if (animatedRim) {
                Modifier.glassShimmerRim(
                    shape = shape,
                    isDark = isDark,
                    accent = if (tint.isSpecified) tint else Color.Unspecified,
                    width = GlassTokens.EdgeHighlightWidth,
                    strength = if (isDark) 0.34f else 0.44f,
                )
            } else {
                Modifier
            },
        )
    }
    return this
        .then(if (shadow) Modifier.glassChromeShadow(shape, alpha = 0.22f) else Modifier)
        .glassFrostedPanel(
            shape = shape,
            isDark = isDark,
            tint = tint,
            tintAlpha =
                if (tint.isSpecified) {
                    tintOpacity.coerceIn(0.14f, 0.85f)
                } else if (isDark) {
                    0.16f
                } else {
                    0.10f
                },
            rimStrength = if (isDark) 0.44f else 0.62f,
            animated = animatedRim,
        )
}

/** Keeps the touch target outside the glass, so the glass is only as big as the visible button. */
internal fun Modifier.keepTouchSize(min: Dp): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val minPx = if (min.isSpecified) min.roundToPx() else 0
        val width = maxOf(placeable.width, minPx)
        val height = maxOf(placeable.height, minPx)
        layout(width, height) { placeable.place((width - placeable.width) / 2, (height - placeable.height) / 2) }
    }
