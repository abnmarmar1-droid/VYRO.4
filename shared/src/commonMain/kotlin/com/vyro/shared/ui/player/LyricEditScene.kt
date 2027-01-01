package com.vyro.shared.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vyro.shared.api.lyrics.LyricsUtils
import com.vyro.shared.generated.resources.*
import com.vyro.shared.model.LyricsEntry
import org.jetbrains.compose.resources.Font
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Kinetic lyric edit: a few words at a time, flat tinted backdrop and spinning stars. */
@Composable
internal fun LyricEditScene(
    color: Color,
    lyrics: List<LyricsEntry>,
    lineIndex: Int,
    positionMs: Long,
    title: String,
    artist: String,
) {
    val top = maxOf(color.red, color.green, color.blue).coerceAtLeast(0.05f)
    val accent = Color(color.red / top, color.green / top, color.blue / top)
    val dark = lineIndex >= 0 && (lineIndex / 2) % 2 == 1
    val background = if (dark) lerp(Color.Black, accent, 0.13f) else lerp(accent, Color.Black, 0.28f)
    val ink = if (dark) lerp(accent, Color.White, 0.65f) else lerp(Color.Black, accent, 0.2f)
    val halo = if (dark) accent else lerp(accent, Color.White, 0.75f)

    val line = lyrics.getOrNull(lineIndex)
    val chunks = remember(line) { chunkWords(line?.text.orEmpty()) }
    val chunkIndex =
        if (line == null || chunks.isEmpty()) {
            0
        } else {
            val words = line.text.split(' ').count { it.isNotBlank() }
            val length = (LyricsUtils.getLineEndTime(line, lyrics.getOrNull(lineIndex + 1)) - line.time)
                .coerceIn(400L, words * 600L + 600L)
            val progress = ((positionMs - line.time).toFloat() / length).coerceIn(0f, 0.999f)
            var passed = 0f
            val total = chunks.sumOf { it.length + 2 }.toFloat()
            chunks.indexOfFirst {
                passed += (it.length + 2) / total
                progress < passed
            }.coerceAtLeast(0)
        }
    val text = chunks.getOrNull(chunkIndex) ?: title

    val transition = rememberInfiniteTransition(label = "stars")
    val turn by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart),
        label = "turn",
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(background)
            val unit = min(size.width, size.height)
            val starColor = ink.copy(alpha = 0.85f)
            star(Offset(unit * 0.08f, unit * 0.1f), unit * 0.22f, 8, turn, starColor, filled = !dark)
            star(Offset(size.width - unit * 0.08f, size.height - unit * 0.18f), unit * 0.24f, 8, -turn, starColor, filled = !dark)
            star(Offset(size.width * 0.5f, size.height * 0.72f), unit * 0.06f, 4, turn * 2f, starColor, lineIndex % 2 == 0)
        }
        key(lineIndex, chunkIndex) {
            EditWords(text = text, variant = (lineIndex + chunkIndex).mod(3), ink = ink, halo = halo, dark = dark)
        }
        Text(
            text = artist,
            color = ink.copy(alpha = 0.7f),
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp),
        )
    }
}

@Composable
private fun EditWords(
    text: String,
    variant: Int,
    ink: Color,
    halo: Color,
    dark: Boolean,
) {
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, tween(220, easing = FastOutSlowInEasing)) }
    val family = FontFamily(Font(Res.font.nunito_black))
    val base =
        TextStyle(
            fontFamily = family,
            fontSize = 52.sp,
            lineHeight = 56.sp,
            letterSpacing = if (text.any { it.code in 0x0590..0x08FF }) 0.em else (-0.03).em,
            textAlign = TextAlign.Center,
        )
    val stroke = with(LocalDensity.current) { 18.dp.toPx() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.padding(horizontal = 40.dp),
    ) {
        if (variant == 1) {
            // Oversized faded copy behind the words.
            Text(
                text = text,
                style = base.copy(fontSize = 96.sp, color = ink.copy(alpha = 0.16f)),
                maxLines = 1,
                softWrap = false,
                modifier =
                    Modifier
                        .graphicsLayer { translationX = (1f - pop.value) * 120f }
                        .blur(2.dp, BlurredEdgeTreatment.Unbounded),
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier.graphicsLayer {
                    val scale = 1.35f - 0.35f * pop.value
                    scaleX = scale
                    scaleY = scale
                    alpha = 0.3f + 0.7f * pop.value
                },
        ) {
            if (variant == 2) {
                // Sticker outline around the word.
                Text(text = text, style = base.copy(color = ink, drawStyle = Stroke(width = stroke * 1.4f, join = StrokeJoin.Round)))
                Text(text = text, style = base.copy(color = halo, drawStyle = Stroke(width = stroke, join = StrokeJoin.Round)))
                Text(text = text, style = base.copy(color = ink))
            } else {
                Text(
                    text = text,
                    style = base.copy(color = ink, shadow = Shadow(color = halo, blurRadius = if (dark) 38f else 28f)),
                )
            }
        }
    }
}

private fun chunkWords(line: String): List<String> {
    val chunks = mutableListOf<String>()
    var current = ""
    var count = 0
    for (word in line.split(' ').filter { it.isNotBlank() }) {
        if (count > 0 && (count == 3 || current.length + word.length + 1 > 13)) {
            chunks += current
            current = ""
            count = 0
        }
        current = if (count == 0) word else "$current $word"
        count++
    }
    if (count > 0) chunks += current
    return chunks
}

private fun DrawScope.star(
    center: Offset,
    radius: Float,
    points: Int,
    degrees: Float,
    color: Color,
    filled: Boolean,
) {
    val path = Path()
    for (i in 0 until points * 2) {
        val angle = (degrees / 180f + i.toFloat() / points) * PI.toFloat()
        val r = if (i % 2 == 0) radius else radius * 0.24f
        val x = center.x + cos(angle) * r
        val y = center.y + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    if (filled) drawPath(path, color) else drawPath(path, color, style = Stroke(width = radius * 0.04f))
}
