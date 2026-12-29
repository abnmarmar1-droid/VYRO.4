/**
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Glass design tokens adapted from CONVX's GlassTintTokens for unified
 * liquid-glass styling across VYRO's navigation bar, mini-player, toggles,
 * and buttons.
 */
package com.vyro.shared.ui.glass

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Unified CONVX-matched capsule shape (CornerBasedShape so AGSL lens refraction works on API 33+). */
val GlassCapsuleShape: CornerBasedShape = RoundedCornerShape(percent = 50)

/** Design tokens mirroring CONVX's liquid-glass material system. */
object GlassTokens {
    // Base glass surfaces: white lift in dark mode, frosted alabaster in light mode.
    val SurfaceBaseDark = Color(0xFF171717)
    val SurfaceBaseLight = Color(0xFFF5F5F7)

    // Neutral tints layered over the base.
    val TintNeutralDark = Color(0xFFEBEBF5).copy(alpha = 0.06f)
    val TintNeutralLight = Color(0xFF3C3C43).copy(alpha = 0.05f)

    // Base surface opacities for live backdrop glass.
    const val BaseSurfaceOpacityDark = 0.15f
    const val BaseSurfaceOpacityLight = 0.40f

    // Fallback translucent fills (when no live backdrop is attached or API < 31).
    const val FallbackNavFillOpacityDark = 0.62f
    const val FallbackNavFillOpacityLight = 0.72f
    const val FallbackButtonFillOpacityDark = 0.14f
    const val FallbackButtonFillOpacityLight = 0.56f
    const val FallbackProminentFillOpacityDark = 0.82f
    const val FallbackProminentFillOpacityLight = 0.88f

    // Selection puck wash opacities (CONVX floating nav bar).
    const val SelectedPuckOpacityDark = 0.16f
    const val SelectedPuckOpacityLight = 0.11f

    // Specular rim ("pluck") tokens.
    val PluckDefaultDark = Color.White
    val PluckDefaultLight = Color.White
    const val PluckAlphaNeutralDark = 0.34f
    const val PluckAlphaNeutralLight = 0.46f
    const val PluckAlphaHeroDark = 0.48f
    const val PluckAlphaHeroLight = 0.55f

    // Dark outer rim tokens paired with the specular rim for crisp contrast over any surface.
    val EdgeHighlightWidth = 0.8.dp
    val DarkRimWidth = 1.4.dp
    const val DarkRimAlphaDark = 0.34f
    const val DarkRimAlphaLight = 0.18f
    const val HighlightAngleDegrees = 45f

    // Hairline borders for non-backdrop glass cards and buttons.
    val BorderDark = Color.White.copy(alpha = 0.16f)
    val BorderLight = Color.Black.copy(alpha = 0.10f)

    // Iridescent stops for the slow specular sweeps and accent glows inside glass panels.
    val IridescentRose = Color(0xFFFF7AD9)
    val IridescentViolet = Color(0xFF8B7BFF)
    val IridescentSky = Color(0xFF6FD6FF)
    val IridescentMint = Color(0xFF6FFFD2)
    val IridescentGold = Color(0xFFFFD58A)

    // Ambient motion timing shared by the aurora backdrop and the specular rim sweeps.
    const val AmbientCycleMillis = 24000
    const val MinimumSheenAlpha = 0.01f

    // Live glass physics (matched to CONVX Q16 nav/mini-player spec).
    const val NavVibrancy = 1.8f
    const val NavBlurDp = 8f
    const val NavLensHeightDp = 18f
    const val NavLensAmountDp = 22f
    const val ControlBlurDp = 4f
    const val ControlLensHeightDp = 10f
    const val ControlLensAmountDp = 14f

    // Capture resolution scaling for smooth 60–120fps scrolling.
    const val MinResolutionScale = 0.35f
    const val FullQualityBlurDp = 2.5f

    // Floating bar & mini-player proportions (matched to CONVX).
    val NavBarHeight = 68.dp
    val NavBarInnerPadding = 4.dp
    val NavBarHorizontalPadding = 16.dp
    val NavBarBottomPadding = 8.dp
    val MiniPlayerHeight = 64.dp
    val MiniPlayerCompactHeight = 50.dp
    val MiniPlayerArtworkSize = 44.dp
    val MiniPlayerCompactArtworkSize = 34.dp
    val MiniPlayerControlSize = 40.dp
    val MiniPlayerCompactControlSize = 34.dp
    val MiniPlayerHorizontalPadding = 16.dp
    val MiniPlayerBottomSpacing = 8.dp

    // Press animation constants (guaranteed spring settle back to 1f).
    const val ButtonPressedScale = 0.94f
    const val IconButtonPressedScale = 0.91f

    fun glassBaseColor(isDark: Boolean): Color = if (isDark) Color.White else SurfaceBaseLight

    fun fallbackNavSurfaceColor(isDark: Boolean): Color =
        if (isDark) SurfaceBaseDark.copy(alpha = FallbackNavFillOpacityDark)
        else SurfaceBaseLight.copy(alpha = FallbackNavFillOpacityLight)

    fun buttonFillColor(isDark: Boolean): Color =
        if (isDark) Color.White.copy(alpha = FallbackButtonFillOpacityDark)
        else Color.White.copy(alpha = FallbackButtonFillOpacityLight)

    fun subtleButtonFillColor(isDark: Boolean): Color =
        if (isDark) Color.White.copy(alpha = 0.08f)
        else Color.Black.copy(alpha = 0.05f)

    fun puckFillColor(isDark: Boolean): Color =
        if (isDark) Color.White.copy(alpha = SelectedPuckOpacityDark)
        else Color.Black.copy(alpha = SelectedPuckOpacityLight)

    fun rimColor(isDark: Boolean): Color =
        if (isDark) PluckDefaultDark else PluckDefaultLight

    fun rimAlpha(isDark: Boolean, isHeroContext: Boolean = false): Float =
        when {
            isDark && isHeroContext -> PluckAlphaHeroDark
            isDark -> PluckAlphaNeutralDark
            isHeroContext -> PluckAlphaHeroLight
            else -> PluckAlphaNeutralLight
        }

    fun darkRimAlpha(isDark: Boolean): Float =
        if (isDark) DarkRimAlphaDark else DarkRimAlphaLight

    fun borderColor(isDark: Boolean): Color =
        if (isDark) BorderDark else BorderLight

    /** Top gloss layer of a frosted glass panel. */
    fun glassTopFill(isDark: Boolean): Color =
        if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.74f)

    /** Bottom smoked layer of a frosted glass panel. */
    fun glassBottomFill(isDark: Boolean): Color =
        if (isDark) Color(0xFF0A0B16).copy(alpha = 0.56f) else Color(0xFFE7EAF7).copy(alpha = 0.40f)

    /** Mid stop between the top gloss and bottom smoke. */
    fun glassMidFill(isDark: Boolean): Color =
        if (isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.24f)

    fun accentGlowAlpha(isDark: Boolean): Float = if (isDark) 0.30f else 0.20f

    fun secondaryGlowAlpha(isDark: Boolean): Float = if (isDark) 0.24f else 0.16f

    /** Accent tint washed into glass panels, cards and rows. */
    fun accentTint(accent: Color, isDark: Boolean, alpha: Float? = null): Color =
        accent.copy(alpha = alpha ?: if (isDark) 0.22f else 0.14f)

    /** Diagonal iridescent stops used by the slow specular rim sweep. */
    fun iridescentStops(accent: Color, secondary: Color): List<Color> =
        listOf(
            Color.White,
            accent,
            IridescentSky,
            IridescentRose,
            secondary,
            IridescentMint,
        )

    fun rimBrush(isDark: Boolean, accent: Color = Color.Unspecified): Brush =
        Brush.verticalGradient(
            if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.46f),
                    (if (accent.isSpecified) accent else Color.White).copy(alpha = if (accent.isSpecified) 0.20f else 0.14f),
                    IridescentSky.copy(alpha = 0.12f),
                    Color.White.copy(alpha = 0.06f),
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.80f),
                    (if (accent.isSpecified) accent else Color.White).copy(alpha = if (accent.isSpecified) 0.28f else 0.25f),
                    IridescentSky.copy(alpha = 0.18f),
                    Color.Black.copy(alpha = 0.10f),
                )
            },
        )

    fun resolutionScale(blurRadiusDp: Float): Float {
        val t = (blurRadiusDp / FullQualityBlurDp).coerceIn(0f, 1f)
        return 1f - t * (1f - MinResolutionScale)
    }

    /** Apple's concentric corner radius rule: inner curve stays parallel to outer curve. */
    fun concentricRadius(outer: Dp, inset: Dp): Dp = (outer - inset).coerceAtLeast(4.dp)
}
