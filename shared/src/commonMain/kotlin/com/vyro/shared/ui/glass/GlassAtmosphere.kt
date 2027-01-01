/**
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Ambient glass atmosphere shared by every platform:
 * - A single app-level animation clock so aurora backdrops and specular rim sweeps
 *   stay in sync without creating an infinite transition per glass element.
 * - Drifting accent aurora backdrop with an iridescent ribbon and a soft edge vignette.
 * - Animated iridescent rim, frosted glass panel, and press-driven gloss overlay.
 */
package com.vyro.shared.ui.glass

import com.vyro.shared.ui.theme.drawWallpaper
import com.vyro.shared.ui.theme.rememberAppWallpaper
import com.vyro.shared.ui.theme.AppBackgroundState
import com.vyro.shared.settings.Settings
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vyro.shared.ui.components.rememberDecorativeAnimationPhase
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Shared ambient clock for every glass animation, read inside draw lambdas (never composition). */
val LocalGlassClock = staticCompositionLocalOf<State<Float>?> { null }

/** Provides one synchronized aurora/shimmer clock to the whole app. */
@Composable
fun GlassAtmosphereProvider(content: @Composable () -> Unit) {
    val phase = rememberDecorativeAnimationPhase(GlassTokens.AmbientCycleMillis)
    CompositionLocalProvider(LocalGlassClock provides phase, content = content)
}

@Composable
private fun rememberGlassPhaseState(animated: Boolean): State<Float> {
    val provided = LocalGlassClock.current
    if (!animated) {
        return remember { mutableFloatStateOf(0.27f) }
    }
    if (provided != null) return provided
    return rememberDecorativeAnimationPhase(GlassTokens.AmbientCycleMillis)
}

/**
 * Opaque base plate with drifting accent aurora blobs, a slow iridescent ribbon and an
 * edge vignette. Placed on the page background so live glass surfaces have colour to refract.
 */
@Composable
fun Modifier.glassAuroraBackdrop(
    isDark: Boolean,
    base: Color,
    accent: Color,
    secondary: Color,
    tertiary: Color,
    shadeColor: Color = Color.Unspecified,
    animated: Boolean = true,
    intensity: Float = 1f,
): Modifier {
    if (isDark) {
        val wallpaper = rememberAppWallpaper()
        val coverColor = if (Settings.shared.appBackgroundFollowCover) AppBackgroundState.coverColor else null
        return drawBehind {
            drawRect(Color.Black)
            if (wallpaper != null) drawWallpaper(wallpaper, coverColor)
        }
    }
    val phaseState = rememberGlassPhaseState(animated)
    return drawBehind {
        drawRect(base)
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@drawBehind
        val r = maxOf(w, h)
        val strength = intensity.coerceIn(0f, 1.5f)
        if (strength > 0f) {
            val p = phaseState.value
            val angle = p * 2f * PI.toFloat()
            val darkAlpha = if (isDark) 1f else 0.82f
            val glowA = accent.copy(alpha = (if (isDark) 0.34f else 0.25f) * strength * darkAlpha)
            val glowB = secondary.copy(alpha = (if (isDark) 0.28f else 0.21f) * strength * darkAlpha)
            val glowC = tertiary.copy(alpha = (if (isDark) 0.20f else 0.15f) * strength * darkAlpha)

            val firstCenter =
                Offset(
                    x = w * (0.20f + 0.12f * cos(angle)),
                    y = h * (0.17f + 0.10f * sin(angle)),
                )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(glowA, Color.Transparent),
                    center = firstCenter,
                    radius = r * 0.78f,
                ),
            )

            val secondCenter =
                Offset(
                    x = w * (0.86f + 0.10f * cos(angle + 2.1f)),
                    y = h * (0.74f + 0.12f * sin(angle + 2.1f)),
                )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(glowB, Color.Transparent),
                    center = secondCenter,
                    radius = r * 0.82f,
                ),
            )

            val thirdCenter =
                Offset(
                    x = w * (0.66f + 0.20f * sin(angle + 4.0f)),
                    y = h * (0.22f + 0.14f * cos(angle + 1.2f)),
                )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(glowC, Color.Transparent),
                    center = thirdCenter,
                    radius = r * 0.62f,
                ),
            )

            // Slow iridescent ribbon sweeping diagonally across the page.
            val sweep = 0.5f * angle
            val shift = 0.12f * sin(sweep)
            val ribbonAlpha = (if (isDark) 0.12f else 0.09f) * strength
            drawRect(
                Brush.linearGradient(
                    0f to Color.Transparent,
                    (0.30f + shift).coerceIn(0.06f, 0.86f) to GlassTokens.IridescentSky.copy(alpha = ribbonAlpha),
                    (0.48f + shift).coerceIn(0.10f, 0.90f) to GlassTokens.IridescentViolet.copy(alpha = ribbonAlpha * 0.9f),
                    (0.66f + shift).coerceIn(0.14f, 0.94f) to accent.copy(alpha = ribbonAlpha * 0.85f),
                    1f to Color.Transparent,
                    start = Offset(w * (0.04f - 0.10f * sin(sweep)), 0f),
                    end = Offset(w * (0.96f + 0.10f * sin(sweep)), h),
                ),
            )

            // Soft vignette keeps foreground content legible over the aurora.
            val vignetteColor = if (isDark) Color.Black.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.22f)
            drawRect(
                Brush.radialGradient(
                    0f to Color.Transparent,
                    0.64f to Color.Transparent,
                    1f to vignetteColor,
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = r * 0.82f,
                ),
            )
        }
        if (shadeColor.isSpecified && shadeColor.alpha > 0f) {
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.55f to Color.Transparent,
                    1f to shadeColor,
                ),
            )
        }
    }
}

/**
 * Animated specular rim: a soft vertical top-light plus an iridescent highlight that
 * orbits the outline, with a bright white glint through the accent stops.
 */
@Composable
fun Modifier.glassShimmerRim(
    shape: Shape,
    isDark: Boolean,
    accent: Color = Color.Unspecified,
    secondary: Color = Color.Unspecified,
    width: Dp = 1.dp,
    strength: Float = if (isDark) 0.58f else 0.76f,
    animated: Boolean = true,
    includeBaseRim: Boolean = true,
): Modifier {
    val phaseState = rememberGlassPhaseState(animated)
    val scheme = MaterialTheme.colorScheme
    val resolvedAccent = if (accent.isSpecified) accent else scheme.primary
    val resolvedSecondary = if (secondary.isSpecified) secondary else scheme.tertiary
    return drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val stroke = Stroke(width = width.toPx())
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        val baseBrush = GlassTokens.rimBrush(isDark, resolvedAccent)
        val clampedStrength = strength.coerceIn(0f, 1f)
        val sweepAlpha = (if (isDark) 0.72f else 0.60f) * clampedStrength
        onDrawWithContent {
            drawContent()
            if (w <= 0f || h <= 0f) return@onDrawWithContent
            if (includeBaseRim) {
                drawOutline(
                    outline = outline,
                    brush = baseBrush,
                    style = stroke,
                    alpha = clampedStrength,
                )
            }
            val p = phaseState.value
            val travel = p * 2f * PI.toFloat()
            val cx = 0.5f + 0.64f * cos(travel)
            val cy = 0.5f + 0.64f * sin(travel + 0.6f)
            val sweep =
                Brush.linearGradient(
                    0f to Color.Transparent,
                    0.24f to Color.White.copy(alpha = 0.08f),
                    0.42f to resolvedAccent.copy(alpha = 0.52f),
                    0.52f to Color.White.copy(alpha = 0.88f),
                    0.62f to resolvedSecondary.copy(alpha = 0.44f),
                    0.80f to GlassTokens.IridescentSky.copy(alpha = 0.34f),
                    1f to Color.Transparent,
                    start = Offset(w * (cx - 0.36f), h * (cy - 0.30f)),
                    end = Offset(w * (cx + 0.36f), h * (cy + 0.30f)),
                )
            drawOutline(
                outline = outline,
                brush = sweep,
                style = stroke,
                alpha = sweepAlpha,
                blendMode = if (isDark) BlendMode.Plus else BlendMode.SrcOver,
            )
        }
    }
}

/**
 * Frosted tinted glass panel that does not need a live backdrop: layered vertical gloss,
 * accent radial glows, sliding gloss ribbon, animated iridescent rim and optional dark edge.
 * Clips its content to [shape].
 */
@Composable
fun Modifier.glassFrostedPanel(
    shape: Shape,
    isDark: Boolean,
    tint: Color = Color.Unspecified,
    tintAlpha: Float = if (isDark) 0.22f else 0.14f,
    fillAlpha: Float = 1f,
    rimStrength: Float = if (isDark) 0.46f else 0.66f,
    withDarkRim: Boolean = true,
    animated: Boolean = true,
): Modifier {
    val phaseState = rememberGlassPhaseState(animated)
    val accent = if (tint.isSpecified) tint else MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val clampedFill = fillAlpha.coerceIn(0f, 1f)
    val fill =
        drawWithCache {
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            val r = maxOf(w, h)
            val top = GlassTokens.glassTopFill(isDark).copy(alpha = GlassTokens.glassTopFill(isDark).alpha * clampedFill)
            val mid = GlassTokens.glassMidFill(isDark).copy(alpha = GlassTokens.glassMidFill(isDark).alpha * clampedFill)
            val bottom = GlassTokens.glassBottomFill(isDark).copy(alpha = GlassTokens.glassBottomFill(isDark).alpha * clampedFill)
            val glossAlpha = (if (isDark) 0.10f else 0.24f) * clampedFill
            onDrawBehind {
                val p = phaseState.value
                val angle = p * 2f * PI.toFloat()
                drawRect(
                    Brush.verticalGradient(
                        0f to top,
                        0.52f to mid,
                        1f to bottom,
                    ),
                )
                if (tint.isSpecified && tintAlpha > 0f) {
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(tint.copy(alpha = tintAlpha * clampedFill), Color.Transparent),
                            center = Offset(w * (0.15f + 0.07f * cos(angle)), 0f),
                            radius = r * 0.95f,
                        ),
                    )
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(tint.copy(alpha = tintAlpha * 0.62f * clampedFill), Color.Transparent),
                            center = Offset(w, h * (0.94f + 0.05f * sin(angle))),
                            radius = r * 0.86f,
                        ),
                    )
                }
                if (glossAlpha > 0f) {
                    val slide = 0.5f + 0.5f * sin(angle)
                    val bandCenter = (-0.20f + 1.40f * slide).coerceIn(-0.25f, 1.25f)
                    drawRect(
                        Brush.linearGradient(
                            0f to Color.Transparent,
                            (bandCenter - 0.16f).coerceIn(0f, 0.96f) to Color.Transparent,
                            bandCenter.coerceIn(0f, 1f) to Color.White.copy(alpha = glossAlpha),
                            (bandCenter + 0.16f).coerceIn(0.04f, 1f) to Color.Transparent,
                            1f to Color.Transparent,
                            start = Offset(0f, 0f),
                            end = Offset(w, h * 0.8f),
                        ),
                    )
                }
            }
        }
    return this
        .clip(shape)
        .then(fill)
        .glassShimmerRim(
            shape = shape,
            isDark = isDark,
            accent = accent,
            secondary = secondary,
            width = GlassTokens.EdgeHighlightWidth,
            strength = rimStrength,
            animated = animated,
        ).then(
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
}

/**
 * Ready-made glass body for dialogs and popup windows: accent-tinted frosted fill,
 * animated iridescent rim and a soft chrome shadow. Pair with a transparent container colour.
 */
@Composable
fun Modifier.glassDialogSurface(
    shape: Shape,
    isDark: Boolean = MaterialTheme.colorScheme.surface.luminance() <= 0.5f,
    accent: Color = MaterialTheme.colorScheme.primary,
    elevation: Dp = 20.dp,
): Modifier =
    this
        .glassChromeShadow(shape, elevation = elevation, alpha = 0.26f)
        .glassFrostedPanel(
            shape = shape,
            isDark = isDark,
            tint = accent,
            tintAlpha = if (isDark) 0.24f else 0.14f,
            rimStrength = if (isDark) 0.54f else 0.72f,
        )

/**
 * Spring-driven gloss that blooms over glass buttons/rows while pressed.
 */
@Composable
fun Modifier.glassPressGlow(
    interactionSource: InteractionSource,
    shape: Shape,
    isDark: Boolean,
    accent: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
    strength: Float = if (isDark) 0.30f else 0.34f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val glow by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec =
            spring(
                dampingRatio = 0.72f,
                stiffness = Spring.StiffnessMediumLow,
                visibilityThreshold = 0.001f,
            ),
        label = "glassPressGlow",
    )
    return drawWithContent {
        drawContent()
        if (glow > 0.01f) {
            val outline = shape.createOutline(size, layoutDirection, this)
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            val t = glow * strength.coerceIn(0f, 1f)
            val sheen =
                Brush.radialGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = (if (isDark) 0.30f else 0.38f) * t),
                            accent.copy(alpha = (if (isDark) 0.26f else 0.18f) * t),
                            Color.Transparent,
                        ),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = maxOf(w, h) * 0.78f,
                )
            drawOutline(
                outline = outline,
                brush = sheen,
                style = Fill,
            )
        }
    }
}
