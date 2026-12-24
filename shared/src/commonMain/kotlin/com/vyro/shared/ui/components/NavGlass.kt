package com.vyro.shared.ui.components

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import com.vyro.shared.ui.glass.GlassTokens
import com.vyro.shared.ui.glass.LocalButtonGlass
import com.vyro.shared.ui.glass.frostedGlassFill
import com.vyro.shared.ui.glass.glassChromeShadow
import com.vyro.shared.ui.glass.liquidGlassSurface

/** Translucent (neutral) containers get the glass; solid accent buttons keep their colour. */
internal val Color.isNeutralContainer: Boolean get() = this == Color.Unspecified || alpha < 0.9f

/** The navigation bar material, for buttons. */
@Composable
fun Modifier.navGlass(shape: Shape): Modifier {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val source = LocalButtonGlass.current
    if (source != null) {
        // The lens shader only accepts corner based shapes.
        val lens = shape is CornerBasedShape
        return liquidGlassSurface(
            source = source,
            shape = shape,
            isDark = isDark,
            blurRadiusDp = GlassTokens.NavBlurDp,
            lensHeightDp = if (lens) GlassTokens.NavLensHeightDp else 0f,
            lensAmountDp = if (lens) GlassTokens.NavLensAmountDp else 0f,
            outerShadow = true,
        )
    }
    val base =
        GlassTokens.glassBaseColor(isDark).copy(
            alpha = if (isDark) GlassTokens.BaseSurfaceOpacityDark else GlassTokens.BaseSurfaceOpacityLight,
        )
    val tint = if (isDark) GlassTokens.TintNeutralDark else GlassTokens.TintNeutralLight
    return glassChromeShadow(shape, alpha = 0.22f)
        .frostedGlassFill(shape = shape, fillColor = tint.compositeOver(base), isDark = isDark)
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
