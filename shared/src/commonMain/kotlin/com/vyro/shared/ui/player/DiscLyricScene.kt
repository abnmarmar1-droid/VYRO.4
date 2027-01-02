package com.vyro.shared.ui.player

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.vyro.shared.model.LyricsEntry
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/** Black and white edit: words stack up beside a spinning disc made from the cover. */
@Composable
internal fun DiscLyricScene(
    lyrics: List<LyricsEntry>,
    lineIndex: Int,
    positionMs: Long,
    artist: String,
    thumbnail: String?,
    isPlaying: Boolean,
) {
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

    val words = lyrics.getOrNull(lineIndex)?.text.orEmpty().split(' ').filter { it.isNotBlank() }
    val revealed = revealedWords(lyrics, lineIndex, positionMs).coerceAtMost(words.size)
    // Up to four words on screen, then the next group starts on a flipped backdrop.
    val group = if (revealed > 0) (revealed - 1) / 4 else 0
    val visible = words.drop(group * 4).take(revealed - group * 4)
    val light = (lineIndex + group).mod(2) == 1
    val paper = if (light) Color(0xFFF7F7F7) else Color.Black
    val ink = if (light) Color(0xFF0A0A0A) else Color.White

    // Keep the disc on the physical right even when the app is in Arabic.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val landscape = maxWidth > maxHeight
        val disc = if (landscape) maxHeight * 0.52f else maxWidth * 0.62f

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(paper)
            if (visible.isEmpty()) {
                // Instrumental: a glowing eclipse.
                drawRect(Color.Black)
                val radius = size.minDimension * (0.24f + 0.015f * sin(clock * 3f))
                drawCircle(
                    Brush.radialGradient(
                        0f to Color.Black,
                        0.34f to Color.Black,
                        0.39f to Color.White,
                        1f to Color.Transparent,
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                )
            }
        }

        if (visible.isNotEmpty()) {
            val lines = stack(visible)
            val longest = lines.maxOf { it.length }
            val column = if (landscape) maxWidth * 0.5f else maxWidth * 0.8f
            val wanted = if (longest > 11) 40.sp else if (longest > 7) 50.sp else 62.sp
            val fitted = with(LocalDensity.current) { (column / (longest.coerceAtLeast(1) * 0.65f)).toSp() }
            val fontSize = if (fitted.value < wanted.value) fitted else wanted
            val style = TextStyle(color = ink, fontSize = fontSize, lineHeight = fontSize * 1.15f)
            Box(
                modifier =
                    Modifier
                        .offset(
                            x = if (landscape) maxWidth * 0.08f else maxWidth * 0.1f,
                            y = if (landscape) maxHeight * 0.24f else maxHeight * 0.58f,
                        ).width(if (landscape) maxWidth * 0.5f else maxWidth * 0.8f)
                        .graphicsLayer {
                            rotationZ = sin(clock * 2.3f) * 2.2f
                            translationY = sin(clock * 3.1f) * 6f
                        },
            ) {
                val content = lines.joinToString("\n")
                if (visible.size == 1 && (lineIndex + group).mod(3) == 0) {
                    // A lone word gets a hollow echo behind it.
                    Text(
                        text = content,
                        style = style.copy(drawStyle = Stroke(width = 2f)),
                        modifier = Modifier.graphicsLayer {
                            scaleX = 1.3f
                            scaleY = 1.3f
                        },
                    )
                }
                Text(text = content, style = style)
            }

            Box(
                modifier =
                    Modifier
                        .offset(
                            x = if (landscape) maxWidth * 0.62f else (maxWidth - disc) / 2,
                            y = if (landscape) maxHeight * 0.2f else maxHeight * 0.14f,
                        ).size(disc),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val side = min(size.width, size.height)
                    // Jewel case with its hinge.
                    drawRect(ink.copy(alpha = 0.5f), size = size, style = Stroke(width = 2f))
                    drawRect(ink.copy(alpha = 0.25f), size = Size(side * 0.07f, side), style = Stroke(width = 2f))
                }
                AsyncImage(
                    model = thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 0.9f
                                scaleY = 0.9f
                                rotationZ = clock * 90f
                            }.clip(CircleShape),
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(ink, radius = size.minDimension * 0.45f, style = Stroke(width = 4f))
                    drawCircle(paper, radius = size.minDimension * 0.06f)
                    drawCircle(ink, radius = size.minDimension * 0.08f, style = Stroke(width = 3f))
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val left = if (landscape) size.width * 0.62f else size.width * 0.2f
                val span = if (landscape) disc.toPx() else size.width * 0.6f
                val y = if (landscape) size.height * 0.8f else size.height * 0.5f
                drawLine(ink.copy(alpha = 0.6f), Offset(left, y), Offset(left + span, y), strokeWidth = 2f)
                for (i in 0 until 48) {
                    val x = left + span * i / 48f
                    val burst = abs(sin(i * 0.55f + clock * 7f) * sin(i * 0.17f - clock * 3f))
                    val height = 22.dp.toPx() * burst * burst * burst
                    drawLine(ink, Offset(x, y - height), Offset(x, y + height), strokeWidth = 3f)
                }
            }

            Text(
                text = artist,
                style = TextStyle(color = ink, fontSize = 12.sp),
                maxLines = 1,
                modifier =
                    Modifier.offset(
                        x = if (landscape) maxWidth * 0.62f else maxWidth * 0.2f,
                        y = if (landscape) maxHeight * 0.13f else maxHeight * 0.1f,
                    ),
            )
        }
    }
    }
}

private fun stack(words: List<String>): List<String> {
    val lines = mutableListOf<String>()
    for (word in words) {
        if (lines.isNotEmpty() && lines.last().length + word.length < 11) {
            lines[lines.lastIndex] = lines.last() + " " + word
        } else {
            lines += word
        }
    }
    return lines
}
