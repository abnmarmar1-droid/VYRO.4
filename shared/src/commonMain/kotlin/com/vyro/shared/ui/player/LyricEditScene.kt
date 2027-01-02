package com.vyro.shared.ui.player

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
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
    isPlaying: Boolean,
    thumbnail: String?,
) {
    val top = maxOf(color.red, color.green, color.blue).coerceAtLeast(0.05f)
    val spread = top - minOf(color.red, color.green, color.blue)
    val accent =
        if (spread / top < 0.18f) {
            Color(0.88f, 0.6f, 0.9f)
        } else {
            Color(color.red / top, color.green / top, color.blue / top)
        }
    val soft = lerp(accent, Color(0.66f, 0.6f, 0.68f), 0.35f)
    // Beat-like clock: the backdrop flips about every half second while music plays.
    var clock by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        var last = 0L
        while (isPlaying) {
            withFrameNanos { now ->
                if (last != 0L) clock += (now - last) / 1_000_000_000f
                last = now
            }
        }
    }
    val beat = (clock / 0.47f).toInt()
    val dark = beat % 2 == 1
    val sinceFlip = clock / 0.47f - beat
    val background = if (dark) lerp(Color.Black, soft, 0.16f) else lerp(soft, Color.White, 0.14f)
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
    // Words of the current chunk appear one after another.
    val wordsBefore = chunks.take(chunkIndex).sumOf { it.split(' ').size }
    val visibleWords = (revealedWords(lyrics, lineIndex, positionMs) - wordsBefore).coerceAtLeast(1)
    // Every other group of four lines shows the cover behind the tint.
    val showCover = thumbnail != null && lineIndex >= 0 && (lineIndex / 4) % 2 == 1

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (showCover) {
            AsyncImage(
                model = thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(background.copy(alpha = if (showCover) 0.82f else 1f))
            // Light swells in the middle right after each flip, then settles.
            val glow = (1f - sinceFlip) * if (dark) 0.22f else 0.45f
            drawRect(
                Brush.radialGradient(
                    colors = listOf(halo.copy(alpha = glow), Color.Transparent),
                    center = center,
                    radius = size.maxDimension * 0.55f,
                ),
            )
            val unit = min(size.width, size.height)
            val kick = 1f + 0.16f * (1f - sinceFlip) * (1f - sinceFlip)
            val starColor = ink.copy(alpha = 0.85f)
            val spin = clock * 38f
            star(Offset(unit * 0.08f, unit * 0.1f), unit * 0.24f * kick, 8, spin, starColor, filled = !dark)
            star(Offset(size.width - unit * 0.08f, size.height - unit * 0.18f), unit * 0.26f * kick, 8, -spin, starColor, filled = !dark)
            star(Offset(size.width * 0.5f, size.height * 0.74f), unit * 0.07f * kick, 4, spin * 2.4f, starColor, beat % 4 < 2)
        }
        AnimatedContent(
            targetState = Triple(lineIndex, chunkIndex, text),
            transitionSpec = {
                fadeIn(tween(60)).togetherWith(fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.8f))
            },
            contentAlignment = Alignment.Center,
            label = "editWords",
        ) { (line, chunk, words) ->
            val current = line == lineIndex && chunk == chunkIndex
            EditWords(
                text = words,
                visibleWords = if (current) visibleWords else Int.MAX_VALUE,
                variant = (line + chunk).mod(3),
                tilt = if ((line + chunk).mod(2) == 0) 1f else -1f,
                ink = ink,
                halo = halo,
                dark = dark,
            )
        }
        Text(
            text = artist,
            color = ink.copy(alpha = 0.7f),
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 96.dp),
        )
    }
}

@Composable
private fun EditWords(
    text: String,
    visibleWords: Int,
    variant: Int,
    tilt: Float,
    ink: Color,
    halo: Color,
    dark: Boolean,
) {
    val pop = remember { Animatable(0f) }
    val drift = remember { Animatable(0f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, tween(190, easing = FastOutSlowInEasing)) }
    LaunchedEffect(Unit) { drift.animateTo(1f, tween(2600, easing = LinearEasing)) }
    val family = FontFamily(Font(Res.font.nunito_black))
    val base =
        TextStyle(
            fontFamily = family,
            fontSize = if (text.length > 9) 48.sp else 58.sp,
            lineHeight = 60.sp,
            letterSpacing = if (text.any { it.code in 0x0590..0x08FF }) 0.em else (-0.03).em,
            textAlign = TextAlign.Center,
        )
    val arabic = text.any { it.code in 0x0590..0x08FF }
    // A thick outline fills Arabic letters into a blob.
    val stroke = with(LocalDensity.current) { (if (arabic) 9.dp else 13.dp).toPx() }
    val shown = text.split(' ').take(visibleWords.coerceAtLeast(1)).joinToString(" ")

    val longest = text.split(' ').maxOf { it.length }.coerceAtLeast(1)
    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .padding(horizontal = 28.dp)
                .blur((12f * (1f - pop.value)).dp, BlurredEdgeTreatment.Unbounded),
    ) {
        // Leave room for the zoom; the system font scale is already counted by toSp().
        val fitted = with(LocalDensity.current) { (maxWidth / (longest * 0.75f)).toSp() }
        val sized = if (fitted.value < base.fontSize.value) base.copy(fontSize = fitted, lineHeight = fitted * 1.1f) else base
        // Oversized faded copy that keeps spreading behind the words.
        if (variant != 2) {
            Text(
                text = shown,
                style = sized.copy(color = ink.copy(alpha = 0.18f)),
                maxLines = 1,
                softWrap = false,
                modifier =
                    Modifier
                        .graphicsLayer {
                            val spread = 1.45f + 0.45f * drift.value
                            scaleX = spread
                            scaleY = spread
                            rotationZ = tilt * (2f - 5f * drift.value)
                        }.blur(2.dp, BlurredEdgeTreatment.Unbounded),
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier.graphicsLayer {
                    // Slam in from large, then keep creeping closer and leaning.
                    val scale = 1f + 0.6f * (1f - pop.value) + 0.16f * drift.value
                    scaleX = scale
                    scaleY = scale
                    rotationZ = tilt * (7f * (1f - pop.value) - 3f + 6f * drift.value)
                    translationY = tilt * 22f * (drift.value - 0.5f)
                    alpha = 0.35f + 0.65f * pop.value
                },
        ) {
            if (variant == 2) {
                // Sticker outline around the word.
                Text(text = shown, style = sized.copy(color = ink, drawStyle = Stroke(width = stroke * 1.4f, join = StrokeJoin.Round)))
                Text(text = shown, style = sized.copy(color = halo, drawStyle = Stroke(width = stroke, join = StrokeJoin.Round)))
                Text(text = shown, style = sized.copy(color = ink))
            } else {
                Text(
                    text = shown,
                    style = sized.copy(color = ink, shadow = Shadow(color = halo, blurRadius = if (dark) 38f else 28f)),
                )
            }
        }
    }
}

/** How many words of the line have been sung, spread evenly over its duration. */
internal fun revealedWords(
    lyrics: List<LyricsEntry>,
    index: Int,
    positionMs: Long,
): Int {
    val line = lyrics.getOrNull(index) ?: return Int.MAX_VALUE
    val words = line.text.split(' ').count { it.isNotBlank() }
    val length =
        (LyricsUtils.getLineEndTime(line, lyrics.getOrNull(index + 1)) - line.time)
            .coerceIn(400L, words * 600L + 600L)
    return (((positionMs - line.time).toFloat() / length).coerceIn(0f, 0.999f) * words).toInt() + 1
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
