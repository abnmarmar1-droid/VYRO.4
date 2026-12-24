package com.vyro.shared.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Neon ring that pulses around the artwork while music plays (like the reference video).
 *
 * - Fades in when playback starts and fades out when it pauses/stops.
 * - Outer soft glow "breathes" (grows / shrinks) with [pulse].
 * - A bright core line has a light that travels around the ring ([phase]).
 *
 * Draw-phase only: the animated values are read inside `drawBehind`, so there is no recomposition per frame.
 * Put it BEFORE `.clip(...)` so the glow is not cut off.
 */
@Composable
internal fun Modifier.playingGlowRing(
    playing: Boolean,
    color: Color,
    cornerRadius: Dp = PlayerArtworkCornerRadius,
    maxGlowSpread: Dp = 18.dp,
): Modifier {
    val intensity by animateFloatAsState(
        targetValue = if (playing) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "playingGlowIntensity",
    )
    val pulse = remember { Animatable(0f) }
    val phase = remember { Animatable(0f) }

    LaunchedEffect(playing) {
        if (playing) {
            launch {
                pulse.animateTo(
                    1f,
                    infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                )
            }
            launch {
                phase.snapTo(0f)
                phase.animateTo(
                    1f,
                    infiniteRepeatable(tween(4500, easing = LinearEasing), RepeatMode.Restart),
                )
            }
        }
    }

    val hot = lerp(color, Color.White, 0.75f)

    return this.drawBehind {
        val visible = intensity
        if (visible <= 0.01f) return@drawBehind

        val p = pulse.value
        val radius = cornerRadius.toPx()
        val spread = maxGlowSpread.toPx() * (0.65f + 0.35f * p)

        // 1) Soft outer glow: stacked strokes, wider = fainter.
        val layers = 7
        for (n in layers downTo 1) {
            val t = n / layers.toFloat() // 1 = outermost
            val extra = spread * t
            drawRoundRect(
                color = color.copy(alpha = visible * (0.10f + 0.10f * p) * (1.1f - t)),
                topLeft = Offset(-extra / 2f, -extra / 2f),
                size = Size(size.width + extra, size.height + extra),
                cornerRadius = CornerRadius(radius + extra / 2f),
                style = Stroke(width = extra),
            )
        }

        // 2) Bright core line with a light that travels around it.
        val steps = 12
        val stops =
            Array(steps + 1) { i ->
                val pos = i / steps.toFloat()
                val wave = (sin(2.0 * PI * (pos - phase.value)).toFloat() + 1f) / 2f
                pos to lerp(color, hot, wave).copy(alpha = visible * (0.55f + 0.45f * wave))
            }
        // Last stop must match the first so the sweep has no seam.
        stops[steps] = 1f to stops[0].second
        drawRoundRect(
            brush = Brush.sweepGradient(colorStops = stops, center = center),
            topLeft = Offset(-1.dp.toPx(), -1.dp.toPx()),
            size = Size(size.width + 2.dp.toPx(), size.height + 2.dp.toPx()),
            cornerRadius = CornerRadius(radius + 1.dp.toPx()),
            style = Stroke(width = (1.5f + 1.0f * p).dp.toPx()),
        )
    }
}
