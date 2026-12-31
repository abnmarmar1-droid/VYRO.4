/*
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vyro.shared.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.vyro.shared.equalizer.AudioSpectrumMeter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sqrt

/** Collects the live output spectrum only while an audio-reactive player surface is active. */
@Composable
internal fun rememberPlayerAudioSpectrum(active: Boolean): FloatArray {
    var levels by remember { mutableStateOf(FloatArray(AudioSpectrumMeter.frequencies.size)) }

    DisposableEffect(active) {
        if (active) AudioSpectrumMeter.addConsumer()
        onDispose {
            if (active) AudioSpectrumMeter.removeConsumer()
        }
    }

    LaunchedEffect(active) {
        if (!active) {
            levels = FloatArray(AudioSpectrumMeter.frequencies.size)
            return@LaunchedEffect
        }

        while (true) {
            levels = withContext(Dispatchers.Default) { AudioSpectrumMeter.levels() }
            delay(48)
        }
    }

    return levels
}

/** A smoothed low/mid-frequency envelope for beat-responsive artwork effects. */
internal fun audioReactivePulse(levels: FloatArray): Float {
    if (levels.isEmpty()) return 0f
    val bassEnd = minOf(5, levels.size)
    val midEnd = minOf(12, levels.size)
    var bassTotal = 0f
    for (index in 0 until bassEnd) bassTotal += levels[index]
    var midTotal = 0f
    for (index in bassEnd until midEnd) midTotal += levels[index]
    val bass = bassTotal / bassEnd
    val midCount = midEnd - bassEnd
    val mids = if (midCount > 0) midTotal / midCount else bass
    return (bass * 0.72f + mids * 0.28f).coerceIn(0f, 1f)
}

/** Maps logarithmic FFT bands to a dense, smooth row of vertical visualizer bars. */
internal fun spectrumBarAmplitude(
    levels: FloatArray,
    barIndex: Int,
    barCount: Int,
): Float {
    if (levels.isEmpty() || barCount <= 1) return 0.08f
    val horizontalPosition = barIndex.coerceIn(0, barCount - 1).toFloat() / (barCount - 1)
    // Low frequencies sit in the middle; high frequencies fan out symmetrically to both sides.
    val distanceFromCenter = abs(horizontalPosition - 0.5f) * 2f
    val position = distanceFromCenter * levels.lastIndex
    val lower = floor(position).toInt().coerceIn(0, levels.lastIndex)
    val upper = (lower + 1).coerceAtMost(levels.lastIndex)
    val fraction = position - lower
    val interpolated = levels[lower] + (levels[upper] - levels[lower]) * fraction
    return (0.08f + sqrt(interpolated.coerceIn(0f, 1f)) * 0.88f).coerceIn(0.08f, 1f)
}
