package com.vyro.shared.ui.glass

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.vyro.shared.ui.glass.backdrop.BackdropEffectScope
import com.vyro.shared.ui.glass.backdrop.backdrops.LayerBackdrop
import com.vyro.shared.ui.glass.backdrop.backdrops.layerBackdrop
import com.vyro.shared.ui.glass.backdrop.backdrops.rememberCanvasBackdrop
import com.vyro.shared.ui.glass.backdrop.backdrops.rememberLayerBackdrop
import com.vyro.shared.ui.glass.backdrop.catalog.components.LiquidToggle
import com.vyro.shared.ui.glass.backdrop.drawBackdrop
import com.vyro.shared.ui.glass.backdrop.effects.blur
import com.vyro.shared.ui.glass.backdrop.effects.colorControls
import com.vyro.shared.ui.glass.backdrop.effects.lens
import com.vyro.shared.ui.glass.backdrop.effects.vibrancy
import com.vyro.shared.ui.glass.backdrop.highlight.Highlight
import com.vyro.shared.ui.glass.backdrop.highlight.HighlightStyle
import com.vyro.shared.ui.glass.backdrop.isRenderEffectSupported
import com.vyro.shared.ui.glass.backdrop.isRuntimeShaderSupported
import com.vyro.shared.ui.glass.backdrop.shadow.Shadow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal class AndroidGlassSource(val backdrop: LayerBackdrop) : GlassSource

private val supported get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

private const val GlassThemeFadeMillis = 260

@Composable
actual fun rememberGlassSource(): GlassSource? {
    if (!supported) return null
    val backdrop = rememberLayerBackdrop()
    return remember(backdrop) { AndroidGlassSource(backdrop) }
}

actual fun Modifier.glassSource(source: GlassSource?): Modifier =
    if (source is AndroidGlassSource) layerBackdrop(source.backdrop) else this

actual fun Modifier.liquidGlass(source: GlassSource?, shape: Shape): Modifier =
    if (source !is AndroidGlassSource) {
        this
    } else {
        drawBackdrop(
            backdrop = source.backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                blur(GlassTokens.NavBlurDp.dp.toPx())
                lens(GlassTokens.NavLensHeightDp.dp.toPx(), GlassTokens.NavLensAmountDp.dp.toPx())
            },
        )
    }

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
    val baseColor = GlassTokens.glassBaseColor(isDark)
    val baseOpacity = if (tintColor.isSpecified) {
        0f
    } else if (isDark) {
        GlassTokens.BaseSurfaceOpacityDark
    } else {
        GlassTokens.BaseSurfaceOpacityLight
    }
    val resolvedTint = if (tintColor.isSpecified) {
        tintColor
    } else if (isDark) {
        GlassTokens.TintNeutralDark
    } else {
        GlassTokens.TintNeutralLight
    }
    val effectiveTintAlpha = if (tintColor.isSpecified) {
        (resolvedTint.alpha * tintOpacity.coerceIn(0f, 1f)).coerceIn(0f, 1f)
    } else {
        resolvedTint.alpha
    }

    if (source !is AndroidGlassSource || !isRenderEffectSupported()) {
        val fallbackFill = if (tintColor.isSpecified) {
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

    val density = LocalDensity.current
    val resolutionScale = GlassTokens.resolutionScale(blurRadiusDp)
    val blurPx = with(density) { blurRadiusDp.dp.toPx() } * resolutionScale
    val lensHeightPx = with(density) { lensHeightDp.dp.toPx() } * resolutionScale
    val lensAmountPx = with(density) { lensAmountDp.dp.toPx() } * resolutionScale
    val saturation = 1f + 0.5f * GlassTokens.NavVibrancy.coerceIn(0f, 2f)

    val fade = remember { tween<Color>(GlassThemeFadeMillis) }
    val animBaseColor = animateColorAsState(baseColor.copy(alpha = baseOpacity), fade, label = "glassBase")
    val animTintColor = animateColorAsState(resolvedTint.copy(alpha = effectiveTintAlpha), fade, label = "glassTint")
    val rimColor = GlassTokens.rimColor(isDark)
    val animRimColor = animateColorAsState(rimColor.copy(alpha = highlightAlpha.coerceIn(0f, 1f)), fade, label = "glassRim")
    val accentColor = MaterialTheme.colorScheme.primary
    val glassClock = LocalGlassClock.current

    val shapeBlock: () -> Shape = remember(shape) { { shape } }
    val effectsBlock: BackdropEffectScope.() -> Unit = remember(saturation, blurPx, lensHeightPx, lensAmountPx) {
        {
            colorControls(saturation = saturation)
            vibrancy()
            if (blurPx > 0f) {
                blur(blurPx)
            }
            if (isRuntimeShaderSupported() && (lensHeightPx > 0f || lensAmountPx > 0f)) {
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = false,
                    chromaticAberration = false,
                )
            }
        }
    }
    val highlightBlock: () -> Highlight = remember {
        {
            Highlight(
                width = GlassTokens.EdgeHighlightWidth,
                style = HighlightStyle.Default(
                    color = animRimColor.value,
                    angle = GlassTokens.HighlightAngleDegrees,
                ),
            )
        }
    }
    val shadowBlock: (() -> Shadow?)? = remember(outerShadow) {
        if (outerShadow) ({ Shadow(radius = 20.dp, color = Color.Black.copy(alpha = 0.18f)) }) else null
    }
    val surfaceBlock: DrawScope.() -> Unit = remember(isDark, accentColor, glassClock) {
        {
            val base = animBaseColor.value
            if (base.alpha > 0f) drawRect(color = base, size = size)
            val tint = animTintColor.value
            if (tint.alpha > 0f) drawRect(color = tint, size = size)
            if (size.width > 0f && size.height > 0f) {
                val clock = glassClock
                val p = clock?.value ?: 0.27f
                val t = p * 2f * PI.toFloat()
                val bloomX = size.width * (0.5f + 0.40f * sin(t))
                val bloomY = size.height * (0.5f + 0.40f * cos(t * 0.8f))
                drawRect(
                    brush =
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    accentColor.copy(alpha = if (isDark) 0.24f else 0.14f),
                                    Color.Transparent,
                                ),
                            center = Offset(bloomX, bloomY),
                            radius = maxOf(size.width, size.height) * 0.85f,
                        ),
                )
                if (clock != null) {
                    val slide = 0.5f + 0.5f * sin(t * 2f)
                    val band = -0.25f + 1.5f * slide
                    val glossAlpha = if (isDark) 0.17f else 0.26f
                    drawRect(
                        brush =
                            Brush.linearGradient(
                                0f to Color.Transparent,
                                (band - 0.18f).coerceIn(0f, 0.96f) to Color.Transparent,
                                band.coerceIn(0f, 1f) to Color.White.copy(alpha = glossAlpha),
                                (band + 0.18f).coerceIn(0.04f, 1f) to Color.Transparent,
                                1f to Color.Transparent,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height * 0.9f),
                            ),
                    )
                }
            }
        }
    }

    return this
        .drawBackdrop(
            backdrop = source.backdrop,
            shape = shapeBlock,
            effects = effectsBlock,
            highlight = highlightBlock,
            shadow = shadowBlock,
            onDrawSurface = surfaceBlock,
            backdropScale = resolutionScale,
        )
        .outerDarkRim(
            shape = shape,
            width = GlassTokens.DarkRimWidth,
            alpha = GlassTokens.darkRimAlpha(isDark),
            angle = GlassTokens.HighlightAngleDegrees,
        )
}

@Composable
actual fun GlassToggle(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
): Boolean {
    if (!supported) return false
    val selected by rememberUpdatedState(checked)
    val change by rememberUpdatedState(onCheckedChange)
    val surface = MaterialTheme.colorScheme.surface
    val backdrop = rememberCanvasBackdrop(remember(surface) { { drawRect(surface) } })
    val interactive = enabled && onCheckedChange != null
    Box(modifier.alpha(if (enabled) 1f else 0.5f)) {
        LiquidToggle(
            selected = remember { { selected } },
            onSelect = remember { { value: Boolean -> change?.invoke(value); Unit } },
            backdrop = backdrop,
            enabled = interactive,
        )
        // Row-controlled or disabled switches must not swallow row touches.
        if (!interactive) {
            Box(Modifier.matchParentSize().pointerInput(Unit) {})
        }
    }
    return true
}
