package com.vyro.shared.ui.player

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush

@Composable
internal actual fun rememberFlowShader(source: String): ((Float, Size, Color, Color) -> Brush)? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    return remember(source) {
        // A shader the device cannot compile falls back instead of crashing.
        runCatching { RuntimeShader(source) }.getOrNull()?.let { shader ->
            val draw: (Float, Size, Color, Color) -> Brush = { time, size, accent, second ->
                shader.setFloatUniform("res", size.width, size.height)
                shader.setFloatUniform("time", time)
                shader.setFloatUniform("accent", accent.red, accent.green, accent.blue)
                shader.setFloatUniform("second", second.red, second.green, second.blue)
                ShaderBrush(shader)
            }
            draw
        }
    }
}
