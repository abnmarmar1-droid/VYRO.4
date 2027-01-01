package com.vyro.shared.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import coil3.compose.rememberAsyncImagePainter
import com.vyro.shared.generated.resources.*
import com.vyro.shared.settings.Settings
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.max

/** Color of the current song cover, published by the player. */
object AppBackgroundState {
    var coverColor by mutableStateOf<Color?>(null)
}

internal val AppWallpapers: List<DrawableResource>
    get() =
        listOf(
            Res.drawable.app_bg_1,
            Res.drawable.app_bg_2,
            Res.drawable.app_bg_3,
            Res.drawable.app_bg_4,
            Res.drawable.app_bg_5,
            Res.drawable.app_bg_6,
            Res.drawable.app_bg_7,
        )

internal const val CustomBackgroundPrefix = "file:"

/** Null means plain smooth black. Values: "", "1".."7", or "file:<path>". */
@Composable
internal fun rememberAppWallpaper(): Painter? {
    val value = Settings.shared.appBackground
    if (value.startsWith(CustomBackgroundPrefix)) {
        return rememberAsyncImagePainter(model = "file://" + value.removePrefix(CustomBackgroundPrefix))
    }
    val resource = value.toIntOrNull()?.let { AppWallpapers.getOrNull(it - 1) } ?: return null
    return painterResource(resource)
}

internal fun DrawScope.drawWallpaper(
    painter: Painter,
    coverColor: Color?,
) {
    val source = painter.intrinsicSize
    val known = source != Size.Unspecified && source.width > 0f && source.height > 0f
    val scale = if (known) max(size.width / source.width, size.height / source.height) else 1f
    val target = if (known) Size(source.width * scale, source.height * scale) else size
    clipRect {
        translate((size.width - target.width) / 2f, (size.height - target.height) / 2f) {
            with(painter) {
                draw(target, colorFilter = coverColor?.let { ColorFilter.tint(it, BlendMode.Color) })
            }
        }
    }
    // Keeps text readable over bright wallpapers.
    drawRect(Color.Black.copy(alpha = 0.35f))
}
