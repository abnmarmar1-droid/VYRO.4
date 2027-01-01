package com.vyro.shared.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
internal actual fun rememberFlowShader(source: String): ((Float, Size, Color, Color) -> Brush)? = null
