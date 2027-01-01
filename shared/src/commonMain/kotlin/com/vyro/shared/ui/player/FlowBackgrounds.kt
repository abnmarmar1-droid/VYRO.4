package com.vyro.shared.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.IntSize
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

internal enum class FlowStyle { NEON_CONTOURS, ELECTRIC_LIQUID, SILK_SWIRL, FLOW_STRANDS, CHROME_BLOBS }

/** Endless procedural backgrounds: time only moves forward, so there is no loop point. */
@Composable
internal fun FlowBackground(
    style: FlowStyle,
    color: Color,
    secondColor: Color,
    beat: Float,
    animate: Boolean,
) {
    var time by remember { mutableFloatStateOf(0f) }
    val latestBeat by rememberUpdatedState(beat)
    LaunchedEffect(animate) {
        var last = 0L
        while (animate) {
            withFrameNanos { now ->
                // About 30 redraws a second leaves the UI thread free for gestures.
                if (last == 0L) {
                    last = now
                } else if (now - last >= 32_000_000L) {
                    time += (now - last) / 1_000_000_000f * (1f + 0.8f * latestBeat)
                    last = now
                }
            }
        }
    }

    val accent = vivid(color)
    val second = vivid(secondColor)
    val background = lerp(Color.Black, color, 0.07f)
    val mesh = remember { FieldBitmap() }

    val shader = rememberFlowShader(flowShaderSource(style))
    if (shader != null) {
        // Shade 60% of the pixels, then stretch: much lighter for the GPU.
        val scale = 0.6f
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier =
                    Modifier
                        // Physical top-left: "start" is on the right in Arabic.
                        .align(AbsoluteAlignment.TopLeft)
                        .size(maxWidth * scale, maxHeight * scale)
                        .graphicsLayer {
                            scaleX = 1f / scale
                            scaleY = 1f / scale
                            transformOrigin = TransformOrigin(0f, 0f)
                            compositingStrategy = CompositingStrategy.Offscreen
                        },
            ) {
                drawRect(shader(time, size, accent, second))
            }
        }
        return
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val t = time
        drawRect(background)
        if (style == FlowStyle.FLOW_STRANDS) {
            drawStrands(t, accent, second)
        } else {
            mesh.resize(size)
            mesh.draw(this) { u, v ->
                when (style) {
                    FlowStyle.NEON_CONTOURS -> neon(u, v, t, background, accent, second)
                    FlowStyle.ELECTRIC_LIQUID -> electric(u, v, t, background, accent)
                    FlowStyle.SILK_SWIRL -> silk(u, v, t, background, accent, second)
                    else -> chrome(u, v, t, background, accent)
                }
            }
        }
    }
}

private fun vivid(c: Color): Color {
    val top = max(c.red, max(c.green, c.blue)).coerceAtLeast(0.05f)
    return Color(c.red / top, c.green / top, c.blue / top)
}

private fun glow(
    base: Color,
    accent: Color,
    amount: Float,
): Color {
    val a = amount.coerceIn(0f, 1f)
    return if (a < 0.7f) lerp(base, accent, a / 0.7f) else lerp(accent, Color.White, (a - 0.7f) / 0.3f * 0.8f)
}

private fun neon(
    u: Float,
    v: Float,
    t: Float,
    bg: Color,
    accent: Color,
    second: Color,
): Color {
    val x = u + 0.22f * sin(v * 3.1f + t * 0.31f) + 0.10f * sin((u + v) * 5.3f - t * 0.23f)
    val y = v + 0.22f * sin(u * 2.7f - t * 0.27f) + 0.10f * cos((u - v) * 4.7f + t * 0.19f)
    val f = sin(x * 4.2f + t * 0.17f) * cos(y * 3.3f - t * 0.13f) + 0.45f * sin((x + y) * 2.6f + t * 0.21f)
    val d = (f - 0.42f) / 0.085f
    val line = exp(-d * d)
    val fill = if (f > 0.42f) 0.55f * exp(-(f - 0.42f) * 3.5f) else 0.18f * exp((f - 0.42f) * 9f)
    val body = lerp(bg, lerp(second, Color.White, 0.35f), fill)
    return lerp(body, lerp(accent, Color.White, 0.25f), line * 0.9f)
}

private fun electric(
    u: Float,
    v: Float,
    t: Float,
    bg: Color,
    accent: Color,
): Color {
    var x = u + 0.20f * sin(v * 4.4f + t * 0.55f)
    var y = v + 0.20f * sin(u * 3.9f - t * 0.47f)
    x += 0.11f * sin(y * 9.0f - t * 0.71f)
    y += 0.11f * cos(x * 8.2f + t * 0.63f)
    val ridge = 1f - abs(sin(x * 5.0f + 1.8f * sin(y * 4.0f + t * 0.3f)))
    val r2 = ridge * ridge
    val mask = 0.5f + 0.5f * sin(x * 2.3f - y * 3.1f + t * 0.4f)
    return glow(bg, accent, r2 * r2 * r2 * (0.25f + 1.0f * mask) + 0.10f * r2 * mask)
}

private fun silk(
    u: Float,
    v: Float,
    t: Float,
    bg: Color,
    accent: Color,
    second: Color,
): Color {
    var x = u
    var y = v
    // Three drifting vortices give the curls.
    for (i in 0 until 3) {
        val cx = 0.5f + 0.55f * sin(t * (0.11f + i * 0.037f) + i * 2.1f)
        val cy = 0.9f + 0.75f * cos(t * (0.09f + i * 0.029f) + i * 1.3f)
        val dx = x - cx
        val dy = y - cy
        val angle = (if (i == 1) -3.4f else 3.0f) * exp(-(dx * dx + dy * dy) * 7f)
        val c = cos(angle)
        val s = sin(angle)
        x = cx + dx * c - dy * s
        y = cy + dx * s + dy * c
    }
    x += 0.16f * sin(y * 3.6f + t * 0.29f)
    y += 0.16f * sin(x * 3.0f - t * 0.24f)
    val ridge = 1f - abs(sin(x * 6.0f + 1.4f * sin(y * 2.8f - t * 0.2f)))
    val r2 = ridge * ridge
    val mask = 0.5f + 0.5f * sin(y * 2.6f + x * 1.7f + t * 0.33f)
    val base = lerp(bg, second, 0.16f * mask)
    return glow(base, accent, r2 * r2 * r2 * (0.3f + 0.9f * mask) + 0.18f * r2)
}

private fun chrome(
    u: Float,
    v: Float,
    t: Float,
    bg: Color,
    accent: Color,
): Color {
    val x = u + 0.035f * sin(v * 17f + t * 0.9f)
    val y = v + 0.035f * sin(u * 15f - t * 0.8f)
    var f = 0f
    for (i in 0 until 9) {
        // Blobs rise and re-enter well outside the screen, so the jump is never visible.
        val travel = (i * 0.83f + t * (0.035f + (i % 4) * 0.011f)) % 3.6f
        val cy = 2.9f - travel
        val cx = ((i * 0.618f) % 1f) * 1.8f - 0.4f + 0.14f * sin(t * 0.23f + i)
        val radius = 0.09f + (i % 3) * 0.045f
        val dx = x - cx
        val dy = y - cy
        f += radius * radius / (dx * dx + dy * dy + 0.0015f)
    }
    if (f < 0.55f) return bg
    if (f < 0.95f) return lerp(bg, accent, (f - 0.55f) * 0.5f)
    val d = (f - 1.08f) / 0.14f
    val rim = exp(-d * d)
    val reflection = 0.5f + 0.5f * sin(f * 3.2f + x * 11f + 2f * sin(y * 8f + t * 0.5f))
    return glow(bg, accent, 0.12f + 0.62f * reflection * reflection + 0.75f * rim)
}

private fun DrawScope.drawStrands(
    t: Float,
    accent: Color,
    second: Color,
) {
    val unit = min(size.width, size.height)
    val columns = 13
    val rows = (columns * size.height / size.width).toInt().coerceIn(6, 26)
    val step = unit * 0.018f
    val path = Path()
    for (row in 0 until rows) {
        for (col in 0 until columns) {
            val jitter = ((row * 31 + col * 17) % 13) / 13f
            var x = (col + jitter) / columns * size.width
            var y = (row + (jitter * 7f) % 1f) / rows * size.height
            val u = x / unit
            val v = y / unit
            val light = 0.5f + 0.5f * sin(u * 3.2f + t * 0.31f) * cos(v * 2.4f - t * 0.27f)
            path.reset()
            path.moveTo(x, y)
            repeat(16) {
                val px = x / unit
                val py = y / unit
                val angle = -1.57f + 1.3f * sin(px * 2.9f + t * 0.23f) + 1.1f * cos(py * 2.3f - t * 0.19f) +
                    0.5f * sin((px + py) * 4.1f + t * 0.41f)
                x += cos(angle) * step
                y += sin(angle) * step
                path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = lerp(second, accent, light).copy(alpha = 0.08f + 0.62f * light * light),
                style = Stroke(width = unit * (0.002f + 0.004f * jitter), cap = StrokeCap.Round),
            )
        }
    }
}

/**
 * Paints the field into a tiny bitmap and lets the screen stretch it smoothly.
 * Do not use drawVertices here: it crashed the Mali GPU driver (SIGSEGV on RenderThread).
 */
private class FieldBitmap {
    private var size = Size.Zero
    private var frames: List<ImageBitmap> = emptyList()
    private var canvases: List<ComposeCanvas> = emptyList()
    private var next = 0
    private val paint = Paint().apply { isAntiAlias = false }

    fun resize(newSize: Size) {
        if (newSize == size || newSize.minDimension <= 0f) return
        size = newSize
        val cell = sqrt(newSize.width * newSize.height / 4500f)
        val cols = (newSize.width / cell).toInt().coerceAtLeast(2)
        val rows = (newSize.height / cell).toInt().coerceAtLeast(2)
        // Two frames, so the one on screen is not rewritten while the GPU reads it.
        frames = List(2) { ImageBitmap(cols, rows) }
        canvases = frames.map { ComposeCanvas(it) }
    }

    fun draw(
        scope: DrawScope,
        field: (Float, Float) -> Color,
    ) {
        if (frames.isEmpty()) return
        next = 1 - next
        val image = frames[next]
        val canvas = canvases[next]
        val unit = size.minDimension
        for (row in 0 until image.height) {
            val v = (row + 0.5f) * size.height / image.height / unit
            for (col in 0 until image.width) {
                paint.color = field((col + 0.5f) * size.width / image.width / unit, v)
                canvas.drawRect(col.toFloat(), row.toFloat(), col + 1f, row + 1f, paint)
            }
        }
        scope.drawImage(
            image = image,
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            filterQuality = FilterQuality.Low,
        )
    }
}
