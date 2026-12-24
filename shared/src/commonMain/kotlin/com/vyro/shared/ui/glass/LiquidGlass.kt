package com.vyro.shared.ui.glass

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

interface GlassSource

val LocalBarGlass = staticCompositionLocalOf<GlassSource?> { null }
val LocalPageGlass = staticCompositionLocalOf<GlassSource?> { null }

/** A backdrop that sits beside (never around) the buttons sampling it. */
val LocalButtonGlass = staticCompositionLocalOf<GlassSource?> { null }

/** null when the device cannot render live liquid glass. */
@Composable expect fun rememberGlassSource(): GlassSource?

expect fun Modifier.glassSource(source: GlassSource?): Modifier

expect fun Modifier.liquidGlass(source: GlassSource?, shape: Shape): Modifier

/**
 * Full CONVX-style liquid glass modifier with live vibrancy, blur, AGSL lens refraction
 * (API 33+), specular top highlight, dual-diagonal dark outer rim, and soft shadow.
 * Falls back gracefully to frosted translucent glass when [source] is null or unsupported.
 */
@Composable
expect fun Modifier.liquidGlassSurface(
    source: GlassSource?,
    shape: Shape,
    isDark: Boolean,
    tintColor: Color = Color.Unspecified,
    tintOpacity: Float = 1f,
    blurRadiusDp: Float = GlassTokens.NavBlurDp,
    lensHeightDp: Float = GlassTokens.NavLensHeightDp,
    lensAmountDp: Float = GlassTokens.NavLensAmountDp,
    outerShadow: Boolean = true,
    highlightAlpha: Float = GlassTokens.rimAlpha(isDark),
): Modifier

/** Returns false when unsupported, so the caller draws the regular switch. */
@Composable
expect fun GlassToggle(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
): Boolean

fun Color.forGlass(source: GlassSource?): Color = if (source != null) copy(alpha = 0.35f) else this

/**
 * CONVX's specular edge hairline: catches light along the top rim and fades out smoothly.
 * Safe on all KMP targets.
 */
fun Modifier.rimLight(
    shape: Shape,
    color: Color = Color.White,
    strength: Float = 0.45f,
    width: Dp = 1.dp,
): Modifier = drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val stroke = Stroke(width = width.toPx())
    val brush = Brush.verticalGradient(
        0f to color.copy(alpha = strength),
        0.45f to color.copy(alpha = strength * 0.14f),
        1f to Color.Transparent,
    )
    onDrawWithContent {
        drawContent()
        drawOutline(
            outline = outline,
            brush = brush,
            style = stroke,
            blendMode = BlendMode.Plus,
        )
    }
}

/**
 * CONVX's dark outer outline paired with the specular rim: dual diagonal passes so the
 * outline swells and thins naturally around the glass capsule.
 */
fun Modifier.outerDarkRim(
    shape: Shape,
    width: Dp = GlassTokens.DarkRimWidth,
    alpha: Float = GlassTokens.DarkRimAlphaDark,
    angle: Float = GlassTokens.HighlightAngleDegrees,
    insideOnly: Boolean = false,
): Modifier = drawWithCache {
    if (alpha <= 0f || size.width <= 0f || size.height <= 0f) {
        return@drawWithCache onDrawWithContent { drawContent() }
    }
    val inset = if (insideOnly) width.toPx() / 4f else 0f
    val outline = shape.createOutline(
        Size(
            (size.width - inset * 2f).coerceAtLeast(0f),
            (size.height - inset * 2f).coerceAtLeast(0f),
        ),
        layoutDirection,
        this,
    )
    val stroke = Stroke(width = if (insideOnly) width.toPx() / 2f else width.toPx())
    val center = Offset(size.width / 2f, size.height / 2f)
    fun flankBrush(axisDeg: Float): Brush {
        val a = axisDeg * (PI / 180f).toFloat()
        val dir = Offset(cos(a), sin(a))
        val reach = dir * (abs(dir.x) * size.width + abs(dir.y) * size.height) / 2f
        return Brush.linearGradient(
            0f to Color.Black.copy(alpha = alpha),
            0.5f to Color.Transparent,
            1f to Color.Black.copy(alpha = alpha),
            start = center - reach,
            end = center + reach,
        )
    }
    val firstBrush = flankBrush(angle)
    val secondBrush = flankBrush(angle + 90f)
    onDrawWithContent {
        drawContent()
        translate(inset, inset) {
            drawOutline(outline = outline, brush = firstBrush, style = stroke)
            drawOutline(outline = outline, brush = secondBrush, style = stroke)
        }
    }
}

/** Lightweight frosted glass styling for buttons, chips, and pills that don't own a backdrop. */
fun Modifier.frostedGlassFill(
    shape: Shape,
    fillColor: Color,
    isDark: Boolean,
    withDarkRim: Boolean = true,
    rimStrength: Float = if (isDark) 0.34f else 0.56f,
): Modifier =
    clip(shape)
        .background(fillColor, shape)
        .rimLight(shape = shape, color = Color.White, strength = rimStrength, width = GlassTokens.EdgeHighlightWidth)
        .then(
            if (withDarkRim) {
                Modifier.outerDarkRim(
                    shape = shape,
                    width = 1.dp,
                    alpha = if (isDark) 0.24f else 0.12f,
                    insideOnly = true,
                )
            } else {
                Modifier
            },
        )

/** Soft floating shadow matching CONVX's elevated glass pills. */
fun Modifier.glassChromeShadow(
    shape: Shape,
    elevation: Dp = 10.dp,
    alpha: Float = 0.22f,
): Modifier = shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = Color.Black.copy(alpha = alpha * 0.7f),
    spotColor = Color.Black.copy(alpha = alpha),
)

/**
 * Draw-only spring press bounce driven strictly by [interactionSource].
 * Always springs cleanly back to 1f on release, cancel, or interrupted tap.
 */
@Composable
fun Modifier.glassPressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = GlassTokens.ButtonPressedScale,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessMedium,
            visibilityThreshold = 0.001f,
        ),
        label = "glassPressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
