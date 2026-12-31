package com.vyro.shared.ui.player

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlayerAudioSpectrumTest {
    @Test
    fun pulseUsesBassAndMidBands() {
        val spectrum = FloatArray(18).also { values ->
            for (index in 0 until 5) values[index] = 1f
        }

        assertEquals(0.72f, audioReactivePulse(spectrum), 0.001f)
    }

    @Test
    fun waveformBarsMapTheWholeSpectrum() {
        val spectrum = floatArrayOf(1f, 0.25f, 0f)

        assertEquals(0.08f, spectrumBarAmplitude(spectrum, 0, 3), 0.001f)
        assertEquals(0.96f, spectrumBarAmplitude(spectrum, 1, 3), 0.001f)
        assertEquals(0.08f, spectrumBarAmplitude(spectrum, 2, 3), 0.001f)
    }

    @Test
    fun emptySpectrumProducesQuietBars() {
        assertEquals(0.08f, spectrumBarAmplitude(floatArrayOf(), 0, 56), 0.001f)
        assertTrue(audioReactivePulse(floatArrayOf()) == 0f)
    }
}
