package com.vyro.shared.ui.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Set by the rotate button in fullscreen; read by the platform when it picks the orientation. */
object FullscreenOrientation {
    var portrait by mutableStateOf(false)
}
